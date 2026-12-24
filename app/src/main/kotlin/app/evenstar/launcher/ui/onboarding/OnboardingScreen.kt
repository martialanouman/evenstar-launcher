package app.evenstar.launcher.ui.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import app.evenstar.domain.common.AppKey
import app.evenstar.launcher.R
import app.evenstar.launcher.ui.profiles.Toggle
import app.evenstar.launcher.ui.settings.lineColor
import app.evenstar.launcher.ui.theme.EvenstarDimens

data class OnboardingActions(
    val onNext: () -> Unit,
    val onRequestRole: () -> Unit,
    val onHomeSettings: () -> Unit,
    val onToggle: (AppKey) -> Unit,
    val onFavoritesDone: () -> Unit,
    val onSkipFavorites: () -> Unit,
    val onFinish: () -> Unit
)

/** Premier lancement en 4 écrans : bienvenue, écran d'accueil, favoris, c'est prêt. */
@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    actions: OnboardingActions,
    modifier: Modifier = Modifier
) {
    val index = state.step.dot()
    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(
                start = EvenstarDimens.ScreenHorizontal,
                end = EvenstarDimens.ScreenHorizontal,
                top = EvenstarDimens.ScreenTop,
                bottom = EvenstarDimens.ScreenBottom
            )
    ) {
        Progress(index)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    top = if (index == 0 || index == LAST) {
                        EvenstarDimens.OnboardingTopHero
                    } else {
                        EvenstarDimens.OnboardingTop
                    }
                )
        ) {
            when (state.step) {
                OnboardingStep.WELCOME -> Welcome()
                OnboardingStep.HOME_ROLE ->
                    Explained(R.string.onboarding_role_title, R.string.onboarding_role_body)
                OnboardingStep.ROLE_REFUSED ->
                    Explained(R.string.onboarding_refused_title, R.string.onboarding_refused_body)
                OnboardingStep.FAVORITES -> Favorites(state, actions.onToggle)
                OnboardingStep.READY -> Ready()
            }
        }
        when (state.step) {
            OnboardingStep.WELCOME -> Buttons(R.string.onboarding_start, actions.onNext)
            OnboardingStep.HOME_ROLE -> Buttons(
                R.string.onboarding_role_choose,
                actions.onRequestRole,
                R.string.onboarding_later,
                actions.onNext
            )
            OnboardingStep.ROLE_REFUSED -> Buttons(
                R.string.onboarding_open_settings,
                actions.onHomeSettings,
                R.string.onboarding_continue,
                actions.onNext
            )
            OnboardingStep.FAVORITES -> Buttons(
                R.string.onboarding_continue,
                actions.onFavoritesDone,
                R.string.onboarding_skip,
                actions.onSkipFavorites
            )
            OnboardingStep.READY -> Buttons(R.string.onboarding_finish, actions.onFinish)
        }
    }
}

@Composable
private fun Progress(index: Int) {
    val description = pluralStringResource(R.plurals.onboarding_step, LAST + 1, index + 1, LAST + 1)
    Row(
        Modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.OnboardingDotGap)
    ) {
        repeat(LAST + 1) { i ->
            Box(
                Modifier
                    .size(
                        if (i ==
                            index
                        ) {
                            EvenstarDimens.OnboardingDotCurrent
                        } else {
                            EvenstarDimens.OnboardingDot
                        },
                        EvenstarDimens.OnboardingDotHeight
                    )
                    .background(
                        if (i <= index) MaterialTheme.colorScheme.primary else lineColor(),
                        CircleShape
                    )
            )
        }
    }
}

@Composable
private fun Welcome() {
    Text(
        stringResource(R.string.onboarding_kicker),
        color = MaterialTheme.colorScheme.primary,
        fontSize = EvenstarDimens.OnboardingKickerSize,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = EvenstarDimens.OnboardingKickerSpacing
    )
    Title(
        R.string.onboarding_welcome_title,
        Modifier.padding(top = EvenstarDimens.OnboardingTextGap),
        EvenstarDimens.OnboardingHeroSize,
        EvenstarDimens.OnboardingHeroSpacing
    )
    Body(stringResource(R.string.onboarding_welcome_body), EvenstarDimens.OnboardingHeroBodySize)
}

