package com.masroufati.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.masroufati.R
import com.masroufati.core.designsystem.theme.MasroufatiTheme
import com.masroufati.core.designsystem.theme.MasroufatiThemeTokens

@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val spacing = MasroufatiThemeTokens.spacing
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = spacing.touchTarget),
        shape = CircleShape,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        leadingIcon = leadingIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                )
            }
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    )
}

@Preview(name = "Light LTR", showBackground = true)
@Preview(name = "Dark LTR", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Arabic RTL", locale = "ar", showBackground = true)
@Composable
private fun CategoryChipPreview() {
    MasroufatiTheme {
        Surface {
            val spacing = MasroufatiThemeTokens.spacing
            Row(
                modifier = Modifier.padding(spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                CategoryChip(
                    label = stringResource(R.string.category_food),
                    selected = true,
                    onClick = {},
                    leadingIcon = CategoryIconMapper.iconFor(CategoryIconMapper.KEY_FOOD),
                )
                CategoryChip(
                    label = stringResource(R.string.category_transport),
                    selected = false,
                    onClick = {},
                    leadingIcon = CategoryIconMapper.iconFor(CategoryIconMapper.KEY_TRANSPORT),
                )
            }
        }
    }
}
