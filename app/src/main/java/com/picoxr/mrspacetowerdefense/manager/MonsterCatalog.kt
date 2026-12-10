package com.picoxr.mrspacetowerdefense.manager

import com.picoxr.mrspacetowerdefense.model.MonsterBehavior
import com.picoxr.mrspacetowerdefense.model.MonsterConfig
import com.picoxr.mrspacetowerdefense.model.MonsterType

object MonsterCatalog {
    private val configs =
        mapOf(
            MonsterType.NORMAL to MonsterConfig(MonsterType.NORMAL, "Grunt", 30f, 1f, 1, 5, "monster_normal"),
            MonsterType.FAST to MonsterConfig(MonsterType.FAST, "Runner", 20f, 2f, 1, 8, "monster_fast"),
            MonsterType.ARMORED to MonsterConfig(MonsterType.ARMORED, "Armored beetle", 150f, 0.5f, 4, 15, "monster_armored"),
            MonsterType.SELF_DESTRUCT to
                MonsterConfig(
                    MonsterType.SELF_DESTRUCT, "Explosive worm", 60f, 1.1f, 0, 12, "monster_self_destruct",
                    MonsterBehavior.SELF_DESTRUCT, selfDestructDamage = 35,
                ),
            MonsterType.ACID to
                MonsterConfig(
                    MonsterType.ACID, "Acid spitter", 80f, 0.75f, 3, 18, "monster_acid",
                    MonsterBehavior.RANGED, attackRange = 2f, attackIntervalSeconds = 1.5f,
                ),
            MonsterType.ELITE to MonsterConfig(MonsterType.ELITE, "Elite guard", 300f, 0.8f, 8, 25, "monster_elite"),
            MonsterType.BOSS to
                MonsterConfig(
                    MonsterType.BOSS, "Giant carapace boss", 2_500f, 0.4f, 25, 150, "monster_boss",
                    MonsterBehavior.BOSS,
                ),
        )

    fun get(type: MonsterType): MonsterConfig = checkNotNull(configs[type])

    fun all(): List<MonsterConfig> = MonsterType.entries.map(::get)
}
