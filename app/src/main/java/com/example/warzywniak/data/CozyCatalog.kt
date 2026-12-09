package com.example.warzywniak.data

import com.example.warzywniak.model.AchievementDef
import com.example.warzywniak.model.AchievementRewardType
import com.example.warzywniak.model.BoardSaveState
import com.example.warzywniak.model.CozyProfileState
import com.example.warzywniak.model.DecorationDef
import kotlin.random.Random

data class CustomerDef(
    val id: String,
    val name: String,
    val avatarKey: String,
    val quotes: List<String>
)

/**
 * Katalog elementów przytulnej warstwy gry (klienci, liściki miłosne, dekoracje i osiągnięcia).
 * Działa w 100% offline.
 */
object CozyCatalog {

    val customers: List<CustomerDef> = listOf(
        CustomerDef(
            id = "cust_grandma",
            name = "Babcia Zosia",
            avatarKey = "cust_grandma",
            quotes = listOf(
                "Na zupkę jarzynową!",
                "Wnuki przyjeżdżają!",
                "Świeże zawsze najlepsze"
            )
        ),
        CustomerDef(
            id = "cust_baker",
            name = "Pan Piekarz",
            avatarKey = "cust_baker",
            quotes = listOf(
                "Do tarty i ciasta!",
                "Chrupiące z pieca!",
                "Pyszny zapach w kuchni"
            )
        ),
        CustomerDef(
            id = "cust_cat",
            name = "Kotek Mruczek",
            avatarKey = "cust_cat",
            quotes = listOf(
                "Miau! Coś pysznego?",
                "Czas na kawkę i drzemkę",
                "Mruczę z zachwytu!"
            )
        ),
        CustomerDef(
            id = "cust_florist",
            name = "Kwiaciarka Maja",
            avatarKey = "cust_florist",
            quotes = listOf(
                "Pachnie tu jak w ogrodzie",
                "Na piękny bukiet!",
                "Słonecznego dnia!"
            )
        ),
        CustomerDef(
            id = "cust_elf",
            name = "Elf Piernik",
            avatarKey = "cust_elf",
            quotes = listOf(
                "Wesołych przygotowań!",
                "Mikołaj już czeka!",
                "Magia świąt w pracy!"
            )
        ),
        CustomerDef(
            id = "cust_love",
            name = "Twój Narzeczony ❤️",
            avatarKey = "cust_love",
            quotes = listOf(
                "Coś wyjątkowego dla Ciebie!",
                "Dla najwspanialszej! ❤️",
                "Otwórz po dostarczeniu!"
            )
        )
    )

    fun customerById(id: String): CustomerDef =
        customers.firstOrNull { it.id == id } ?: customers.first()

    fun pickCustomerForOrder(
        themeId: String,
        isSpecial: Boolean,
        completedOrdersCount: Int,
        random: Random = Random.Default
    ): Triple<String, String, Boolean> {
        val isLove = (completedOrdersCount > 0 && completedOrdersCount % 5 == 4) ||
            (isSpecial && completedOrdersCount == 2)
        if (isLove) {
            val loveCustomer = customerById("cust_love")
            val quote = loveCustomer.quotes[random.nextInt(loveCustomer.quotes.size)]
            return Triple(loveCustomer.id, quote, true)
        }

        val poolIds = when (themeId) {
            ThemeCatalog.WARZYWNIAK_ID -> listOf("cust_grandma", "cust_baker")
            ThemeCatalog.SWIATECZNA_ID -> listOf("cust_elf", "cust_grandma", "cust_baker")
            ThemeCatalog.KAWIARNIA_ID -> listOf("cust_cat", "cust_baker", "cust_florist")
            ThemeCatalog.KWIACIARNIA_ID -> listOf("cust_florist", "cust_grandma", "cust_cat")
            else -> listOf("cust_grandma", "cust_baker")
        }
        val pickedId = poolIds[random.nextInt(poolIds.size)]
        val customer = customerById(pickedId)
        val quote = customer.quotes[random.nextInt(customer.quotes.size)]
        return Triple(customer.id, quote, false)
    }

    val defaultLoveNotes: List<String> = listOf(
        "Lecisz wysoko czy odpoczywasz w domu — pamiętaj, że jestem Twoim największym fanem każdego dnia! ❤️",
        "Nawet bez zasięgu i wysoko w chmurach moje myśli zawsze lecą prosto do Ciebie. Spokojnej podróży, Kochanie!",
        "Jesteś moją ulubioną osobą do wspólnej porannej kawy, śmiechu do łez i planowania całego naszego życia. ❤️",
        "Gdy łączysz te małe kafelki, pomyśl, że tak samo pięknie składamy nasze wspólne dni w jedną cudowną historię.",
        "Małe przypomnienie na dziś: Twój uśmiech potrafi rozjaśnić nawet najbardziej pochmurny dzień. Kocham Cię!",
        "Za każdym razem, gdy odkrywasz nowy poziom, wysyłam Ci w myślach wielkiego przytulasa i buziaka! ✨❤️",
        "Bez względu na to, jak długa jest droga czy lot, zawsze czekam na Ciebie z ciepłą herbatą i otwartymi ramionami.",
        "Moja przyszła Żono — dziękuję, że jesteś tak ciepła, dzielna i absolutnie wyjątkowa. Wracaj z uśmiechem! 💐"
    )

