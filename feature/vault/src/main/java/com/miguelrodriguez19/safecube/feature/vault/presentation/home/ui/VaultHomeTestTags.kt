package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import java.util.UUID

internal object VaultHomeTestTags {
    const val SCREEN = "vault_home_screen"
    const val SYNC = "vault_home_sync"
    const val SYNC_FEEDBACK = "vault_home_sync_feedback"
    const val SYNC_RESULT = "vault_home_sync_result"
    const val CREATE = "vault_home_create"
    const val CREATE_SHEET = "vault_home_create_sheet"
    const val CLOSE_CREATE_SHEET = "vault_home_close_create_sheet"
    const val CREATE_PASSWORD = "vault_home_create_password"
    const val CREATE_NOTE = "vault_home_create_note"
    const val LOCAL_ERROR = "vault_home_local_error"
    const val SEARCH = "vault_home_search"
    const val FILTER = "vault_home_filter"
    fun item(id: UUID) = "vault_home_item_$id"
    fun itemTitle(id: UUID) = "vault_home_item_title_$id"
    fun itemSubtitle(id: UUID) = "vault_home_item_subtitle_$id"
    fun itemDraftStatus(id: UUID) = "vault_home_item_draft_status_$id"
    fun itemConflictStatus(id: UUID) = "vault_home_item_conflict_status_$id"
}
