# Vault Home — SCDK-M143

Sources: [SPEC-UI-V1](../specs/features/ui-brand-motion-v1.md),
[SPEC-HARDENING-V1](../specs/features/hardening-resilience-v1.md),
[SPEC-VAULT-SYNC-V2](../architecture/vault-sync-versioning-v2.md),
[brand guide](brand-guide-v1.md), [ADR-0003](../architecture/adr/ADR-0003-SENSITIVE-DATA-SURFACES.md)
and [ADR-0004](../architecture/adr/ADR-0004-DESIGN-SYSTEM-APPEARANCE.md).

## Ownership

Home consumes the existing `VaultHomeUiState` and callbacks. Local availability and remote sync
remain separate. Room, draft overlay, automatic sync, request guards, error classification and
conflict resolution stay under their existing owners. No metadata or secret previews are added.

## Composition

The top bar owns the single sync action. A scrolling content surface contains feedback, local
states and items; a floating create action sits above the existing bottom navigation. Creation
opens a modal bottom sheet with password and secure-note options using the existing destinations.
Dismissal restores the create action's focus; selection navigates only once.

Owner refinement approved on 2026-11-24: the app bar is a free page heading with Sync on its
right. The list has no local-availability or Items heading. Feedback is the first conditional
list item directly below the app bar, without an empty reserved slot. The bottom navigation
uses a 64dp minimum content height plus system insets, growing when text requires it; selection
uses a subtle rounded background behind the icon, with the label always present.

`VaultScreen` connects the ViewModel and composes the shell. `VaultHomeList` owns the single
scrolling list and local states; `VaultItemCard` owns row metadata and status semantics.
`VaultHomeSyncFeedback` groups remote feedback and transient manual-sync announcements.
`VaultCreateSheet` owns modal interaction and its ephemeral state, while `VaultCreateSheetContent`
owns the body and its previews. These boundaries do not add business state or change callbacks.

Initial loading, empty, content and local-read failure have distinct representations. Retained
items remain visible during local-read failure, with a warning, and during remote failures.
Empty copy describes this device's local store, not the remote account: a failed first sync
does not establish that the remote vault is empty.
Syncing hides remote banners; remote failures precede pending feedback. Idle has no banner.
Only a retryable error changes the top action to retry. There is no duplicate banner retry.
Manual sync guards and terminal-operation policy are preserved.

Successful user-requested sync uses transient accessible snackbar feedback, without a persistent
success header or replay of historical results. Its inverse surface and inverse foreground are
paired: light background with
dark text/icons under the dark palette, and the reverse under the light palette. The native
window opts out of automatic Force Dark so platform rendering does not reinterpret these colors.
The Android 11/System-dark regression checks resolved text color and rendered foreground/background
pixels; a vendor-specific MIUI report still requires a real-device confirmation.
`SafeCubeSnackbar` and `SafeCubeSnackbarHost` in `core:ui` own the shared presentation and
Material host behavior. `VaultSyncSnackbar` renders one localized result outside `VaultScreen`;
`VaultHomeSyncFeedback` still owns when a manual result is shown. Successful results show
“Sync completed” / “Sinc. completada” when `conflictCount` is zero, and
“Review conflicts” / “Revisa los conflictos” when it is greater than zero.
For conflicts, the full message and a decorative conflict icon share an error tone with AA contrast on the inverse surface:
dark red on the light snackbar and light red on the dark snackbar. Readable themed error
colors are retained; otherwise the approved brand error tone for that inverse surface is used.
Successful messages retain the inverse foreground. The shared visual surface fits its
content, with 12dp outer gutters and the existing Material 600dp maximum container width.
The Material host centers it horizontally; it still owns the queue, animation, announcements
and accessible timeout. Long content wraps within the available width and grows vertically.
Shared message/action/dismiss presentation uses canonical controls; actions can wrap and the
explicit action-on-new-line option is preserved. Intrinsic measurement avoids an initial
full-width frame or resize effects.
Both shared overloads and the Vault sync adapter expose `textAlign` (default `TextAlign.Center`)
and `widthMode` (default `SafeCubeSnackbarWidth.Content`). `Left`, `Right` and `Center` apply to
text and wrapped groups. `Content` uses the retained 600dp cap; `Screen` fills the available
parent width, retaining safe insets and 12dp outer gutters, including in medium windows.

```kotlin
SafeCubeSnackbar(
    snackbarData = data,
    textAlign = TextAlign.Left,
    widthMode = SafeCubeSnackbarWidth.Screen,
)
```

The counters remain in the sync result but are not rendered in this snackbar. Conflict selection
uses the existing `conflictCount > 0` predicate without an additional Room read. The existing
sync result, manual-intent guard and accessible duration are unchanged.

Remote error/protocol and pending banners have an upper-right close action. Dismissal hides the
current notice during that screen composition,
without clearing errors or drafts; another sync cycle or relevant condition change permits a
new notice. Closing returns focus to Sync. Local-read failures remain distinct persistent
explanations. Sync feedback does not rely on Toast.
When a remote error/pending banner appears or its message/variant changes, the list scrolls to
the first item so the notice is visible even after browsing lower items. The effect is keyed to
the visible banner, not ordinary item recompositions: later manual scrolling is preserved until
another notice appears. A notice redisplayed after a new sync cycle is revealed again. This
does not request input/accessibility focus, alter search/filter state or initiate synchronization.

