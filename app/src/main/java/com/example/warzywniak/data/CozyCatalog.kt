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
        random: Random = Random.Default,
        excludeCustomerId: String? = null
    ): Triple<String, String, Boolean> {
        val isLove = (completedOrdersCount > 0 && completedOrdersCount % 5 == 4) ||
            (isSpecial && completedOrdersCount == 2)
        if (isLove && excludeCustomerId != "cust_love") {
            val loveCustomer = customerById("cust_love")
            val rawQuote = loveCustomer.quotes[random.nextInt(loveCustomer.quotes.size)]
            val quote = customerQuoteForTheme(loveCustomer.id, themeId, rawQuote)
            return Triple(loveCustomer.id, quote, true)
        }

        val basePoolIds = when (themeId) {
            ThemeCatalog.WARZYWNIAK_ID -> listOf("cust_grandma", "cust_baker")
            ThemeCatalog.SWIATECZNA_ID -> listOf("cust_elf", "cust_grandma", "cust_baker")
            ThemeCatalog.KAWIARNIA_ID -> listOf("cust_cat", "cust_baker", "cust_florist")
            ThemeCatalog.KWIACIARNIA_ID -> listOf("cust_florist", "cust_grandma", "cust_cat")
            else -> listOf("cust_grandma", "cust_baker")
        }
        val poolIds = if (excludeCustomerId != null) {
            basePoolIds.filter { it != excludeCustomerId }.ifEmpty { basePoolIds }
        } else {
            basePoolIds
        }
        val pickedId = poolIds[random.nextInt(poolIds.size)]
        val customer = customerById(pickedId)
        val rawQuote = customer.quotes[random.nextInt(customer.quotes.size)]
        val quote = customerQuoteForTheme(customer.id, themeId, rawQuote)
        return Triple(customer.id, quote, false)
    }

    private fun normalizeThemeKey(themeId: String): String = when {
        themeId == ThemeCatalog.WARZYWNIAK_ID || themeId.contains("warzywniak", ignoreCase = true) ->
            ThemeCatalog.WARZYWNIAK_ID
        themeId == ThemeCatalog.KWIACIARNIA_ID || themeId.contains("kwiaciarnia", ignoreCase = true) ->
            ThemeCatalog.KWIACIARNIA_ID
        themeId == ThemeCatalog.KAWIARNIA_ID || themeId.contains("kawiarnia", ignoreCase = true) ->
            ThemeCatalog.KAWIARNIA_ID
        themeId == ThemeCatalog.SWIATECZNA_ID || themeId.contains("swiateczn", ignoreCase = true) ->
            ThemeCatalog.SWIATECZNA_ID
        else -> themeId
    }

    private val themedCustomerQuotes: Map<Pair<String, String>, List<String>> = mapOf(
        ("cust_grandma" to ThemeCatalog.WARZYWNIAK_ID) to listOf(
            "Na zupkę jarzynową!",
            "Wnuki przyjeżdżają!",
            "Świeże zawsze najlepsze"
        ),
        ("cust_grandma" to ThemeCatalog.KWIACIARNIA_ID) to listOf(
            "Na bukiet do wazonu na stole!",
            "Wnuki przyniosą babci kwiatki!",
            "Pachnące zawsze najpiękniejsze"
        ),
        ("cust_grandma" to ThemeCatalog.KAWIARNIA_ID) to listOf(
            "Poproszę coś ciepłego do kawki!",
            "Jak tu przytulnie i pachnąco!",
            "Do popołudniowej herbatki!"
        ),
        ("cust_grandma" to ThemeCatalog.SWIATECZNA_ID) to listOf(
            "Na świąteczny stół dla rodziny!",
            "Pod choinkę będzie jak znalazł!",
            "Ciepłych i pachnących świąt!"
        ),
        ("cust_baker" to ThemeCatalog.WARZYWNIAK_ID) to listOf(
            "Do tarty i ciasta!",
            "Chrupiące z pieca!",
            "Pyszny zapach w kuchni"
        ),
        ("cust_baker" to ThemeCatalog.KWIACIARNIA_ID) to listOf(
            "Kwiatek na ladę piekarni!",
            "Niech pachnie jak w ogródku!",
            "Bukiecik na słoneczny poranek!"
        ),
        ("cust_baker" to ThemeCatalog.KAWIARNIA_ID) to listOf(
            "Idealne do świeżego croissanta!",
            "Chrupiące wypieki do espresso!",
            "Słodki aromat w kawiarni!"
        ),
        ("cust_baker" to ThemeCatalog.SWIATECZNA_ID) to listOf(
            "Do pierniczków i makowca!",
            "Prosto z pieca na Wigilię!",
            "Świąteczny zapach cynamonu!"
        ),
        ("cust_cat" to ThemeCatalog.WARZYWNIAK_ID) to listOf(
            "Miau! Coś chrupiącego?",
            "Mruczek pilnuje grządek!",
            "Mruczę z zachwytu!"
        ),
        ("cust_cat" to ThemeCatalog.KWIACIARNIA_ID) to listOf(
            "Miau! Lubię wąchać stokrotki!",
            "Drzemka wśród płatków kwiatów!",
            "Mruczę na widok bukietu!"
        ),
        ("cust_cat" to ThemeCatalog.KAWIARNIA_ID) to listOf(
            "Miau! Coś pysznego?",
            "Czas na kawkę i drzemkę",
            "Mruczę z zachwytu!"
        ),
        ("cust_cat" to ThemeCatalog.SWIATECZNA_ID) to listOf(
            "Miau! Błyszcząca bombka!",
            "Ciepłe mleczko przy kominku!",
            "Mruczę pod choinką!"
        ),
        ("cust_florist" to ThemeCatalog.WARZYWNIAK_ID) to listOf(
            "Kolorowe jak na rabacie!",
            "Świeże plony prosto ze słońca!",
            "Słonecznego dnia!"
        ),
        ("cust_florist" to ThemeCatalog.KWIACIARNIA_ID) to listOf(
            "Pachnie tu jak w ogrodzie",
            "Na piękny bukiet!",
            "Słonecznego dnia!"
        ),
        ("cust_florist" to ThemeCatalog.KAWIARNIA_ID) to listOf(
            "Bukiecik na stolik przy oknie!",
            "Kwiatowa herbata i dobra kawa!",
            "Słonecznego dnia w kawiarni!"
        ),
        ("cust_florist" to ThemeCatalog.SWIATECZNA_ID) to listOf(
            "Na świąteczny stroik z igliwia!",
            "Zimowy bukiet pełen blasku!",
            "Magicznych świąt!"
        ),
        ("cust_elf" to ThemeCatalog.WARZYWNIAK_ID) to listOf(
            "Świeże zapasy do warsztatu!",
            "Witaminki na zimową pracę!",
            "Elfiki uwielbiają chrupać!"
        ),
        ("cust_elf" to ThemeCatalog.KWIACIARNIA_ID) to listOf(
            "Zimowy bukiet dla Pani Mikołajowej!",
            "Nawet zimą kwiaty cieszą oko!",
            "Magia barw w pracowni!"
        ),
        ("cust_elf" to ThemeCatalog.KAWIARNIA_ID) to listOf(
            "Kakao i kawa na nocną zmianę!",
            "Elf potrzebuje małej czarnej!",
            "Ciepły kubek w pracowni!"
        ),
        ("cust_elf" to ThemeCatalog.SWIATECZNA_ID) to listOf(
            "Wesołych przygotowań!",
            "Mikołaj już czeka!",
            "Magia świąt w pracy!"
        ),
        ("cust_love" to ThemeCatalog.WARZYWNIAK_ID) to listOf(
            "Coś wyjątkowego dla Ciebie!",
            "Dla najwspanialszej! ❤️",
            "Otwórz po dostarczeniu!"
        ),
        ("cust_love" to ThemeCatalog.KWIACIARNIA_ID) to listOf(
            "Najpiękniejsze kwiaty dla Ciebie! 💐",
            "Dla mojej przyszłej Żony! ❤️",
            "Otwórz po dostarczeniu!"
        ),
        ("cust_love" to ThemeCatalog.KAWIARNIA_ID) to listOf(
            "Zapraszam Cię na wspólną kawkę! ☕❤️",
            "Dla najwspanialszej! ❤️",
            "Otwórz po dostarczeniu!"
        ),
        ("cust_love" to ThemeCatalog.SWIATECZNA_ID) to listOf(
            "Najcieplejszy prezent dla Ciebie! 🎁❤️",
            "Dla najwspanialszej pod choinkę! ❤️",
            "Otwórz po dostarczeniu!"
        )
    )

    fun customerQuoteForTheme(
        customerId: String,
        themeId: String,
        fallbackQuote: String
    ): String {
        val normalizedTheme = normalizeThemeKey(themeId)
        val quotes = themedCustomerQuotes[customerId to normalizedTheme] ?: return fallbackQuote
        if (quotes.isEmpty()) return fallbackQuote
        val defaultIdx = customerById(customerId).quotes.indexOf(fallbackQuote)
        return if (defaultIdx >= 0) {
            quotes[defaultIdx % quotes.size]
        } else if (fallbackQuote in quotes) {
            fallbackQuote
        } else {
            quotes.first()
        }
    }

    val defaultLoveNotes: List<String> = listOf(
        "Lecisz wysoko czy odpoczywasz w domu — pamiętaj, że jestem Twoim największym fanem każdego dnia! ❤️",
        "Nawet bez zasięgu i wysoko w chmurach moje myśli zawsze lecą prosto do Ciebie. Spokojnej podróży, Kochanie!",
        "Jesteś moją ulubioną osobą do wspólnej porannej kawy, śmiechu do łez i planowania całego naszego życia. ❤️",
        "Gdy łączysz te małe kafelki, pomyśl, że tak samo pięknie składamy nasze wspólne dni w jedną cudowną historię.",
        "Małe przypomnienie na dziś: Twój uśmiech potrafi rozjaśnić nawet najbardziej pochmurny dzień. Kocham Cię!",
        "Za każdym razem, gdy odkrywasz nowy poziom, wysyłam Ci w myślach wielkiego przytulasa i buziaka! ✨❤️",
        "Bez względu na to, jak długa jest droga czy lot, zawsze czekam na Ciebie z ciepłą herbatą i otwartymi ramionami.",
        "Moja przyszła Żono — dziękuję, że jesteś tak ciepła, dzielna i absolutnie wyjątkowa. Wracaj z uśmiechem! 💐",
        "Jeśli właśnie siedzisz w samolocie albo pociągu, spójrz za okno — pod tym samym niebem tęsknię za Tobą z całych sił. ✈️",
        "Twój spokój, czułość i determinacja każdego dnia sprawiają, że jestem z Ciebie niesamowicie dumny. ❤️",
        "Nie potrzebuję Wi-Fi ani zasięgu, żeby wysłać Ci milion ciepłych myśli. Zawsze jestem tuż obok w Twojej kieszeni!",
        "Kiedy wrócisz do domu, obiecuję ulubioną kolację, długi spacer i wieczór bez żadnego pośpiechu. 🕯️",
        "Każda chwila z Tobą to mój ulubiony rozdział. Nie mogę się doczekać wszystkich kolejnych naszych przygód! ✨",
        "Zrób sobie przerwę, weź głęboki oddech i uśmiechnij się do siebie — jesteś absolutnie cudowna dokładnie taka, jaka jesteś.",
        "Nawet zwykłe zakupy czy leniwy niedzielny poranek zamieniają się przy Tobie w najpiękniejsze wspomnienia. ☕❤️",
        "Gdyby szczęście miało kształt, wyglądałoby dokładnie jak Twój śmiech o poranku.",
        "Dziękuję za każdą cierpliwość, każdą rozmowę do późna i za to, że przy Tobie zawsze czuję się jak w domu. 🏡",
        "Kiedy załatwiasz ważne sprawy daleko stąd, pamiętaj, że trzymam za Ciebie oba kciuki najmocniej na świecie!",
        "W Twoich oczach wciąż widzę wszystko to, za co zakochałem się w Tobie od pierwszego dnia — tylko jeszcze mocniej. 💛",
        "Mały kupon miłości ważny w każdej chwili: jeden bardzo długi masaż ramion i gorące kakao po powrocie!",
        "Świat pędzi szybko, więc graj sobie powoli, po swojemu i ciesz się chwilą. Zasługujesz na całą masę spokoju. 🌿",
        "Jesteś najpiękniejszym prezentem, jaki kiedykolwiek dostałem od losu. Kocham Cię bardziej, niż da się zapisać.",
        "Wystarczy jedna myśl o Tobie i nawet najbardziej zabiegany dzień od razu staje się jaśniejszy. ☀️",
        "Nasza przyszłość wygląda jak najprzytulniejszy warzywniak, kawiarnia i różany ogród w jednym — bo będziemy tam razem. 🌹",
        "Przesyłam Ci wirtualnego całusa w czółko na dobranoc albo na dobry początek nowego dnia! 😘",
        "Zawsze będę wybierał Ciebie — w słoneczne dni, w deszczowe poranki i w każdej podróży naszego życia. ❤️💍"
    )

    fun pickNextLoveNote(
        seenNotes: List<String>,
        customNote: String = "",
        extraCustomNotes: List<String> = emptyList(),
        lastShownNote: String? = null,
        random: Random = Random.Default
    ): String {
        val pool = buildList {
            addAll(defaultLoveNotes)
            val cleanPrimaryCustom = customNote.trim()
            if (cleanPrimaryCustom.isNotEmpty()) {
                add(cleanPrimaryCustom)
            }
            extraCustomNotes.forEach { note ->
                val clean = note.trim()
                if (clean.isNotEmpty()) {
                    add(clean)
                }
            }
        }.distinct()

        if (pool.isEmpty()) return ""

        val seenSet = seenNotes.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val unseen = pool.filter { it !in seenSet }
        val candidates = if (unseen.isNotEmpty()) {
            if (unseen.size > 1 && lastShownNote != null) {
                unseen.filter { it != lastShownNote }.ifEmpty { unseen }
            } else {
                unseen
            }
        } else {
            if (pool.size > 1 && lastShownNote != null) {
                pool.filter { it != lastShownNote }.ifEmpty { pool }
            } else {
                pool
            }
        }
        return candidates[random.nextInt(candidates.size)]
    }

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
        decorations.firstOrNull { it.id == id } ?: CafeRoom.options.firstOrNull { it.id == id }
            ?: MarketRoom.options.firstOrNull { it.id == id }
            ?: FlowerRoom.options.firstOrNull { it.id == id }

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
