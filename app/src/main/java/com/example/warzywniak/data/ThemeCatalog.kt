package com.example.warzywniak.data

import androidx.compose.ui.graphics.Color
import com.example.warzywniak.model.ItemDefinition
import com.example.warzywniak.model.ThemeConfig
import com.example.warzywniak.model.ThemePalette
import java.util.Calendar

/**
 * Centralny katalog motywów (plansz) zdefiniowanych jako dane.
 *
 * Aby dodać czwarty motyw:
 * 1. Dopisz nowy obiekt [ThemeConfig] do listy [allThemes] z unikalnym `id`, listą poziomów [ItemDefinition]
 *    oraz paletą [ThemePalette].
 * 2. Dodaj rysowanie ikon nowych przedmiotów w `ui/artwork/ItemArtwork.kt` (po kluczu `artworkKey`).
 * 3. Dodaj rysunek generatora w `ui/artwork/GeneratorArtwork.kt` oraz tło w `ui/artwork/ThemeBackground.kt`.
 */
object ThemeCatalog {

    const val WARZYWNIAK_ID = "warzywniak"
    const val SWIATECZNA_ID = "swiateczna_pracownia"
    const val KAWIARNIA_ID = "kocia_kawiarnia"
    const val KWIACIARNIA_ID = "kwiaciarnia_rozana"