The sync icon itself rotates clockwise in one-second linear turns. Completion finishes the
current turn, while enabled state follows only functional progress. Motion scale zero removes
rotation and waiting. The generic icon button keeps its original spinner default elsewhere.

Home's `LazyListState` and selected type filter are saveable within the Navigation3 entry, so
opening an item and returning restores both the visible list position and its pixel offset. A
banner is revealed when it changes while Home remains composed. On a restored Home entry, an
already visible banner does not override the restored scroll position; the comparison state is
composition-local and does not persist banner text or diagnostics.

Initial sync remains once per Home ViewModel, with dirty-state behavior unchanged. A request
blocked by an already active operation must not consume the initial-request marker; it starts
when that operation ends if Home is still visible. Leaving Home defers that initial request
until re-entry. No periodic refresh, retries or protocol behavior are introduced.

## Items and accessibility

`VaultHomeList.kt` includes private content/empty development previews, each in EN light
and ES dark. Content uses deterministic synthetic normal, pending-draft and conflict items;
previews invoke the list directly with no ViewModel or services.

Home sorts visible items by their final `displayHint` after applying draft overlays. It uses the
current locale's `Collator.PRIMARY`, making case and accents equivalent for ordering; canonical
UUID text is the deterministic tie-breaker. Create drafts participate with their draft title, and
an update draft moves the existing item according to its overlaid title. `updatedAt` does not
affect presentation order; storage and sync ordering are unchanged.

Compose constraint layouts use `androidx.constraintlayout.compose` and the
`libs.androidx.constraintlayout.compose` dependency, versioned separately as
`constraintlayoutCompose`. The View/XML artifact is not required by these composables.

Independent cards prioritize the existing display hint and item type. The leading type icon is
the same Password/Note alias used in the creation panel. The update date is not displayed.
Owner-approved option A (2026-12-02) places
at most one status chip. The owner's later refinement on the same day places it at the
trailing edge beside the title, reserving its natural width while the title fills the
remaining space and wraps to at most two lines, with ellipsis if it still does not fit.
The full title remains in text semantics. The subtitle follows the taller of the title and chip. Without
a chip the title fills the available text width. Draft uses the
localized generic “Draft” / “Borrador” label, document icon and tertiary colors. Conflict
replaces that chip with “Conflict” / “Conflicto”, warning icon and the theme's error-container
colors. A normal item has no chip. Cards adapt to the title's bounded height and status.
When local items exist, a localized search field sits immediately below sync feedback and before
the item cards. It filters locally by display hint or item type, retains the list state contract,
and offers a clear-search action when there are no matches. Search never inspects secret contents.
Draft create/update/delete and conflict expose text, icon and a combined state description.
The state description retains the draft operation even when the visible label is generic;
conflict takes precedence over pending. Chips are informational, without independent focus
or duplicate announcements; the card remains the single action. Visual exclusivity does not
remove the underlying draft or alter conflict resolution. Ordinary items have no redundant
synchronized badge. Colocated private card previews cover normal, draft and conflict in
English light and Spanish dark.
Raw `lastDraftError` is never rendered. Localized safe feedback conveys failure without payloads,
tokens, backend bodies or arbitrary diagnostic strings.
When a draft has a failure, its safe warning occupies a separate full-width lower row,
with the theme's error background and contrasting onError text/icon, with inner padding
and no horizontal divider. The upper layout and its vertical divider cover only
the icon, title, subtitle and status. Without failure, neither the lower row nor its divider
is composed. Failure previews are colocated with the card in EN light/ES dark.

All visible copy has EN/ES parity. Targets are at least 48dp and critical actions remain reachable
at 200% font scale and medium windows. Static availability messages are not live regions;
dynamic operation feedback is announced without stealing input focus.

## Evidence

Home has four private development previews at the end of `VaultScreen.kt`:
empty and content, each in English/light and Spanish/dark. There is no separate Home
preview file. The sheet keeps its separate
content previews. Critical state/configuration coverage remains in the selected screenshot tests.
Fixtures use fixed synthetic data and no services. Dates remain fixture inputs but are no longer
rendered or formatted. Selected goldens are reviewed for the approved composition changes.

Use state-injected previews and golden fixtures only: no Hilt, Room, network, credentials or
Keystore. See the [visual testing workflow](../testing/visual-regression-testing.md) and
[agent report](../sdd/agent-reports/SCDK-M143.md) for actual verification and remaining manual checks.

## Real-service review checklist

Use an emulator or authorized synthetic test account, never production secrets. With TalkBack
enabled, enter Home, identify the heading and sync action, then traverse a normal item and a
draft/conflict. Each row must expose its title/type and status once; activation must preserve the
existing editor route. No title, badge or action may be clipped at 200% text or medium width.

Open Create item, identify the sheet title, close control and both item types. Dismiss using Back
and verify return to the create action; reopen and select a type, checking exactly one navigation.
Trigger a retryable remote failure while local items exist, identify retained content and the one
retry action, activate it and verify disabled progress prevents duplicate requests. Terminal
feedback must not offer a contextual retry or imply loss of local changes. Successful manual
sync must announce new results without replaying historical results after leaving/re-entering.

Record device/API, locale/theme/font scale, service availability and observed outcomes in the
agent report. A passing semantics test or installed TalkBack package alone is not a passing
spoken-navigation walkthrough. Never collect debug HTTP logs as review evidence.
