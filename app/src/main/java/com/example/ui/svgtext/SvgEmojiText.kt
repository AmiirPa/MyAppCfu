@file:Suppress("DEPRECATION")

package com.example.ui.svgtext

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import com.example.ui.theme.UiStyleState

/*
 * «بدون ایموجی در مینیمال» (درخواست کاربر): هر ایموجی داخل متن، فقط در سبک مینیمال، هنگام نمایش با آیکون
 * برداری (SVG) هم‌معنا از مجموعهٔ آیکون‌های Material برنامه جایگزین می‌شود — با InlineTextContent روی همان
 * بازهٔ متن، پس رشتهٔ محتوا هرگز ویرایش یا حذف نمی‌شود و اندیس‌ها (نشانه‌گذاری‌ها، خط زیر، هایلایت) ثابت می‌مانند.
 * در سبک کلاسیک این Text دقیقاً همان androidx.compose.material3.Text با همان پارامترهاست (رفتار = main).
 * فایل‌های رابط کاربری فقط import را از material3.Text به همین Text تغییر داده‌اند.
 */

/** آیکون جایگزین یک ایموجی (رنگ مشخص فقط برای دایره‌های رنگی 🟢🟡🔴…). */
class EmojiIcon(val vector: ImageVector, val color: Color)

object EmojiSvg {
    private const val INLINE_TAG = "androidx.compose.foundation.text.inlineContent"
    private const val ID_PREFIX = "svgemoji:"

