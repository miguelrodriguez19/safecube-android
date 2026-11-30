package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.miguelrodriguez19.safecube.core.ui.R as UiR
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeCard
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeShape
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftType
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemType
import com.miguelrodriguez19.safecube.feature.vault.R as VaultR
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultItemSummaryUiModel

@Composable
internal fun VaultItemCard(
    item: VaultItemSummaryUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val draftTypeLabel = item.draftType?.asLabel()
    val conflictLabel = stringResource(UiR.string.sync_status_conflict)
    val pendingLabel = stringResource(UiR.string.sync_status_pending)
    val itemStateDescription = when {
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
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = when (item.itemType) {
                    SecureItemType.PASSWORD -> SafeCubeIcons.Password
                    SecureItemType.NOTE -> SafeCubeIcons.Note
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(SafeCubeIconSize.Default),
            )
            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                thickness = DividerDefaults.Thickness,
                color = MaterialTheme.colorScheme.outline,
            )
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
                verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
                ) {
                    Text(
                        text = item.displayHint,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = item.itemType.asLabel(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (item.hasDraft) {
                    VaultItemStatusChip(
                        label = draftTypeLabel ?: stringResource(UiR.string.draft_badge_label),
                        icon = SafeCubeIcons.Draft,
                    )
                }

                if (item.isDraftConflict) {
                    VaultItemStatusChip(
                        label = conflictLabel,
                        icon = SafeCubeIcons.Warning,
                    )
                }
            }
        }

        if (item.hasDraft && item.lastDraftError != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
            ) {
                Icon(
                    imageVector = SafeCubeIcons.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(SafeCubeIconSize.Medium),
                )
                Text(
                    text = stringResource(VaultR.string.vault_home_draft_sync_failure),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun VaultItemStatusChip(
    label: String,
    icon: ImageVector,
) {
    Surface(
        shape = SafeCubeShape.Full,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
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
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(SafeCubeIconSize.Small),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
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
