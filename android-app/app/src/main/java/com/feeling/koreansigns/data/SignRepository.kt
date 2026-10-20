package com.feeling.koreansigns.data

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.feeling.koreansigns.R

enum class AppLanguage(val shortLabel: String) { EN("EN"), JA("日本語"), ZH("中文") }
enum class SignCategory(val emoji: String) { TRANSPORT("🚇"), FOOD("🍜") }

data class SignCard(
    val id: String,
    val korean: String,
    val romanization: String,
    val meaning: String,
    val note: String,
    val category: SignCategory,
    @DrawableRes val imageRes: Int,
    @RawRes val audioRes: Int
)

object SignRepository {
    val cards = listOf(
        SignCard("subway", "지하철", "ji-ha-cheol", "Subway", "Marks a subway entrance or nearby direction sign.", SignCategory.TRANSPORT, R.drawable.transport_subway, R.raw.transport_subway),
        SignCard("station", "서울역", "seo-ul-yeok", "Seoul Station", "A major station name. 역 at the end of a place name means station.", SignCategory.TRANSPORT, R.drawable.transport_station, R.raw.transport_station),
        SignCard("platform", "승강장", "seung-gang-jang", "Platform", "Follow this sign to the area where passengers board trains or subway cars.", SignCategory.TRANSPORT, R.drawable.transport_platform, R.raw.transport_platform),
        SignCard("exit", "출구", "chul-gu", "Exit", "Usually appears on bright yellow station signs that guide you outside.", SignCategory.TRANSPORT, R.drawable.transport_exit, R.raw.transport_exit),
        SignCard("transfer", "환승", "hwan-seung", "Transfer", "Follow this sign when changing to another subway line or transport service.", SignCategory.TRANSPORT, R.drawable.transport_transfer, R.raw.transport_transfer),
        SignCard("train_station", "기차역", "gi-cha-yeok", "Train station", "Marks a railway station for intercity trains such as KTX or SRT.", SignCategory.TRANSPORT, R.drawable.transport_train_station, R.raw.transport_train_station),
        SignCard("bus_stop", "버스 정류장", "beo-seu jeong-ryu-jang", "Bus stop", "Marks the roadside place where city and local buses pick up passengers.", SignCategory.TRANSPORT, R.drawable.transport_bus_stop, R.raw.transport_bus_stop),
        SignCard("express_bus", "고속버스", "go-sok-beo-seu", "Express bus", "Look for this at terminals when traveling by bus to another city.", SignCategory.TRANSPORT, R.drawable.transport_express_bus, R.raw.transport_express_bus),
        SignCard("terminal", "터미널", "teo-mi-neol", "Terminal", "The Korean spelling of terminal, used for major transport buildings.", SignCategory.TRANSPORT, R.drawable.transport_terminal, R.raw.transport_terminal),
        SignCard("airport_bus", "공항버스", "gong-hang-beo-seu", "Airport bus", "Marks a bus or stop that travels to an airport.", SignCategory.TRANSPORT, R.drawable.transport_airport_bus, R.raw.transport_airport_bus),
        SignCard("taxi_stand", "택시 승강장", "taek-si seung-gang-jang", "Taxi stand", "A designated place to board taxis at airports, stations, and busy areas.", SignCategory.TRANSPORT, R.drawable.transport_taxi_stand, R.raw.transport_taxi_stand),
        SignCard("vacant_taxi", "빈차", "bin-cha", "Vacant taxi", "A red 빈차 light means the taxi is empty and available for hire.", SignCategory.TRANSPORT, R.drawable.transport_vacant_taxi, R.raw.transport_vacant_taxi),
        SignCard("reserved_taxi", "예약", "ye-yak", "Reserved", "This taxi is already booked; 휴무 means it is off duty.", SignCategory.TRANSPORT, R.drawable.transport_reserved_taxi, R.raw.transport_reserved_taxi),
        SignCard("bike_rental", "자전거 대여소", "ja-jeon-geo dae-yeo-so", "Bicycle rental", "A station where public bicycles can be rented and returned.", SignCategory.TRANSPORT, R.drawable.transport_bike_rental, R.raw.transport_bike_rental),
        SignCard("transit_card", "교통카드", "gyo-tong-ka-deu", "Transit card", "Look for this where rechargeable bus and subway cards are sold or accepted.", SignCategory.TRANSPORT, R.drawable.transport_transit_card, R.raw.transport_transit_card),
        SignCard("card_topup", "카드 충전", "ka-deu chung-jeon", "Card top-up", "Marks a machine or counter where money can be added to a transit card.", SignCategory.TRANSPORT, R.drawable.transport_card_topup, R.raw.transport_card_topup),
        SignCard("ticket_machine", "무인 발권기", "mu-in bal-gwon-gi", "Ticket machine", "A self-service machine for buying or printing tickets.", SignCategory.TRANSPORT, R.drawable.transport_ticket_machine, R.raw.transport_ticket_machine),
        SignCard("tourist_info", "관광안내소", "gwan-gwang-an-nae-so", "Tourist information", "Find this counter when you need directions, maps, or travel help.", SignCategory.TRANSPORT, R.drawable.transport_tourist_info, R.raw.transport_tourist_info),
        SignCard("ticket_office", "매표소", "mae-pyo-so", "Ticket office", "A staffed place that sells tickets at stations, terminals, and attractions.", SignCategory.TRANSPORT, R.drawable.transport_ticket_office, R.raw.transport_ticket_office),
        SignCard("restroom", "화장실", "hwa-jang-sil", "Restroom", "One of the most useful signs in stations, terminals, and public facilities.", SignCategory.TRANSPORT, R.drawable.transport_restroom, R.raw.transport_restroom),
        SignCard("dakgalbi", "닭갈비", "dak-gal-bi", "Spicy stir-fried chicken", "Spicy chicken stir-fried with cabbage and rice cakes, often finished with fried rice.", SignCategory.FOOD, R.drawable.food_dakgalbi, R.raw.food_dakgalbi),
        SignCard("donkatsu", "돈까스", "don-kka-seu", "Pork cutlet", "Breaded fried pork cutlets with sauce, rice, cabbage, and soup.", SignCategory.FOOD, R.drawable.food_donkatsu, R.raw.food_donkatsu),
        SignCard("budae_jjigae", "부대찌개", "bu-dae-jji-gae", "Army-base stew", "A spicy stew with sausage, ham, beans, tofu, and instant noodles.", SignCategory.FOOD, R.drawable.food_budae_jjigae, R.raw.food_budae_jjigae),
        SignCard("gamjatang", "감자탕", "gam-ja-tang", "Pork backbone stew", "Pork backbone stew with potatoes, greens, and perilla seeds.", SignCategory.FOOD, R.drawable.food_gamjatang, R.raw.food_gamjatang),
        SignCard("samgyeopsal", "삼겹살", "sam-gyeop-sal", "Grilled pork belly", "Thick pork belly slices grilled at the table with wraps and side dishes.", SignCategory.FOOD, R.drawable.food_samgyeopsal, R.raw.food_samgyeopsal),
        SignCard("jokbal", "족발", "jok-bal", "Braised pig's trotters", "Soy-braised pig's trotters sliced for sharing with wraps and sauces.", SignCategory.FOOD, R.drawable.food_jokbal, R.raw.food_jokbal),
        SignCard("bunsikjip", "분식집", "bun-sik-jip", "Korean snack shop", "Sells tteokbokki, gimbap, fish cake, and fried snacks.", SignCategory.FOOD, R.drawable.food_bunsikjip, R.raw.food_bunsikjip),
        SignCard("gopchang", "곱창", "gop-chang", "Grilled intestines", "Beef or pork intestines grilled with vegetables, often followed by fried rice.", SignCategory.FOOD, R.drawable.food_gopchang, R.raw.food_gopchang),
        SignCard("gukbap", "국밥", "guk-bap", "Soup with rice", "A hot meat or vegetable soup served with rice in the bowl or on the side.", SignCategory.FOOD, R.drawable.food_gukbap, R.raw.food_gukbap),
        SignCard("bibimbap", "비빔밥", "bi-bim-bap", "Mixed rice", "Rice mixed with seasoned vegetables, egg, meat, and gochujang.", SignCategory.FOOD, R.drawable.food_bibimbap, R.raw.food_bibimbap),
        SignCard("gimbap", "김밥", "gim-bap", "Seaweed rice rolls", "Rice and fillings rolled in seaweed, often served with noodles or tteokbokki.", SignCategory.FOOD, R.drawable.food_gimbap, R.raw.food_gimbap),
        SignCard("samgyetang", "삼계탕", "sam-gye-tang", "Ginseng chicken soup", "A whole young chicken stuffed with rice, ginseng, garlic, and jujube in broth.", SignCategory.FOOD, R.drawable.food_samgyetang, R.raw.food_samgyetang),
        SignCard("bulgogi", "불고기", "bul-go-gi", "Marinated beef", "Thin beef slices in a sweet-savory sauce, grilled or pan-cooked.", SignCategory.FOOD, R.drawable.food_bulgogi, R.raw.food_bulgogi),
        SignCard("hanwoo", "한우", "han-u", "Korean beef", "Premium Korean-raised beef, commonly served as barbecue or selected cuts.", SignCategory.FOOD, R.drawable.food_hanwoo, R.raw.food_hanwoo),
        SignCard("pojangmacha", "포장마차", "po-jang-ma-cha", "Street tent bar", "Casual drinking snacks such as fish cake, pancakes, grilled dishes, and soju.", SignCategory.FOOD, R.drawable.food_pojangmacha, R.raw.food_pojangmacha),
        SignCard("naengmyeon", "냉면", "naeng-myeon", "Cold noodles", "Chewy buckwheat noodles in cold broth or mixed with a spicy sauce.", SignCategory.FOOD, R.drawable.food_naengmyeon, R.raw.food_naengmyeon),
        SignCard("hoetjip", "횟집", "hoe-jip", "Raw fish restaurant", "Sliced raw fish, shellfish, and other fresh seafood with side dishes.", SignCategory.FOOD, R.drawable.food_hoetjip, R.raw.food_hoetjip),
        SignCard("kalguksu", "칼국수", "kal-guk-su", "Knife-cut noodles", "Handmade wheat noodles in a hot anchovy, clam, or chicken broth.", SignCategory.FOOD, R.drawable.food_kalguksu, R.raw.food_kalguksu),
        SignCard("gisa_sikdang", "기사식당", "gi-sa-sik-dang", "Drivers' restaurant", "Generous, affordable home-style set meals originally aimed at drivers.", SignCategory.FOOD, R.drawable.food_gisa_sikdang, R.raw.food_gisa_sikdang),
        SignCard("sundae_gukbap", "순대국밥", "sun-dae-guk-bap", "Blood sausage soup with rice", "A hot soup with Korean blood sausage and pork, served with rice.", SignCategory.FOOD, R.drawable.food_sundae_gukbap, R.raw.food_sundae_gukbap)
    )
}