    /** نگاشت نقطه‌کد اول ایموجی ← آیکون برداری. */
    val map: Map<Int, EmojiIcon> by lazy {
        HashMap<Int, EmojiIcon>().apply {
        put(0x1F3EB, EmojiIcon(Icons.Outlined.School, Color.Unspecified)) // 🏫
        put(0x1F393, EmojiIcon(Icons.Outlined.School, Color.Unspecified)) // 🎓
        put(0x1F468, EmojiIcon(Icons.Outlined.Person, Color.Unspecified)) // 👨
        put(0x1F466, EmojiIcon(Icons.Outlined.Person, Color.Unspecified)) // 👦
        put(0x1F469, EmojiIcon(Icons.Outlined.Person, Color.Unspecified)) // 👩
        put(0x1F9D1, EmojiIcon(Icons.Outlined.Person, Color.Unspecified)) // 🧑
        put(0x1F9D5, EmojiIcon(Icons.Outlined.Person, Color.Unspecified)) // 🧕
        put(0x1F476, EmojiIcon(Icons.Outlined.ChildCare, Color.Unspecified)) // 👶
        put(0x1F454, EmojiIcon(Icons.Outlined.Person, Color.Unspecified)) // 👔
        put(0x1F46A, EmojiIcon(Icons.Outlined.Groups, Color.Unspecified)) // 👪
        put(0x1F465, EmojiIcon(Icons.Outlined.Groups, Color.Unspecified)) // 👥
        put(0x1F46F, EmojiIcon(Icons.Outlined.Groups, Color.Unspecified)) // 👯
        put(0x1F4D6, EmojiIcon(Icons.Outlined.AutoStories, Color.Unspecified)) // 📖
        put(0x1F4DA, EmojiIcon(Icons.Outlined.CollectionsBookmark, Color.Unspecified)) // 📚
        put(0x1F4D7, EmojiIcon(Icons.Outlined.Book, Color.Unspecified)) // 📗
        put(0x1F4D8, EmojiIcon(Icons.Outlined.Book, Color.Unspecified)) // 📘
        put(0x1F4D9, EmojiIcon(Icons.Outlined.Book, Color.Unspecified)) // 📙
        put(0x1F4D5, EmojiIcon(Icons.Outlined.Book, Color.Unspecified)) // 📕
        put(0x1F4D2, EmojiIcon(Icons.Outlined.Book, Color.Unspecified)) // 📒
        put(0x1F4D1, EmojiIcon(Icons.Outlined.Bookmarks, Color.Unspecified)) // 📑
        put(0x1F4DC, EmojiIcon(Icons.Outlined.Description, Color.Unspecified)) // 📜
        put(0x1F4C4, EmojiIcon(Icons.Outlined.Article, Color.Unspecified)) // 📄
        put(0x1F4CB, EmojiIcon(Icons.Outlined.Assignment, Color.Unspecified)) // 📋
        put(0x1F5C2, EmojiIcon(Icons.Outlined.Folder, Color.Unspecified)) // 🗂
        put(0x1F3B5, EmojiIcon(Icons.Outlined.MusicNote, Color.Unspecified)) // 🎵
        put(0x1F3BC, EmojiIcon(Icons.Outlined.MusicNote, Color.Unspecified)) // 🎼
        put(0x1F3B9, EmojiIcon(Icons.Outlined.Piano, Color.Unspecified)) // 🎹
        put(0x1F941, EmojiIcon(Icons.Outlined.MusicNote, Color.Unspecified)) // 🥁
        put(0x1F3A7, EmojiIcon(Icons.Outlined.Headphones, Color.Unspecified)) // 🎧
        put(0x1F399, EmojiIcon(Icons.Outlined.Mic, Color.Unspecified)) // 🎙
        put(0x1F524, EmojiIcon(Icons.Outlined.Abc, Color.Unspecified)) // 🔤
        put(0x1F521, EmojiIcon(Icons.Outlined.Abc, Color.Unspecified)) // 🔡
        put(0x1F170, EmojiIcon(Icons.Outlined.Abc, Color.Unspecified)) // 🅰
        put(0x1F171, EmojiIcon(Icons.Outlined.Abc, Color.Unspecified)) // 🅱
        put(0x1F522, EmojiIcon(Icons.Outlined.Pin, Color.Unspecified)) // 🔢
        put(0x2705, EmojiIcon(Icons.Outlined.CheckCircle, Color.Unspecified)) // ✅
        put(0x2714, EmojiIcon(Icons.Filled.Check, Color.Unspecified)) // ✔
        put(0x274C, EmojiIcon(Icons.Outlined.Cancel, Color.Unspecified)) // ❌
        put(0x2716, EmojiIcon(Icons.Filled.Close, Color.Unspecified)) // ✖
        put(0x2753, EmojiIcon(Icons.Outlined.QuestionMark, Color.Unspecified)) // ❓
        put(0x2757, EmojiIcon(Icons.Filled.PriorityHigh, Color.Unspecified)) // ❗
        put(0x26A0, EmojiIcon(Icons.Outlined.WarningAmber, Color.Unspecified)) // ⚠
        put(0x1F6A8, EmojiIcon(Icons.Outlined.NotificationImportant, Color.Unspecified)) // 🚨
        put(0x1F530, EmojiIcon(Icons.Outlined.Flag, Color.Unspecified)) // 🔰
        put(0x1F511, EmojiIcon(Icons.Outlined.Key, Color.Unspecified)) // 🔑
        put(0x1F4A1, EmojiIcon(Icons.Outlined.Lightbulb, Color.Unspecified)) // 💡
        put(0x1F4CC, EmojiIcon(Icons.Outlined.PushPin, Color.Unspecified)) // 📌
        put(0x1F4CD, EmojiIcon(Icons.Outlined.Place, Color.Unspecified)) // 📍
        put(0x1F9E9, EmojiIcon(Icons.Outlined.Extension, Color.Unspecified)) // 🧩
        put(0x1F5FA, EmojiIcon(Icons.Outlined.Map, Color.Unspecified)) // 🗺
        put(0x1F9ED, EmojiIcon(Icons.Outlined.Explore, Color.Unspecified)) // 🧭
        put(0x1F4DD, EmojiIcon(Icons.Outlined.EditNote, Color.Unspecified)) // 📝
        put(0x270D, EmojiIcon(Icons.Outlined.Edit, Color.Unspecified)) // ✍
        put(0x270F, EmojiIcon(Icons.Outlined.Edit, Color.Unspecified)) // ✏
        put(0x1F50D, EmojiIcon(Icons.Filled.Search, Color.Unspecified)) // 🔍
        put(0x1F50E, EmojiIcon(Icons.Filled.Search, Color.Unspecified)) // 🔎
        put(0x26A1, EmojiIcon(Icons.Outlined.Bolt, Color.Unspecified)) // ⚡
        put(0x1F4D0, EmojiIcon(Icons.Outlined.SquareFoot, Color.Unspecified)) // 📐
        put(0x1F4CF, EmojiIcon(Icons.Outlined.Straighten, Color.Unspecified)) // 📏
        put(0x1F4F2, EmojiIcon(Icons.Outlined.PhoneAndroid, Color.Unspecified)) // 📲
        put(0x1F5BC, EmojiIcon(Icons.Outlined.Image, Color.Unspecified)) // 🖼
        put(0x1F449, EmojiIcon(Icons.Outlined.TouchApp, Color.Unspecified)) // 👉
        put(0x1F448, EmojiIcon(Icons.Outlined.TouchApp, Color.Unspecified)) // 👈
        put(0x1F446, EmojiIcon(Icons.Outlined.TouchApp, Color.Unspecified)) // 👆
        put(0x1F447, EmojiIcon(Icons.Outlined.TouchApp, Color.Unspecified)) // 👇
        put(0x1F3AF, EmojiIcon(Icons.Outlined.GpsFixed, Color.Unspecified)) // 🎯
        put(0x1F517, EmojiIcon(Icons.Outlined.Link, Color.Unspecified)) // 🔗
        put(0x1F34E, EmojiIcon(Icons.Outlined.Spa, Color.Unspecified)) // 🍎
        put(0x1F5E3, EmojiIcon(Icons.Outlined.RecordVoiceOver, Color.Unspecified)) // 🗣
        put(0x2B50, EmojiIcon(Icons.Outlined.StarOutline, Color.Unspecified)) // ⭐
        put(0x1F31F, EmojiIcon(Icons.Outlined.StarOutline, Color.Unspecified)) // 🌟
        put(0x2728, EmojiIcon(Icons.Outlined.AutoAwesome, Color.Unspecified)) // ✨
        put(0x2696, EmojiIcon(Icons.Outlined.Balance, Color.Unspecified)) // ⚖
        put(0x1F309, EmojiIcon(Icons.Outlined.Timeline, Color.Unspecified)) // 🌉
        put(0x1F513, EmojiIcon(Icons.Outlined.LockOpen, Color.Unspecified)) // 🔓
        put(0x1F510, EmojiIcon(Icons.Outlined.Lock, Color.Unspecified)) // 🔐
        put(0x1F504, EmojiIcon(Icons.Outlined.Autorenew, Color.Unspecified)) // 🔄
        put(0x1F501, EmojiIcon(Icons.Outlined.Autorenew, Color.Unspecified)) // 🔁
        put(0x1F19A, EmojiIcon(Icons.Outlined.CompareArrows, Color.Unspecified)) // 🆚
        put(0x2600, EmojiIcon(Icons.Outlined.WbSunny, Color.Unspecified)) // ☀
        put(0x1F305, EmojiIcon(Icons.Outlined.WbTwilight, Color.Unspecified)) // 🌅
        put(0x1F4CA, EmojiIcon(Icons.Outlined.BarChart, Color.Unspecified)) // 📊
        put(0x1F4C8, EmojiIcon(Icons.Outlined.TrendingUp, Color.Unspecified)) // 📈
        put(0x1F3DB, EmojiIcon(Icons.Outlined.AccountBalance, Color.Unspecified)) // 🏛
        put(0x1F3F0, EmojiIcon(Icons.Outlined.Castle, Color.Unspecified)) // 🏰
        put(0x1F54C, EmojiIcon(Icons.Outlined.Mosque, Color.Unspecified)) // 🕌
        put(0x1F9F1, EmojiIcon(Icons.Outlined.GridView, Color.Unspecified)) // 🧱
        put(0x1F3C6, EmojiIcon(Icons.Outlined.EmojiEvents, Color.Unspecified)) // 🏆
        put(0x1F451, EmojiIcon(Icons.Outlined.WorkspacePremium, Color.Unspecified)) // 👑
        put(0x23F1, EmojiIcon(Icons.Outlined.Timer, Color.Unspecified)) // ⏱
        put(0x23F0, EmojiIcon(Icons.Outlined.Alarm, Color.Unspecified)) // ⏰
        put(0x23F3, EmojiIcon(Icons.Outlined.HourglassEmpty, Color.Unspecified)) // ⏳
        put(0x1F550, EmojiIcon(Icons.Outlined.Schedule, Color.Unspecified)) // 🕐
        put(0x270B, EmojiIcon(Icons.Outlined.PanTool, Color.Unspecified)) // ✋
        put(0x1F590, EmojiIcon(Icons.Outlined.PanTool, Color.Unspecified)) // 🖐
        put(0x1F44F, EmojiIcon(Icons.Outlined.PanTool, Color.Unspecified)) // 👏
        put(0x1F44B, EmojiIcon(Icons.Outlined.PanTool, Color.Unspecified)) // 👋
        put(0x1F333, EmojiIcon(Icons.Outlined.Park, Color.Unspecified)) // 🌳
        put(0x1F334, EmojiIcon(Icons.Outlined.Park, Color.Unspecified)) // 🌴
        put(0x1F331, EmojiIcon(Icons.Outlined.Eco, Color.Unspecified)) // 🌱
        put(0x1F33F, EmojiIcon(Icons.Outlined.Eco, Color.Unspecified)) // 🌿
        put(0x1F337, EmojiIcon(Icons.Outlined.LocalFlorist, Color.Unspecified)) // 🌷
        put(0x1F338, EmojiIcon(Icons.Outlined.LocalFlorist, Color.Unspecified)) // 🌸
        put(0x1F341, EmojiIcon(Icons.Outlined.Eco, Color.Unspecified)) // 🍁
        put(0x1F3AC, EmojiIcon(Icons.Outlined.Movie, Color.Unspecified)) // 🎬
        put(0x1F4FA, EmojiIcon(Icons.Outlined.Tv, Color.Unspecified)) // 📺
        put(0x1F30D, EmojiIcon(Icons.Outlined.Public, Color.Unspecified)) // 🌍
        put(0x1F30A, EmojiIcon(Icons.Outlined.Water, Color.Unspecified)) // 🌊
        put(0x1F30C, EmojiIcon(Icons.Outlined.NightsStay, Color.Unspecified)) // 🌌
        put(0x1F319, EmojiIcon(Icons.Outlined.DarkMode, Color.Unspecified)) // 🌙
        put(0x1F327, EmojiIcon(Icons.Outlined.Grain, Color.Unspecified)) // 🌧
        put(0x2744, EmojiIcon(Icons.Outlined.AcUnit, Color.Unspecified)) // ❄
        put(0x2601, EmojiIcon(Icons.Outlined.Cloud, Color.Unspecified)) // ☁
        put(0x1F308, EmojiIcon(Icons.Outlined.Looks, Color.Unspecified)) // 🌈
        put(0x1F3DC, EmojiIcon(Icons.Outlined.Landscape, Color.Unspecified)) // 🏜
        put(0x1F306, EmojiIcon(Icons.Outlined.LocationCity, Color.Unspecified)) // 🌆
        put(0x2796, EmojiIcon(Icons.Filled.Remove, Color.Unspecified)) // ➖
        put(0x27A1, EmojiIcon(Icons.Filled.East, Color.Unspecified)) // ➡
        put(0x1F539, EmojiIcon(Icons.Filled.Circle, Color.Unspecified)) // 🔹
        put(0x1F538, EmojiIcon(Icons.Filled.Circle, Color.Unspecified)) // 🔸
        put(0x1F4B0, EmojiIcon(Icons.Outlined.Paid, Color.Unspecified)) // 💰
        put(0x1F48E, EmojiIcon(Icons.Outlined.Diamond, Color.Unspecified)) // 💎
        put(0x1F48D, EmojiIcon(Icons.Outlined.Diamond, Color.Unspecified)) // 💍
        put(0x1F9E0, EmojiIcon(Icons.Outlined.Psychology, Color.Unspecified)) // 🧠
        put(0x1F682, EmojiIcon(Icons.Outlined.Train, Color.Unspecified)) // 🚂
        put(0x1F683, EmojiIcon(Icons.Outlined.Train, Color.Unspecified)) // 🚃
        put(0x1F68B, EmojiIcon(Icons.Outlined.Tram, Color.Unspecified)) // 🚋
        put(0x1F68C, EmojiIcon(Icons.Outlined.DirectionsBus, Color.Unspecified)) // 🚌
        put(0x1F6B2, EmojiIcon(Icons.Outlined.DirectionsBike, Color.Unspecified)) // 🚲
        put(0x1F3C3, EmojiIcon(Icons.Outlined.DirectionsRun, Color.Unspecified)) // 🏃
        put(0x1F463, EmojiIcon(Icons.Outlined.DirectionsWalk, Color.Unspecified)) // 👣
        put(0x1F40E, EmojiIcon(Icons.Outlined.Pets, Color.Unspecified)) // 🐎
        put(0x1F981, EmojiIcon(Icons.Outlined.Pets, Color.Unspecified)) // 🦁
        put(0x1F40D, EmojiIcon(Icons.Outlined.Pets, Color.Unspecified)) // 🐍
        put(0x1F525, EmojiIcon(Icons.Outlined.LocalFireDepartment, Color.Unspecified)) // 🔥
        put(0x1F440, EmojiIcon(Icons.Outlined.Visibility, Color.Unspecified)) // 👀
        put(0x1F441, EmojiIcon(Icons.Outlined.Visibility, Color.Unspecified)) // 👁
        put(0x1F4AD, EmojiIcon(Icons.Outlined.ChatBubbleOutline, Color.Unspecified)) // 💭
        put(0x2699, EmojiIcon(Icons.Outlined.Settings, Color.Unspecified)) // ⚙
        put(0x1F6E0, EmojiIcon(Icons.Outlined.Build, Color.Unspecified)) // 🛠
        put(0x1F9F0, EmojiIcon(Icons.Outlined.Build, Color.Unspecified)) // 🧰
        put(0x1FA7A, EmojiIcon(Icons.Outlined.MedicalServices, Color.Unspecified)) // 🩺
        put(0x1F3A8, EmojiIcon(Icons.Outlined.Palette, Color.Unspecified)) // 🎨
        put(0x1F3AE, EmojiIcon(Icons.Outlined.SportsEsports, Color.Unspecified)) // 🎮
        put(0x1F680, EmojiIcon(Icons.Outlined.RocketLaunch, Color.Unspecified)) // 🚀
        put(0x1F6A6, EmojiIcon(Icons.Outlined.Traffic, Color.Unspecified)) // 🚦
        put(0x1F3AD, EmojiIcon(Icons.Outlined.TheaterComedy, Color.Unspecified)) // 🎭
        put(0x1F514, EmojiIcon(Icons.Outlined.Notifications, Color.Unspecified)) // 🔔
        put(0x1F3E0, EmojiIcon(Icons.Outlined.Home, Color.Unspecified)) // 🏠
        put(0x1F5D3, EmojiIcon(Icons.Outlined.CalendarMonth, Color.Unspecified)) // 🗓
        put(0x1F4C5, EmojiIcon(Icons.Outlined.CalendarMonth, Color.Unspecified)) // 📅
        put(0x1F4BC, EmojiIcon(Icons.Outlined.Work, Color.Unspecified)) // 💼
        put(0x1F6E1, EmojiIcon(Icons.Outlined.Shield, Color.Unspecified)) // 🛡
        put(0x1F52C, EmojiIcon(Icons.Outlined.Science, Color.Unspecified)) // 🔬
        put(0x1F9EA, EmojiIcon(Icons.Outlined.Science, Color.Unspecified)) // 🧪
        put(0x1F3F7, EmojiIcon(Icons.Outlined.Label, Color.Unspecified)) // 🏷
        put(0x1F389, EmojiIcon(Icons.Outlined.Celebration, Color.Unspecified)) // 🎉
        put(0x1F9EE, EmojiIcon(Icons.Outlined.Calculate, Color.Unspecified)) // 🧮
        put(0x2764, EmojiIcon(Icons.Outlined.FavoriteBorder, Color.Unspecified)) // ❤
        put(0x1F4E1, EmojiIcon(Icons.Outlined.SatelliteAlt, Color.Unspecified)) // 📡
        put(0x1F6F0, EmojiIcon(Icons.Outlined.SatelliteAlt, Color.Unspecified)) // 🛰
        put(0x2693, EmojiIcon(Icons.Outlined.Anchor, Color.Unspecified)) // ⚓
        put(0x1F3ED, EmojiIcon(Icons.Outlined.Factory, Color.Unspecified)) // 🏭
        put(0x1F194, EmojiIcon(Icons.Outlined.Badge, Color.Unspecified)) // 🆔
        put(0x2615, EmojiIcon(Icons.Outlined.Coffee, Color.Unspecified)) // ☕
        put(0x1F5A8, EmojiIcon(Icons.Outlined.Print, Color.Unspecified)) // 🖨
        put(0x1F3B0, EmojiIcon(Icons.Outlined.Casino, Color.Unspecified)) // 🎰
        put(0x2694, EmojiIcon(Icons.Outlined.Gavel, Color.Unspecified)) // ⚔
        put(0x1FA9E, EmojiIcon(Icons.Outlined.Flip, Color.Unspecified)) // 🪞
        put(0x1F9FC, EmojiIcon(Icons.Outlined.Soap, Color.Unspecified)) // 🧼
        put(0x1F373, EmojiIcon(Icons.Outlined.Restaurant, Color.Unspecified)) // 🍳
        put(0x1F95B, EmojiIcon(Icons.Outlined.LocalDrink, Color.Unspecified)) // 🥛
        put(0x1F37C, EmojiIcon(Icons.Outlined.LocalDrink, Color.Unspecified)) // 🍼
        put(0x1F9F8, EmojiIcon(Icons.Outlined.ChildCare, Color.Unspecified)) // 🧸
        put(0x1F45F, EmojiIcon(Icons.Outlined.DirectionsRun, Color.Unspecified)) // 👟
        put(0x1F483, EmojiIcon(Icons.Outlined.Nightlife, Color.Unspecified)) // 💃
        put(0x1F453, EmojiIcon(Icons.Outlined.Visibility, Color.Unspecified)) // 👓
        put(0x1F620, EmojiIcon(Icons.Outlined.SentimentDissatisfied, Color.Unspecified)) // 😠
        put(0x1F910, EmojiIcon(Icons.Outlined.VolumeOff, Color.Unspecified)) // 🤐
        put(0x2642, EmojiIcon(Icons.Outlined.Male, Color.Unspecified)) // ♂
        put(0x2640, EmojiIcon(Icons.Outlined.Female, Color.Unspecified)) // ♀
        put(0x1F7E2, EmojiIcon(Icons.Filled.Circle, Color(0xFF2E9E6B))) // 🟢
        put(0x1F7E1, EmojiIcon(Icons.Filled.Circle, Color(0xFFD9A21B))) // 🟡
        put(0x1F534, EmojiIcon(Icons.Filled.Circle, Color(0xFFD9534F))) // 🔴
        put(0x1F535, EmojiIcon(Icons.Filled.Circle, Color(0xFF3F7CC4))) // 🔵
        put(0x1F7E0, EmojiIcon(Icons.Filled.Circle, Color(0xFFE07B39))) // 🟠
        put(0x1F7E3, EmojiIcon(Icons.Filled.Circle, Color(0xFF8A63C7))) // 🟣
        put(0x26AA, EmojiIcon(Icons.Filled.Circle, Color(0xFFBDBDBD))) // ⚪
        put(0x1F1EC, EmojiIcon(Icons.Outlined.Flag, Color.Unspecified)) // 🇬
        put(0x1F1E7, EmojiIcon(Icons.Outlined.Flag, Color.Unspecified)) // 🇧
        put(0x1F1EE, EmojiIcon(Icons.Outlined.Flag, Color.Unspecified)) // 🇮
        put(0x1F1F7, EmojiIcon(Icons.Outlined.Flag, Color.Unspecified)) // 🇷
        put(0x1F1F8, EmojiIcon(Icons.Outlined.Flag, Color.Unspecified)) // 🇸
        put(0x1F1E6, EmojiIcon(Icons.Outlined.Flag, Color.Unspecified)) // 🇦
        }
    }
    private val fallback by lazy { EmojiIcon(Icons.Outlined.AutoAwesome, Color.Unspecified) }

