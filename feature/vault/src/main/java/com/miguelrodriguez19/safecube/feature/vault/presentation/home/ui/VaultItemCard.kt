package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextOverflow
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeCard
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceMode
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceSettings
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeShape
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftSyncStatus
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftType
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemType
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultItemSummaryUiModel
import java.time.Instant
import java.util.UUID
import com.miguelrodriguez19.safecube.core.ui.R as UiR
import com.miguelrodriguez19.safecube.feature.vault.R as VaultR

@Composable
internal fun VaultItemCard(
    item: VaultItemSummaryUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val draftTypeLabel = item.draftType?.asLabel()
    val conflictLabel = stringResource(UiR.string.sync_status_conflict)
    val pendingLabel = stringResource(UiR.string.sync_status_pending)
    val itemStateDescription =
        itemStateDescription(item, draftTypeLabel, conflictLabel, pendingLabel)

    SafeCubeCard(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                if (itemStateDescription != null) {
                    stateDescription = itemStateDescription
                }
            },
        onClick = onClick,
    ) {
        ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
            val (iconRef, dividerRef, titleRef, subtitleRef, statusRef) = createRefs()
            val hasStatus = item.hasDraft || item.isDraftConflict
            val headerBottom = if (hasStatus) {
                createBottomBarrier(titleRef, statusRef)
            } else {
                titleRef.bottom
            }
            Icon(
                imageVector = when (item.itemType) {
                    SecureItemType.PASSWORD -> SafeCubeIcons.Password
                    SecureItemType.NOTE -> SafeCubeIcons.Note
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(SafeCubeIconSize.Default)
                    .constrainAs(iconRef) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    },
            )
            VerticalDivider(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.outline)
                    .constrainAs(dividerRef) {
                        start.linkTo(iconRef.end, margin = SafeCubeSpacing.Small)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        width = Dimension.value(DividerDefaults.Thickness)
                        height = Dimension.fillToConstraints
                    },
                thickness = DividerDefaults.Thickness,
                color = MaterialTheme.colorScheme.outline,
            )
            Text(
                text = item.displayHint,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .testTag(VaultHomeTestTags.itemTitle(item.logicalItemId))
                    .constrainAs(titleRef) {
                        start.linkTo(dividerRef.end, margin = SafeCubeSpacing.Small)
                        if (hasStatus) {
                            end.linkTo(statusRef.start, margin = SafeCubeSpacing.Small)
                        } else {
                            end.linkTo(parent.end)
                        }
                        top.linkTo(parent.top)
                        width = Dimension.fillToConstraints
                    },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = item.itemType.asLabel(),
                modifier = Modifier
                    .testTag(VaultHomeTestTags.itemSubtitle(item.logicalItemId))
                    .constrainAs(subtitleRef) {
                        start.linkTo(titleRef.start)
                        end.linkTo(parent.end)
                        top.linkTo(headerBottom, margin = SafeCubeSpacing.ExtraSmall)
                        bottom.linkTo(parent.bottom)
                        width = Dimension.fillToConstraints
                    },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val statusModifier = Modifier.constrainAs(statusRef) {
                top.linkTo(parent.top)
                end.linkTo(parent.end)
            }
            when {
                item.isDraftConflict -> VaultItemStatusChip(
                    label = conflictLabel,
                    icon = SafeCubeIcons.Warning,
                    isConflict = true,
                    testTag = VaultHomeTestTags.itemConflictStatus(item.logicalItemId),
                    modifier = statusModifier,
                )

                item.hasDraft -> VaultItemStatusChip(
                    label = stringResource(UiR.string.draft_badge_label),
                    icon = SafeCubeIcons.Draft,
                    isConflict = false,
                    testTag = VaultHomeTestTags.itemDraftStatus(item.logicalItemId),
                    modifier = statusModifier,
                )
            }
        }

        val hasFailure = item.hasDraft && item.lastDraftError != null
        if (hasFailure) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.error, MaterialTheme.shapes.medium)
                    .padding(SafeCubeSpacing.Small),
                horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = SafeCubeIcons.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.size(SafeCubeIconSize.Medium),
                )
                Text(
                    text = stringResource(VaultR.string.vault_home_draft_sync_failure),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onError,
                )
            }
        }
    }
}

@Composable
private fun itemStateDescription(
    item: VaultItemSummaryUiModel,
    draftTypeLabel: String?,
    conflictLabel: String,
    pendingLabel: String
): String? = when {
    item.isDraftConflict -> stringResource(
        VaultR.string.vault_home_item_state_with_status,
        draftTypeLabel ?: stringResource(UiR.string.draft_badge_label),
        conflictLabel,
    )

    item.isDraftPendingSync -> stringResource(
        VaultR.string.vault_home_item_state_with_status,
        draftTypeLabel ?: stringResource(UiR.string.draft_badge_label),
        pendingLabel,
    )

    item.hasDraft -> draftTypeLabel ?: stringResource(UiR.string.draft_badge_label)
    else -> null
}

