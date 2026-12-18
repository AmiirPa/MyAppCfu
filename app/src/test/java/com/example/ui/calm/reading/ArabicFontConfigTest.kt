package com.example.ui.calm.reading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** ذخیرهٔ تنظیم فونت عربی + بررسی فایل فونت دلخواه (سرآیند و حروف عربی). */
class ArabicFontConfigTest {

    @Test
    fun defaults_when_nothing_saved() {
        val c = ArabicFontConfig.load(MapKeyValueStore())
        assertEquals(ArabicFontChoice.FOLLOW_APP, c.choice)  // v58.3: default = the app font (phone font by default)
        assertEquals(ArabicFontConfig.DEFAULT_SCALE, c.textScale, 0.0001f)
        assertFalse(c.quranFontForVerses)
    }

    @Test
    fun old_default_scale_migrates_once_and_the_chosen_font_stays() {
        val kv = MapKeyValueStore()
        kv.put(mapOf(ArabicFontConfig.K_CHOICE to "scheherazade_new", ArabicFontConfig.K_SCALE to 1.12f))
        val c = ArabicFontConfig.load(kv)
        // the font itself is SystemFontMigration's (v58.3) business, not this one
        assertEquals(ArabicFontChoice.SCHEHERAZADE_NEW, c.choice)
        assertEquals(1.0f, c.textScale, 0.0001f)
        // after the migration a 1.12 the student picks again stays
        ArabicFontConfig.save(kv, c.copy(textScale = 1.12f))
        assertEquals(1.12f, ArabicFontConfig.load(kv).textScale, 0.0001f)
    }

    @Test
    fun other_saved_choices_survive_migration() {
        val kv = MapKeyValueStore()
        kv.put(mapOf(ArabicFontConfig.K_CHOICE to "amiri", ArabicFontConfig.K_SCALE to 1.3f))
        val c = ArabicFontConfig.load(kv)
        assertEquals(ArabicFontChoice.AMIRI, c.choice)
        assertEquals(1.3f, c.textScale, 0.0001f)
    }

    @Test
    fun save_and_load_round_trip() {
        val kv = MapKeyValueStore()
        val a = CustomArabicFont("a1b2", "MyNaskh", "/data/fonts/arabic_custom_a1b2.ttf")
        val b = CustomArabicFont("c3d4", "Kufi Bold", "/data/fonts/arabic_custom_c3d4.otf")
        val c = ArabicFontConfig(ArabicFontChoice.CUSTOM, listOf(a, b), "c3d4", 1.4f, false)
        ArabicFontConfig.save(kv, c)
        assertEquals(c, ArabicFontConfig.load(kv))
        assertEquals("Kufi Bold", ArabicFontConfig.load(kv).customName)
        ArabicFontConfig.save(kv, c.selectBuiltIn(ArabicFontChoice.AMIRI))
        val back = ArabicFontConfig.load(kv)
        assertEquals(ArabicFontChoice.AMIRI, back.choice)
        assertEquals(null, back.customPath)
        assertEquals("added fonts stay in the list after choosing a built-in", 2, back.customFonts.size)
    }

    @Test
    fun system_default_choice_persists() {
        val kv = MapKeyValueStore()
        ArabicFontConfig.save(kv, ArabicFontConfig().selectBuiltIn(ArabicFontChoice.SYSTEM))
        assertEquals(ArabicFontChoice.SYSTEM, ArabicFontConfig.load(kv).choice)
        assertTrue(ArabicFontChoice.SYSTEM in ArabicFontChoice.builtIns)
        assertFalse(ArabicFontChoice.CUSTOM in ArabicFontChoice.builtIns)
    }