    private fun isEmojiBase(cp: Int): Boolean =
        cp in 0x1F000..0x1FAFF || cp in 0x2600..0x2604 || cp in 0x2607..0x2712 || cp == 0x2714 ||
            cp == 0x2716 || cp in 0x2719..0x2793 || cp in 0x2795..0x27BF || cp == 0x2B50 || cp == 0x2B55 ||
            cp == 0x231A || cp == 0x231B || cp in 0x23E9..0x23FA

    private fun isModifier(cp: Int): Boolean =
        cp == 0xFE0F || cp == 0xFE0E || cp == 0x20E3 || cp in 0x1F3FB..0x1F3FF || cp in 0xE0020..0xE007F

    /** بازه‌های ایموجی (خوشه‌ها: ایموجی + انتخابگر گونه + پوست + ZWJ + پرچم دوحرفی). */
    fun ranges(text: String): List<Pair<IntRange, Int>> {
        var out: ArrayList<Pair<IntRange, Int>>? = null
        var i = 0
        val n = text.length
        while (i < n) {
            val cp = text.codePointAt(i)
            if (!isEmojiBase(cp)) { i += Character.charCount(cp); continue }
            val start = i
            i += Character.charCount(cp)
            // پرچم: دو نماد منطقه‌ای پشت هم
            if (cp in 0x1F1E6..0x1F1FF && i < n) {
                val c2 = text.codePointAt(i)
                if (c2 in 0x1F1E6..0x1F1FF) i += Character.charCount(c2)
            }
            while (i < n) {
                val c = text.codePointAt(i)
                if (isModifier(c)) { i += Character.charCount(c); continue }
                if (c == 0x200D && i + 1 < n) {
                    val nx = text.codePointAt(i + 1)
                    if (isEmojiBase(nx) || nx in 0x2640..0x2642 || nx == 0x2764) { i += 1 + Character.charCount(nx); continue }
                }
                break
            }
            if (out == null) out = ArrayList()
            out.add(start until i to cp)
        }
        return out ?: emptyList()
    }