    val allThemes: List<ThemeConfig> = listOf(
        ThemeConfig(
            id = WARZYWNIAK_ID,
            name = "Warzywniak",
            subtitle = "Słoneczny supermarket pełen świeżych zbiorów",
            generatorName = "Koszyk sklepowy",
            generatorArtworkKey = "gen_basket",
            items = listOf(
                ItemDefinition(1, "Sałata", "veg_lettuce"),
                ItemDefinition(2, "Pomidor", "veg_tomato"),
                ItemDefinition(3, "Papryka", "veg_pepper"),
                ItemDefinition(4, "Marchewka", "veg_carrot"),
                ItemDefinition(5, "Czosnek", "veg_garlic"),
                ItemDefinition(6, "Pieczarki", "veg_mushroom"),
                ItemDefinition(7, "Ogórek", "veg_cucumber"),
                ItemDefinition(8, "Bakłażan", "veg_eggplant"),
                ItemDefinition(9, "Kukurydza", "veg_corn"),
                ItemDefinition(10, "Dynia", "veg_pumpkin"),
                ItemDefinition(11, "Arbuz", "veg_watermelon"),
                ItemDefinition(12, "Złoty kosz warzyw", "veg_basket")
            ),
            palette = ThemePalette(
                backgroundTop = Color(0xFFEAF7E4),
                backgroundBottom = Color(0xFF8B5326),
                accentPrimary = Color(0xFF2E8B3C),
                accentSecondary = Color(0xFFFF9F1C),
                boardFrameOuter = Color(0xFF8B4F21),
                boardFrameInner = Color(0xFFD68D45),
                tileOpenLight = Color(0xFF90C8FF),
                tileOpenDark = Color(0xFF81BDFB),
                tileSemiLockedLight = Color(0xFFE3A871),
                tileSemiLockedDark = Color(0xFFD89A60),
                tileCoveredLight = Color(0xFFFFF3CA),
                tileCoveredDark = Color(0xFFFBEAB5),
                goldHighlight = Color(0xFFFFD54F),
                tileNextUnlockBorder = Color(0xFF2E8B3C),
                orderCardBg = Color(0xFF6B3E19),
                orderCardBorder = Color(0xFFF4B942),
                deliverButtonBg = Color(0xFF34A853),
                generatorRingOuter = Color(0xFF6BBF3B),
                generatorRingInner = Color(0xFFFFD15C),
                textOnDark = Color(0xFFFFFBF2),
                textOnLight = Color(0xFF3E2411)
            )
        ),
        ThemeConfig(
            id = SWIATECZNA_ID,
            name = "Świąteczna Pracownia",
            subtitle = "Ciepła pracownia elfów ze śniegiem za oknem",
            generatorName = "Worek z prezentami",
            generatorArtworkKey = "gen_santa_sack",
            seasonalHighlightMonth = Calendar.DECEMBER,
            specialDiscoveryLevel = 11, // Pierwsze odkrycie sań odtwarza dzwoneczki
            items = listOf(
                ItemDefinition(1, "Pierniczek", "xmas_gingerbread"),
                ItemDefinition(2, "Laska cukrowa", "xmas_candy_cane"),
                ItemDefinition(3, "Bombka", "xmas_bauble"),
                ItemDefinition(4, "Szyszka z kokardą", "xmas_pinecone"),
                ItemDefinition(5, "Dzwoneczek", "xmas_bell"),
                ItemDefinition(6, "Gorące kakao", "xmas_cocoa"),
                ItemDefinition(7, "Prezent", "xmas_gift"),
                ItemDefinition(8, "Świąteczny wianek", "xmas_wreath"),
                ItemDefinition(9, "Mała choinka", "xmas_tree"),
                ItemDefinition(10, "Kula śnieżna", "xmas_snowglobe"),
                ItemDefinition(11, "Sanie Mikołaja", "xmas_sleigh"),
                ItemDefinition(12, "Pełny worek Mikołaja", "xmas_full_sack")
            ),
            palette = ThemePalette(
                backgroundTop = Color(0xFF3B2418),
                backgroundBottom = Color(0xFF5A201E),
                accentPrimary = Color(0xFFC62828),
                accentSecondary = Color(0xFFFFC107),
                boardFrameOuter = Color(0xFF5C2C18),
                boardFrameInner = Color(0xFF9C512D),
                tileOpenLight = Color(0xFFFFF7EB),
                tileOpenDark = Color(0xFFF6E3CA),
                tileSemiLockedLight = Color(0xFFD7A57E),
                tileSemiLockedDark = Color(0xFFC89167),
                tileCoveredLight = Color(0xFFFCE4C4),
                tileCoveredDark = Color(0xFFF5D4A8),
                goldHighlight = Color(0xFFFFD54F),
                tileNextUnlockBorder = Color(0xFFD32F2F),
                orderCardBg = Color(0xFF4B1E1A),
                orderCardBorder = Color(0xFFFFCA28),
                deliverButtonBg = Color(0xFF2E7D32),
                generatorRingOuter = Color(0xFFD32F2F),
                generatorRingInner = Color(0xFFFFE082),
                textOnDark = Color(0xFFFFF8EE),
                textOnLight = Color(0xFF3D1C15)
            )
        ),
        ThemeConfig(
            id = KAWIARNIA_ID,
            name = "Kocia Kawiarnia",
            subtitle = "Aromatyczna kawa i mruczący kot na parapecie",
            generatorName = "Mały ekspres",
            generatorArtworkKey = "gen_espresso_machine",
            items = listOf(
                ItemDefinition(1, "Ziarenko kawy", "cafe_bean"),
                ItemDefinition(2, "Mielona kawa", "cafe_ground"),
                ItemDefinition(3, "Espresso", "cafe_espresso"),
                ItemDefinition(4, "Cappuccino", "cafe_cappuccino"),
                ItemDefinition(5, "Kocie Latte", "cafe_cat_latte"),
                ItemDefinition(6, "Matcha Latte", "cafe_matcha"),
                ItemDefinition(7, "Makaroniki", "cafe_macarons"),
                ItemDefinition(8, "Sernik z malinami", "cafe_cheesecake"),
                ItemDefinition(9, "Kawa z deserem", "cafe_dessert"),
                ItemDefinition(10, "Tort truskawkowy", "cafe_berry_cake"),
                ItemDefinition(11, "Kotek przy imbryku", "cafe_teapot_cat"),
                ItemDefinition(12, "Królewska kocia uczta", "cafe_feast")
            ),
            palette = ThemePalette(
                backgroundTop = Color(0xFFF8EDE3),
                backgroundBottom = Color(0xFF6D4C41),
                accentPrimary = Color(0xFF8D5B4C),
                accentSecondary = Color(0xFFE09F3E),
                boardFrameOuter = Color(0xFF5D4037),
                boardFrameInner = Color(0xFFA17863),
                tileOpenLight = Color(0xFFFFFBF7),
                tileOpenDark = Color(0xFFF4E6D8),
                tileSemiLockedLight = Color(0xFFD2A684),
                tileSemiLockedDark = Color(0xFFC49470),
                tileCoveredLight = Color(0xFFF9EBD9),
                tileCoveredDark = Color(0xFFF1DDC4),
                goldHighlight = Color(0xFFFFD166),
                tileNextUnlockBorder = Color(0xFFE07A5F),
                orderCardBg = Color(0xFF4E342E),
                orderCardBorder = Color(0xFFF3C677),
                deliverButtonBg = Color(0xFF6B8E4E),
                generatorRingOuter = Color(0xFFD98A4E),
                generatorRingInner = Color(0xFFFFF0D4),
                textOnDark = Color(0xFFFFFBF7),
                textOnLight = Color(0xFF3E2723)
            )
        ),
        ThemeConfig(
            id = KWIACIARNIA_ID,
            name = "Kwiaciarnia Różana",
            subtitle = "Pachnąca oranżeria pełna róż, piwonii i słońca",
            generatorName = "Złota konewka",
            generatorArtworkKey = "gen_watering_can",
            items = listOf(
                ItemDefinition(1, "Nasionko", "flw_seed"),
                ItemDefinition(2, "Zielony pączek", "flw_sprout"),
                ItemDefinition(3, "Stokrotka", "flw_daisy"),
                ItemDefinition(4, "Tulipan", "flw_tulip"),
                ItemDefinition(5, "Lawenda", "flw_lavender"),
                ItemDefinition(6, "Słonecznik", "flw_sunflower"),
                ItemDefinition(7, "Różowa róża", "flw_rose"),
                ItemDefinition(8, "Piwonia", "flw_peony"),
                ItemDefinition(9, "Orchidea", "flw_orchid"),
                ItemDefinition(10, "Wianek kwiatowy", "flw_crown"),
                ItemDefinition(11, "Kosz kwiatów", "flw_basket"),
                ItemDefinition(12, "Królewski Bukiet Narzeczonej", "flw_bridal_bouquet")
            ),
            palette = ThemePalette(
                backgroundTop = Color(0xFFFFF0F3),
                backgroundBottom = Color(0xFF7B3B3A),
                accentPrimary = Color(0xFFD84B6E),
                accentSecondary = Color(0xFF2E8B57),
                boardFrameOuter = Color(0xFF7B3B3A),
                boardFrameInner = Color(0xFFC47A74),
                tileOpenLight = Color(0xFFC8EFE6),
                tileOpenDark = Color(0xFFB5E6DB),
                tileSemiLockedLight = Color(0xFFE3AD8B),
                tileSemiLockedDark = Color(0xFFD79C78),
                tileCoveredLight = Color(0xFFFFF5DC),
                tileCoveredDark = Color(0xFFFCEBC4),
                goldHighlight = Color(0xFFFFD54F),
                tileNextUnlockBorder = Color(0xFF2E8B57),
                orderCardBg = Color(0xFF632D2E),
                orderCardBorder = Color(0xFFF3B7C2),
                deliverButtonBg = Color(0xFF2E8B57),
                generatorRingOuter = Color(0xFF2E8B57),
                generatorRingInner = Color(0xFFF48FB1),
                textOnDark = Color(0xFFFFF9FA),
                textOnLight = Color(0xFF4A2023)
            )
        )
    )

    fun byId(id: String): ThemeConfig =
        allThemes.firstOrNull { it.id == id } ?: allThemes.first()

    fun isSeasonallyHighlighted(theme: ThemeConfig, currentMonth: Int = Calendar.getInstance().get(Calendar.MONTH)): Boolean =
        theme.seasonalHighlightMonth == currentMonth
}