    @Test
    fun legacy_single_custom_font_is_migrated_into_the_list() {
        val kv = MapKeyValueStore(
            hashMapOf(
                ArabicFontConfig.K_CHOICE to "custom",
                ArabicFontConfig.K_PATH to "/data/fonts/arabic_custom_1.ttf",
                ArabicFontConfig.K_NAME to "Old.ttf"
            )
        )
        val c = ArabicFontConfig.load(kv)
        assertEquals(ArabicFontChoice.CUSTOM, c.choice)
        assertEquals(1, c.customFonts.size)
        assertEquals("/data/fonts/arabic_custom_1.ttf", c.customPath)
        ArabicFontConfig.save(kv, c)
        assertEquals(null, kv.getString(ArabicFontConfig.K_PATH))
        assertEquals(c, ArabicFontConfig.load(kv))
    }

    @Test
    fun scale_is_clamped_and_unknown_choice_falls_back() {
        val kv = MapKeyValueStore(hashMapOf(ArabicFontConfig.K_SCALE to 9f, ArabicFontConfig.K_CHOICE to "gone_font"))
        val c = ArabicFontConfig.load(kv)
        assertEquals(ArabicFontConfig.MAX_SCALE, c.textScale, 0.0001f)
        assertEquals(ArabicFontChoice.DEFAULT, c.choice)
        val low = ArabicFontConfig.load(MapKeyValueStore(hashMapOf(ArabicFontConfig.K_SCALE to 0.1f)))
        assertEquals(ArabicFontConfig.MIN_SCALE, low.textScale, 0.0001f)
    }

    @Test
    fun custom_without_file_falls_back_safely() {
        val f = CustomArabicFont("x", "x", "/missing.ttf")
        val c = ArabicFontConfig(customFonts = listOf(f)).selectCustom("x")
        assertEquals(ArabicFontChoice.DEFAULT, c.effectiveChoice(customFileExists = false))
        assertEquals(ArabicFontChoice.CUSTOM, c.effectiveChoice(customFileExists = true))
        // انتخاب شناسه‌ای که در فهرست نیست
        assertEquals(ArabicFontChoice.DEFAULT, ArabicFontConfig(ArabicFontChoice.CUSTOM, emptyList(), "gone").effectiveChoice(true))
        assertEquals(ArabicFontConfig(), ArabicFontConfig().selectCustom("nope"))
    }

    @Test
    fun add_select_remove_custom_fonts() {
        val a = CustomArabicFont("a", "A", "/f/a.ttf")
        val b = CustomArabicFont("b", "B", "/f/b.ttf")
        var c = ArabicFontConfig().withAdded(a).withAdded(b)
        assertEquals(listOf(a, b), c.customFonts)
        assertEquals("b", c.selectedCustomId)
        // همان فایل دوباره: تکراری نمی‌شود، فقط انتخاب می‌شود
        c = c.withAdded(a.copy(name = "A again"))
        assertEquals(2, c.customFonts.size)
        assertEquals("a", c.selectedCustomId)
        // حذف فونتِ انتخاب‌نشده: انتخاب سر جایش می‌ماند
        c = c.withRemoved("b")
        assertEquals(listOf(a), c.customFonts)
        assertEquals(ArabicFontChoice.CUSTOM, c.choice)
        // حذف فونتِ انتخاب‌شده: برمی‌گردد به پیش‌فرض
        c = c.withRemoved("a")
        assertTrue(c.customFonts.isEmpty())
        assertEquals(ArabicFontChoice.DEFAULT, c.choice)
        assertEquals(null, c.selectedCustomId)
    }

    @Test
    fun custom_list_is_capped() {
        var c = ArabicFontConfig()
        repeat(ArabicFontConfig.MAX_CUSTOM_FONTS + 3) { i -> c = c.withAdded(CustomArabicFont("id$i", "F$i", "/f/$i.ttf")) }
        assertEquals(ArabicFontConfig.MAX_CUSTOM_FONTS, c.customFonts.size)
        assertEquals("id${ArabicFontConfig.MAX_CUSTOM_FONTS + 2}", c.selectedCustomId)
    }

