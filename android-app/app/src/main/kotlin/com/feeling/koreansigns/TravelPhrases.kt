@file:Suppress("MaxLineLength", "ktlint:standard:max-line-length")

package com.feeling.koreansigns

import com.feeling.koreansigns.core.domain.CategoryId

// Short Korean phrases a traveller can use at the kind of place a sign marks.
// AI self-reviewed development copy; no native-speaker review.
data class TravelPhrase(
    val korean: String,
    val romanization: String,
    val translations: Map<String, String>,
)

private fun phrase(
    korean: String,
    romanization: String,
    en: String,
    ja: String,
    zh: String,
) = TravelPhrase(korean, romanization, mapOf("en" to en, "ja" to ja, "zh-Hans" to zh))

object TravelPhrases {
    private val byCategory =
        mapOf(
            CategoryId.TRANSPORT to
                listOf(
                    phrase("이 역 어디예요?", "i yeok eo-di-ye-yo?", "Where is this station?", "この駅はどこですか？", "这个站在哪里？"),
                    phrase("여기서 갈아타요?", "yeo-gi-seo ga-ra-ta-yo?", "Do I transfer here?", "ここで乗り換えますか？", "在这里换乘吗？"),
                    phrase(
                        "교통카드 충전해 주세요.",
                        "gyo-tong-ka-deu chung-jeon-hae ju-se-yo.",
                        "Please top up my transit card.",
                        "交通カードをチャージしてください。",
                        "请帮我给交通卡充值。",
                    ),
                    phrase(
                        "이 버스 시내 가요?",
                        "i beo-seu si-nae ga-yo?",
                        "Does this bus go downtown?",
                        "このバスは市内に行きますか？",
                        "这辆公交车去市区吗？",
                    ),
                ),
            CategoryId.FOOD to
                listOf(
                    phrase("메뉴판 주세요.", "me-nyu-pan ju-se-yo.", "Can I have the menu?", "メニューをください。", "请给我菜单。"),
                    phrase("이거 하나 주세요.", "i-geo ha-na ju-se-yo.", "One of these, please.", "これを一つください。", "请给我一个这个。"),
                    phrase("안 맵게 해 주세요.", "an maep-ge hae ju-se-yo.", "Not spicy, please.", "辛くしないでください。", "请不要做辣的。"),
                    phrase("포장해 주세요.", "po-jang-hae ju-se-yo.", "Please make it to go.", "持ち帰りでお願いします。", "请帮我打包。"),
                ),
            CategoryId.STAY to
                listOf(
                    phrase(
                        "체크인하고 싶어요.",
                        "che-keu-in-ha-go si-peo-yo.",
                        "I'd like to check in.",
                        "チェックインしたいです。",
                        "我想办理入住。",
                    ),
                    phrase(
                        "짐 맡길 수 있어요?",
                        "jim mat-gil su i-sseo-yo?",
                        "Can I leave my bags?",
                        "荷物を預けられますか？",
                        "可以寄存行李吗？",
                    ),
                    phrase(
                        "입장료가 얼마예요?",
                        "ip-jang-nyo-ga eol-ma-ye-yo?",
                        "How much is admission?",
                        "入場料はいくらですか？",
                        "门票多少钱？",
                    ),
                    phrase(
                        "사진 찍어 주실 수 있어요?",
                        "sa-jin jji-geo ju-sil su i-sseo-yo?",
                        "Could you take a photo for me?",
                        "写真を撮っていただけますか？",
                        "能帮我拍张照吗？",
                    ),
                ),
            CategoryId.DAILY to
                listOf(
                    phrase("얼마예요?", "eol-ma-ye-yo?", "How much is it?", "いくらですか？", "多少钱？"),
                    phrase("카드 돼요?", "ka-deu dwae-yo?", "Can I pay by card?", "カードは使えますか？", "可以刷卡吗？"),
                    phrase("봉투 주세요.", "bong-tu ju-se-yo.", "A bag, please.", "袋をください。", "请给我一个袋子。"),
                    phrase(
                        "몇 시까지 해요?",
                        "myeot si-kka-ji hae-yo?",
                        "What time do you close?",
                        "何時まで営業していますか？",
                        "营业到几点？",
                    ),
                ),
            CategoryId.SAFETY to
                listOf(
                    phrase("도와주세요!", "do-wa-ju-se-yo!", "Help me, please!", "助けてください！", "请帮帮我！"),
                    phrase(
                        "여기 들어가도 돼요?",
                        "yeo-gi deu-reo-ga-do dwae-yo?",
                        "May I go in here?",
                        "ここに入ってもいいですか？",
                        "这里可以进去吗？",
                    ),
                    phrase("화장실 어디예요?", "hwa-jang-sil eo-di-ye-yo?", "Where is the restroom?", "トイレはどこですか？", "洗手间在哪里？"),
                    phrase(
                        "119에 전화해 주세요.",
                        "il-il-gu-e jeon-hwa-hae ju-se-yo.",
                        "Please call 119.",
                        "119に電話してください。",
                        "请拨打119。",
                    ),
                ),
        )

    fun forCategory(category: CategoryId): List<TravelPhrase> = byCategory.getValue(category)
}
