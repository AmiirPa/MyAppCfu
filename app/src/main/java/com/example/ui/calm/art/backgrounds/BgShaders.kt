package com.example.ui.calm.art.backgrounds

import android.graphics.RuntimeShader
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.DrawScope

/*
 * سایه‌زن‌های AGSL (اندروید ۱۳+). هر سایه‌زن فقط سه یکنواخت دارد: iRes، iTime، iDark.
 * اگر کامپایل سایه‌زن روی دستگاهی شکست بخورد، null برمی‌گردد و صحنه با Canvas رسم می‌شود.
 */

private const val NOISE = """
uniform float2 iRes;
uniform float iTime;
uniform float iDark;
float hash(float2 p) { return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453); }
float noise(float2 p) {
  float2 i = floor(p); float2 f = fract(p); float2 u = f * f * (3.0 - 2.0 * f);
  return mix(mix(hash(i), hash(i + float2(1.0, 0.0)), u.x), mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), u.x), u.y);
}
float fbm(float2 p) {
  float v = 0.0; float a = 0.5;
  for (int k = 0; k < 4; k++) { v += a * noise(p); p = p * 2.03 + float2(1.7, 9.2); a *= 0.5; }
  return v;
}
"""

internal const val AGSL_AURORA = NOISE + """
half4 main(float2 fc) {
  float2 uv = fc / iRes;
  float3 skyD = mix(float3(0.010, 0.020, 0.055), float3(0.030, 0.085, 0.130), uv.y);
  float3 skyL = mix(float3(0.780, 0.880, 0.920), float3(0.970, 0.950, 0.900), uv.y);
  float3 col = mix(skyL, skyD, iDark);
  for (int k = 0; k < 3; k++) {
    float fk = float(k);
    float x = uv.x * 2.2 + iTime * 0.02 * (fk + 1.0);
    float c = 0.18 + 0.09 * fk + 0.16 * (fbm(float2(x, fk * 3.1 + iTime * 0.04)) - 0.5);
    float d = uv.y - c;
    float band = smoothstep(-0.015, 0.0, d) * exp(-max(d, 0.0) * (9.0 + 3.0 * fk));
    float rays = 0.45 + 0.9 * fbm(float2(uv.x * 38.0 + fk * 7.0, iTime * 0.15));
    float3 tint = mix(float3(0.25, 1.0, 0.62), float3(0.62, 0.35, 1.0), clamp(fk * 0.4 + max(d, 0.0) * 3.0, 0.0, 1.0));
    col += band * rays * tint * mix(0.22, 0.55, iDark);
  }
  float s = step(0.9975, hash(floor(fc / 2.5))) * (0.6 + 0.4 * sin(iTime * 2.0 + hash(floor(fc / 2.5)) * 40.0));
  col += s * iDark * (1.0 - uv.y) * 0.9;
  float hill = 0.86 + 0.035 * sin(uv.x * 7.0 + 1.3) + 0.02 * fbm(float2(uv.x * 9.0, 2.0));
  float3 ground = mix(float3(0.86, 0.90, 0.93), float3(0.010, 0.025, 0.035), iDark);
  col = mix(col, ground, smoothstep(hill - 0.004, hill + 0.004, uv.y));
  col += (hash(fc) - 0.5) * 0.035;
  return half4(half3(col), 1.0);
}
"""

internal const val AGSL_NEBULA = NOISE + """
half4 main(float2 fc) {
  float2 uv = fc / iRes.y;
  float2 p = uv * 2.6 + float2(iTime * 0.012, -iTime * 0.008);
  float n1 = fbm(p + fbm(p * 1.4 + iTime * 0.02));
  float n2 = fbm(p * 2.1 - float2(4.0, 1.3));
  float3 deep = mix(float3(0.88, 0.87, 0.96), float3(0.012, 0.010, 0.040), iDark);
  float3 c1 = mix(float3(0.98, 0.70, 0.80), float3(0.55, 0.10, 0.55), iDark);
  float3 c2 = mix(float3(0.65, 0.80, 1.00), float3(0.05, 0.35, 0.70), iDark);
  float3 col = deep;
  col = mix(col, c1, smoothstep(0.42, 0.85, n1) * 0.85);
  col = mix(col, c2, smoothstep(0.50, 0.95, n2) * 0.70);
  col += float3(1.0, 0.9, 0.8) * pow(smoothstep(0.62, 1.0, n1 * n2 * 1.6), 2.0) * mix(0.25, 0.6, iDark);
  float h = hash(floor(fc / 2.0));
  col += step(0.996, h) * (0.6 + 0.4 * sin(iTime * 1.7 + h * 60.0)) * mix(0.25, 1.0, iDark);
  col += (hash(fc + 3.0) - 0.5) * 0.03;
  return half4(half3(col), 1.0);
}
"""

