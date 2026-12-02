package com.masroufati.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.masroufati.R
import com.masroufati.core.designsystem.theme.MasroufatiTheme
import com.masroufati.core.designsystem.theme.MasroufatiThemeTokens

private const val SKELETON_ANIMATION_MS = 1000
private const val SKELETON_MIN_ALPHA = 0.45f
private const val SKELETON_MAX_ALPHA = 0.9f
private val HeroSkeletonHeight = 120.dp
private val ChipSkeletonWidth = 88.dp
private val ChipSkeletonHeight = 40.dp
private val CardSkeletonHeight = 160.dp

@Composable
fun LoadingSkeletonList(
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    val loadingDesc = stringResource(R.string.state_loading_description)
    val reduceMotion = rememberReduceMotionPreference()

    val animatedAlpha = if (reduceMotion) {
        SKELETON_MAX_ALPHA
    } else {
        val transition = rememberInfiniteTransition(label = "skeleton_pulse")
        val alpha by transition.animateFloat(
            initialValue = SKELETON_MIN_ALPHA,
            targetValue = SKELETON_MAX_ALPHA,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = SKELETON_ANIMATION_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "skeleton_alpha",
        )
        alpha
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg, vertical = spacing.sm)
            .semantics { contentDescription = loadingDesc },
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        SkeletonBlock(
            height = HeroSkeletonHeight,
            alpha = animatedAlpha,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            repeat(3) {
                SkeletonBlock(
                    height = ChipSkeletonHeight,
                    alpha = animatedAlpha,
                    shape = CircleShape,
                    modifier = Modifier.width(ChipSkeletonWidth),
                )
            }
        }
        SkeletonBlock(
            height = CardSkeletonHeight,
            alpha = animatedAlpha,
            modifier = Modifier.fillMaxWidth(),
        )
        SkeletonBlock(
            height = HeroSkeletonHeight,
            alpha = animatedAlpha,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SkeletonBlock(
    height: Dp,
    alpha: Float,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .alpha(alpha)
            .background(MaterialTheme.colorScheme.surfaceContainer),
    )
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun LoadingSkeletonListPreview() {
    MasroufatiTheme {
        Surface {
            LoadingSkeletonList()
        }
    }
}
