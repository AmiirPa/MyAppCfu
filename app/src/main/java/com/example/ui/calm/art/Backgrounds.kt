package com.example.ui.calm.art

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BackgroundStyle

/*
 * پس‌زمینه‌های تزئینی برداری برای طراحی مینیمال غیرفعال شده‌اند تا صفحهٔ اصلی کاملاً سبک، تمیز و خوانا باشد.
 */

@Composable
fun AppBackdrop(style: BackgroundStyle, modifier: Modifier = Modifier.fillMaxSize()) = Unit

@Composable
fun DawnGlow(modifier: Modifier = Modifier) = Unit

@Composable
fun SoftBokeh(modifier: Modifier = Modifier) = Unit

@Composable
fun AuroraBlobs(modifier: Modifier = Modifier, intensity: Float = 1f) = Unit

@Composable
fun GirihPattern(modifier: Modifier = Modifier, cell: Float = 120f) = Unit

@Composable
fun FloatingParticles(modifier: Modifier = Modifier, count: Int = 26) = Unit

@Composable
fun WaveLines(modifier: Modifier = Modifier, lines: Int = 5) = Unit

@Composable
fun TwinkleStars(modifier: Modifier = Modifier, color: Color = Color.White, count: Int = 9) = Unit

@Composable
fun OrbitRings(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) = Unit
