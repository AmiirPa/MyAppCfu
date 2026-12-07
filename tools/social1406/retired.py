# v7 «کتاب دقیق ۱۴۰۶» — درس‌های قدیمی تاریخ، جغرافیا و جامعه‌شناسی که با درس‌های کتاب‌محور جایگزین شده‌اند.
# BY_BOOK[book] = { old_id: new_id }  (فقط برای کتاب‌هایی که books/<book>.txt دارند اعمال می‌شود)
BY_BOOK = {
    "hist3": {
        # جمع‌بندی‌های چنددرسی و جداول تکراری تاریخ ۳ (چاپ ۱۴۰۵)
        "hist_12_ch1_afshar_zand_qajar_constitution": "hist3-03",
        "hist_12_ch2_pahlavi_oil_nationalization_revolution": "hist3-09",
        "hist_03_grade12_1405": "hist3-01",
        "hist_05_safavid_constitutional_oil": "hist3-05",
        "hist_04_treaties_kings_konkoor_tables": "hist3-03",
        # تمرین جداگانهٔ یک درس؛ مثال‌ها و آزمونک حالا داخل خود درس است
        "hist-practice-01-history3-lesson8-world-war2": "hist3-08",
    },
    "soc3": {
        # جمع‌بندی‌های چنددرسی، تمرین جداگانه و نکتهٔ تکی جامعه‌شناسی ۳ (چاپ ۱۴۰۵)
        "soc_12_ch1_three_approaches_social_sciences": "soc3-03",
        "soc_12_ch2_social_order_family_policy": "soc3-06",
        "soc_03_grade12_1405_complete": "soc3-01",
        "soc-practice-03-soc3": "soc3-01",
        "soc-gap-soc3-06-personality-persuasive-power": "soc3-06",
    },
    "geo3": {
        # جغرافیا ۳ (کاربردی، چاپ ۱۴۰۵): درس‌های تکراری/ادغامی قدیمی، جمع‌بندی‌ها و تمرین‌های جداگانهٔ هر درس
        "geo1406-01-settlements": "geo3-01",
        "geo1406-02-city-rural-management": "geo3-02",
        "geo1406-03-transport": "geo3-03",
        "geo1406-04-natural-hazards": "geo3-05",
        "geo3-04-transport-management": "geo3-04",
        "geo3-06-crisis-management": "geo3-06",
        "geo3-skills-geo-techniques": "geo3-02",
        "geo-practice-06-geo3-lesson1": "geo3-01",
        "geo-practice-07-geo3-lesson2": "geo3-02",
        "geo-practice-08-geo3-lesson3": "geo3-03",
        "geo-practice-09-geo3-lesson4": "geo3-04",
        "geo_12_ch1_applied_geography_hazards": "geo3-01",
        "geo_12_ch2_climate_spatial_planning_gis": "geo3-02",
        "geo_03_grade12_1405": "geo3-01",
        "geo3-01-joghrafia-karbordi": "geo3-01",
        "geo3-02-makanyabi-shahri-roostayi": "geo3-02",
        "geo3-03-modiriyat-ab-khak-gardeshgari": "geo3-03",
        "geo3-05-shenakht-mokhaterat-tabiyi": "geo3-05",
    },
    "hist2": {
        # تاریخ ۲ (چاپ ۱۴۰۴، کد ۱۱۱۲۱۹): جمع‌بندی‌های چنددرسی و تمرین‌های جداگانهٔ هر درس → درس کتاب‌محور
        # (History2Part1/2/3Completion1406 هم‌شناسه‌اند؛ آن‌ها در LegacyDeletedFileLessons1406 ماندند)
        "hist_02_grade11_1404": "hist2-01",
        "hist_11_ch1_islam_prophet_caliphates": "hist2-03",
        "hist_11_ch2_iran_islamic_dynasties_tahirid_to_timurid": "hist2-09",
        "hist-practice-08-history2-lesson1-sources": "hist2-01",
        "hist-practice-09-history2-lesson4-medina": "hist2-04",
        "hist-practice-10-history2-lesson5-first-caliphs": "hist2-05",
        "hist-practice-11-history2-lesson7-abbasid": "hist2-07",
        "hist-practice-12-history2-lesson8-islam-in-iran": "hist2-08",
        "hist-practice-13-history2-lesson10-ghaznavid-seljuk-khwarazmshahi": "hist2-10",
        "hist-practice-14-history2-lesson11-mongol-timurid": "hist2-11",
        "hist-practice-15-history2-lesson12-culture-mongol-timurid": "hist2-12",
        "hist-practice-16-history2-lesson13-safavid": "hist2-13",
    },
    "soc2": {
        # جامعه‌شناسی ۲ (چاپ ۱۴۰۴، کد ۱۱۱۲۲۲): جمع‌بندی‌های چنددرسی، تمرین جداگانه و نکته‌های تکی → درس کتاب‌محور
        # (Sociology2Part1/2Completion1406 هم‌شناسه‌اند؛ آن‌ها در LegacyDeletedFileLessons1406 ماندند)
        "soc_02_grade11_1404_complete": "soc2-01",
        "soc_02b_grade11_west_islam_modernity": "soc2-05",
        "soc_11_ch1_cultural_world_globalization": "soc2-01",
        "soc-practice-02-soc2": "soc2-01",
        "soc-gap-soc2-06-jean-calvin": "soc2-06",
        "soc-gap-soc2-10-cuban-crisis-iran-famine": "soc2-10",
        "soc-gap-soc2-14-social-revolution-jihad-treatises": "soc2-14",
        "soc-gap-soc2-15-cultural-geography-palestine": "soc2-15",
    },
    "hist1": {
        # تاریخ ۱ (چاپ ۱۴۰۵، کد ۱۱۰۲۱۹؛ ساختار ۱۶ درس با چاپ ۱۴۰۳ یکسان): جمع‌بندی‌های چنددرسی و تمرین‌های جداگانهٔ هر درس → درس کتاب‌محور
        # (History1Part1/2/3Completion1406 هم‌شناسه‌اند؛ آن‌ها در LegacyDeletedFileLessons1406 ماندند)
        "hist_01_grade10_1403": "hist1-01",
        "hist_10_ch1_ancient_world_mesopotamia_egypt": "hist1-04",
        "hist_10_ch2_ancient_iran_medes_achaemenids_parthians_sasanians": "hist1-09",
        "hist-practice-02-history1-lesson1-history-science": "hist1-01",
        "hist-practice-03-history1-lesson2-time-place": "hist1-02",
        "hist-practice-04-history1-lesson3-archaeology": "hist1-03",
        "hist-practice-05-history1-lesson6-greece-rome": "hist1-06",
        "hist-practice-06-history1-lesson8-dawn-iranian-civilization": "hist1-08",
        "hist-practice-07-history1-lesson11-statecraft": "hist1-11",
    },
    "soc1": {
        # جامعه‌شناسی ۱ (چاپ ۱۴۰۵، کد ۱۱۰۲۲۰): جمع‌بندی‌های چنددرسی، تمرین جداگانه و نکته‌های تکی → درس کتاب‌محور
        # (Sociology1Part1/2/3Completion1406 هم‌شناسه‌اند؛ آن‌ها در LegacyDeletedFileLessons1406 ماندند)
        "soc_01_grade10_1403_complete": "soc1-01",
        # «درس ۸ تا ۱۴: هویت، جامعه‌پذیری، تحرک…»؛ گام اول و آزمونک آن (هویت اکتسابی) دربارهٔ درس ۸ است
        "soc_01b_grade10_identity_mobility_control": "soc1-08",
        "soc_10_ch1_human_social_action": "soc1-01",
        "soc_10_ch2_culture_layers_values": "soc1-04",
        "soc-practice-01-soc1": "soc1-01",
        "soc-gap-soc1-06-weber-iron-cage": "soc1-06",
        "soc-gap-soc1-11-cultural-transformation-chain": "soc1-11",
        "soc-gap-soc1-15-aristotle-six-systems": "soc1-15",
        "soc-gap-soc1-thinkers-chapter-openings": "soc1-01",
    },
    "geo1": {
        # جغرافیای ایران (پایه دهم، چاپ ۱۴۰۵، کد ۱۱۰۲۱۸): جمع‌بندی‌های چنددرسی و تمرین‌های جداگانه → درس کتاب‌محور
        # (Geography1Part1/2Completion1406 هم‌شناسه‌اند؛ آن‌ها در LegacyDeletedFileLessons1406 ماندند)
        "geo_01_grade10_1403": "geo1-01-joghrafia-elmi-baraye-zendegi-behtar",
        "geo_10_ch1_location_topography_climate_rivers": "geo1-03-mogheiyat-joghrafiayi-iran",
        "geo_10_ch2_iran_population_settlements_economy": "geo1-07-vizhegihaye-jamiyat-iran",
        "geo_10_ch3_economy_transport_borders": "geo1-10-tavanhaye-eqtesadi-iran",
        "geo-practice-01-geo1-lesson3": "geo1-03-mogheiyat-joghrafiayi-iran",
        "geo-practice-02-geo1-lesson6": "geo1-06-manabe-ab-iran",
        "geo-practice-03-geo1-lesson7": "geo1-07-vizhegihaye-jamiyat-iran",
        "geo-practice-04-geo1-lesson9": "geo1-09-sokonatgahhaye-iran",
        "geo-practice-05-geo1-lesson10": "geo1-10-tavanhaye-eqtesadi-iran",
    },
    "geo2": {
        # جغرافیا ۲ (ناحیه‌ای جهان، پایه یازدهم، چاپ ۱۴۰۵، کد ۱۱۱۲۱۸): جمع‌بندی‌های چنددرسی و تمرین‌های جداگانه → درس کتاب‌محور
        # (Geography2Part1/2/3Completion1406 هم‌شناسه‌اند؛ آن‌ها در LegacyDeletedFileLessons1406 ماندند)
        "geo_02_grade11_1404": "geo2-01-mana-va-mafhum-nahiye",
        "geo_11_ch1_regions_biomes_culture": "geo2-01-mana-va-mafhum-nahiye",
        "geo_11_ch2_economic_political_regions_seas": "geo2-07-navahi-eqtesadi-keshavarzi-va-sanati",
        "geo_11_ch3_case_studies_sw_asia_europe": "geo2-11-geopolitik",
        "geo-practice-10-geo2-l1-6": "geo2-01-mana-va-mafhum-nahiye",
        "geo-practice-11-geo2-l7-11": "geo2-07-navahi-eqtesadi-keshavarzi-va-sanati",
    },
}
