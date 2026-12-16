package com.example.ui.calm.art

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class CelebrationVariant { CONFETTI, FIREWORKS, STAR_SHOWER, RIBBONS }

object CelebrationRotation {
    private var next = 0
    fun pick(): CelebrationVariant {
        val v = CelebrationVariant.entries[next % CelebrationVariant.entries.size]
        next++
        return v
    }
}

@Composable
fun CelebrationBurst(variant: CelebrationVariant, modifier: Modifier = Modifier, intensity: Int = 1) = Unit