internal const val AGSL_MESH = NOISE + """
float3 pt(float3 c, float2 p, float2 uv, inout float wsum) {
  float d = distance(uv, p); float w = 1.0 / (d * d * 8.0 + 0.05); wsum += w; return c * w;
}
half4 main(float2 fc) {
  float2 uv = fc / iRes;
  float t = iTime * 0.07;
  uv += 0.03 * float2(fbm(uv * 3.0 + t), fbm(uv * 3.0 - t));
  float w = 0.0;
  float3 a = mix(float3(0.99, 0.80, 0.70), float3(0.32, 0.10, 0.45), iDark);
  float3 b = mix(float3(0.70, 0.85, 1.00), float3(0.05, 0.20, 0.45), iDark);
  float3 c = mix(float3(0.80, 0.97, 0.85), float3(0.02, 0.35, 0.35), iDark);
  float3 d = mix(float3(1.00, 0.92, 0.75), float3(0.45, 0.20, 0.10), iDark);
  float3 s = pt(a, float2(0.2 + 0.15 * sin(t * 1.3), 0.15 + 0.1 * cos(t)), uv, w);
  s += pt(b, float2(0.85 + 0.1 * cos(t * 0.9), 0.3 + 0.15 * sin(t * 1.1)), uv, w);
  s += pt(c, float2(0.25 + 0.12 * cos(t * 0.7), 0.8 + 0.1 * sin(t * 1.4)), uv, w);
  s += pt(d, float2(0.75 + 0.15 * sin(t * 0.8), 0.85 + 0.08 * cos(t * 1.2)), uv, w);
  float3 col = s / w;
  col += (hash(fc) - 0.5) * 0.03;
  return half4(half3(col), 1.0);
}
"""

/** سایه‌زن کامپایل‌شده یا null (API پایین‌تر از ۳۳ یا خطای کامپایل). */
@Composable
internal fun rememberAgsl(src: String): RuntimeShader? = remember(src) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) null else compileAgsl(src)
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun compileAgsl(src: String): RuntimeShader? = try {
    RuntimeShader(src)
} catch (e: Throwable) {
    Log.w("AppBackground", "AGSL compile failed, using Canvas fallback", e)
    null
}

/** رسم تمام‌صفحهٔ سایه‌زن با به‌روزرسانی یکنواخت‌ها؛ اگر یکنواختی تنظیم نشد false برمی‌گردد. */
internal fun DrawScope.drawAgsl(shader: RuntimeShader, time: State<Float>, dark: Boolean): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
    // classic-perf: RuntimeShader فقط روی بوم سخت‌افزاری رسم می‌شود. روی بوم نرم‌افزاری (لایهٔ نرم‌افزاری،
    // ضبط تصویر/پیش‌نمایش، برخی دستگاه‌ها و شبیه‌سازها) هیچ چیز یا تکهٔ ناقصی کشیده می‌شد؛ اکنون false
    // برمی‌گردد تا صحنه همان نسخهٔ Canvas خودش را رسم کند.
    val hw = runCatching { drawContext.canvas.nativeCanvas.isHardwareAccelerated }.getOrDefault(false)
    if (!hw) return false
    return setUniforms(shader, size.width, size.height, time.value, dark).also { ok ->
        if (ok) drawRect(ShaderBrush(shader))
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun setUniforms(s: RuntimeShader, w: Float, h: Float, t: Float, dark: Boolean): Boolean = try {
    s.setFloatUniform("iRes", w, h)
    s.setFloatUniform("iTime", t)
    s.setFloatUniform("iDark", if (dark) 1f else 0f)
    true
} catch (e: Throwable) {
    false
}
