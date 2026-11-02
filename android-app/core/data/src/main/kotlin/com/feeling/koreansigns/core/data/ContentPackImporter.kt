package com.feeling.koreansigns.core.data

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import androidx.room.withTransaction
import com.feeling.koreansigns.core.data.db.AudioAssetEntity
import com.feeling.koreansigns.core.data.db.CardTranslationEntity
import com.feeling.koreansigns.core.data.db.ContentCardEntity
import com.feeling.koreansigns.core.data.db.ContentPackEntity
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContentPackImporter
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val database: FeelingDatabase,
    ) {
        private val interfaceCopies = ConcurrentHashMap<String, Map<String, String>>()

        suspend fun interfaceCopy(locale: String): Map<String, String> =
            withContext(Dispatchers.IO) {
                val language =
                    when {
                        locale.startsWith("ja") -> "ja"
                        locale.startsWith("ko") -> "ko"
                        locale.startsWith("zh") -> "zh-Hans"
                        else -> "en"
                    }
                interfaceCopies.getOrPut(language) {
                    context.assets.open("content/ui/$language.json").bufferedReader().use { reader ->
                        Json
                            .parseToJsonElement(
                                reader.readText(),
                            ).jsonObject
                            .mapValues { it.value.jsonPrimitive.content }
                    }
                }
            }

        suspend fun seed(): Boolean =
            withContext(Dispatchers.IO) {
                val bytes = context.assets.open("content/manifest.json").use { it.readBytes() }
                val manifest = Json.parseToJsonElement(bytes.decodeToString()).jsonObject
                val version = manifest.text("contentVersion").toLong()
                val localeHashes =
                    listOf("en", "ko", "ja", "zh-Hans").joinToString("") { locale ->
                        context.assets.open("content/locales/$locale.json").use { hash(it.readBytes()) }
                    }
                val digest = hash(bytes + localeHashes.encodeToByteArray())
                // Pack assets are immutable inside the installed APK and verified before the first commit.
                // Avoid decoding every image and probing every audio file on subsequent cold starts.
                val installed = database.contentDao().getPack()
                if (installed?.version == version) {
                    require(installed.sha256 == digest) { "Changed content must increment its version" }
                    return@withContext false
                }
                val prepared = prepare(manifest)
                database.withTransaction {
                    val dao = database.contentDao()
                    val current = dao.getPack()
                    require(current == null || version >= current.version) { "Content downgrade is not supported" }
                    if (current?.version == version) {
                        require(current.sha256 == digest) { "Changed content must increment its version" }
                        return@withTransaction false
                    }
                    dao.unpublishAll()
                    dao.upsertCards(prepared.cards)
                    dao.upsertTranslations(prepared.translations)
                    dao.upsertAudioAssets(prepared.audio)
                    dao.upsertPack(ContentPackEntity(version = version, sha256 = digest))
                    true
                }
            }

        private fun prepare(manifest: JsonObject): PreparedPack {
            val cards = manifest.getValue("cards").jsonArray
            require(cards.size == CARD_COUNT)
            require(cards.map { it.jsonObject.text("id") }.distinct().size == CARD_COUNT)
            val translations =
                listOf("en", "ko", "ja", "zh-Hans").associateWith { locale ->
                    context.assets.open("content/locales/$locale.json").bufferedReader().use {
                        Json
                            .parseToJsonElement(it.readText())
                            .jsonObject
                            .getValue("cards")
                            .jsonObject
                    }
                }
            val result = PreparedPack()
            cards.forEach { element ->
                val card = element.jsonObject
                val id = card.text("id")
                val image = card.getValue("image").jsonObject
                val imageBytes = verifiedBytes(image)
                val bitmap = requireNotNull(BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size))
                bitmap.recycle()
                result.cards +=
                    ContentCardEntity(
                        id,
                        card.text("korean"),
                        card.text("romanization"),
                        card.text("categoryId"),
                        card.text("sortOrder").toInt(),
                        "content/${image.text("path")}",
                        manifest.text("contentVersion").toInt(),
                        true,
                    )
                translations.forEach { (locale, entries) ->
                    val copy = entries.getValue(id).jsonObject
                    require(copy.text("meaning").isNotBlank() && copy.text("explanation").isNotBlank())
                    result.translations +=
                        CardTranslationEntity(
                            id,
                            locale,
                            copy.text("meaning"),
                            copy.text("explanation"),
                            copy.text("reviewStatus"),
                        )
                }
                val audio = card.getValue("audio").jsonArray
                require(audio.isNotEmpty())
                audio.forEach { result.audio += audioEntity(id, it.jsonObject) }
            }
            return result
        }

        private fun audioEntity(
            id: String,
            audio: JsonObject,
        ): AudioAssetEntity {
            verifiedBytes(audio)
            val assetPath = "content/${audio.text("path")}"
            val retriever = MediaMetadataRetriever()
            val duration =
                try {
                    context.assets.openFd(assetPath).use {
                        retriever.setDataSource(it.fileDescriptor, it.startOffset, it.length)
                        requireNotNull(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)).toLong()
                    }
                } finally {
                    retriever.release()
                }
            require(duration > 0)
            return AudioAssetEntity(
                cardId = id,
                provider = audio.text("provider"),
                assetPath = assetPath,
                mimeType = audio.text("mimeType"),
                durationMillis = duration,
                sha256 = audio.text("sha256"),
            )
        }

        private fun verifiedBytes(asset: JsonObject): ByteArray {
            val path = asset.text("path")
            require(path.matches(Regex("(?:images|audio)/[a-z0-9/.-]+")) && ".." !in path.split('/'))
            val bytes = context.assets.open("content/$path").use { it.readBytes() }
            require(bytes.isNotEmpty() && bytes.size.toLong() == asset.text("bytes").toLong())
            require(hash(bytes) == asset.text("sha256")) { "Corrupt asset: $path" }
            return bytes
        }

        private fun hash(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        private fun JsonObject.text(key: String): String = getValue(key).jsonPrimitive.content

        private class PreparedPack {
            val cards = mutableListOf<ContentCardEntity>()
            val translations = mutableListOf<CardTranslationEntity>()
            val audio = mutableListOf<AudioAssetEntity>()
        }

        private companion object {
            const val CARD_COUNT = 100
        }
    }