@Composable
private fun VaultItemStatusChip(
    label: String,
    icon: ImageVector,
    isConflict: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (isConflict) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = if (isConflict) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        modifier = modifier.testTag(testTag),
        shape = SafeCubeShape.Full,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier
                .clearAndSetSemantics {}
                .padding(
                    horizontal = SafeCubeSpacing.Small,
                    vertical = SafeCubeSpacing.ExtraSmall,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(SafeCubeIconSize.Small),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun SecureItemType.asLabel(): String = when (this) {
    SecureItemType.PASSWORD -> stringResource(UiR.string.vault_item_type_password)
    SecureItemType.NOTE -> stringResource(UiR.string.vault_item_type_note)
}

@Composable
private fun SecureItemDraftType.asLabel(): String = when (this) {
    SecureItemDraftType.CREATE -> stringResource(UiR.string.draft_type_create)
    SecureItemDraftType.UPDATE -> stringResource(UiR.string.draft_type_update)
    SecureItemDraftType.DELETE -> stringResource(UiR.string.draft_type_delete)
}

@Preview(
    name = "Item normal · EN claro",
    locale = "en",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    apiLevel = 36,
)
@Preview(
    name = "Item normal · ES oscuro",
    locale = "es",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    apiLevel = 36,
)
@Composable
private fun VaultItemCardNormalPreview() {
    VaultItemCardPreview(
        item = previewItem(
            id = "00000000-0000-0000-0000-000000000301",
            displayHint = previewDisplayHint(),
        ),
    )
}

@Preview(
    name = "Item borrador · EN claro",
    locale = "en",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    apiLevel = 36,
)
@Preview(
    name = "Item borrador · ES oscuro",
    locale = "es",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    apiLevel = 36,
)
@Composable
private fun VaultItemCardDraftPreview() {
    VaultItemCardPreview(
        item = previewItem(
            id = "00000000-0000-0000-0000-000000000302",
            displayHint = previewDisplayHint(),
            draftType = SecureItemDraftType.UPDATE,
        ),
    )
}

@Preview(
    name = "Item conflicto · EN claro",
    locale = "en",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    apiLevel = 36,
)
@Preview(
    name = "Item conflicto · ES oscuro",
    locale = "es",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    apiLevel = 36,
)
@Composable
private fun VaultItemCardConflictPreview() {
    VaultItemCardPreview(
        item = previewItem(
            id = "00000000-0000-0000-0000-000000000303",
            displayHint = previewDisplayHint(),
            draftType = SecureItemDraftType.UPDATE,
            draftSyncStatus = SecureItemDraftSyncStatus.CONFLICT,
        ),
    )
}

@Composable
private fun VaultItemCardPreview(item: VaultItemSummaryUiModel) {
    val darkTheme = LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES
    SafeCubeTheme(
        appearance = AppearanceSettings(
            mode = if (darkTheme) AppearanceMode.Dark else AppearanceMode.Light,
            dynamicColorEnabled = false,
        ),
    ) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            VaultItemCard(
                item = item,
                onClick = {},
                modifier = Modifier.padding(SafeCubeSpacing.Medium),
            )
        }
    }
}

@Preview(
    name = "Item sync failure · EN light",
    locale = "en",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Item fallo sync · ES oscuro",
    locale = "es",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun VaultItemCardFailurePreview() {
    VaultItemCardPreview(
        item = previewItem(
            id = "00000000-0000-0000-0000-000000000304",
            displayHint = previewDisplayHint(),
            draftType = SecureItemDraftType.UPDATE,
        ).copy(lastDraftError = "synthetic-preview-failure"),
    )
}

private fun previewItem(
    id: String,
    displayHint: String,
    draftType: SecureItemDraftType? = null,
    draftSyncStatus: SecureItemDraftSyncStatus? = draftType?.let {
        SecureItemDraftSyncStatus.READY_TO_SYNC
    },
) = VaultItemSummaryUiModel(
    logicalItemId = UUID.fromString(id),
    displayHint = displayHint,
    itemType = SecureItemType.PASSWORD,
    updatedAt = Instant.parse("2025-01-15T12:00:00Z"),
    hasDraft = draftType != null,
    draftType = draftType,
    draftSyncStatus = draftSyncStatus,
    lastDraftError = null,
)

@Composable
private fun previewDisplayHint(): String = if (
    LocalConfiguration.current.locales[0].language == "es"
) {
    "Cuenta de ejemplo"
} else {
    "Example account"
}
