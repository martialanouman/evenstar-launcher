package app.evenstar.launcher.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Constantes visuelles alignées sur le prototype. */
object EvenstarDimens {
    val ScreenHorizontal = 28.dp
    val ScreenTop = 64.dp
    val ScreenTopCompact = 40.dp
    val ScreenBottom = 24.dp
    val ClockSize = 64.sp
    val ClockSizeCompact = 52.sp
    val ClockLetterSpacing = (-2).sp
    val CompactHeight = 700.dp
    val TextShadowBlur = 6.dp
    val TopScrimHeight = 280.dp
    val AllAppsSize = 14.sp
    val AllAppsIcon = 18.dp
    val AllAppsGap = 6.dp
    val TouchTarget = 48.dp
    val DrawerSwipeThreshold = 48.dp
    const val DRAWER_ANIMATION_MILLIS = 280

    val DrawerStart = 20.dp
    val BackButtonWidth = 44.dp
    val BackButtonHeight = 52.dp
    val SectionLetterSize = 13.sp
    val SectionLetterSpacing = 1.5.sp
    val SectionLetterTop = 18.dp
    val SectionLetterBottom = 4.dp
    val AppNameSize = 22.sp
    val AppNameSpacing = (-0.3).sp
    val RailWidth = 44.dp
    val RailBottom = 24.dp
    val RailLetterSize = 12.sp
    val BubbleSize = 80.dp
    val BubbleEnd = 56.dp
    val BubbleLetterSize = 44.sp
    const val BUBBLE_LINGER_MILLIS = 900L
    val SafeModeGap = 12.dp
    val SearchTextSize = 22.sp
    val SearchTextSpacing = (-0.4).sp
    val ResultRow = 56.dp
    val ResultCorner = 14.dp
    val ResultPadding = 8.dp
    val ResultGap = 12.dp
    val ResultGlyph = 36.dp
    val ResultGlyphCorner = 10.dp
    val ResultNameSize = 17.sp
    const val HIGHLIGHT_ALPHA = 0.1f

    val FavoriteSpacing = (-0.6).sp
    const val FAVORITE_LINE_HEIGHT = 1.15f
    val FavoriteEditSize = 26.sp
    val CaptionSize = 13.sp
    val CaptionBottom = 6.dp
    val PreviewGap = 8.dp
    val PreviewMaxWidth = 270.dp

    // L'aperçu remonte sous le nom du favori, dont la ligne garde de l'air. ChipHeight moins ce
    // chevauchement : EvenstarRules.NOTIFICATION_PREVIEW_HEIGHT_DP, réservé dans la mise en page.
    val PreviewOverlap = 12.dp
    val BadgeSize = 18.dp
    val BadgePadding = 5.dp
    val BadgeTextSize = 12.sp
    val ClearIcon = 18.dp
    val ReplyTextTop = 2.dp
    val ReplyFieldTop = 12.dp
    val ConversationMaxHeight = 280.dp
    val MessageGap = 10.dp
    val SummaryTop = 18.dp

    // Pastille du profil sous l'heure, et ses feuilles.
    val ProfileChipTop = 12.dp
    val AgendaTop = 4.dp
    val AgendaSize = 16.sp
    val ProfileChipStart = 16.dp
    val ProfileDot = 7.dp
    val ProfileRow = 72.dp
    val ProfileRadio = 24.dp
    val ProfileRadioDot = 12.dp
    val FieldCorner = 14.dp
    val ChipPadding = 18.dp
    val SummaryStart = 12.dp
    val SummaryEnd = 14.dp
    val SummaryIcon = 16.dp
    val EmptyFavoritesSize = 17.sp
    val EmptyFavoritesWidth = 280.dp
    val DockButton = 58.dp
    val DockBorder = 1.5.dp
    val DockPadding = 8.dp
    val DockWideGap = 48.dp
    val WideWidth = 500.dp
    val ChipHeight = 44.dp
    val DashedBorder = 1.dp
    val DashLength = 4.dp
    const val LINE_ALPHA = 0.25f
    val MoreButtonSize = 44.dp
    val StarIcon = 20.dp
    val ToastBottom = 150.dp
    val ToastPadding = 20.dp
    val ToastTextSize = 14.sp
    const val NOTICE_MILLIS = 3_000L
    const val DRAWER_SCRIM_ALPHA = 0.75f
    const val TOP_SCRIM_ALPHA = 0.5f
    const val TEXT_SHADOW_ALPHA = 0.35f

