package com.picoxr.mrspacetowerdefense.manager

import com.picoxr.mrspacetowerdefense.model.PermanentBonusSnapshot
import com.picoxr.mrspacetowerdefense.model.PermanentProgress
import com.picoxr.mrspacetowerdefense.model.PermanentUpgradeConfig
import com.picoxr.mrspacetowerdefense.model.PermanentUpgradeType
import kotlin.math.roundToInt

object PermanentGrowthCatalog {
    private val configs =
        listOf(
            config(PermanentUpgradeType.STARTING_GOLD, "Starting gold", "Starting gold +5% per level", 0.05f, 20),
            config(PermanentUpgradeType.KILL_GOLD, "Kill rewards", "Gold per kill +5% per level", 0.05f, 25),
            config(PermanentUpgradeType.WAVE_REWARD, "Wave rewards", "Wave gold +5% per level", 0.05f, 25),
            config(PermanentUpgradeType.WALL_INITIAL_HP, "Wall foundation", "Starting wall HP +10% per level", 0.10f, 30),
            config(PermanentUpgradeType.WALL_DAMAGE_REDUCTION, "Reinforced wall", "Wall damage reduction +2% per level", 0.02f, 35),
            config(PermanentUpgradeType.REPAIR_EFFICIENCY, "Efficient repairs", "Wall repairs +5% per level", 0.05f, 25),
            config(PermanentUpgradeType.TOWER_DAMAGE, "Firepower", "Tower base damage +3% per level", 0.03f, 35),
            config(PermanentUpgradeType.TOWER_ATTACK_SPEED, "Fast reload", "Tower attack speed +2% per level", 0.02f, 35),
            config(PermanentUpgradeType.TOWER_RANGE, "Long range", "Tower range +2% per level", 0.02f, 35),
            config(PermanentUpgradeType.RAY_WARNING, "Early warning", "Beam warning time +5% per level", 0.05f, 30),
            config(PermanentUpgradeType.DEATH_SHIELD, "Death shield", "1 charge at level 1; 2 at level 6", 0f, 45),
            config(PermanentUpgradeType.SAFE_GRID_WINDOW, "Quick step", "Safe-cell movement window +2% per level", 0.02f, 30),
        ).associateBy(PermanentUpgradeConfig::type)

    fun all(): List<PermanentUpgradeConfig> = PermanentUpgradeType.entries.map(::get)

    fun get(type: PermanentUpgradeType): PermanentUpgradeConfig = checkNotNull(configs[type])

    fun upgradeCost(type: PermanentUpgradeType, currentLevel: Int): Int {
        val config = get(type)
        require(currentLevel in 0..config.maxLevel)
        return config.baseCost + config.costStep * currentLevel
    }

    fun bonuses(progress: PermanentProgress): PermanentBonusSnapshot {
        fun bonus(type: PermanentUpgradeType): Float = get(type).bonusPerLevel * progress.levelOf(type)
        val shieldLevel = progress.levelOf(PermanentUpgradeType.DEATH_SHIELD)
        return PermanentBonusSnapshot(
            startingGoldBonus = bonus(PermanentUpgradeType.STARTING_GOLD),
            killGoldBonus = bonus(PermanentUpgradeType.KILL_GOLD),
            waveRewardBonus = bonus(PermanentUpgradeType.WAVE_REWARD),
            wallInitialHpBonus = bonus(PermanentUpgradeType.WALL_INITIAL_HP),
            wallDamageReduction = bonus(PermanentUpgradeType.WALL_DAMAGE_REDUCTION),
            repairEfficiencyBonus = bonus(PermanentUpgradeType.REPAIR_EFFICIENCY),
            towerDamageBonus = bonus(PermanentUpgradeType.TOWER_DAMAGE),
            towerAttackSpeedBonus = bonus(PermanentUpgradeType.TOWER_ATTACK_SPEED),
            towerRangeBonus = bonus(PermanentUpgradeType.TOWER_RANGE),
            warningDurationBonus = bonus(PermanentUpgradeType.RAY_WARNING),
            deathShieldCharges = when {
                shieldLevel >= 6 -> 2
                shieldLevel >= 1 -> 1
                else -> 0
            },
            safeGridWindowBonus = bonus(PermanentUpgradeType.SAFE_GRID_WINDOW),
        )
    }

    fun applyMultiplier(baseValue: Int, bonus: Float): Int =
        (baseValue * (1f + bonus)).roundToInt().coerceAtLeast(0)

    fun applyMultiplier(baseValue: Float, bonus: Float): Float = baseValue * (1f + bonus)

    private fun config(
        type: PermanentUpgradeType,
        name: String,
        description: String,
        bonusPerLevel: Float,
        baseCost: Int,
    ) = PermanentUpgradeConfig(
        type = type,
        name = name,
        description = description,
        bonusPerLevel = bonusPerLevel,
        baseCost = baseCost,
        costStep = (baseCost / 2f).roundToInt().coerceAtLeast(1),
    )
}