    val decorations: List<DecorationDef> = listOf(
        DecorationDef(
            id = "decor_cat",
            name = "Śpiący Kotek",
            description = "Rudy mruczek drzemiący przy ladzie",
            cost = 140
        ),
        DecorationDef(
            id = "decor_lights",
            name = "Girlanda Lampek",
            description = "Ciepłe, migoczące światełka pod sufitem",
            cost = 160
        ),
        DecorationDef(
            id = "decor_flowers",
            name = "Skrzynki Kwiatów",
            description = "Słoneczniki i pachnąca lawenda",
            cost = 190
        ),
        DecorationDef(
            id = "decor_bunting",
            name = "Proporczyki i Serce",
            description = "Urocza girlanda w pastelowych barwach",
            cost = 230
        ),
        DecorationDef(
            id = "decor_gramophone",
            name = "Złota Pozytywka",
            description = "Gramofon z unoszącymi się nutkami",
            cost = 280
        )
    )

    fun decorationById(id: String): DecorationDef? =
        decorations.firstOrNull { it.id == id }

    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "ach_first_harvest",
            title = "Pierwsze Zbiory",
            description = "Zrealizuj 3 zamówienia klientów",
            rewardType = AchievementRewardType.COINS,
            rewardCoins = 60
        ),
        AchievementDef(
            id = "ach_combo_4",
            title = "Szybkie Rączki",
            description = "Osiągnij serię Combo x4 lub wyższą",
            rewardType = AchievementRewardType.COINS,
            rewardCoins = 80
        ),
        AchievementDef(
            id = "ach_ladybug",
            title = "Łowca Biedronek",
            description = "Złap biedronkę przy łączeniu na planszy",
            rewardType = AchievementRewardType.COINS,
            rewardCoins = 75
        ),
        AchievementDef(
            id = "ach_bubble",
            title = "Pogromca Baniek",
            description = "Przebij lub zatrzymaj Magiczną Bańkę",
            rewardType = AchievementRewardType.COINS,
            rewardCoins = 70
        ),
        AchievementDef(
            id = "ach_treasure",
            title = "Poszukiwacz Skarbów",
            description = "Odkryj skarb narożny lub użyj Złotej Łopatki",
            rewardType = AchievementRewardType.COINS,
            rewardCoins = 90
        ),
        AchievementDef(
            id = "ach_decorator",
            title = "Mały Dekorator",
            description = "Kup swoją pierwszą dekorację wystroju",
            rewardType = AchievementRewardType.COINS,
            rewardCoins = 85
        ),
        AchievementDef(
            id = "ach_interior_3",
            title = "Przytulny Kącik",
            description = "Posiadaj co najmniej 3 dekoracje",
            rewardType = AchievementRewardType.WILD_CARD,
            rewardCoins = 0
        ),
        AchievementDef(
            id = "ach_love_note",
            title = "List z Sercem",
            description = "Zrealizuj wyjątkowe zamówienie ❤️",
            rewardType = AchievementRewardType.COINS,
            rewardCoins = 100
        ),
        AchievementDef(
            id = "ach_tier_10",
            title = "Mistrz Zbiorów",
            description = "Odkryj przedmiot poziomu 10 w dowolnym świecie",
            rewardType = AchievementRewardType.WILD_CARD,
            rewardCoins = 0
        ),
        AchievementDef(
            id = "ach_tier_12",
            title = "Korona Kolekcji",
            description = "Odkryj finałowy poziom 12 w dowolnym świecie",
            rewardType = AchievementRewardType.COINS,
            rewardCoins = 250
        )
    )

    fun achievementById(id: String): AchievementDef? =
        achievements.firstOrNull { it.id == id }

    fun evaluateUnlockedAchievements(
        board: BoardSaveState,
        profile: CozyProfileState,
        allHighestLevels: Map<String, Int>
    ): Set<String> {
        val unlocked = profile.unlockedAchievements.toMutableSet()
        val highestAnywhere = maxOf(
            board.highestDiscoveredLevel,
            allHighestLevels.values.maxOrNull() ?: 1
        )

        if (board.completedOrdersCount >= 3) unlocked.add("ach_first_harvest")
        if (profile.highestComboEver >= 4) unlocked.add("ach_combo_4")
        if (profile.totalLadybugsCaught >= 1) unlocked.add("ach_ladybug")
        if (profile.totalBubblesPopped >= 1) unlocked.add("ach_bubble")
        if (profile.totalTreasuresDug >= 1) unlocked.add("ach_treasure")
        if (profile.ownedDecorations.isNotEmpty()) unlocked.add("ach_decorator")
        if (profile.ownedDecorations.size >= 3) unlocked.add("ach_interior_3")
        if (profile.totalLoveNotesRead >= 1) unlocked.add("ach_love_note")
        if (highestAnywhere >= 10) unlocked.add("ach_tier_10")
        if (highestAnywhere >= 12) unlocked.add("ach_tier_12")

        return unlocked
    }
}
