package com.example.ui.calm.art

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

@Composable
fun SubjectMotifLayer(subjectId: String, modifier: Modifier = Modifier, tint: Color = Color.White) = Unit

fun DrawScope.drawSubjectMotif(kind: SubjectArtKind, t: Float, tint: Color) = Unit

@Composable
fun SectionOrnament(subjectId: String, color: Color, modifier: Modifier = Modifier) = Unit
