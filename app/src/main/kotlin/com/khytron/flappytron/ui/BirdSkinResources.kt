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
            "crimson_ninja" -> Triple(
                R.drawable.bird_skin_crimson_ninja_01,
                R.drawable.bird_skin_crimson_ninja_02,
                R.drawable.bird_skin_crimson_ninja_03,
            )
            "cyber_tron" -> Triple(
                R.drawable.bird_skin_cyber_tron_01,
                R.drawable.bird_skin_cyber_tron_02,
                R.drawable.bird_skin_cyber_tron_03,
            )
            "golden_king" -> Triple(
                R.drawable.bird_skin_golden_king_01,
                R.drawable.bird_skin_golden_king_02,
                R.drawable.bird_skin_golden_king_03,
            )
            "magma_phoenix" -> Triple(
                R.drawable.bird_skin_magma_phoenix_01,
                R.drawable.bird_skin_magma_phoenix_02,
                R.drawable.bird_skin_magma_phoenix_03,
            )
            "frost_valkyrie" -> Triple(
                R.drawable.bird_skin_frost_valkyrie_01,
                R.drawable.bird_skin_frost_valkyrie_02,
                R.drawable.bird_skin_frost_valkyrie_03,
            )
            "void_reaper" -> Triple(
                R.drawable.bird_skin_void_reaper_01,
                R.drawable.bird_skin_void_reaper_02,
                R.drawable.bird_skin_void_reaper_03,
            )
            "prismatic_god" -> Triple(
                R.drawable.bird_skin_prismatic_god_01,
                R.drawable.bird_skin_prismatic_god_02,
                R.drawable.bird_skin_prismatic_god_03,
            )
            else -> Triple(
                R.drawable.bird_01,
                R.drawable.bird_02,
                R.drawable.bird_03,
            )
        }
    }
}
