package tv.afnon.home;

// Generated from afnon-mihrab/tokens.json by site/scripts/tokens.mjs. Do not edit: run `npm run tokens` in site/.

/**
 * Design tokens in px at 1920×1080. Multiply lengths by {@link Ui#px}. Colours are the day palette until
 * {@link #use} switches them to night mode's (afnon-mihrab/tokens.night.json).
 */
final class Tokens {
    private Tokens() {}

    /** color.lapis-950: Settings sidebar, below the ground */
    static int LAPIS_950 = 0xFF0A1730;
    /** color.lapis-900: Ground / page background */
    static int LAPIS_900 = 0xFF0C1B33;
    /** color.lapis-800: Surface: arch fill, tiles, cells, panels */
    static int LAPIS_800 = 0xFF12264A;
    /** color.lapis-700: Raised: badges, stepper buttons, toggle off track */
    static int LAPIS_700 = 0xFF1A3360;
    /** color.gold-400: Accent, sacred text, focus fill, next prayer · 8.9:1 on ground */
    static int GOLD_400 = 0xFFD8B46A;
    /** color.gold-200: Approaching-prayer glow, pressed state */
    static int GOLD_200 = 0xFFF0D79C;
    /** color.plaster-100: Primary text, focus ring, current prayer · 13.9:1 on ground */
    static int PLASTER_100 = 0xFFEFE7D6;
    /** color.mist-400: Secondary text, past prayers · 7.7:1 on ground */
    static int MIST_400 = 0xFF9FB0CC;
    /** color.disabled-text */
    static int DISABLED_TEXT = 0xFF6F7F9C;
    /** color.lapis-800-60: Past prayer cells (lapis-800 at 60%) */
    static int LAPIS_800_60 = 0x9912264A;
    /** color.gold-400-60: Arch foot button border at rest */
    static int GOLD_400_60 = 0x99D8B46A;
    /** color.line-soft: Chip borders, Qibla outer ring */
    static int LINE_SOFT = 0x40EFE7D6;
    /** color.line-dash: Dashed "All apps" border */
    static int LINE_DASH = 0x4DEFE7D6;
    /** color.arch-inner: Inner arch line */
    static int ARCH_INNER = 0x73D8B46A;
    /** color.bell-off-border: Prayer Day: reminder bell when off (mist-400 at 40%) */
    static int BELL_OFF_BORDER = 0x669FB0CC;
    /** color.banner-track: Reminder banner: time-left track (gold-400 at 25%) */
    static int BANNER_TRACK = 0x40D8B46A;
    /** color.seg-track-focused: Settings: segmented control track on a focused gold row (lapis-900 at 15%) */
    static int SEG_TRACK_FOCUSED = 0x260C1B33;
    /** color.qibla-ring: Qibla inner ring (plaster-100 at 10%) */
    static int QIBLA_RING = 0x1AEFE7D6;
    /** color.qibla-tick: Qibla cardinal ticks (plaster-100 at 50%) */
    static int QIBLA_TICK = 0x80EFE7D6;
    /** color.scrim: Prayer-time-now overlay (no blur) */
    static int SCRIM = 0xF0081224;
    /** color.scrim-menu: Behind menus, pickers and choosers (lapis-900 at 92%) */
    static int SCRIM_MENU = 0xEB0C1B33;
    /** color.scrim-panel: Behind side panels (Inputs) */
    static int SCRIM_PANEL = 0xB8060D1A;
    /** color.app-icon-tint: Other apps' icons (Home's favourites, All apps) are multiplied by it in night mode; white by day, when no filter is applied */
    static int APP_ICON_TINT = 0xFFFFFFFF;
    /** color.on-plaster.label: Approaching card: caps label on plaster */
    static int ON_PLASTER_LABEL = 0xFF5A4A22;
    /** color.on-plaster.secondary: Approaching card: secondary text on plaster */
    static int ON_PLASTER_SECONDARY = 0xFF3D4A63;
    /** color.on-plaster.border: Approaching card border (lapis-900 at 60%) */
    static int ON_PLASTER_BORDER = 0x990C1B33;
    /** color.on-plaster.button-border: Approaching card: outlined button border (lapis-900 at 35%) */
    static int ON_PLASTER_BUTTON_BORDER = 0x590C1B33;
    /** color.card.fill: Approaching card (Home's reminder) ground */
    static int CARD_FILL = 0xFFEFE7D6;
    /** color.card.text: Approaching card: title and outlined button label */
    static int CARD_TEXT = 0xFF0C1B33;
    /** color.current.fill: The current prayer (Home's cell, Prayer day's row) and a chosen segment */
    static int CURRENT_FILL = 0xFFEFE7D6;
    /** color.current.text: Text and icons on current.fill */
    static int CURRENT_TEXT = 0xFF0C1B33;
    /** color.sky.fajr.top */
    static int SKY_FAJR_TOP = 0xFF0B1533;
    /** color.sky.fajr.upper */
    static int SKY_FAJR_UPPER = 0xFF2B2F63;
    /** color.sky.fajr.lower */
    static int SKY_FAJR_LOWER = 0xFF8D5A7C;
    /** color.sky.fajr.horizon */
    static int SKY_FAJR_HORIZON = 0xFFE79A7D;
    /** color.sky.fajr.sun */
    static int SKY_FAJR_SUN = 0xFFF4C3A0;
    /** color.sky.fajr.ground */
    static int SKY_FAJR_GROUND = 0xFF10122B;
    /** color.sky.fajr.page-top */
    static int SKY_FAJR_PAGE_TOP = 0xFF0A1030;
    /** color.sky.fajr.page-middle */
    static int SKY_FAJR_PAGE_MIDDLE = 0xFF1D1F4A;
    /** color.sky.fajr.page-end */
    static int SKY_FAJR_PAGE_END = 0xFF5C4060;
    /** color.sky.fajr.light */
    static int SKY_FAJR_LIGHT = 0xFFF0B6B4;
    /** color.sky.fajr.shade */
    static int SKY_FAJR_SHADE = 0xFF0D0E2A;
    /** color.sky.day.top */
    static int SKY_DAY_TOP = 0xFF0F4C86;
    /** color.sky.day.upper */
    static int SKY_DAY_UPPER = 0xFF2C7BB8;
    /** color.sky.day.lower */
    static int SKY_DAY_LOWER = 0xFF7DB8D8;
    /** color.sky.day.horizon */
    static int SKY_DAY_HORIZON = 0xFFD9E6DC;
    /** color.sky.day.sun */
    static int SKY_DAY_SUN = 0xFFFFE9A8;
    /** color.sky.day.ground */
    static int SKY_DAY_GROUND = 0xFF0D3658;
    /** color.sky.day.page-top */
    static int SKY_DAY_PAGE_TOP = 0xFF0B3763;
    /** color.sky.day.page-middle */
    static int SKY_DAY_PAGE_MIDDLE = 0xFF165079;
    /** color.sky.day.page-end */
    static int SKY_DAY_PAGE_END = 0xFF2B6485;
    /** color.sky.day.light */
    static int SKY_DAY_LIGHT = 0xFFD6ECF6;
    /** color.sky.day.shade */
    static int SKY_DAY_SHADE = 0xFF072242;
    /** color.sky.asr.top */
    static int SKY_ASR_TOP = 0xFF15254F;
    /** color.sky.asr.upper */
    static int SKY_ASR_UPPER = 0xFF41497A;
    /** color.sky.asr.lower */
    static int SKY_ASR_LOWER = 0xFFAD6A62;
    /** color.sky.asr.horizon */
    static int SKY_ASR_HORIZON = 0xFFEFAE6C;
    /** color.sky.asr.sun */
    static int SKY_ASR_SUN = 0xFFFFD48A;
    /** color.sky.asr.ground */
    static int SKY_ASR_GROUND = 0xFF191A3A;
    /** color.sky.asr.page-top */
    static int SKY_ASR_PAGE_TOP = 0xFF101A3C;
    /** color.sky.asr.page-middle */
    static int SKY_ASR_PAGE_MIDDLE = 0xFF2B2A51;
    /** color.sky.asr.page-end */
    static int SKY_ASR_PAGE_END = 0xFF70484A;
    /** color.sky.asr.light */
    static int SKY_ASR_LIGHT = 0xFFFFCE9C;
    /** color.sky.asr.shade */
    static int SKY_ASR_SHADE = 0xFF11112C;
    /** color.sky.maghrib.top */
    static int SKY_MAGHRIB_TOP = 0xFF101638;
    /** color.sky.maghrib.upper */
    static int SKY_MAGHRIB_UPPER = 0xFF3B3566;
    /** color.sky.maghrib.lower */
    static int SKY_MAGHRIB_LOWER = 0xFF8C4F6C;
    /** color.sky.maghrib.horizon */
    static int SKY_MAGHRIB_HORIZON = 0xFFE08A62;
    /** color.sky.maghrib.sun */
    static int SKY_MAGHRIB_SUN = 0xFFFFCF9A;
    /** color.sky.maghrib.ground */
    static int SKY_MAGHRIB_GROUND = 0xFF14132E;
    /** color.sky.maghrib.page-top */
    static int SKY_MAGHRIB_PAGE_TOP = 0xFF0C1230;
    /** color.sky.maghrib.page-middle */
    static int SKY_MAGHRIB_PAGE_MIDDLE = 0xFF251F4A;
    /** color.sky.maghrib.page-end */
    static int SKY_MAGHRIB_PAGE_END = 0xFF5E3A50;
    /** color.sky.maghrib.light */
    static int SKY_MAGHRIB_LIGHT = 0xFFFFC4AA;
    /** color.sky.maghrib.shade */
    static int SKY_MAGHRIB_SHADE = 0xFF0F0D26;
    /** color.sky.isha.top */
    static int SKY_ISHA_TOP = 0xFF050A1C;
    /** color.sky.isha.upper */
    static int SKY_ISHA_UPPER = 0xFF0C1738;
    /** color.sky.isha.lower */
    static int SKY_ISHA_LOWER = 0xFF1B2B57;
    /** color.sky.isha.horizon */
    static int SKY_ISHA_HORIZON = 0xFF33427A;
    /** color.sky.isha.sun */
    static int SKY_ISHA_SUN = 0xFFE8E4D2;
    /** color.sky.isha.ground */
    static int SKY_ISHA_GROUND = 0xFF060A1C;
    /** color.sky.isha.page-top */
    static int SKY_ISHA_PAGE_TOP = 0xFF04081A;
    /** color.sky.isha.page-middle */
    static int SKY_ISHA_PAGE_MIDDLE = 0xFF0A1230;
    /** color.sky.isha.page-end */
    static int SKY_ISHA_PAGE_END = 0xFF15224A;
    /** color.sky.isha.light */
    static int SKY_ISHA_LIGHT = 0xFFB0C2F0;
    /** color.sky.isha.shade */
    static int SKY_ISHA_SHADE = 0xFF05091C;
    /** color.occasion.ramadan.top */
    static int OCCASION_RAMADAN_TOP = 0xFF1B1440;
    /** color.occasion.ramadan.upper */
    static int OCCASION_RAMADAN_UPPER = 0xFF54305F;
    /** color.occasion.ramadan.lower */
    static int OCCASION_RAMADAN_LOWER = 0xFFC06054;
    /** color.occasion.ramadan.horizon */
    static int OCCASION_RAMADAN_HORIZON = 0xFFF6B464;
    /** color.occasion.ramadan.sun */
    static int OCCASION_RAMADAN_SUN = 0xFFFFD083;
    /** color.occasion.ramadan.ground */
    static int OCCASION_RAMADAN_GROUND = 0xFF1C1030;
    /** color.occasion.ramadan.page-top */
    static int OCCASION_RAMADAN_PAGE_TOP = 0xFF150F33;
    /** color.occasion.ramadan.page-middle */
    static int OCCASION_RAMADAN_PAGE_MIDDLE = 0xFF38204A;
    /** color.occasion.ramadan.page-end */
    static int OCCASION_RAMADAN_PAGE_END = 0xFF83483E;
    /** color.occasion.ramadan.light */
    static int OCCASION_RAMADAN_LIGHT = 0xFFFFD096;
    /** color.occasion.ramadan.shade */
    static int OCCASION_RAMADAN_SHADE = 0xFF180D28;
    /** color.occasion.ramadan.inlay-1 */
    static int OCCASION_RAMADAN_INLAY_1 = 0xFFB4762F;
    /** color.occasion.ramadan.inlay-2 */
    static int OCCASION_RAMADAN_INLAY_2 = 0xFF7C2F4C;
    /** color.occasion.ramadan.inlay-3 */
    static int OCCASION_RAMADAN_INLAY_3 = 0xFF2A6670;
    /** color.occasion.ramadan.inlay-4 */
    static int OCCASION_RAMADAN_INLAY_4 = 0xFF59357A;
    /** color.occasion.last-ten.top */
    static int OCCASION_LAST_TEN_TOP = 0xFF030716;
    /** color.occasion.last-ten.upper */
    static int OCCASION_LAST_TEN_UPPER = 0xFF0A1A48;
    /** color.occasion.last-ten.lower */
    static int OCCASION_LAST_TEN_LOWER = 0xFF173A86;
    /** color.occasion.last-ten.horizon */
    static int OCCASION_LAST_TEN_HORIZON = 0xFF3766B4;
    /** color.occasion.last-ten.sun */
    static int OCCASION_LAST_TEN_SUN = 0xFFE9EEFF;
    /** color.occasion.last-ten.ground */
    static int OCCASION_LAST_TEN_GROUND = 0xFF050A22;
    /** color.occasion.last-ten.page-top */
    static int OCCASION_LAST_TEN_PAGE_TOP = 0xFF02040F;
    /** color.occasion.last-ten.page-middle */
    static int OCCASION_LAST_TEN_PAGE_MIDDLE = 0xFF071238;
    /** color.occasion.last-ten.page-end */
    static int OCCASION_LAST_TEN_PAGE_END = 0xFF0F2A66;
    /** color.occasion.last-ten.light */
    static int OCCASION_LAST_TEN_LIGHT = 0xFFC4D6FF;
    /** color.occasion.last-ten.shade */
    static int OCCASION_LAST_TEN_SHADE = 0xFF04081C;
    /** color.occasion.last-ten.inlay-1 */
    static int OCCASION_LAST_TEN_INLAY_1 = 0xFF2C5CB4;
    /** color.occasion.last-ten.inlay-2 */
    static int OCCASION_LAST_TEN_INLAY_2 = 0xFF8FA8DC;
    /** color.occasion.last-ten.inlay-3 */
    static int OCCASION_LAST_TEN_INLAY_3 = 0xFF1D3F86;
    /** color.occasion.last-ten.inlay-4 */
    static int OCCASION_LAST_TEN_INLAY_4 = 0xFFC9A052;
    /** color.occasion.eid-fitr.top */
    static int OCCASION_EID_FITR_TOP = 0xFF1A5688;
    /** color.occasion.eid-fitr.upper */
    static int OCCASION_EID_FITR_UPPER = 0xFF3F88B2;
    /** color.occasion.eid-fitr.lower */
    static int OCCASION_EID_FITR_LOWER = 0xFFA5CDD0;
    /** color.occasion.eid-fitr.horizon */
    static int OCCASION_EID_FITR_HORIZON = 0xFFF6DFAE;
    /** color.occasion.eid-fitr.sun */
    static int OCCASION_EID_FITR_SUN = 0xFFFFE4A3;
    /** color.occasion.eid-fitr.ground */
    static int OCCASION_EID_FITR_GROUND = 0xFF103850;
    /** color.occasion.eid-fitr.page-top */
    static int OCCASION_EID_FITR_PAGE_TOP = 0xFF0C3858;
    /** color.occasion.eid-fitr.page-middle */
    static int OCCASION_EID_FITR_PAGE_MIDDLE = 0xFF1A5F7C;
    /** color.occasion.eid-fitr.page-end */
    static int OCCASION_EID_FITR_PAGE_END = 0xFF2F6F76;
    /** color.occasion.eid-fitr.light */
    static int OCCASION_EID_FITR_LIGHT = 0xFFFFEAC4;
    /** color.occasion.eid-fitr.shade */
    static int OCCASION_EID_FITR_SHADE = 0xFF07243A;
    /** color.occasion.eid-fitr.inlay-1 */
    static int OCCASION_EID_FITR_INLAY_1 = 0xFF1F8D8D;
    /** color.occasion.eid-fitr.inlay-2 */
    static int OCCASION_EID_FITR_INLAY_2 = 0xFFC4606E;
    /** color.occasion.eid-fitr.inlay-3 */
    static int OCCASION_EID_FITR_INLAY_3 = 0xFFD49A3F;
    /** color.occasion.eid-fitr.inlay-4 */
    static int OCCASION_EID_FITR_INLAY_4 = 0xFF2F62A8;
    /** color.occasion.eid-adha.top */
    static int OCCASION_EID_ADHA_TOP = 0xFF0E4650;
    /** color.occasion.eid-adha.upper */
    static int OCCASION_EID_ADHA_UPPER = 0xFF37817C;
    /** color.occasion.eid-adha.lower */
    static int OCCASION_EID_ADHA_LOWER = 0xFFB4CCAB;
    /** color.occasion.eid-adha.horizon */
    static int OCCASION_EID_ADHA_HORIZON = 0xFFF4DCA4;
    /** color.occasion.eid-adha.sun */
    static int OCCASION_EID_ADHA_SUN = 0xFFFFE4A3;
    /** color.occasion.eid-adha.ground */
    static int OCCASION_EID_ADHA_GROUND = 0xFF0C322E;
    /** color.occasion.eid-adha.page-top */
    static int OCCASION_EID_ADHA_PAGE_TOP = 0xFF072C2C;
    /** color.occasion.eid-adha.page-middle */
    static int OCCASION_EID_ADHA_PAGE_MIDDLE = 0xFF115048;
    /** color.occasion.eid-adha.page-end */
    static int OCCASION_EID_ADHA_PAGE_END = 0xFF2F6653;
    /** color.occasion.eid-adha.light */
    static int OCCASION_EID_ADHA_LIGHT = 0xFFF6ECC4;
    /** color.occasion.eid-adha.shade */
    static int OCCASION_EID_ADHA_SHADE = 0xFF042220;
    /** color.occasion.eid-adha.inlay-1 */
    static int OCCASION_EID_ADHA_INLAY_1 = 0xFF25785A;
    /** color.occasion.eid-adha.inlay-2 */
    static int OCCASION_EID_ADHA_INLAY_2 = 0xFFC99A45;
    /** color.occasion.eid-adha.inlay-3 */
    static int OCCASION_EID_ADHA_INLAY_3 = 0xFF14504C;
    /** color.occasion.eid-adha.inlay-4 */
    static int OCCASION_EID_ADHA_INLAY_4 = 0xFF8C5A3A;
    /** color.occasion.new-year.top */
    static int OCCASION_NEW_YEAR_TOP = 0xFF0B0C2A;
    /** color.occasion.new-year.upper */
    static int OCCASION_NEW_YEAR_UPPER = 0xFF2A2560;
    /** color.occasion.new-year.lower */
    static int OCCASION_NEW_YEAR_LOWER = 0xFF6A4F8E;
    /** color.occasion.new-year.horizon */
    static int OCCASION_NEW_YEAR_HORIZON = 0xFFDC9F8C;
    /** color.occasion.new-year.sun */
    static int OCCASION_NEW_YEAR_SUN = 0xFFFFF0CF;
    /** color.occasion.new-year.ground */
    static int OCCASION_NEW_YEAR_GROUND = 0xFF120F2C;
    /** color.occasion.new-year.page-top */
    static int OCCASION_NEW_YEAR_PAGE_TOP = 0xFF090A24;
    /** color.occasion.new-year.page-middle */
    static int OCCASION_NEW_YEAR_PAGE_MIDDLE = 0xFF1D1A4A;
    /** color.occasion.new-year.page-end */
    static int OCCASION_NEW_YEAR_PAGE_END = 0xFF4A3A70;
    /** color.occasion.new-year.light */
    static int OCCASION_NEW_YEAR_LIGHT = 0xFFE2D4FF;
    /** color.occasion.new-year.shade */
    static int OCCASION_NEW_YEAR_SHADE = 0xFF0C0A26;
    /** color.occasion.new-year.inlay-1 */
    static int OCCASION_NEW_YEAR_INLAY_1 = 0xFF5D52A6;
    /** color.occasion.new-year.inlay-2 */
    static int OCCASION_NEW_YEAR_INLAY_2 = 0xFFA7688E;
    /** color.occasion.new-year.inlay-3 */
    static int OCCASION_NEW_YEAR_INLAY_3 = 0xFF31407F;
    /** color.occasion.new-year.inlay-4 */
    static int OCCASION_NEW_YEAR_INLAY_4 = 0xFFC79C52;
    /** color.occasion.mawlid.top */
    static int OCCASION_MAWLID_TOP = 0xFF041A1E;
    /** color.occasion.mawlid.upper */
    static int OCCASION_MAWLID_UPPER = 0xFF0A3A3C;
    /** color.occasion.mawlid.lower */
    static int OCCASION_MAWLID_LOWER = 0xFF1F6A58;
    /** color.occasion.mawlid.horizon */
    static int OCCASION_MAWLID_HORIZON = 0xFF9CB884;
    /** color.occasion.mawlid.sun */
    static int OCCASION_MAWLID_SUN = 0xFFFFF2CF;
    /** color.occasion.mawlid.ground */
    static int OCCASION_MAWLID_GROUND = 0xFF04201F;
    /** color.occasion.mawlid.page-top */
    static int OCCASION_MAWLID_PAGE_TOP = 0xFF031516;
    /** color.occasion.mawlid.page-middle */
    static int OCCASION_MAWLID_PAGE_MIDDLE = 0xFF07302E;
    /** color.occasion.mawlid.page-end */
    static int OCCASION_MAWLID_PAGE_END = 0xFF165044;
    /** color.occasion.mawlid.light */
    static int OCCASION_MAWLID_LIGHT = 0xFFD8F0D2;
    /** color.occasion.mawlid.shade */
    static int OCCASION_MAWLID_SHADE = 0xFF021616;
    /** color.occasion.mawlid.inlay-1 */
    static int OCCASION_MAWLID_INLAY_1 = 0xFF2A8059;
    /** color.occasion.mawlid.inlay-2 */
    static int OCCASION_MAWLID_INLAY_2 = 0xFFC9A24E;
    /** color.occasion.mawlid.inlay-3 */
    static int OCCASION_MAWLID_INLAY_3 = 0xFF165247;
    /** color.occasion.mawlid.inlay-4 */
    static int OCCASION_MAWLID_INLAY_4 = 0xFF7FA56A;
    /** color.scene.kaaba */
    static int SCENE_KAABA = 0xFF14110F;
    /** color.scene.kaaba-side */
    static int SCENE_KAABA_SIDE = 0xFF0B0908;
    /** color.scene.kaaba-band */
    static int SCENE_KAABA_BAND = 0xFFD9AE58;
    /** color.scene.green-dome */
    static int SCENE_GREEN_DOME = 0xFF2F8460;
    /** color.scene.green-dome-rib */
    static int SCENE_GREEN_DOME_RIB = 0xFF1D5C43;
    /** color.scene.lantern */
    static int SCENE_LANTERN = 0xFF5B2A3E;
    /** color.scene.lantern-light */
    static int SCENE_LANTERN_LIGHT = 0xFFFFCF78;
    /** color.screensaver.ground: Screensaver and Audio Only ground */
    static int SCREENSAVER_GROUND = 0xFF000000;
    /** color.screensaver.text */
    static int SCREENSAVER_TEXT = 0xFFA69F90;
    /** color.screensaver.text-dim */
    static int SCREENSAVER_TEXT_DIM = 0xFF7D7769;
    /** color.screensaver.next */
    static int SCREENSAVER_NEXT = 0xFFB8A578;
    /** color.screensaver.arch-line */
    static int SCREENSAVER_ARCH_LINE = 0x59D8B46A;
    /** font.size.display-xl: Countdown */
    static final float FONT_SIZE_DISPLAY_XL = 150f;
    /** font.size.display-xl-hours: Countdown when it has hours */
    static final float FONT_SIZE_DISPLAY_XL_HOURS = 120f;
    /** font.size.display-l: Clock */
    static final float FONT_SIZE_DISPLAY_L = 96f;
    /** font.size.display-m: Next prayer name */
    static final float FONT_SIZE_DISPLAY_M = 88f;
    /** font.size.display-s: Settings chooser title */
    static final float FONT_SIZE_DISPLAY_S = 44f;
    /** font.size.display-xs: Settings Asr preview time */
    static final float FONT_SIZE_DISPLAY_XS = 36f;
    /** font.size.title-l */
    static final float FONT_SIZE_TITLE_L = 64f;
    /** font.size.title */
    static final float FONT_SIZE_TITLE = 52f;
    /** font.size.heading */
    static final float FONT_SIZE_HEADING = 40f;
    /** font.size.body-l */
    static final float FONT_SIZE_BODY_L = 30f;
    /** font.size.body */
    static final float FONT_SIZE_BODY = 26f;
    /** font.size.label */
    static final float FONT_SIZE_LABEL = 22f;
    /** font.size.caption: Minimum size on screen */
    static final float FONT_SIZE_CAPTION = 20f;
    /** font.size.sacred */
    static final float FONT_SIZE_SACRED = 32f;
    /** font.lineHeight.display */
    static final float FONT_LINEHEIGHT_DISPLAY = 1f;
    /** font.lineHeight.title */
    static final float FONT_LINEHEIGHT_TITLE = 1.15f;
    /** font.lineHeight.body */
    static final float FONT_LINEHEIGHT_BODY = 1.5f;
    /** font.lineHeight.sacred */
    static final float FONT_LINEHEIGHT_SACRED = 1.55f;
    /** font.letterSpacing.caps-en: English caps labels only */
    static final float FONT_LETTERSPACING_CAPS_EN = 0.2f;
    /** font.letterSpacing.ar: Arabic is never letter-spaced */
    static final float FONT_LETTERSPACING_AR = 0f;
    /** space.1 */
    static final float SPACE_1 = 8f;
    /** space.2 */
    static final float SPACE_2 = 12f;
    /** space.3 */
    static final float SPACE_3 = 16f;
    /** space.4 */
    static final float SPACE_4 = 24f;
    /** space.5 */
    static final float SPACE_5 = 32f;
    /** space.6 */
    static final float SPACE_6 = 48f;
    /** space.7 */
    static final float SPACE_7 = 64f;
    /** space.8 */
    static final float SPACE_8 = 96f;
    /** space.safe-inline */
    static final float SPACE_SAFE_INLINE = 96f;
    /** space.safe-block */
    static final float SPACE_SAFE_BLOCK = 56f;
    /** layout.arch.width */
    static final float ARCH_W = 600f;
    /** layout.arch.height */
    static final float ARCH_H = 900f;
    /** layout.arch.inset-inline-start */
    static final float ARCH_X = 96f;
    /** layout.arch.top */
    static final float ARCH_Y = 120f;
    /** layout.arch.crown-height */
    static final float LAYOUT_ARCH_CROWN_HEIGHT = 380f;
    /** layout.courtyard.inset-inline-start */
    static final float COURT_X = 760f;
    /** layout.courtyard.width */
    static final float COURT_W = 1064f;
    /** layout.bento.gap */
    static final float LAYOUT_BENTO_GAP = 24f;
    /** layout.bento.half-width: The next prayer, the clock (and the radio with the weather off) */
    static final float LAYOUT_BENTO_HALF_WIDTH = 852f;
    /** layout.bento.quarter-width: Weather, radio */
    static final float LAYOUT_BENTO_QUARTER_WIDTH = 414f;
    /** layout.bento.row-height: Clock, weather, radio; the next prayer spans two rows and their gap */
    static final float LAYOUT_BENTO_ROW_HEIGHT = 192f;
    /** layout.bento.end-half: Start edge of the second half */
    static final float LAYOUT_BENTO_END_HALF = 972f;
    /** layout.bento.times-top */
    static final float LAYOUT_BENTO_TIMES_TOP = 488f;
    /** layout.bento.times-height */
    static final float LAYOUT_BENTO_TIMES_HEIGHT = 120f;
    /** layout.bento.apps-top */
    static final float LAYOUT_BENTO_APPS_TOP = 632f;
    /** layout.bento.app-width */
    static final float LAYOUT_BENTO_APP_WIDTH = 268f;
    /** layout.bento.app-height */
    static final float LAYOUT_BENTO_APP_HEIGHT = 160f;
    /** layout.bento.hints-top */
    static final float LAYOUT_BENTO_HINTS_TOP = 990f;
    /** layout.gap-prayer-cells */
    static final float LAYOUT_GAP_PRAYER_CELLS = 12f;
    /** layout.day-row.width */
    static final float LAYOUT_DAY_ROW_WIDTH = 620f;
    /** layout.day-row.height */
    static final float LAYOUT_DAY_ROW_HEIGHT = 104f;
    /** layout.button-height */
    static final float LAYOUT_BUTTON_HEIGHT = 72f;
    /** layout.toast-width */
    static final float LAYOUT_TOAST_WIDTH = 680f;
    /** layout.banner-width */
    static final float LAYOUT_BANNER_WIDTH = 640f;
    /** layout.side-panel-width */
    static final float LAYOUT_SIDE_PANEL_WIDTH = 600f;
    /** layout.settings.sidebar-width */
    static final float LAYOUT_SETTINGS_SIDEBAR_WIDTH = 560f;
    /** layout.settings.row-width */
    static final float LAYOUT_SETTINGS_ROW_WIDTH = 1184f;
    /** radius.badge */
    static final float RADIUS_BADGE = 8f;
    /** radius.cell */
    static final float RADIUS_CELL = 14f;
    /** radius.row */
    static final float RADIUS_ROW = 16f;
    /** radius.tile */
    static final float RADIUS_TILE = 18f;
    /** radius.panel */
    static final float RADIUS_PANEL = 24f;
    /** radius.pill */
    static final float RADIUS_PILL = 999f;
    /** focus.fill: A focused tile, row or button */
    static int FOCUS_FILL = 0xFFD8B46A;
    /** focus.text: Text and icons on focus.fill */
    static int FOCUS_TEXT = 0xFF0C1B33;
    /** focus.ring-color: The ring round a focused tile */
    static int FOCUS_RING_COLOR = 0xFFEFE7D6;
    /** focus.ring-width */
    static final float FOCUS_RING_WIDTH = 4f;
    /** focus.ring-offset */
    static final float FOCUS_RING_OFFSET = 6f;
    /** focus.scale */
    static final float FOCUS_SCALE = 1.06f;
    /** focus.scale-row */
    static final float FOCUS_SCALE_ROW = 1.04f;
    /** focus.scale-settings-row: Settings rows, which are wide */
    static final float FOCUS_SCALE_SETTINGS_ROW = 1.02f;
    /** focus.on-light.fill */
    static int FOCUS_ON_LIGHT_FILL = 0xFF0C1B33;
    /** focus.on-light.text */
    static int FOCUS_ON_LIGHT_TEXT = 0xFFEFE7D6;
    /** focus.on-light.ring-color */
    static int FOCUS_ON_LIGHT_RING_COLOR = 0xFFD8B46A;
    /** focus.on-light.ring-offset */
    static final float FOCUS_ON_LIGHT_RING_OFFSET = 4f;
    /** focus.pressed.fill */
    static int FOCUS_PRESSED_FILL = 0xFFF0D79C;
    /** focus.pressed.scale */
    static final float FOCUS_PRESSED_SCALE = 1.02f;
    /** focus.pressed.ring-offset */
    static final float FOCUS_PRESSED_RING_OFFSET = 4f;
    /** border.arch-rest.color */
    static int BORDER_ARCH_REST_COLOR = 0xFFD8B46A;
    /** border.arch-rest.width */
    static final float BORDER_ARCH_REST_WIDTH = 3f;
    /** border.arch-focused.color */
    static int BORDER_ARCH_FOCUSED_COLOR = 0xFFEFE7D6;
    /** border.arch-focused.width */
    static final float BORDER_ARCH_FOCUSED_WIDTH = 5f;
    /** border.arch-approaching.color */
    static int BORDER_ARCH_APPROACHING_COLOR = 0xFFF0D79C;
    /** border.arch-approaching.width */
    static final float BORDER_ARCH_APPROACHING_WIDTH = 6f;
    /** border.next-prayer.color */
    static int BORDER_NEXT_PRAYER_COLOR = 0xFFD8B46A;
    /** border.next-prayer.width */
    static final float BORDER_NEXT_PRAYER_WIDTH = 3f;
    /** border.chip.color */
    static int BORDER_CHIP_COLOR = 0x40EFE7D6;
    /** border.chip.width */
    static final float BORDER_CHIP_WIDTH = 2f;
    /** motion.focus */
    static final long DUR_FOCUS_MS = 120;
    /** motion.panel-slide */
    static final long MOTION_PANEL_SLIDE_MS = 240;
    /** motion.overlay-fade: linear */
    static final long MOTION_OVERLAY_FADE_MS = 200;
    /** motion.screensaver-fade: As AfnonDream.FADE_MS */
    static final long MOTION_SCREENSAVER_FADE_MS = 800;
    /** motion.screensaver-drift-interval */
    static final long MOTION_SCREENSAVER_DRIFT_INTERVAL_MS = 60000;
    /** motion.banner-lifetime */
    static final long MOTION_BANNER_LIFETIME_MS = 12000;
    /** motion.saved-lifetime: Settings: how long ✓ Saved shows after a change */
    static final long MOTION_SAVED_LIFETIME_MS = 2000;
    /** motion.call-auto-dismiss: The call screen closes by itself: the default of Settings → Reminders → Close the call screen */
    static final long MOTION_CALL_AUTO_DISMISS_MS = 600000;
    /** motion.call-silent-dismiss: The call screen set to close when the adhan ends, with no adhan playing */
    static final long MOTION_CALL_SILENT_DISMISS_MS = 60000;
    /** timing.approach: Before a prayer, the arch switches to its approaching outline */
    static final int APPROACH_MIN = 15;

