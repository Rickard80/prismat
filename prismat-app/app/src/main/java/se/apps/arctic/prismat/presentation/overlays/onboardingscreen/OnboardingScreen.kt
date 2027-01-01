package se.apps.arctic.prismat.presentation.overlays.onboardingscreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.apps.arctic.prismat.R
import se.apps.arctic.prismat.domain.model.FilterType
import se.apps.arctic.prismat.extensions.toFormattedMarkdown
import se.apps.arctic.prismat.presentation.screens.loadingscreen.LoadingScreen
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme
import se.apps.arctic.prismat.ui.theme.spacing

@Composable
fun OnboardingScreen(filter: FilterType, modifier: Modifier = Modifier) {
    val onboardingImage = if (filter == FilterType.SELECTED) R.drawable.onboarding_tap else R.drawable.onboarding_swipe
    val annotatedText = if (filter === FilterType.SELECTED) R.string.onboarding_selected else R.string.onboarding_watchlist

    when (filter) {
        FilterType.SELECTED, FilterType.WATCHLIST -> {
            BoxWithConstraints(
                modifier = modifier.fillMaxSize()
            ) {
                val screenHeight = maxHeight
                val topOffset = screenHeight * 0.25f

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = topOffset),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Theme.spacing.double)
                ) {
                    Image(
                        painter = painterResource(id = onboardingImage),
                        contentDescription = "onboarding",
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .heightIn(max = 150.dp),
                        contentScale = ContentScale.FillWidth
                    )
                    Text(
                        text = stringResource(annotatedText).toFormattedMarkdown(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Theme.spacing.normal),
                        color = Theme.colorScheme.onSurface
                    )
                }
            }
        }
        else -> {
            LoadingScreen()
        }
    }
}

@Preview(name = "Light mode")
@Composable
fun OnboardingScreenPreview() {
    PrismatTheme {
        OnboardingScreen(filter = FilterType.WATCHLIST)
    }
}
@Preview(name = "Light mode")
@Composable
fun OnboardingScreen2Preview() {
    PrismatTheme {
        OnboardingScreen(filter = FilterType.SELECTED)
    }
}