    @Test
    fun encoding_survives_odd_file_names() {
        val list = listOf(
            CustomArabicFont("1", "فونت من (نسخ) – بولد", "/f/1.ttf"),
            CustomArabicFont("2", "name\u001Fwith\u001Eseparators\nline", "/f/2.otf")
        )
        val back = CustomArabicFont.decode(CustomArabicFont.encode(list))
        assertEquals(2, back.size)
        assertEquals("فونت من (نسخ) – بولد", back[0].name)
        assertEquals("namewithseparatorsline", back[1].name)
        assertTrue(CustomArabicFont.decode("garbage").isEmpty())
        assertTrue(CustomArabicFont.decode(null).isEmpty())
    }

    @Test
    fun display_name_drops_extension_and_stays_short_for_360dp_rows() {
        assertEquals("Amiri-Regular", CustomArabicFont.displayName("Amiri-Regular.ttf"))
        assertEquals("X", CustomArabicFont.displayName("/storage/emulated/0/Download/X.OTF"))
        val long = CustomArabicFont.displayName("a".repeat(120) + ".ttf")
        assertTrue(long.length <= 40)
        assertEquals("فونت", CustomArabicFont.displayName(".ttf"))
    }

    @Test
    fun content_id_is_stable_and_extension_comes_from_header() {
        val ttf = font("amiri.ttf").readBytes()
        assertEquals(FontImportRules.contentId(ttf), FontImportRules.contentId(ttf.copyOf()))
        assertFalse(FontImportRules.contentId(ttf) == FontImportRules.contentId(font("lateef.ttf").readBytes()))
        assertEquals("ttf", FontImportRules.extensionFor("whatever.otf.bin", ttf))
        assertEquals("otf", FontImportRules.extensionFor("x", "OTTO____".toByteArray()))
        assertEquals("۱۲", FontImportRules.fa(12))
    }

    @Test
    fun scaled_arabic_size_stays_bounded_at_font_scale_1_6() {
        // متن بدنه ۱۶sp × مقیاس دسترس‌پذیری ۱٫۶ (سقف CalmTheme) × بیشترین اندازهٔ عربی
        val worst = 16f * 1.6f * ArabicFontConfig.MAX_SCALE
        assertTrue("worst-case Arabic glyph size $worst sp", worst <= 41f)
        assertTrue(ArabicFontConfig.DEFAULT_SCALE in ArabicFontConfig.MIN_SCALE..ArabicFontConfig.MAX_SCALE)
    }

    private fun font(name: String): File {
        val candidates = listOf(File("src/main/res/font/$name"), File("app/src/main/res/font/$name"))
        return candidates.first { it.exists() }
    }

    @Test
    fun bundled_arabic_fonts_pass_inspection_with_harakat() {
        for (f in listOf("scheherazade_new.ttf", "amiri.ttf", "amiri_quran.ttf", "noto_naskh_arabic.ttf", "lateef.ttf", "harmattan.ttf", "markazi_text.ttf", "noto_kufi_arabic.ttf", "mirza.ttf", "kufam.ttf", "ibm_plex_sans_arabic.ttf", "cairo.ttf", "almarai.ttf", "alexandria.ttf", "changa.ttf", "el_messiri.ttf", "aref_ruqaa.ttf", "noto_nastaliq_urdu.ttf", "reem_kufi.ttf", "vazirmatn.ttf")) {
            val r = FontFileInspector.inspect(font(f).readBytes())
            assertTrue("$f: $r", r.isFont && r.hasArabic && r.hasHarakat)
        }
    }

    @Test
    fun latin_only_font_and_garbage_are_rejected() {
        val r = FontFileInspector.inspect("<html>not a font</html>".toByteArray())
        assertFalse(r.usable)
        assertFalse(FontFileInspector.inspect(ByteArray(3)).usable)
        val corrupt = font("amiri.ttf").readBytes().copyOf(64)
        assertFalse(FontFileInspector.inspect(corrupt).usable)
    }
}