    /** Whether the colours above are night mode's. */
    static boolean night;

    /**
     * The day or the night palette for every colour above. Views take their colours when they are built, so a
     * screen in front rebuilds after a switch; the others build in the new palette when they next open.
     */
    static void use(boolean night) {
        if (Tokens.night == night) return;
        Tokens.night = night;
        LAPIS_950 = night ? 0xFF090806 : 0xFF0A1730;
        LAPIS_900 = night ? 0xFF0B0A08 : 0xFF0C1B33;
        LAPIS_800 = night ? 0xFF17140F : 0xFF12264A;
        LAPIS_700 = night ? 0xFF221D16 : 0xFF1A3360;
        GOLD_400 = night ? 0xFF84703F : 0xFFD8B46A;
        GOLD_200 = night ? 0xFF93835C : 0xFFF0D79C;
        PLASTER_100 = night ? 0xFF8F877A : 0xFFEFE7D6;
        MIST_400 = night ? 0xFF6A655C : 0xFF9FB0CC;
        DISABLED_TEXT = night ? 0xFF57524A : 0xFF6F7F9C;
        LAPIS_800_60 = night ? 0x9917140F : 0x9912264A;
        GOLD_400_60 = night ? 0x9984703F : 0x99D8B46A;
        LINE_SOFT = night ? 0x388F877A : 0x40EFE7D6;
        LINE_DASH = night ? 0x458F877A : 0x4DEFE7D6;
        ARCH_INNER = night ? 0x7384703F : 0x73D8B46A;
        BELL_OFF_BORDER = night ? 0x666A655C : 0x669FB0CC;
        BANNER_TRACK = night ? 0x4084703F : 0x40D8B46A;
        SEG_TRACK_FOCUSED = night ? 0x4D0B0A08 : 0x260C1B33;
        QIBLA_RING = night ? 0x1A8F877A : 0x1AEFE7D6;
        QIBLA_TICK = night ? 0x738F877A : 0x80EFE7D6;
        SCRIM = night ? 0xF0070605 : 0xF0081224;
        SCRIM_MENU = night ? 0xF00B0A08 : 0xEB0C1B33;
        SCRIM_PANEL = night ? 0xB8050403 : 0xB8060D1A;
        APP_ICON_TINT = night ? 0xFFA0927A : 0xFFFFFFFF;
        ON_PLASTER_LABEL = night ? 0xFF84703F : 0xFF5A4A22;
        ON_PLASTER_SECONDARY = night ? 0xFF6A655C : 0xFF3D4A63;
        ON_PLASTER_BORDER = night ? 0x8084703F : 0x990C1B33;
        ON_PLASTER_BUTTON_BORDER = night ? 0x598F877A : 0x590C1B33;
        CARD_FILL = night ? 0xFF221D16 : 0xFFEFE7D6;
        CARD_TEXT = night ? 0xFFA99C80 : 0xFF0C1B33;
        CURRENT_FILL = night ? 0xFF2A241B : 0xFFEFE7D6;
        CURRENT_TEXT = night ? 0xFFB0A27F : 0xFF0C1B33;
        SCREENSAVER_TEXT = night ? 0xFF6A655C : 0xFFA69F90;
        SCREENSAVER_TEXT_DIM = night ? 0xFF4F4B44 : 0xFF7D7769;
        SCREENSAVER_NEXT = night ? 0xFF75684A : 0xFFB8A578;
        SCREENSAVER_ARCH_LINE = night ? 0x4784703F : 0x59D8B46A;
        FOCUS_FILL = night ? 0xFF3A3022 : 0xFFD8B46A;
        FOCUS_TEXT = night ? 0xFFCDB68A : 0xFF0C1B33;
        FOCUS_RING_COLOR = night ? 0xFFA8987A : 0xFFEFE7D6;
        FOCUS_ON_LIGHT_FILL = night ? 0xFF0B0A08 : 0xFF0C1B33;
        FOCUS_ON_LIGHT_TEXT = night ? 0xFF8F877A : 0xFFEFE7D6;
        FOCUS_ON_LIGHT_RING_COLOR = night ? 0xFF84703F : 0xFFD8B46A;
        FOCUS_PRESSED_FILL = night ? 0xFF93835C : 0xFFF0D79C;
        BORDER_ARCH_REST_COLOR = night ? 0xFF84703F : 0xFFD8B46A;
        BORDER_ARCH_FOCUSED_COLOR = night ? 0xFF8F877A : 0xFFEFE7D6;
        BORDER_ARCH_APPROACHING_COLOR = night ? 0xFF93835C : 0xFFF0D79C;
        BORDER_NEXT_PRAYER_COLOR = night ? 0xFF84703F : 0xFFD8B46A;
        BORDER_CHIP_COLOR = night ? 0x388F877A : 0x40EFE7D6;
    }
}
