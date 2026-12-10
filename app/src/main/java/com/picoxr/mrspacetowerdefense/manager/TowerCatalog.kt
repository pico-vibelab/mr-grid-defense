package com.picoxr.mrspacetowerdefense.manager

import com.picoxr.mrspacetowerdefense.model.TowerConfig
import com.picoxr.mrspacetowerdefense.model.TowerRole
import com.picoxr.mrspacetowerdefense.model.TowerType

object TowerCatalog {
    private const val MAX_LEVEL = 5
    private const val DAMAGE_BONUS = 0.30f
    private const val ATTACK_SPEED_BONUS = 0.10f
    private const val TOWER_HEIGHT = 1f

    private val configs =
        mapOf(
            TowerType.ARCHER to
                TowerConfig(
                    TowerType.ARCHER, "Archer tower", 50, 5f, 0.3f, 2f, 0f,
                    MAX_LEVEL, DAMAGE_BONUS, ATTACK_SPEED_BONUS, TOWER_HEIGHT,
                    description = "Rapid single-target fire. Lv. 3: two arrows. Lv. 5: three arrows, +20% range.",
                ),
            TowerType.CROSSBOW to
                TowerConfig(
                    TowerType.CROSSBOW, "Crossbow tower", 100, 15f, 0.8f, 3f, 0f,
                    MAX_LEVEL, DAMAGE_BONUS, ATTACK_SPEED_BONUS, TOWER_HEIGHT,
                    description = "Heavy piercing shots. Lv. 3: pierce 2. Lv. 5: pierce 4 and slow.",
                ),
            TowerType.CANNON to
                TowerConfig(
                    TowerType.CANNON, "Cannon", 200, 50f, 2f, 4f, 0.5f,
                    MAX_LEVEL, DAMAGE_BONUS, ATTACK_SPEED_BONUS, TOWER_HEIGHT,
                    description = "Area blasts. Lv. 3: +50% splash. Lv. 5: double splash and stun.",
                ),
            TowerType.FROST to
                TowerConfig(
                    TowerType.FROST, "Frost tower", 150, 0f, 1f, 2.5f, 0f,
                    MAX_LEVEL, 0f, ATTACK_SPEED_BONUS, TOWER_HEIGHT,
                    TowerRole.SUPPORT,
                    "30% slow, 10% chance to freeze for 1 s. Lv. 5: 50% slow, 25% freeze for 1.5 s.",
                ),
            TowerType.BURN to
                TowerConfig(
                    TowerType.BURN, "Burn turret", 180, 0f, 1.5f, 3f, 0f,
                    MAX_LEVEL, 0f, ATTACK_SPEED_BONUS, TOWER_HEIGHT,
                    TowerRole.SUPPORT,
                    "Stacking burn: 8/s for 3 s, 10% slow. Lv. 5: double effects and ignite.",
                ),
            TowerType.TOTEM to
                TowerConfig(
                    TowerType.TOTEM, "Power totem", 120, 0f, 1f, 2f, 0f,
                    MAX_LEVEL, 0f, 0f, TOWER_HEIGHT,
                    TowerRole.SUPPORT,
                    "Nearby towers: +20% damage, +15% speed; no stacking. Lv. 5: +35%/+25%.",
                ),
        )

    fun get(type: TowerType): TowerConfig = checkNotNull(configs[type])

    fun all(): List<TowerConfig> = TowerType.entries.map(::get)

    fun featureDescription(type: TowerType, level: Int): String =
        when (type) {
            TowerType.ARCHER -> when {
                level >= 5 -> "Triple arrows · +20% range"
                level >= 3 -> "Double arrows"
                else -> "Rapid single-target fire"
            }
            TowerType.CROSSBOW -> when {
                level >= 5 -> "Pierce 4 · Slow on hit"
                level >= 3 -> "Pierce 2"
                else -> "Heavy single-target fire"
            }
            TowerType.CANNON -> when {
                level >= 5 -> "Double splash · 1 s stun"
                level >= 3 -> "+50% splash"
                else -> "Area blast"
            }
            TowerType.FROST -> if (level >= 5) "50% slow · 25% freeze for 1.5 s" else "30% slow · 10% freeze for 1 s"
            TowerType.BURN -> if (level >= 5) "Burn 16/s · 20% slow · Ignite on kill" else "Burn 8/s for 3 s · 10% slow"
            TowerType.TOTEM -> if (level >= 5) "3.5 m · +35% damage · +25% speed" else "2 m · +20% damage · +15% speed"
        }
}
