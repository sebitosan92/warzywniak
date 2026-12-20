package com.example.warzywniak.model

import androidx.compose.ui.graphics.Color

enum class TileState {
    OPEN,
    SEMI_LOCKED,
    COVERED
}

enum class TileObstacle {
    NONE,
    CRACKED_CRATE,
    FROZEN_ICE,
    WEEDS,
    STONE_BOULDER,
    STONE_CRACKED,
    CATERPILLAR
}

enum class BoosterType {
    SHOVEL,
    WATERING_CAN,
    FERTILIZER
}

enum class TileTreasure {
    NONE,
    COIN_POUCH,
    WILD_CARD
}

enum class WheelPrizeType {
    COINS_100,
    ENERGY_25,
    GEMS_3,
    BOOSTER_SHOVEL,
    BOOSTER_WATERING,
    BOOSTER_FERTILIZER,
    WILD_CARD,
    COINS_250_JACKPOT
}

data class OrderRequirement(
    val targetLevel: Int,
    val requiredCount: Int
)

enum class UpgradeType {
    BACKPACK,
    BASKET,
    PRICING,
    LUCKY
}

data class ShopUpgrades(
    val backpackLevel: Int = 0,
    val basketLevel: Int = 0,
    val pricingLevel: Int = 0,
    val luckyMergeLevel: Int = 0
) {
    val backpackCapacity: Int get() = 5 + backpackLevel * 2
    val coinMultiplier: Float get() = 1f + pricingLevel * 0.20f
    val luckyDoubleJumpChance: Float get() = luckyMergeLevel * 0.05f
}

data class ItemDefinition(
    val level: Int,
    val name: String,
    val artworkKey: String
)

data class ThemePalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val boardFrameOuter: Color,
    val boardFrameInner: Color,
    val tileOpenLight: Color,
    val tileOpenDark: Color,
    val tileSemiLockedLight: Color,
    val tileSemiLockedDark: Color,
    val tileCoveredLight: Color,
    val tileCoveredDark: Color,
    val goldHighlight: Color,
    val tileNextUnlockBorder: Color,
    val orderCardBg: Color,
    val orderCardBorder: Color,
    val deliverButtonBg: Color,
    val generatorRingOuter: Color,
    val generatorRingInner: Color,
    val textOnDark: Color,
    val textOnLight: Color
) {
    val tileUnlockedLight: Color get() = tileOpenLight
    val tileUnlockedDark: Color get() = tileOpenDark
    val tileLocked: Color get() = tileCoveredLight
}

data class ThemeConfig(
    val id: String,
    val name: String,
    val subtitle: String,
    val generatorName: String,
    val generatorArtworkKey: String,
    val items: List<ItemDefinition>,
    val palette: ThemePalette,
    val seasonalHighlightMonth: Int? = null,
    val specialDiscoveryLevel: Int? = null
) {
    val maxLevel: Int get() = items.size

    fun itemForLevel(level: Int): ItemDefinition? =
        items.firstOrNull { it.level == level }
}

data class OrderState(
    val targetLevel: Int,
    val requiredCount: Int,
    val isFinalOrder: Boolean = false,
    val isTutorialOrder: Boolean = false,
    val isSpecialOrder: Boolean = false,
    val customerId: String = "cust_grandma",
    val customerQuote: String = "",
    val isLoveOrder: Boolean = false,
    val extraRequirements: List<OrderRequirement> = emptyList(),
    val gemReward: Int = 0
) {
    val allRequirements: List<OrderRequirement>
        get() = listOf(OrderRequirement(targetLevel, requiredCount)) + extraRequirements
}

enum class TutorialStep {
    DRAG_MERGE,
    DELIVER_ORDER,
    DONE
}

data class BoardSaveState(
    val themeId: String,
    val boardSize: Int = 6,
    val grid: List<Int?>,
    val tileStates: List<TileState>,
    val tileTreasures: List<TileTreasure> = List(grid.size) { TileTreasure.NONE },
    val highestDiscoveredLevel: Int,
    val orders: List<OrderState>,
    val completedOrdersCount: Int,
    val finalOrderCompleted: Boolean,
    val tutorialStep: TutorialStep,
    val backpack: List<Int> = emptyList(),
    val coins: Int = 0,
    val stageIndex: Int = 0,
    val stageProgress: Int = 0,
    val stageTarget: Int = 22,
    val spawnMultiplier: Int = 1,
    val x3SpawnsLeft: Int = 0,
    val shopUpgrades: ShopUpgrades = ShopUpgrades(),
    val totalMerges: Int = 0,
    val mergeCounts: Map<Int, Int> = emptyMap(),
    val ladybugIndex: Int? = null,
    val ladybugMovesLeft: Int = 0,
    val bubbleIndex: Int? = null,
    val bubbleLevel: Int = 0,
    val bubbleMovesLeft: Int = 0,
    val tileObstacles: List<TileObstacle> = List(grid.size) { TileObstacle.NONE },
    val gems: Int = 15,
    val energy: Int = 50,
    val maxEnergy: Int = 50,
    val lastEnergyTimestampMs: Long = 0L,
    val stageMovesUsed: Int = 0,
    val stageParMoves: Int = 26,
    val totalStarsEarned: Int = 0,
    val lastStageStars: Int = 3,
    val shovelBoosterCount: Int = 2,
    val wateringBoosterCount: Int = 1,
    val fertilizerBoosterCount: Int = 2,
    val freeWheelSpins: Int = 1,
    val dailyHarvestProgress: Int = 0,
    val dailyHarvestTarget: Int = 50,
    val dailyEpochDay: Long = 0L,
    val stageStars: Map<Int, Int> = emptyMap()
) {
    val cellCount: Int get() = boardSize * boardSize
    val currentOrder: OrderState get() = orders.first()
    val unlocked: List<Boolean>
        get() = tileStates.map { it == TileState.OPEN }
}

data class AppSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val zen: Boolean = false,
    val hints: Boolean = true,
    val lighting: String = "auto",
    val musicVolume: Int = 0
)

data class DecorationDef(
    val id: String,
    val name: String,
    val description: String,
    val cost: Int
)

enum class AchievementRewardType { COINS, WILD_CARD }

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardType: AchievementRewardType,
    val rewardCoins: Int = 0
)

data class TownState(
    val production: Production = Production(),
    val warehouse: Int = 0,
    val greenhouse: Int = 0,
    val workshop: Int = 0,
    val stock: Map<String,List<Int>> = emptyMap(),
    val crop: Int = 0,
    val quantity: Int = 0,
    val readyAt: Long = 0
) {
    val capacity get() = warehouse * 6
    fun ready(now: Long) = quantity > 0 && now >= readyAt
}

data class CozyProfileState(
    val town: TownState = TownState(),
    val ownedDecorations: Set<String> = emptySet(),
    val activeDecorations: Set<String> = emptySet(),
    val cafeRemaining: Int = 0,
    val cafeEvenings: Int = 0,
    val cafePhotos: Set<String> = emptySet(),
    val unlockedAchievements: Set<String> = emptySet(),
    val claimedAchievements: Set<String> = emptySet(),
    val customLoveNote: String = "",
    val totalLadybugsCaught: Int = 0,
    val totalBubblesPopped: Int = 0,
    val totalTreasuresDug: Int = 0,
    val totalLoveNotesRead: Int = 0,
    val highestComboEver: Int = 0,
    val unlockedLoveNotes: List<String> = emptyList(),
    val customLoveNotes: List<String> = emptyList()
)