data class UiCopy(
    val tagline: String,
    val features: String,
    val getStarted: String,
    val choose: String,
    val chooseHelp: String,
    val continueText: String,
    val homeQuestion: String,
    val startLearning: String,
    val chooseCategory: String,
    val know: String,
    val notYet: String,
    val studyQuestion: String,
    val swipeHint: String,
    val next: String,
    val results: String,
    val complete: String,
    val backHome: String,
    val play: String
)

fun copyFor(language: AppLanguage) = when (language) {
    AppLanguage.EN -> UiCopy(
        "Read Korea. Feel at home.", "Real signs · Quick swipes · Offline audio", "Get started",
        "What signs do you want to recognize first?", "Choose at least one. You can change this later.",
        "Continue", "What will you recognize today?", "Start learning", "Choose a category", "I KNOW",
        "NOT YET", "Do you know what this sign means?", "Swipe left for I know · right for Not yet",
        "Next sign", "See results", "Set complete!", "Back to Learn", "Play pronunciation"
    )
    AppLanguage.JA -> UiCopy(
        "韓国を読んで、旅をもっと身近に。", "実際の看板 · 簡単スワイプ · オフライン音声", "はじめる",
        "まず、どの看板を覚えたいですか？", "1つ以上選んでください。あとで変更できます。", "次へ",
        "今日は何を覚えますか？", "学習を始める", "カテゴリーを選ぶ", "知っている", "まだ",
        "この看板の意味がわかりますか？", "左：知っている · 右：まだ", "次の看板", "結果を見る",
        "セット完了！", "学習画面へ", "発音を聞く"
    )
    AppLanguage.ZH -> UiCopy(
        "读懂韩国，旅行更自在。", "真实招牌 · 快速滑动 · 离线语音", "开始",
        "你最想先认识哪些招牌？", "请至少选择一项，之后可以更改。", "继续", "今天想认识什么？",
        "开始学习", "选择分类", "认识", "还不会", "你知道这个招牌的意思吗？",
        "向左：认识 · 向右：还不会", "下一个招牌", "查看结果", "本组完成！", "返回学习", "播放发音"
    )
}

fun categoryName(category: SignCategory, language: AppLanguage): String = when (category) {
    SignCategory.TRANSPORT -> when (language) { AppLanguage.EN -> "Transport"; AppLanguage.JA -> "交通"; AppLanguage.ZH -> "交通" }
    SignCategory.FOOD -> when (language) { AppLanguage.EN -> "Food"; AppLanguage.JA -> "グルメ"; AppLanguage.ZH -> "餐饮" }
}