    fun hasEmoji(text: String): Boolean {
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            if (isEmojiBase(cp)) return true
            i += Character.charCount(cp)
        }
        return false
    }

    /** متن با برچسب جای‌نگهدار روی هر ایموجی + نقشهٔ آیکون‌ها؛ رشتهٔ اصلی دست نمی‌خورد. */
    fun annotate(text: AnnotatedString, tint: Color): Pair<AnnotatedString, Map<String, InlineTextContent>> {
        val rs = ranges(text.text)
        if (rs.isEmpty()) return text to emptyMap()
        val existing = text.getStringAnnotations(INLINE_TAG, 0, text.length)
        val inline = HashMap<String, InlineTextContent>()
        val b = AnnotatedString.Builder(text)
        for ((r, cp) in rs) {
            if (existing.any { it.start < r.last + 1 && r.first < it.end }) continue
            val id = ID_PREFIX + Integer.toHexString(cp)
            b.addStringAnnotation(INLINE_TAG, id, r.first, r.last + 1)
            if (id !in inline) {
                val icon = map[cp] ?: fallback
                inline[id] = InlineTextContent(Placeholder(1.15.em, 1.em, PlaceholderVerticalAlign.TextCenter)) {
                    Icon(
                        icon.vector,
                        contentDescription = null,
                        tint = if (icon.color.isSpecified) icon.color else tint,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        return b.toAnnotatedString() to inline
    }
}

@Composable
private fun resolveTint(color: Color, style: TextStyle): Color =
    if (color.isSpecified) color else if (style.color.isSpecified) style.color else LocalContentColor.current

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    // classic-perf: در کلاسیک هیچ پیمایش متنی انجام نمی‌شود؛ در مینیمال نتیجهٔ پیمایش برای همان متن به خاطر سپرده می‌شود.
    val plain = if (!UiStyleState.minimal) true else !remember(text) { EmojiSvg.hasEmoji(text) }
    if (plain) {
        androidx.compose.material3.Text(
            text, modifier, color, fontSize, fontStyle, fontWeight, fontFamily, letterSpacing, textDecoration,
            textAlign, lineHeight, overflow, softWrap, maxLines, minLines, onTextLayout, style
        )
        return
    }
    val tint = resolveTint(color, style)
    val (annotated, inline) = remember(text, tint) { EmojiSvg.annotate(AnnotatedString(text), tint) }
    androidx.compose.material3.Text(
        annotated, modifier, color, fontSize, fontStyle, fontWeight, fontFamily, letterSpacing, textDecoration,
        textAlign, lineHeight, overflow, softWrap, maxLines, minLines, inline, onTextLayout ?: {}, style
    )
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, InlineTextContent> = mapOf(),
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current
) {
    // classic-perf: در کلاسیک هیچ پیمایش متنی انجام نمی‌شود؛ در مینیمال نتیجهٔ پیمایش برای همان متن به خاطر سپرده می‌شود.
    val plain = if (!UiStyleState.minimal) true else !remember(text.text) { EmojiSvg.hasEmoji(text.text) }
    if (plain) {
        androidx.compose.material3.Text(
            text, modifier, color, fontSize, fontStyle, fontWeight, fontFamily, letterSpacing, textDecoration,
            textAlign, lineHeight, overflow, softWrap, maxLines, minLines, inlineContent, onTextLayout, style
        )
        return
    }
    val tint = resolveTint(color, style)
    val (annotated, inline) = remember(text, tint) { EmojiSvg.annotate(text, tint) }
    androidx.compose.material3.Text(
        annotated, modifier, color, fontSize, fontStyle, fontWeight, fontFamily, letterSpacing, textDecoration,
        textAlign, lineHeight, overflow, softWrap, maxLines, minLines, inlineContent + inline, onTextLayout, style
    )
}
