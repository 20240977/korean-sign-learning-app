package com.feeling.koreansigns.core.data

import com.feeling.koreansigns.core.data.db.ContentDao
import com.feeling.koreansigns.core.data.db.toDomain
import com.feeling.koreansigns.core.domain.CardCatalogPort
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.LearningCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomCardCatalogAdapter
    @Inject
    constructor(
        private val contentDao: ContentDao,
    ) : CardCatalogPort {
        override fun observePublishedCards(): Flow<List<LearningCard>> =
            contentDao.observePublished().map { records -> records.map { it.toDomain() } }

        override suspend fun getCard(id: CardId): LearningCard? = contentDao.get(id.value)?.toDomain()
    }