    // Feuille d'appui long (prototype).
    const val SCRIM_ALPHA = 0.5f
    const val SHEET_ANIMATION_MILLIS = 280
    val SheetCorner = 26.dp
    val SheetHorizontal = 24.dp
    val SheetTop = 20.dp
    val SheetBottom = 24.dp
    val SheetHeaderBottom = 14.dp
    val SheetHeaderGap = 14.dp
    val SheetInitialBox = 44.dp
    val SheetInitialCorner = 12.dp
    val SheetInitialSize = 18.sp
    val SheetTitleSize = 20.sp
    val SheetDivider = 1.dp
    val SheetRow = 52.dp
    val SheetRowSize = 16.sp

    // Réglages (prototype).
    const val SETTINGS_MAX_HEIGHT = 0.9f
    val SettingsTop = 24.dp
    val SettingsBottom = 28.dp
    val CaptionTopFirst = 8.dp
    val CaptionTop = 20.dp
    val SettingsCaptionBottom = 8.dp
    val SegmentHeight = 48.dp
    val SegmentGap = 8.dp
    val KeywordWidth = 40.dp
    val KeywordFieldWidth = 120.dp
    val SelectedBorder = 2.dp
    val SettingsRow = 62.dp
    val SettingsRowGap = 16.dp
    val SettingsLinkRow = 64.dp

    /** Marge interne du bouton retour, rendue au bord de la feuille. */
    val HeaderBackInset = 12.dp
    val SettingsButtonSize = 15.sp
    val AccentGap = 14.dp
    val AccentBorder = 3.dp
    val WallpaperGap = 12.dp
    val WallpaperWidth = 68.dp
    val WallpaperHeight = 80.dp
    val WallpaperCorner = 14.dp
    val WallpaperLabelGap = 6.dp
    val TileLabelSize = 12.sp
    val TextSampleSmall = 13.sp
    val TextSampleMedium = 17.sp
    val TextSampleLarge = 21.sp
    val ChevronIcon = 20.dp
    val WideButton = 50.dp

    // Pause consciente (prototype).
    val PauseHorizontal = 28.dp
    val PauseIntentionTop = 88.dp
    val BreathBox = 240.dp
    val BreathCircle = 160.dp
    val BreathBorder = 2.dp
    const val BREATH_MIN_SCALE = 0.75f
    val BreathNumberSize = 56.sp
    val BreathWordSize = 14.sp
    val BreathWordSpacing = 2.sp
    val PauseTitleSize = 32.sp
    val PauseTitleSpacing = (-0.8).sp
    val PauseTitleLineHeight = 37.sp
    val PauseTextSize = 15.sp
    val PauseTextWidth = 290.dp
    val PauseButton = 52.dp
    val PauseButtonWidth = 300.dp
    val PauseGap = 12.dp
    val PauseSectionGap = 28.dp
    val StatCorner = 18.dp
    val StatPadding = 14.dp
    val StatNumberSize = 30.sp

    // Premier lancement (maquettes Onb1 à Onb4).
    val OnboardingDotGap = 6.dp
    val OnboardingDot = 12.dp
    val OnboardingDotCurrent = 28.dp
    val OnboardingDotHeight = 4.dp
    val OnboardingTopHero = 120.dp
    val OnboardingTop = 40.dp
    val OnboardingKickerSize = 15.sp
    val OnboardingKickerSpacing = 1.5.sp
    val OnboardingHeroSize = 38.sp
    val OnboardingHeroSpacing = (-1.2).sp
    val OnboardingTitleSize = 28.sp
    val OnboardingTitleSpacing = (-0.7).sp
    val OnboardingReadySize = 34.sp
    val OnboardingBodySize = 16.sp
    val OnboardingHeroBodySize = 17.sp
    const val ONBOARDING_TITLE_LINE_HEIGHT = 1.15f
    const val ONBOARDING_BODY_LINE_HEIGHT = 1.5f
    val OnboardingTextGap = 16.dp
    val OnboardingSectionGap = 24.dp
    val OnboardingTipPadding = 14.dp
    val OnboardingTipTextSize = 14.sp
}
