package com.masroufati.feature.settings

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masroufati.R
import com.masroufati.core.designsystem.component.CategoryChip
import com.masroufati.core.designsystem.component.CategoryIconMapper
import com.masroufati.core.designsystem.component.LoadingSkeletonList
import com.masroufati.core.designsystem.theme.MasroufatiTheme
import com.masroufati.core.designsystem.theme.MasroufatiThemeTokens
import com.masroufati.core.model.AppLanguage
import com.masroufati.core.model.ThemeMode
import com.masroufati.core.model.UserPreferences

private val MaxSettingsWidth = 720.dp
private val SupportedCurrencies = listOf("SAR", "YER", "USD", "AED", "EGP")
private val SelectableIconKeys = listOf(
    CategoryIconMapper.KEY_FOOD,
    CategoryIconMapper.KEY_TRANSPORT,
    CategoryIconMapper.KEY_BILLS,
    CategoryIconMapper.KEY_SHOPPING,
    CategoryIconMapper.KEY_HEALTH,
    CategoryIconMapper.KEY_OTHER,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    val isArabic = uiState.preferences.appLanguage == AppLanguage.ARABIC

    if (uiState.showAddCategoryDialog) {
        AddCategoryDialog(
            nameAr = uiState.newCategoryNameAr,
            nameEn = uiState.newCategoryNameEn,
            selectedIconKey = uiState.newCategoryIconKey,
            hasNameError = uiState.error == SettingsErrorType.CATEGORY_NAME_EMPTY,
            onNameArChange = { onAction(SettingsAction.UpdateNewCategoryNameAr(it)) },
            onNameEnChange = { onAction(SettingsAction.UpdateNewCategoryNameEn(it)) },
            onIconSelect = { onAction(SettingsAction.SelectNewCategoryIcon(it)) },
            onConfirm = { onAction(SettingsAction.ConfirmAddCategory) },
            onDismiss = { onAction(SettingsAction.DismissAddCategoryDialog) },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (uiState.isLoading) {
                LoadingSkeletonList(modifier = Modifier.widthIn(max = MaxSettingsWidth))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = MaxSettingsWidth),
                    contentPadding = PaddingValues(
                        start = spacing.lg,
                        end = spacing.lg,
                        top = spacing.sm,
                        bottom = spacing.xl,
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.lg),
                ) {
                    if (uiState.error != null && !uiState.showAddCategoryDialog) {
                        item(key = "settings_error", contentType = "banner") {
                            val errorText = when (uiState.error) {
                                SettingsErrorType.CATEGORY_IN_USE -> stringResource(R.string.error_category_in_use)
                                SettingsErrorType.CATEGORY_NAME_EMPTY ->
                                    stringResource(R.string.error_category_name_empty)
                                SettingsErrorType.SAVE_FAILED -> stringResource(R.string.error_settings_save)
                            }
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.errorContainer,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(spacing.md),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = errorText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = { onAction(SettingsAction.ClearError) }) {
                                        Text(text = stringResource(R.string.action_cancel))
                                    }
                                }
                            }
                        }
                    }

                    item(key = "prefs_section", contentType = "section") {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            SectionLabel(text = stringResource(R.string.settings_section_preferences))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(spacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.settings_currency),
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                            verticalArrangement = Arrangement.spacedBy(spacing.sm),
                                        ) {
                                            SupportedCurrencies.forEach { code ->
                                                CategoryChip(
                                                    label = code,
                                                    selected = uiState.preferences.currencyCode == code,
                                                    onClick = { onAction(SettingsAction.SelectCurrency(code)) },
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(
                                        thickness = spacing.hairline,
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                    )

                                    Column(
                                        modifier = Modifier.padding(spacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.settings_language),
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                            verticalArrangement = Arrangement.spacedBy(spacing.sm),
                                        ) {
                                            CategoryChip(
                                                label = stringResource(R.string.settings_lang_ar),
                                                selected = uiState.preferences.appLanguage == AppLanguage.ARABIC,
                                                onClick = {
                                                    onAction(SettingsAction.SelectLanguage(AppLanguage.ARABIC))
                                                },
                                            )
                                            CategoryChip(
                                                label = stringResource(R.string.settings_lang_en),
                                                selected = uiState.preferences.appLanguage == AppLanguage.ENGLISH,
                                                onClick = {
                                                    onAction(SettingsAction.SelectLanguage(AppLanguage.ENGLISH))
                                                },
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        thickness = spacing.hairline,
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                    )

                                    Column(
                                        modifier = Modifier.padding(spacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.settings_theme),
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                            verticalArrangement = Arrangement.spacedBy(spacing.sm),
                                        ) {
                                            CategoryChip(
                                                label = stringResource(R.string.settings_theme_system),
                                                selected = uiState.preferences.themeMode == ThemeMode.SYSTEM,
                                                onClick = { onAction(SettingsAction.SelectTheme(ThemeMode.SYSTEM)) },
                                            )
                                            CategoryChip(
                                                label = stringResource(R.string.settings_theme_light),
                                                selected = uiState.preferences.themeMode == ThemeMode.LIGHT,
                                                onClick = { onAction(SettingsAction.SelectTheme(ThemeMode.LIGHT)) },
                                            )
                                            CategoryChip(
                                                label = stringResource(R.string.settings_theme_dark),
                                                selected = uiState.preferences.themeMode == ThemeMode.DARK,
                                                onClick = { onAction(SettingsAction.SelectTheme(ThemeMode.DARK)) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "categories_section", contentType = "section") {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SectionLabel(text = stringResource(R.string.settings_section_categories))
                                FilledTonalButton(
                                    onClick = { onAction(SettingsAction.OpenAddCategoryDialog) },
                                    shape = CircleShape,
                                    modifier = Modifier.defaultMinSize(minHeight = spacing.touchTarget),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_add_category_cta),
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(start = spacing.xs),
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                if (uiState.customCategories.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.settings_custom_categories_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(spacing.lg),
                                    )
                                } else {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        uiState.customCategories.forEachIndexed { idx, cat ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = spacing.touchTarget)
                                                    .padding(
                                                        start = spacing.lg,
                                                        end = spacing.sm,
                                                        top = spacing.sm,
                                                        bottom = spacing.sm,
                                                    ),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(spacing.iconContainer)
                                                        .clip(MaterialTheme.shapes.small)
                                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = CategoryIconMapper.iconFor(cat.iconKey),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    )
                                                }
                                                Text(
                                                    text = cat.localizedName(isArabic),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                IconButton(
                                                    onClick = { onAction(SettingsAction.DeleteCustomCategory(cat.id)) },
                                                    modifier = Modifier.size(spacing.touchTarget),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.DeleteOutline,
                                                        contentDescription = stringResource(
                                                            R.string.cd_delete_category,
                                                        ),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                            if (idx < uiState.customCategories.lastIndex) {
                                                HorizontalDivider(
                                                    thickness = spacing.hairline,
                                                    color = MaterialTheme.colorScheme.outlineVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "storage_section", contentType = "section") {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            SectionLabel(text = stringResource(R.string.settings_section_storage))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_storage_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(spacing.lg),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(horizontal = spacing.xs),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCategoryDialog(
    nameAr: String,
    nameEn: String,
    selectedIconKey: String,
    hasNameError: Boolean,
    onNameArChange: (String) -> Unit,
    onNameEnChange: (String) -> Unit,
    onIconSelect: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = MasroufatiThemeTokens.spacing
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_add_category_cta)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = onNameArChange,
                    label = { Text(text = stringResource(R.string.settings_category_name_ar)) },
                    isError = hasNameError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (hasNameError) {
                    Text(
                        text = stringResource(R.string.error_category_name_empty),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                OutlinedTextField(
                    value = nameEn,
                    onValueChange = onNameEnChange,
                    label = { Text(text = stringResource(R.string.settings_category_name_en)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.settings_category_icon_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    SelectableIconKeys.forEach { key ->
                        val isSelected = selectedIconKey == key
                        val iconLabel = stringResource(CategoryIconMapper.labelResFor(key))
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            modifier = Modifier
                                .size(spacing.touchTarget)
                                .clip(CircleShape)
                                .selectable(
                                    selected = isSelected,
                                    onClick = { onIconSelect(key) },
                                    role = Role.RadioButton,
                                ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = CategoryIconMapper.iconFor(key),
                                    contentDescription = iconLabel,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.action_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}

@Preview(name = "Settings Arabic RTL", locale = "ar", showBackground = true)
@Preview(name = "Settings Dark LTR", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    MasroufatiTheme {
        SettingsScreen(
            uiState = SettingsUiState(
                isLoading = false,
                preferences = UserPreferences(
                    currencyCode = "SAR",
                    themeMode = ThemeMode.LIGHT,
                    appLanguage = AppLanguage.ARABIC,
                ),
            ),
            onAction = {},
        )
    }
}
