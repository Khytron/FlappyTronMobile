package com.khytron.flappytron.ui

import com.khytron.flappytron.R

internal object BirdSkinResources {
    fun frameResIds(skinId: String): Triple<Int, Int, Int> {
        return when (skinId) {
            "bluejay" -> Triple(
                R.drawable.bird_skin_bluejay_01,
                R.drawable.bird_skin_bluejay_02,
                R.drawable.bird_skin_bluejay_03,
            )
            "emerald_falcon" -> Triple(
                R.drawable.bird_skin_emerald_falcon_01,
                R.drawable.bird_skin_emerald_falcon_02,
                R.drawable.bird_skin_emerald_falcon_03,
            )
            "cyber_hawk" -> Triple(
                R.drawable.bird_skin_cyber_hawk_01,
                R.drawable.bird_skin_cyber_hawk_02,
                R.drawable.bird_skin_cyber_hawk_03,
            )
            "royal_emperor" -> Triple(
                R.drawable.bird_skin_royal_emperor_01,
                R.drawable.bird_skin_royal_emperor_02,
                R.drawable.bird_skin_royal_emperor_03,
            )
            "magma_phoenix" -> Triple(
                R.drawable.bird_skin_magma_phoenix_01,
                R.drawable.bird_skin_magma_phoenix_02,
                R.drawable.bird_skin_magma_phoenix_03,
            )
            "frost_guardian" -> Triple(
                R.drawable.bird_skin_frost_guardian_01,
                R.drawable.bird_skin_frost_guardian_02,
                R.drawable.bird_skin_frost_guardian_03,
            )
            "shadow_dragon" -> Triple(
                R.drawable.bird_skin_shadow_dragon_01,
                R.drawable.bird_skin_shadow_dragon_02,
                R.drawable.bird_skin_shadow_dragon_03,
            )
            "celestial_sovereign" -> Triple(
                R.drawable.bird_skin_celestial_sovereign_01,
                R.drawable.bird_skin_celestial_sovereign_02,
                R.drawable.bird_skin_celestial_sovereign_03,
            )
            "hard_vanguard" -> Triple(
                R.drawable.bird_skin_hard_vanguard_01,
                R.drawable.bird_skin_hard_vanguard_02,
                R.drawable.bird_skin_hard_vanguard_03,
            )
            "hard_viper" -> Triple(
                R.drawable.bird_skin_hard_viper_01,
                R.drawable.bird_skin_hard_viper_02,
                R.drawable.bird_skin_hard_viper_03,
            )
            "hard_storm" -> Triple(
                R.drawable.bird_skin_hard_storm_01,
                R.drawable.bird_skin_hard_storm_02,
                R.drawable.bird_skin_hard_storm_03,
            )
            "hard_shogun" -> Triple(
                R.drawable.bird_skin_hard_shogun_01,
                R.drawable.bird_skin_hard_shogun_02,
                R.drawable.bird_skin_hard_shogun_03,
            )
            "hard_solar" -> Triple(
                R.drawable.bird_skin_hard_solar_01,
                R.drawable.bird_skin_hard_solar_02,
                R.drawable.bird_skin_hard_solar_03,
            )
            "hard_frost_king" -> Triple(
                R.drawable.bird_skin_hard_frost_king_01,
                R.drawable.bird_skin_hard_frost_king_02,
                R.drawable.bird_skin_hard_frost_king_03,
            )
            "hard_wyvern" -> Triple(
                R.drawable.bird_skin_hard_wyvern_01,
                R.drawable.bird_skin_hard_wyvern_02,
                R.drawable.bird_skin_hard_wyvern_03,
            )
            "hard_eclipse" -> Triple(
                R.drawable.bird_skin_hard_eclipse_01,
                R.drawable.bird_skin_hard_eclipse_02,
                R.drawable.bird_skin_hard_eclipse_03,
            )
            else -> Triple(
                R.drawable.bird_01,
                R.drawable.bird_02,
                R.drawable.bird_03,
            )
        }
    }
}