@Composable
private fun Explained(@StringRes title: Int, @StringRes body: Int) {
    Title(title)
    Body(stringResource(body))
}

@Composable
private fun Favorites(state: OnboardingUiState, onToggle: (AppKey) -> Unit) {
    Title(R.string.onboarding_favorites_title)
    Body(
        pluralStringResource(
            R.plurals.onboarding_favorites_body,
            state.capacity,
            state.selected.size,
            state.capacity
        )
    )
    FlowRow(
        Modifier.padding(top = EvenstarDimens.OnboardingSectionGap),
        horizontalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap),
        verticalArrangement = Arrangement.spacedBy(EvenstarDimens.SegmentGap)
    ) {
        state.apps.forEach { app ->
            Toggle(app.key in state.selected, { onToggle(app.key) }) {
                Text(
                    app.label,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = EvenstarDimens.SheetRowSize,
                    modifier = Modifier.padding(horizontal = EvenstarDimens.ChipPadding)
                )
            }
        }
    }
}

@Composable
private fun Ready() {
    Title(R.string.onboarding_ready_title, size = EvenstarDimens.OnboardingReadySize)
    Column(Modifier.padding(top = EvenstarDimens.OnboardingSectionGap)) {
        TIPS.forEach { (title, text) ->
            HorizontalDivider(color = lineColor())
            Column(Modifier.padding(vertical = EvenstarDimens.OnboardingTipPadding)) {
                Text(
                    stringResource(title),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = EvenstarDimens.OnboardingBodySize,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    stringResource(text),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = EvenstarDimens.OnboardingTipTextSize,
                    lineHeight = EvenstarDimens.ONBOARDING_BODY_LINE_HEIGHT.em
                )
            }
        }
    }
}

@Composable
private fun Title(
    @StringRes text: Int,
    modifier: Modifier = Modifier,
    size: TextUnit = EvenstarDimens.OnboardingTitleSize,
    spacing: TextUnit = EvenstarDimens.OnboardingTitleSpacing
) {
    Text(
        stringResource(text),
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = size,
        fontWeight = FontWeight.Light,
        letterSpacing = spacing,
        lineHeight = EvenstarDimens.ONBOARDING_TITLE_LINE_HEIGHT.em,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
private fun Body(text: String, size: TextUnit = EvenstarDimens.OnboardingBodySize) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = size,
        lineHeight = EvenstarDimens.ONBOARDING_BODY_LINE_HEIGHT.em,
        modifier = Modifier.padding(top = EvenstarDimens.OnboardingTextGap)
    )
}

@Composable
private fun Buttons(
    @StringRes primary: Int,
    onPrimary: () -> Unit,
    @StringRes secondary: Int? = null,
    onSecondary: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onPrimary,
        modifier = Modifier.fillMaxWidth().heightIn(min = EvenstarDimens.PauseButton),
        colors = ButtonDefaults.buttonColors(colors.onBackground, colors.background)
    ) { Text(stringResource(primary), fontWeight = FontWeight.SemiBold) }
    if (secondary != null) {
        TextButton(
            onClick = onSecondary,
            modifier = Modifier.fillMaxWidth().heightIn(min = EvenstarDimens.TouchTarget)
        ) {
            Text(
                stringResource(secondary),
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun OnboardingStep.dot() = when (this) {
    OnboardingStep.WELCOME -> 0
    OnboardingStep.HOME_ROLE, OnboardingStep.ROLE_REFUSED -> 1
    OnboardingStep.FAVORITES -> 2
    OnboardingStep.READY -> LAST
}

private const val LAST = 3

private val TIPS = listOf(
    R.string.onboarding_tip_longpress_title to R.string.onboarding_tip_longpress,
    R.string.onboarding_tip_swipe_title to R.string.onboarding_tip_swipe,
    R.string.onboarding_tip_pause_title to R.string.onboarding_tip_pause
)
