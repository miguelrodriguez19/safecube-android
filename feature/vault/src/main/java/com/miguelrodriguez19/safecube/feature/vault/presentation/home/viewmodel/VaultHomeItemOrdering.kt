package com.miguelrodriguez19.safecube.feature.vault.presentation.home.viewmodel

import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultItemSummaryUiModel
import java.text.Collator
import java.util.Locale

internal fun sortVaultItemsAlphabetically(
    items: List<VaultItemSummaryUiModel>,
    locale: Locale,
): List<VaultItemSummaryUiModel> {
    val collator = Collator.getInstance(locale).apply {
        strength = Collator.PRIMARY
        decomposition = Collator.CANONICAL_DECOMPOSITION
    }
    return items.sortedWith { left, right ->
        val titleOrder = collator.compare(left.displayHint, right.displayHint)
        if (titleOrder != 0) {
            titleOrder
        } else {
            left.logicalItemId.toString().compareTo(right.logicalItemId.toString())
        }
    }
}
