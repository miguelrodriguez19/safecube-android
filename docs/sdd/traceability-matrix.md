# Matriz de trazabilidad SDD

La matriz relaciona intención, ejecución y evidencia:

```text
Spec → Requirement ID → Trello task → código → test → evidencia
```

`N/A` solo es válido para un documento puramente normativo, y debe explicarse en la columna de
notas. Un gap no se oculta: se registra y genera una tarea posterior.

La evidencia adicional de `SCDK-M121` incluye la resolución de mutation gateways por
`SecureItemType` mediante factory y multibinding Hilt, junto con
`SecureItemEditorMutationCoordinatorTest` y `SecureItemEditorMutationGatewayFactoryTest`.

Corrección de instrumentación de `SCDK-M138` (2026-11-02): la anotación runtime
`DeviceCredentialIsolation` separa los tests que mutan la credencial del sistema del grupo general.
El workflow ejecuta filtros complementarios sobre `pixel2Api30` y `pixel2Api30Credential`, evitando
que el resto de la suite dependa de la invalidación de Keystore posterior a `locksettings clear`.
Comandos de reproducción y alcance en [testing.md](../testing/testing.md). Validación local ARM64:
grupo general `PASS` 13/13 (52s), grupo credencial `PASS` 5/5 (59s). Confirmación CI x86_64 pendiente.

Corrección de CI de `SCDK-M138` (2026-11-02): los SVG de launcher y preview round comparten
`translate(-120,1100) scale(0.12,-0.12)`, conservando la composición de los VectorDrawable de
producción. `generateLogoVectorDrawables verifyLogoGeometry --offline` pasa; la verificación
solo se ordena después del generador si ambos se solicitan, sin regeneración automática en CI.

| Spec                          | Requirement ID    | Trello task                        | Código                                                                                                                                                                                                                                                             | Test/evidencia                                                                                                               | Estado        | Notas/gap                                                                                                                                                       |
|-------------------------------|-------------------|------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------|---------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `SPEC-CRYPTO-V1`              | `SEC-CRYPTO-001`  | `PENDING`                          | `core/crypto`, `core/vault`                                                                                                                                                                                                                                        | Tests crypto/vault                                                                                                           | `GAP`         | Crear task tras normalizar requisitos                                                                                                                           |
| `SPEC-SECURE-ITEM-PAYLOAD-V1` | `FR-VAULT-001`    | `PENDING`                          | `core/vault`                                                                                                                                                                                                                                                       | `VaultItemCipherTest`                                                                                                        | `GAP`         | Crear task tras normalizar requisitos                                                                                                                           |
| `SPEC-VAULT-SYNC-V2`          | `FR-SYNC-001`     | `SCDK-M90`, `SCDK-M115`, `SCDK-M120`, `SCDK-M121`, `SCDK-M126` | `core/vault`, `core/storage`, `core/network`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/home`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/sync/pull/PullVaultDeltaUseCase.kt`, `core/storage/src/main/java/com/miguelrodriguez19/safecube/core/storage/local/SecureItemLocalStorage.kt`, `docs/sdd/local-storage-inventory.md` | Sync/conflict tests, `RemoteSecureItemDataSourceIntegrationTest`, `PullVaultDeltaUseCaseTest`, `PushLocalVaultChangesUseCaseTest`, `SecureItemOfficializationIntegrationTest`, `VaultHomeViewModelTest`, `./gradlew :core:vault:testDebugUnitTest`, `./gradlew :core:storage:testDebugUnitTest`, `./gradlew :core:network:testDebugUnitTest`, `./gradlew :feature:vault:testDebugUnitTest` | `IMPLEMENTED` | M126 documenta y verifica que Room sigue siendo source of truth y que la limpieza elimina officials, drafts y checkpoints sin cambiar schema ni sync semantics; validación backend real pendiente |
| `SPEC-AUTH-CONTRACT`          | `FR-AUTH-001`     | `PENDING`                          | `core/auth`, `core/network`                                                                                                                                                                                                                                        | Auth integration tests                                                                                                       | `GAP`         | Crear task con ID real de Trello                                                                                                                                |
| `SPEC-STORAGE`                | `NFR-STORAGE-001` | `SCDK-M126`                        | `core/storage/src/main/java/com/miguelrodriguez19/safecube/core/storage/AppDatabase.kt`, `core/storage/src/main/java/com/miguelrodriguez19/safecube/core/storage/local/SecureItemLocalStorage.kt`, `docs/sdd/local-storage-inventory.md` | `SecureItemOfficializationIntegrationTest`, `./gradlew :core:storage:testDebugUnitTest`, `./gradlew :app:verifyReleaseSecurityManifest` | `IMPLEMENTED` | M126 confirma Room como source of truth, mantiene schema/migraciones y documenta protección, backup y borrado de items, drafts y checkpoints; no se añade fallback destructivo |
| `SPEC-TESTING`                | `NFR-QUALITY-001` | `SCDK-M94`, `SCDK-M95`, `SCDK-M96`, `SCDK-M97`, `SCDK-M98`, `SCDK-M99`, `SCDK-M100`, `SCDK-M101`, `EXTRA-CD-PIPELINE` | `app/build.gradle.kts`, recursos Android, tests, `gradle.properties`, `.github/actions/setup-android-gradle/action.yml`, `.github/dependabot.yml`, `.gitleaks.toml`, `.github/workflows/pull-request-quality.yml` y `.github/workflows/kotlin-ci-reusable.yml` | `./gradlew ciVerify`, `./gradlew releaseVerify`, `:app:pixel2Api30DebugAndroidTest`, `MainActivitySmokeTest`, checks `Pull Request Quality / quality / verify`, `Pull Request Quality / quality / instrumented-tests`, `Dependency Review / dependency-review`, `CodeQL / Analyze (java-kotlin)` y `Secret scan / gitleaks` | `IMPLEMENTED` | Gates canónicos de PR, preparación Gradle compartida con build cache, suite instrumentada API 30, revisión de dependencias high/critical, actualización quincenal controlada sin rebase automático, análisis CodeQL Java/Kotlin y detección de secretos con fixture sintético redactado; avisos advisory de versiones siguen fuera de alcance |
| `SPEC-RELEASE-POLICY`         | `NFR-RELEASE-001` | `SCDK-M91`, `SCDK-M92`, `SCDK-M93`, `SCDK-M98`, `SCDK-M102`, `SCDK-M103`, `SCDK-M104`, `SCDK-M105`, `SCDK-M106`, `EXTRA-CD-PIPELINE` | `version.properties`, `buildSrc/src/main/kotlin/com/miguelrodriguez19/safecube/buildlogic/AppVersion.kt`, `buildSrc/src/main/kotlin/com/miguelrodriguez19/safecube/buildlogic/ReleaseSigningConfig.kt`, `app/build.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `.github/actions/setup-android-gradle/action.yml`, `.github/workflows/pull-request-quality.yml`, `.github/workflows/kotlin-ci-reusable.yml`, `.github/workflows/release.yml`, `scripts/create-immutable-release-tag.sh`, `scripts/generate-changelog.sh`, `scripts/verify-changelog-test.sh`, `scripts/verify-release-sbom.sh`, `cliff.toml`, `CHANGELOG.md`, `docs/release` | `AppVersionTest`, `ReleaseSigningConfigTest`, configuración Gradle de `AppVersionParser`, `validateVersionBump`, `scripts/verify-create-immutable-release-tag.sh`, `scripts/verify-changelog-test.sh`, `git diff --check`, `Release Train / create-candidate-tag`, `Release Train / publish`, runbook y verificación manual de notas/assets | `PARTIAL` | `git-cliff` genera notas deterministas del rango de tags; los commits no convencionales quedan en `Other`, los mecánicos conocidos se omiten; falta evidencia de una publicación remota real con las nuevas notas |
| `SPEC-PRODUCT-V1`             | `OBJ-V1-001`      | `SCDK-M91`                         | `docs/specs/product`                                                                                                                                                                                                                                               | Product brief review                                                                                                         | `VERIFIED`    | Baseline documental; feature specs pendientes                                                                                                                   |
| `SPEC-UI-V1` | `FR-UI-001` | `SCDK-M134`, `SCDK-M147` | `N/A` — requisito normativo; inventario en `docs/specs/features/ui-brand-motion-v1.md` | Auditoría de `Routes.kt`, superficies auxiliares, matriz pantalla × estado y matriz final de Fase 8 | `APPROVED` | M134 define inventario, ownership y clasificación `Required/Conditional/N/A`; M147 aportará evidencia final. |
| `SPEC-UI-V1` | `FR-UI-002` | `SCDK-M135`, `SCDK-M136`, `SCDK-M138` | `docs/design` en M135; `ADR-0004-DESIGN-SYSTEM-APPEARANCE` en M136; `core/ui/src/main/.../theme`, `app/src/main/.../appearance`, `MainActivity`, recursos de launcher/splash y nueve referencias visuales en M138 | Guía/validadores de marca; tests JVM de paletas, tokens, defaults, corrupción y recuperación; gate de paridad SVG/VectorDrawable; `AppearanceThemeInstrumentedTest` en API 30/31; `verifyVisualRegression` | `VERIFIED` | M138 elimina el tema de plantilla, aplica el root solo tras `Ready`, conserva defaults `System`/dynamic off y verifica degradación API 30 frente a color dinámico Android 12+. La corrección de owner ajusta launcher y themed icon dentro de la safe zone y publica la etiqueta `SafeCube`. Settings UI permanece en M145. |
| `SPEC-UI-V1` | `FR-UI-003` | `SCDK-M139`–`SCDK-M145` | `core/ui/.../component`; catálogo debug; scaffold y shell de Vault/Settings | `ComposeDesignSystem*Test`, `DesignSystemContractTest`, tests/referencias de componentes y shell; reports M139/M140 | `IMPLEMENTING` | M139 aporta primitives y M140 adopta el shell; rediseño de contenido por pantalla pendiente de M141–M145. |

Seguimiento de modularidad de primitives (SCDK-M143, paso 1; 2026-12-02): `SafeCubeStructure.kt`
se descompone en cuatro ficheros de componente con sus previews privadas EN claro/ES oscuro. Se
conservan package, nombres, firmas y comportamiento; la reorganización de subpaquetes queda fuera
de este paso. Evidencia de compilación pendiente de `app:compileDebugKotlin` y
`app:compileDebugAndroidTestKotlin`, ejecutadas por el agente padre.
| `SPEC-UI-V1` | `FR-UI-004` | `SCDK-M140`, `SCDK-M147` | `SafeCubeScaffold`, tabs canónicas en Vault/Settings, `SafeCubeNavigationHost` y `NavigationController` | Tests de selección, back, gates, set-root, lock y reduced motion; detalle en report M140 | `IMPLEMENTING` | M140 adopta el shell conservando rutas, operaciones del stack y acceso de Fase 7; M147 agrega evidencia de fase. |
| `SPEC-UI-V1` | `NFR-UI-001` | `SCDK-M140`, `SCDK-M146` | Aliases semánticos de `SafeCubeMotion`, fundidos del host y guards de entradas salientes | Tests con motion scale `0/1/2`, eliminación de composición protegida y auditoría de M146 | `IMPLEMENTING` | Destino, foco y retirada de contenido no dependen de la duración de animación. |
| `SPEC-UI-V1` | `NFR-UI-002` | `SCDK-M140`–`SCDK-M147` | Shell con safe insets y márgenes únicos; resto de layouts por flujo | Shell landscape/200%, compact/medium; auditoría transversal en M146/M147 | `IMPLEMENTING` | M140 verifica adaptación del shell; no declara completada la matriz de pantallas API 30–36. |
| `SPEC-UI-V1` | `NFR-UI-003` | `SCDK-M139`–`SCDK-M147` | Semántica, foco, targets y roles de primitives en core:ui; flujos accesibles por pantalla pendientes | Tests `ComposeDesignSystem*Test`, regresión de contraste en banner, previews y goldens; TalkBack por flujo en tareas posteriores | `IMPLEMENTING` | M139 aporta evidencia de componentes, no certifica los cinco recorridos críticos de toda la aplicación. |
| `SPEC-UI-V1` | `NFR-UI-004` | `SCDK-M139`–`SCDK-M146` | Recursos EN/ES de componentes, shell y fixtures; localización por pantalla pendiente | `DesignSystemContractTest`, paridad XML de shell y previews/goldens localizados | `IMPLEMENTING` | M139/M140 conservan paridad de primitives/shell; las consecuencias funcionales por flujo permanecen bajo sus owners. |
| `SPEC-UI-V1` | `NFR-UI-005` | `SCDK-M137`, `SCDK-M147` | `build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `app/src/screenshotTest`, `app/src/screenshotTestDebug/reference`, `.github/workflows/kotlin-ci-reusable.yml`, `docs/testing/visual-regression-testing.md` | `./gradlew verifyVisualRegression`, adaptador experimental `:app:validateDebugScreenshotTest`, `ComposeVisualRegressionCanarySemanticsTest`, HTML en `app/build/reports/screenshotTest/preview/debug/index.html` | `VERIFIED` | El comando público no está ligado al roadmap ni al motor. M137 fija temporalmente el plugin oficial `0.0.1-alpha16`, siete referencias deterministas, fallo controlado con diff y gate CI read-only; se migrará al test suite nativo cuando esté disponible sobre el AGP estable del proyecto. M147 agregará la cobertura final. |
| `SPEC-UI-V1` | `SEC-UI-001` | `SCDK-M137`–`SCDK-M147` | `app/src/debug/java/com/miguelrodriguez19/safecube/app/testsupport/visual`, `app/src/screenshotTestDebug/reference`, `docs/testing/visual-regression-testing.md`; se conserva `ADR-0003` | Revisión de los siete PNG, fixtures `.invalid` sin secretos, `ComposeVisualRegressionCanarySemanticsTest` y auditoría de artefactos | `VERIFIED` | M137 impide ViewModel/red/Room/Keystore y datos reales en la baseline; cada task posterior debe mantener esta política hasta la auditoría final de M147. |

| SPEC-HARDENING-V1           | NFR-RESILIENCE-001 | SCDK-M109 / SCDK-M117–SCDK-M121, SCDK-M125 | `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/model/VaultState.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/session/VaultSessionManagerImpl.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/model/initialize/PendingVaultInitializationStatus.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/vault/VaultInitializeUseCase.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/gate/NavigationGates.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationGraph.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationSessionCoordinator.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationWrapper.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/state/AuthUiOperationState.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/login/viewmodel/LoginViewModel.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/signup/viewmodel/SignupViewModel.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/state/VaultUiOperationState.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/create`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/unlock`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/recovery`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/home/state`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/home/viewmodel`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/editor/shared`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/editor/password`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/editor/note` | `VaultSessionManagerImplTest`, `VaultKeyMaterialCacheTest`, `NavigationGatesTest`, `NavigationSessionCoordinatorTest`, `VaultInitializeRecoveryUseCaseTest`, `LoginViewModelTest`, `SignupViewModelTest`, `CreateVaultViewModelTest`, `UnlockVaultViewModelTest`, `RecoveryKeyViewModelTest`, `VaultHomeViewModelTest`, `PasswordEditorViewModelTest`, `NoteEditorViewModelTest`, `./gradlew :core:vault:testDebugUnitTest`, `./gradlew :app:testDebugUnitTest`, `./gradlew :feature:auth:testDebugUnitTest`, `./gradlew :feature:vault:testDebugUnitTest` | VERIFIED | SCDK-M117 cierra la state machine y resolución del bootstrap; SCDK-M118 añade estados explícitos y retry de auth; SCDK-M119 añade estados explícitos, bloqueo de acciones y eventos únicos para Create/Unlock/Recovery; M120 separa loading/empty/content/error de Room y expone feedback retryable/terminal de sync; M121 añade estados compartidos de editor, limpieza de plaintext, cancelación por lock, retry de lectura y guards ante corrupción; M125 inspecciona el registro pendiente sin exponer secretos, bloquea el back stack restaurado durante el arranque y conserva drafts guardados; M130 añade evidencia instrumentada de sesión, lifecycle y contenido retryable |
| SPEC-HARDENING-V1           | NFR-RESILIENCE-002 | SCDK-M109 / SCDK-M113–SCDK-M121 | `core/network/src/main/java/com/miguelrodriguez19/safecube/core/network/domain/model/NetworkFailure.kt`, `core/auth/src/main/java/com/miguelrodriguez19/safecube/core/auth/data/session/AuthTokenRefreshHandler.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/mapper/AuthUiErrorMapper.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/state/AuthUiOperationState.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/model/sync`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/sync`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/vault/VaultInitializeUseCase.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/model/secureitem/crud/SecureItemCrudError.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/secureitem/ObserveSecureItemDetailUseCase.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/secureitem/ObserveSecureItemDraftDetailUseCase.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/secureitem/SecureItemDraftMutationCoordinator.kt`, `core/storage/src/main/java/com/miguelrodriguez19/safecube/core/storage/local/SecureItemLocalStorage.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/create/viewmodel/CreateVaultViewModel.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/unlock/viewmodel/UnlockVaultViewModel.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/recovery/viewmodel/RecoveryKeyViewModel.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/home/viewmodel/VaultHomeViewModel.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/shared/sync/VaultSyncUiErrorCategory.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/editor/shared` | `NetworkFailureClassifierTest`, `AuthErrorMapperTest`, `RemoteAuthDataSourceTest`, `AuthRepositoryImplTest`, `LoginViewModelTest`, `SignupViewModelTest`, `core/auth/.../AuthTokenRefreshHandlerTest`, `core/network/.../TokenRefreshAuthenticatorFlowIntegrationTest`, `PullVaultDeltaUseCaseTest`, `PushLocalVaultChangesUseCaseTest`, `RemoteSecureItemDataSourceIntegrationTest`, `SecureItemOfficializationIntegrationTest`, `VaultInitializeRecoveryUseCaseTest`, `ObserveSecureItemDetailUseCaseTest`, `ObserveSecureItemDraftDetailUseCaseTest`, `SecureItemDraftMutationCoordinatorTest`, `CreateVaultViewModelTest`, `UnlockVaultViewModelTest`, `RecoveryKeyViewModelTest`, `VaultHomeViewModelTest`, `PasswordEditorViewModelTest`, `NoteEditorViewModelTest`, `./gradlew :feature:auth:testDebugUnitTest`, `./gradlew :feature:vault:testDebugUnitTest`, `./gradlew ciVerify` | VERIFIED | SCDK-M113 implementa clasificación y mapeo sanitizados; SCDK-M114 cierra refresh terminal/transitorio; M115 expone retry/terminal en pull/push, conserva identidad y checkpoint; M116 conserva el candidato de bootstrap y expone reconciliación; M118 proyecta retryable/terminal en Login y Signup; M119 proyecta los estados y acciones de retry en Create/Unlock/Recovery; M120 clasifica feedback de sync sin bodies ni excepciones y limita Retry a resultados retryable; M121 convierte fallos de lectura/mutación en estados sanitizados de editor y conserva fallos de checkpoint ante payload remoto corrupto; el refactor centraliza observación/reconciliación, mutaciones y lifecycle en coordinadores testables; M130 verifica la proyección instrumentada retryable y terminal |
| SPEC-HARDENING-V1           | FR-AUTH-002     | SCDK-M109 / SCDK-M114, SCDK-M118 | `core/auth/src/main/java/com/miguelrodriguez19/safecube/core/auth/domain/model/SessionTerminationReason.kt`, `core/auth/src/main/java/com/miguelrodriguez19/safecube/core/auth/domain/session/SessionManagerImpl.kt`, `core/auth/src/main/java/com/miguelrodriguez19/safecube/core/auth/data/session/AuthTokenRefreshHandler.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/session/AccountSessionLifecycleImpl.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationSessionCoordinator.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/ForcedLogoutNoticeDialog.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/login/viewmodel/LoginViewModel.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/signup/viewmodel/SignupViewModel.kt` | `core/auth/.../AuthTokenRefreshHandlerTest`, `core/auth/.../SessionManagerImplTest`, `core/network/.../TokenRefreshAuthenticatorTest`, `core/network/.../TokenRefreshAuthenticatorFlowIntegrationTest`, `app/.../AccountSessionLifecycleImplTest`, `app/.../NavigationSessionCoordinatorTest`, `feature/auth/.../LoginViewModelTest`, `feature/auth/.../SignupViewModelTest`; `./gradlew verifyKover`, `./gradlew ciVerify` | VERIFIED | SCDK-M114 completa refresh terminal/transitorio, razones observables, limpieza local y redirect a Login con stack raíz; el cierre forzado presenta después un diálogo modal sanitizado y localizado, y el reconocimiento consume el motivo process-local sin afectar al logout manual; SCDK-M118 completa la proyección UI de fallos de Login/Signup, retry explícito y limpieza de credenciales |
| SPEC-HARDENING-V1           | FR-VAULT-002    | SCDK-M109 / SCDK-M116, SCDK-M117, SCDK-M119, SCDK-M120, SCDK-M125 | `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/vault/VaultInitializeUseCase.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/local/PendingVaultInitializationStore.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/session/LocalVaultDataCleanerImpl.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/session/VaultSessionManagerImpl.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/gate/NavigationGates.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationGraph.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationWrapper.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/create/viewmodel/CreateVaultViewModel.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/recovery/viewmodel/RecoveryKeyViewModel.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/state/VaultUiOperationState.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/home/state/VaultHomeUiState.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/home/viewmodel/VaultHomeViewModel.kt` | `VaultInitializeUseCaseTest`, `VaultInitializeRecoveryUseCaseTest`, `PendingVaultInitializationCodecTest`, `LocalVaultDataCleanerImplTest`, `VaultSessionManagerImplTest`, `NavigationGatesTest`, `NavigationSessionCoordinatorTest`, `CreateVaultViewModelTest`, `RecoveryKeyViewModelTest`, `VaultHomeViewModelTest`, `./gradlew :core:vault:testDebugUnitTest`, `./gradlew :feature:vault:testDebugUnitTest`, `./gradlew :app:testDebugUnitTest` | VERIFIED | SCDK-M116 persiste el candidato cifrado antes del POST y reconcilia GET/404/409; SCDK-M117 cierra los estados y destinos seguros de bootstrap; SCDK-M119 expone la recovery key desde el registro cifrado, conserva el candidato en retry y solo lo elimina tras confirmación explícita; M125 conserva la prioridad de inicialización pendiente, evita restaurar rutas protegidas y mantiene items/drafts locales; M130 verifica recovery pendiente en Compose y cold start Locked en un proceso nuevo |
| SPEC-HARDENING-V1           | SEC-SESSION-001 | SCDK-M109 / SCDK-M110, SCDK-M122, SCDK-M125 | `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/model/AutoLockTimeout.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/repository/AutoLockTimeoutRepository.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/local/AutoLockTimeoutRepositoryImpl.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/session/VaultSessionManagerImpl.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/session/autolock`, `app/src/main/java/com/miguelrodriguez19/safecube/app/entrypoint/SafeCubeApp.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/VaultNavigationCoordinator.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationWrapper.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/settings` | `AutoLockTimeoutRepositoryImplTest`, `VaultAutoLockCoordinatorTest`, `NavigationSessionCoordinatorTest`, `VaultSessionManagerImplTest`, `VaultHomeViewModelTest`, `PasswordEditorViewModelTest`, `NoteEditorViewModelTest`, `./gradlew :core:vault:testDebugUnitTest :feature:vault:testDebugUnitTest :app:testDebugUnitTest`, `./gradlew ciVerify` | VERIFIED | M122 implementa las opciones cerradas sin Never, default Immediately, persistencia con fallback seguro, reloj monotónico, scheduler cancelable, lifecycle de proceso, Lock now, redirección a Unlock raíz y cancelación/limpieza de operaciones protegidas existentes; account session y datos cifrados permanecen intactos |
| SPEC-HARDENING-V1           | SEC-SESSION-002 | SCDK-M109 / SCDK-M110 / SCDK-M131 | `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/quickunlock/QuickUnlockManager.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/quickunlock/AndroidKeystoreQuickUnlockAdapter.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/quickunlock/QuickUnlockEnvelopeCodec.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/quickunlock/QuickUnlockStore.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/session/PendingQuickUnlockEnrollmentStore.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/session/VaultSessionManagerImpl.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/quickunlock/QuickUnlockPrompt.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/unlock`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/settings`, `app/src/main/res/xml/backup_rules.xml`, `app/src/main/res/xml/data_extraction_rules.xml` | `QuickUnlockEnvelopeCodecTest`, `QuickUnlockStoreTest`, `QuickUnlockManagerImplTest`, `PendingQuickUnlockEnrollmentStoreTest`, `VaultSessionManagerImplTest`, `LocalVaultDataCleanerImplTest`, `UnlockVaultViewModelTest`, `SettingsViewModelTest`, `QuickUnlockAccountSessionValidatorImplTest`, `QuickUnlockDeviceCredentialTest`; `./gradlew :core:vault:testDebugUnitTest`, `./gradlew :feature:vault:testDebugUnitTest`, `./gradlew :app:pixel2Api30DebugAndroidTest`, `./gradlew verifyKover` | VERIFIED | SCDK-M131 añade envelope v1 AES-256-GCM con AAD por cuenta, alias Keystore no exportable y auth por uso con `BIOMETRIC_STRONG | DEVICE_CREDENTIAL`; el formulario de passphrase sigue visible como fallback. La política process-local separa `AutomaticOnUnlockEntry` y `ManualOnly`; auto-lock/Lock now no relanzan prompt, mientras cold start/restauración presentan como máximo uno al entrar en `RESUMED`. El enrolamiento pendiente se liga a la cuenta activa, no sobrevive logout ni process death, y recovery unlock no lo consume. Cancelación/fallo conservan Locked; invalidación/corrupción fallan en cerrado y permiten re-enrolar. |
| SPEC-HARDENING-V1           | SEC-CRYPTO-002  | SCDK-M109 / SCDK-M111, SCDK-M123, SCDK-M124, SCDK-M132 | `core/network/openapi/OpenAPI.json`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/remote/RemoteVaultKeyMaterialDataSource.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/model/remote`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/session/VaultLockReason.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/session/VaultSessionManagerImpl.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/vault/ChangeVaultPassphraseUseCase.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/passphrase`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/unlock` | `VaultKeyMaterialOpenApiContractTest`, `RemoteVaultKeyMaterialDataSourceTest`, `RemoteVaultKeyMaterialDataSourceIntegrationTest`, `VaultSessionManagerImplTest`, `ChangeVaultPassphraseUseCaseTest`, `ChangePassphraseViewModelTest`, `UnlockVaultViewModelTest`, `./gradlew verifyKover`, `./gradlew ciVerify` | VERIFIED | M132 importa el contrato CAS de B55, exige GET fresco con ETag fuerte, envía `If-Match` literal, tipa `412`/`428`, impide PUT ciego, reconcilia candidato/base/tercer wrapper y falla cerrado. La carrera determinista de dos clientes produce un ganador; el perdedor actualiza solo `kekEncMaster`, limpia quick unlock best-effort, zeroiza y bloquea en `ManualOnly`. Unlock consume una causa process-local y muestra un aviso distinto para cambio remoto confirmado o reconciliación indeterminada, sin cerrar la sesión de cuenta ni afectar locks ordinarios. `kekEncRecovery`, items, drafts y checkpoints no se mutan. `verifyKover` y la ejecución final única de `ciVerify` pasan. |
| SPEC-HARDENING-V1           | SEC-PRIVACY-001 | SCDK-M109 / SCDK-M112, SCDK-M116, SCDK-M119, SCDK-M124, SCDK-M125, SCDK-M126, SCDK-M127–SCDK-M128 / Fase 9 | `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/local/PendingVaultInitializationStore.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/model/initialize/PendingVaultInitializationStatus.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/usecase/vault/VaultInitializeUseCase.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/session/LocalVaultDataCleanerImpl.kt`, `core/auth/src/main/java/com/miguelrodriguez19/safecube/core/auth/data/local/EncryptedTokenStorage.kt`, `core/storage/src/main/java/com/miguelrodriguez19/safecube/core/storage/local/SecureItemLocalStorage.kt`, `core/network/src/main/java/com/miguelrodriguez19/safecube/core/network/data/client/NetworkClientFactory.kt`, `core/network/build.gradle.kts`, `core/auth/src/main/java/com/miguelrodriguez19/safecube/core/auth/domain/model/AuthError.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/data/remote/RemoteSecureItemDataSource.kt`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/backup_rules.xml`, `app/src/main/res/xml/data_extraction_rules.xml`, `app/build.gradle.kts`, `build.gradle.kts`, `app/proguard-rules.pro`, `docs/sdd/local-storage-inventory.md`, `core/ui/src/main/java/com/miguelrodriguez19/safecube/core/ui/component/input/SecretOutlinedTextField.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/entrypoint/MainActivity.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/gate/NavigationGates.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationGraph.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationWrapper.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/login/ui/LoginScreen.kt`, `feature/auth/src/main/java/com/miguelrodriguez19/safecube/feature/auth/presentation/signup/ui/SignupScreen.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/create/ui/CreateVaultScreen.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/unlock/ui/UnlockVaultScreen.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/passphrase/ui/ChangePassphraseScreen.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/editor/password/ui/PasswordEditorScreen.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/recovery/viewmodel/RecoveryKeyViewModel.kt` | `PendingVaultInitializationCodecTest`, `VaultInitializeRecoveryUseCaseTest`, `RecoveryKeyViewModelTest`, `NavigationSessionCoordinatorTest`, `LocalVaultDataCleanerImplTest`, `EncryptedTokenStorageTest`, `SessionManagerImplTest`, `SecureItemOfficializationIntegrationTest`, `AccountSessionLifecycleImplTest`, `MainActivitySmokeTest`, `NetworkClientFactoryIntegrationTest`, `AuthErrorMapperTest`, `RemoteVaultKeyMaterialDataSourceTest`, `SensitiveSourcePolicyTest`, `:app:verifyReleaseSecurityManifest`, `./gradlew releaseVerify`, `./gradlew :app:assembleRelease`, `./gradlew :app:assembleBenchmark` | VERIFIED | M128 mantiene release/benchmark sin logging HTTP, elimina cuerpos/mensajes crudos de errores y valida R8. Por decisión del owner de 2026-08-28, debug recupera temporalmente logging `BODY` centralizado hasta Fase 9. La fila queda verificada para el contrato transitorio aprobado de Fase 7; Fase 9 mantiene el follow-up obligatorio de retirada y sustitución por observabilidad redactada.
| SPEC-HARDENING-V1           | NFR-LIFECYCLE-001 | SCDK-M109 / SCDK-M117, SCDK-M125 / SCDK-M131 | `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/gate/NavigationGates.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/gate/viewmodel/PostLoginGateViewModel.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationGraph.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationSessionCoordinator.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationWrapper.kt`, `core/vault/src/main/java/com/miguelrodriguez19/safecube/core/vault/domain/model/initialize/PendingVaultInitializationStatus.kt`, `app/src/debug/java/com/miguelrodriguez19/safecube/app/testsupport/QuickUnlockColdStartProbeService.kt` | `NavigationGatesTest`, `PostLoginGateViewModelTest.live unlocked vault skips destructive refresh and emits home navigation`, `NavigationSessionCoordinatorTest`, `VaultInitializeRecoveryUseCaseTest`, `QuickUnlockDeviceCredentialTest.activityRecreationKeepsLiveSessionAndRemoteProcessStartsLocked`, `./gradlew :core:vault:testDebugUnitTest`, `./gradlew :app:testDebugUnitTest`, `./gradlew :app:pixel2Api30DebugAndroidTest` | VERIFIED | SCDK-M117 evita flashes durante bootstrap; M125 no renderiza rutas restauradas protegidas mientras el proceso nuevo resuelve sesión/vault/registro y prioriza RecoveryKey confirmada. El gate reutiliza una sesión process-local ya desbloqueada sin ejecutar un refresh destructivo ni contactar backend durante la recreación de Activity. M130 acepta el probe multiproceso como evidencia determinista de cold start Locked porque forzar la muerte del paquete principal también mata al runner; la matriz documenta explícitamente esta justificación. |
| SPEC-HARDENING-V1           | FR-SCOPE-001    | SCDK-M109 / SCDK-M129 | `app/build.gradle.kts`, `app/src/main/java/com/miguelrodriguez19/safecube/app/entrypoint/MainActivity.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/route/Routes.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/route/RouteAccessPolicy.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationGraph.kt`, `app/src/main/java/com/miguelrodriguez19/safecube/app/presentation/navigation/host/NavigationBackPolicy.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/shared/navigation/NavigationBar.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/home/ui/VaultScreen.kt`, `feature/vault/src/main/java/com/miguelrodriguez19/safecube/feature/vault/presentation/settings/ui/SettingsScreen.kt`, `core/ui/src/main/res/values/strings.xml`, `core/ui/src/main/res/values-es/strings.xml` | `V1ScopePolicyTest`, `NavigationBackPolicyTest`, `NavigationSessionCoordinatorTest`, `MainActivitySmokeTest.cleanLaunchDoesNotExposeDeferredV1Features`, `rg` de rutas/textos aplazados, `./gradlew :app:testDebugUnitTest`, `./gradlew :app:lintDebug`, `./gradlew ciVerify` | VERIFIED | Folders, Profile, App y Error no forman parte de las rutas ni de la navegación v1; Settings expone solo acciones funcionales. Por decisión del owner, `feature:profile` permanece registrado como módulo aplazado, pero `app` no depende de él y un test de política impide volver a exponerlo. |

### Vault Home SCDK-M143 — 2026-11-23

Contrato de presentación: [Vault Home v1](../design/vault-home-v1.md). Resultados y estado real
por AC: [agent report M143](agent-reports/SCDK-M143.md).

| Requisito | Implementación M143 | Evidencia requerida |
| --- | --- | --- |
| `FR-UI-003`, `NFR-UI-002/003` | Shell canónico, creación flotante con panel inferior, lista adaptable y semántica de estados | Tests Compose, previews EN/ES y recorrido TalkBack |
| `NFR-RESILIENCE-001/002`, `SPEC-VAULT-SYNC-V2` | Disponibilidad local independiente de sync; estado preservado y solicitud inicial no consumida por una guarda de progreso | Tests existentes de Home/sync, regresión de entrada con sync activa y contenido retenido/retry |
| `SEC-UI-001`, `SEC-PRIVACY-001`, `NFR-UI-004` | Sin secretos ni error raw; copy EN/ES e icono/texto/state description de drafts/conflictos | Fixtures sintéticos, paridad de recursos y tests merged/unmerged |
| `NFR-UI-005` | Goldens de estados críticos y adaptación | Gate visual read-only y revisión PNG según informe |

Evidencia anterior al refinamiento visual final: `ciVerify` PASS, 795 tests JVM, 17 casos
instrumentados de Home/shell/resiliencia y 57 referencias visuales (16 nuevas, las 41 anteriores
con hashes idénticos). Estado de M143: `PARTIAL` por recorrido TalkBack y aprobación visual humana
pendientes. No se promueve la spec global a `VERIFIED`; no cambia Room, retries, protocolo,
UiState ni resolución de conflictos. La corrección posterior del ViewModel evita perder la
solicitud inicial si otra sync está activa, sin añadir refresh periódico o al regresar limpio.
El informe separa evidencia y revisión pendiente.

Refinamiento del owner (2026-11-24): Home tiene cuatro previews privadas al final de
`VaultScreen.kt`: vacío/contenido, cada uno EN claro/ES oscuro, sin Hilt/servicios.
La pantalla usa AppBar libre, banner remoto cerrable sin hueco en idle/progreso y cards sin fecha
con icono de tipo y chips cálidos. La navegación inferior compacta conserva labels e insets.
La pantalla delega listado, tarjetas, feedback de sync y panel en componentes
cohesionados, conservando las firmas y contratos funcionales. El panel mantiene
sus previews propias; los estados críticos, 200% y ventana media conservan cobertura en goldens.
Verificación previa, tras la extracción: debug/release y 72 tests del módulo PASS; 17 casos instrumentados
PASS; `ciVerify` PASS (795 tests JVM, 57 goldens, lint, Kover y release). Las 57 referencias
conservan su SHA-256; la revisión manual pendiente no se sustituye por estas pruebas.

Verificación final de la composición elegida: `ciVerify` PASS con 797 tests JVM y 57 goldens;
53/53 casos instrumentados PASS en Pixel_8a API 36 tras reiniciar el emulador que había reportado
un crash del sistema. Se comprueban cierre y foco del banner, nuevo aviso tras cambios/ciclo,
fin de vuelta sin bloquear input, escala cero y navegación compacta. Se inspeccionaron los 22
PNG afectados (15 Home + 7 navegación/shell); las otras 35 referencias conservan su SHA-256.
Las dos regresiones de sync inicial fallaron antes de corregir la guarda y pasan después.

Seguimiento de contraste (2026-11-30, `FR-UI-002`, `NFR-UI-003`): los temas nativos claro/oscuro,
incluido splash, y la ventana de MainActivity excluyen Force Dark. Compose mantiene el modo Auto
y la pareja inversa del snackbar (fondo claro, contenido oscuro en modo oscuro). Cinco pruebas
instrumentadas PASS en Android 11/API 30: estilos nativos, ventana, contraste oscuro explícito,
Auto con sistema oscuro y no reanuncio del resultado. El test de Auto verifica color resuelto,
píxeles y contraste AA. La confirmación específica de MIUI en el Redmi sigue pendiente; la
hipótesis de recoloreado del fabricante no se declara causa reproducida en AOSP.
`ciVerify` del seguimiento: 797 tests JVM PASS, pero 29/57 goldens fallan. La comparación usando
los estilos nativos originales conserva exactamente los mismos 29 casos fallidos; se restauró
la corrección y no se regeneraron referencias ajenas al arreglo del snackbar.
Los builds finales debug/release, lint de app, tests de core UI y `koverVerify` pasan con la
corrección restaurada. La comprobación visual específica de MIUI sigue pendiente.
Modularización posterior (2026-11-30, `FR-UI-002`, `NFR-UI-003`, ADR-0004):
`SafeCubeSnackbar`/`SafeCubeSnackbarHost` viven en `core:ui`, sin dependencias de dominio;
`VaultSyncSnackbar` compone el resultado fuera de `VaultScreen`. Los mensajes son
`Sync completed` / `Sinc. completada` y `Review conflicts` / `Revisa los conflictos`, según el
predicate actual `conflictCount > 0`; sin consulta adicional a Room. El texto completo y un icono
decorativo de conflicto usan `SafeCubeSnackbarDefaults.errorContentColor`.
Core UI: 19 tests y compilación debug/release/lint PASS. Suite ampliada Android 11: 24/25 PASS;
todos los checks de snackbar pasan (contraste, píxeles de icono/texto, timeout, acción y cierre).
El único fallo es el selector `Password` del test existente de filtros, ajeno al snackbar.
Refinamiento posterior: los contadores funcionales ya no se presentan en el snackbar. `VaultHomeSemanticsTest`
cubre las dos frases EN/ES para resultados con/sin conflicto en todos los patrones de conteo; el
test confirma que los labels de subida/descarga/conflicto no aparecen. El texto completo y el icono
de conflicto se verifican con el color de error en ambos temas.
`ciVerify`: 799 tests JVM PASS; mismos 29/57 fallos visuales que la evidencia anterior,
sin casos adicionales ni cambios en PNG de referencia. M143 conserva sus pendientes manuales.
Release, lint de app/Vault/core UI, `verifyKover` y geometría del logo completados aparte: PASS.

Refinamiento posterior autorizado por el owner: el snackbar se ajusta al contenido mediante
la superficie compartida en `SafeCubeSnackbar`, con gutters de 12dp y máximo previo de Material
de 600dp. `SafeCubeSnackbarHost` lo centra; `VaultSyncSnackbar` centra el mensaje. El host
Material conserva animación, cola, semántica y timeout accesible.
Las acciones canónicas y el cierre se mantienen accesibles, con salto de línea cuando hace falta.
Verificación de tamaño/centrado y evidencia sintética en el informe M143.
Parámetros de los overloads compartidos y del adaptador Vault: `textAlign = TextAlign.Center`
y `widthMode = SafeCubeSnackbarWidth.Content` por defecto. `Left`/`Right`/`Center` alinean texto
y grupos; `Screen` ocupa el ancho disponible del padre con márgenes, también en ventana media.
Quince tests Android 11 PASS (25.706s), incluidos compact 200%, posición de líneas dibujadas y
callback/cierre con acción en nueva línea. Dos capturas sintéticas ES oscuro 200% inspeccionadas.
Previews del componente y de las seis configuraciones junto a `SafeCubeSnackbar.kt`, EN claro/
ES oscuro. `ciVerify --continue`: 799 tests JVM PASS y release/lint/cobertura PASS; solo persisten
los mismos 29/57 casos visuales previos, sin nuevas referencias ni casos adicionales.
Corrección posterior de visibilidad del banner: `VaultHomeList` desplaza al primer item cuando
aparece/cambia un aviso remoto, con un efecto ligado al banner y sin reiniciar el scroll por
recomposiciones ordinarias. Las dos regresiones de error/pendientes tras desplazar 30 items
fallan antes de la corrección; también cubren reaparición tras cierre/ciclo y ausencia de sync extra.
Tras corregirlo: 34/34 tests instrumentados Home/snackbar PASS en Android 11 (41.818s), incluidos
los dos fallos previos, cambio de error, scroll manual posterior, foco/cierre y callbacks.
Se excluye el test de filtros con selector ambiguo ya registrado, sin modificarlo ni debilitarlo.
Gate final del banner: `ciVerify --continue` completa release/lint/cobertura y 799 tests JVM PASS;
29/57 referencias visuales siguen fallando (mismo conjunto de casos, cero errores de render).
No se aceptan/regeneran PNG; los casos Home ya fallidos pueden reflejar además la nueva política
de mostrar el aviso. La corrección del banner queda en el diff posterior al commit `1e0a754`.

#### Refinamiento de tarjetas — SCDK-M143 — 2026-12-02

Error actions (2026-12-04): opción 2 aprobada por el owner, nueva variante ErrorOutlined
en SafeCubeButton y adopción en SafeCubeErrorStates. Fondo error, acción transparente con
borde/texto/loading onError; conserva callbacks/disabled/loading y TouchTarget=38dp del owner.
Previews EN claro/ES oscuro junto al botón; tests de contraste y callbacks específicos.

Refactor feedback (2026-12-03): componentes separados y entrada común SafeCubeBanner con
SafeCubeBannerType.Standard/Mini. Compilación final PASS; instrumentación API30 20/21 PASS,
fallo de cierre 38dp frente a 48dp del contrato por TouchTarget actual. CI también detecta
ese contrato y 64/73 referencias distintas; sin actualizar goldens ni cambiar el token previo.

Previews de VaultHomeList (2026-12-03): con/sin datos, EN claro/ES oscuro, junto al composable.
Fixtures sintéticos deterministas de item normal, borrador y conflicto; sin ViewModel ni servicios.

Previews de componentes (2026-12-03): SecretOutlinedTextField, SafeCubeButton/IconButton,
FloatingActionButton y RecoveryKey tienen previews privadas EN claro/ES oscuro en su fichero,
con recursos localizados y datos sintéticos, sin modificar comportamiento ni referencias visuales.

Validación final de los cinco follow-ups: commits locales independientes para extracción,
familias de componentes, orden alfabético, restauración de lista y mini banner. Cada paso
compila antes de su commit. Tests instrumentados restauración/banners 4/4 PASS y mini banner
8/8 PASS en emulator-5554; `ciVerify --continue` final PASS (1m47s), 73/73 referencias visuales.
32 referencias reconciliadas tras revisión individual; otras 41 con hash intacto, sin cambios
de umbral ni excepciones a gates. Evidencia local: `SCDK-M143-followups-2026-12-02.md`.

Paso 3: Vault Home ordena los items visibles por el `displayHint` final después del overlay de
draft, con `Collator.PRIMARY` de la locale actual y UUID canónico como desempate estable. El test
determinista de `VaultHomeViewModel` fija `es-ES` y cubre mayúsculas/acentos, draft create, cambio
de posición por título de update y fechas discordantes. Cambio solo de presentación; no modifica
Room ni sync. La validación queda al agente padre por instrucción expresa.

Decisión posterior del owner sustituye la colocación inferior: chip al extremo derecho
junto al título. El título ocupa el ancho restante y puede envolver; el subtítulo queda
debajo de ambos mediante barrera inferior. Sin chip, el título llega al borde final.
El título admite como máximo dos líneas con ellipsis; la prueba al 200 % verifica ambos límites.

Regresión de constraints corregida: el título no depende de un chip ausente; el chip
se ancla debajo del subtítulo dentro del bloque superior, no fuera del borde derecho.

Refinamiento del owner: aviso de fallo en fila inferior independiente, con fondo `error` y
texto/icono `onError`, sin divisor horizontal. El bloque superior no depende de anchors del
aviso; previews EN/ES junto a la tarjeta.

Corrección posterior de imports del diff del owner: `VaultItemCard` usa ConstraintLayout y
Dimension de Compose; se retira la dependencia View no utilizada. Versión Compose explícita
en el catálogo como `constraintlayoutCompose`. Compilación Vault debug/release PASS.

Decisión del owner: opción A, un único chip bajo el subtítulo en `VaultItemCard`.
`Conflict` / `Conflicto` sustituye visualmente a `Draft` / `Borrador`; no elimina el draft
del dominio. Se mantienen operación y estado en `stateDescription`, tarjeta como única
acción y mensajes sanitizados. Tokens terciarios para borrador y de error para conflicto.
Previews privadas junto al componente: normal, borrador y conflicto en EN claro/ES oscuro.
`VaultHomeSemanticsTest` añade exclusión y posición del chip, callbacks y título largo al 200 %;
conserva además operación y estado sin diagnósticos crudos. `ciVerify --continue` ejecuta 799
tests JVM sin fallos y completa release/lint/cobertura; solo falla la regresión visual (29/57).
Las imágenes Home reflejan el cambio aprobado; no se regeneran referencias. Se inspeccionan
los renders de drafts ES claro y conflicto compacto ES oscuro al 200 %.
Cuatro tests instrumentados seleccionados PASS en emulator-5554/API 36 (26s), incluidos
exclusividad/posición/callbacks y título largo al 200 %, sobre el código final con tags
informativos. Compilación debug/release y de instrumentación PASS. Revisión humana TalkBack
y aceptación de referencias visuales siguen pendientes.
Contrato visual: [Vault Home v1](../design/vault-home-v1.md#items-and-accessibility).
Evidencia de verificación de este refinamiento en el [informe M143](agent-reports/SCDK-M143.md).

Paso 4: `rememberLazyListState` restaura índice y offset mediante el `SaveableStateHolder` de la
entrada Navigation3 al volver del editor. El tipo de filtro también usa estado saveable. El efecto
de banner inicializa su referencia con el banner ya presente, por lo que solo desplaza la lista si
el aviso cambia mientras Home permanece compuesta; al restaurar la entrada no pisa la posición.
Se añade prueba instrumentada con 30 items, offset no nulo, retorno desde editor simulado y los
casos de banner presente/ausente. La prueba está añadida, pendiente de ejecución solicitada por el
agente padre.

Paso 5: `SafeCubeBanner(type = Mini)` conserva feedback compacto en `core:ui` bajo el dispatcher
público común; el renderer es interno y vive en `SafeCubeMiniBanner.kt`. Variante, icono,
cierre localizado de 48dp, `announceState` y `liveRegionMode` se comparten con Standard. Error usa
roles `error/onError`; el resto reutiliza la paleta estándar. Acciones contextuales no aplican a Mini
y se rechazan explícitamente. Las previews EN claro/ES oscuro permanecen junto a cada componente.
`SafeCubeMiniBannerTest` cubre dispatch, cierre, localización, unidad de lectura, escala 200%, no
solapamiento y contraste; `DesignSystemContractTest` cubre el guard de acciones. **Refactor follow-up**:
`SafeCubeFeedback.kt` se dividió en `SafeCubeBanner.kt`, `SafeCubeBannerDefaults.kt`,
`SafeCubeConfirmationDialog.kt`, `SafeCubeProgress.kt`, `SafeCubeEmptyState.kt` y
`SafeCubeErrorStates.kt`; no cambian estilos estándar, comportamiento de diálogo, acciones ni estados.
Los tests fueron migrados; compilación, instrumentación y `ciVerify` quedan pendientes de validación
por el agente padre, según solicitud.
### Vault access SCDK-M142 — 2026-11-23

Long-notice follow-up (2026-11-24): `ComposeDesignSystemFeedbackTest` matches HTML-rendered
notice text rather than its pre-render newline representation. The 200-percent overflow range,
scroll action, visible acknowledgement and single confirmation checks remain intact.
Focused API-30 feedback class PASS (12 tests, zero failures/skips); full hosted rerun pending.

Runner follow-up (2026-11-24): localized HTML assertions match rendered text and acknowledge
the reminder modal before accessing the underlying screen. Focused API-30 Recovery/privacy and
accessibility suite PASS (25 tests, zero skipped/failures). CI diagnostics bound each adb call
and the entire collection step; shell syntax and a simulated unresponsive-adb run PASS.
GitHub-hosted re-execution remains pending; production state machines are unchanged.

Sources: [presentation contract](../design/vault-access-v1.md),
[agent report](agent-reports/SCDK-M142.md). Task status `PARTIAL`: code and automated
verification complete; real TalkBack walkthrough and owner visual acceptance pending.

| Requirement | Implementation and intended evidence |
| --- | --- |
| `FR-UI-003` | Canonical gate, create, recovery, unlock and quick-unlock presentation |
| `NFR-UI-002/003` | Scroll/IME, pane headings, labeled actions, 200 percent adaptation and TalkBack Unlock walkthrough |
| `NFR-UI-004/005` | EN/ES parity, theme previews, safe visual references and semantic regression tests |
| `SEC-UI-001` | Hidden recovery by default, explicit ephemeral reveal, immediate lifecycle hiding, no saved secrets or clipboard |
| Phase 7 behavior | Existing state-machine, navigation, process-death and device-credential tests retained |
| Recovery interaction guard (owner approval) | Controlled `SafeCubeRecoveryKey` and screen-local interception; `VaultAccessSemanticsTest.recoveryContinueRequiresRevealAndSecondConfirmation`, manual Show/Hide and ES 200-percent polite guidance; `VaultRecoveryPrivacyTest` covers pause, resumed explicit reveal, key replacement, disposal and saved-instance restoration |

Owner decisions: preserve gate retry for existing non-loading failures; recovery is hidden until
explicit Show or the owner-approved premature Continue interaction. Confirmation now requires
actual presentation in this screen instance and renewed checkbox consent after interception. No crypto/storage or
route-priority change. Evidence: 795 JVM tests, 93 API-30 general instrumented tests and 5
credential-isolated tests PASS; 16 safe new goldens, 57 total, with all 41 previous hashes
unchanged. `ciVerify`, version bump and diff checks PASS. Manual TalkBack is not inferred from
semantic assertions; see the report's remaining acceptance criterion.

Reveal-before-confirmation follow-up: 27 focused API-30 instrumented tests PASS (privacy,
accessibility and resilience), including restored-instance reset and first reveal after foregrounding.
`ciVerify` PASS with all 57 goldens; two Recovery references reconciled with existing owner visuals.
ViewModel cleanup/retry tests remain unchanged and passing. No manual TalkBack result is claimed.

Owner-selected refinement: compact expandable Recovery card, without visible hidden/demo
captions; one accessible header action, immediate lifecycle hiding, monospaced revealed value
and a concise warning below. Access/privacy/resilience subset PASS (20); final caption/privacy
regressions PASS (4), `ciVerify` PASS. Three Recovery references updated; three Create references
reconciled to current rendered spacing without changing Create production code.

### Account entry SCDK-M141 — 2026-11-10

Contrato de composición: [auth entry v1](../design/auth-entry-v1.md). Evidencia y estado real por
AC: [agent report M141](agent-reports/SCDK-M141.md).

| Requisito | Implementación M141 | Evidencia |
| --- | --- | --- |
| `FR-UI-003` | Welcome/Login/Signup consumen scaffold, campos, botones y feedback canónicos | Contenido real con estado inyectado, pruebas Compose y goldens |
| `NFR-UI-002/003` | Scroll, IME, foco por error, orden de campos, headings y acciones etiquetadas; Welcome estática; panel y encabezado prioritario; mismatch conserva contraseña, limpia solo confirmación y devuelve foco a confirmación, sin banner | `AuthEntrySemanticsTest` (Welcome, entrada Signup y mismatch), adaptación 200%/landscape; `SignupViewModelTest` verifica limpieza de confirmación; TalkBack manual según informe |
| `NFR-UI-004` | Recursos auth EN/ES; contraseña de cuenta distinta de passphrase | `DesignSystemContractTest`, previews localizados y revisión de copy |
| `NFR-UI-005` | Diez goldens seleccionados, separados de previews de desarrollo | `AuthScreenshotTest`, gate visual read-only y revisión PNG |
| `SEC-UI-001` / `SEC-PRIVACY-001` | Campos secretos canónicos, reveal efímero y fixtures sintéticos | Tests merged/unmerged, política de fuentes y regresiones de Fase 7 |
| `NFR-RESILIENCE-001/002` / contrato auth | UiState/UiAction/UiEvent y ownership del retry/limpieza preservados | `LoginViewModelTest`, `SignupViewModelTest`, guards Compose y smoke de navegación |

La adopción se limita a Welcome/Login/Signup. M142 mantiene el bootstrap y Unlock; M146/M147
mantienen auditoría y cierre agregado. No se promueve toda `SPEC-UI-V1` a `VERIFIED` por M141.
Los resultados pendientes no se consideran evidencia aprobada: prevalece el estado del informe.
Verificación: `ciVerify` PASS con 787 tests JVM y 41 referencias; suite general API 30 PASS
66/66 y auth en API 36 PASS 26/26. Se añaden diez goldens y los 31 anteriores conservan sus hashes.
La prioridad del campo elegido al recrear con validación existente se verifica además con 3/3
regresiones de restauración API 30 y un `ciVerify` final sobre el código definitivo.
Estado de M141: `PARTIAL` por recorrido manual TalkBack Login y aprobación visual humana pendientes;
el rediseño inicial no cambia endpoints, validación de dominio, sesión, crypto, storage ni sync.
Seguimiento del owner: Welcome, Login y Signup declaran además previews anotadas junto a cada
pantalla (EN claro / ES oscuro), con tema canónico y estado vacío inyectado sin Hilt. No se añaden
casos golden por esta mejora de descubrimiento en Android Studio.

Corrección de cambio de cuenta solicitada por el owner: reproducido que logout limpiaba claves y
metadata pero conservaba `VaultState.Unlocked`, permitiendo Home para la siguiente cuenta sin
Unlock. El seguimiento restaura el invariante de `ADR-0001` y `SPEC-HARDENING-V1`: invalidar la
sesión de bóveda antes de la limpieza al terminar/iniciar una sesión de cuenta nueva; un refresh
de tokens conserva el unlock existente. Evidencia y revisión del owner en el informe M141.
Regresiones de app PASS 86/86 y vault PASS 421/421; APK debug compilado e instalado para revisión.
Release, lint de app y Kover PASS; 791 tests JVM sin fallos/errores/skips.
`ciVerify` del seguimiento detecta tres goldens de Welcome que difieren respecto al cambio previo
del logo (`9888b08`); 38/41 referencias coinciden. No se regeneran referencias como parte del fix.

Seguimiento de login rechazado: el owner detecta un aviso de cierre de sesión al usar credenciales
inválidas. La elegibilidad de refresh debe limitarse a operaciones protegidas (`FR-AUTH-002`):
un 401 en login/register pertenece al resultado de autenticación y no debe disparar renovación ni
logout global. El seguimiento conserva el manejo de 401 de endpoints protegidos y de logout.
Tests de red/auth/formularios/app PASS 208/208 y APK debug instalado. La verificación global de
cobertura queda pendiente: una edición concurrente de `SafeCubeButton.kt` contiene `size()` sin
argumento y bloquea compilación de core:ui. Esa edición se preserva sin cambios del agente.

### Shell, navegación y motion SCDK-M140 — 2026-11-09

Contrato: [shell v1](../design/shell-navigation-motion-v1.md). Resultados de ejecución y estado de
cada AC: [agent report M140](agent-reports/SCDK-M140.md).

| Requisito | Implementación M140 | Evidencia |
| --- | --- | --- |
| `FR-UI-003/004` | Scaffold/bares canónicos, lista de tabs y selección por destino; operaciones de stack preservadas | Tests de componentes, host y `NavigationControllerTest` |
| `NFR-UI-001` | Fundidos ordinarios; gates, reemplazos y revocación instantáneos; escalado nativo | Tests del host con escalas 0/1/2 y `NavigationMotionPolicyTest` |
| `NFR-UI-002/003/004` | Insets/márgenes únicos, headings, roles tab y labels EN/ES; system bars según tema resuelto | Instrumentación, adaptación landscape/200%, apariencia y seis goldens de shell |
| `NFR-UI-005` | Seis capturas deliberadas además de las 25 anteriores; previews independientes | Gate visual read-only y matriz de cobertura |
| `SEC-UI-001` | Guard por entrada con estado vivo, incluyendo composición saliente; `FLAG_SECURE` conservado | Tests de retirada al lock/expiración y regresiones de Fase 7 |

Corrección del owner — 2026-11-09: Back en Bóveda raíz se intercepta también sin entrada previa
(Navigation3 desactiva su handler en ese caso). La confirmación usa Toast corto nativo sin acciones;
su visibilidad delimita la segunda pulsación y el estado se limpia al abandonar Bóveda o pausar.
La excepción informativa queda registrada en `SPEC-UI-V1`; por decisión posterior del owner se
elimina el fallback temporal: solo `onToastShown()`/`onToastHidden()` habilitan/limpian la confirmación.
`VaultExitBackPolicyTest` cubre entrega pendiente o suprimida, visibilidad, reset y callbacks
obsoletos. `SafeCubeShellSemanticsTest` ejercita el dispatcher real con raíz única y tras volver
desde Ajustes.
Verificación previa a retirar el fallback: `ciVerify` PASS (789 tests JVM, lint, Kover, 31 goldens y
release sin firma); suite general API 30 PASS (46/46, sin fallos/errores/skips), incluidas ambas
regresiones de Back. Las 31 referencias PNG conservan exactamente sus bytes.
Verificación tras eliminar reloj y fallback: `ciVerify` PASS (787 tests JVM, lint, Kover, 31 goldens
y release sin firma); clase `SafeCubeShellSemanticsTest` en API 30 PASS (11/11, sin fallos/errores/skips),
incluidas las regresiones de Back, motion reducido y retirada inmediata de contenido protegido.

Mantenibilidad de recursos — 2026-11-09: por preferencia del owner se consolidan los 15 XML de
textos en ocho `strings.xml`, uno por módulo/source set/idioma, manteniendo producción y fixtures
debug separados. Se conservan claves, valores, atributos y plurales. `DesignSystemContractTest`
comprueba paridad EN/ES y argumentos de formato por recursos, sin depender de nombres de archivo.
Comparación estructurada PASS: 504 entradas antes/después, sin altas, bajas ni valores/atributos
modificados. Tests de `core:ui` y procesamiento de recursos debug/release PASS; `ciVerify` PASS
(787 tests JVM, lint, Kover, 31 referencias visuales y release sin firma).

La adopción se limita al shell y splash. Las pantallas conservan sus owners M141–M145; M146/M147
mantienen auditoría y verificación agregada. No se cambia la política de acceso ni se declara
verificada toda la spec por esta tarea.

Regresión Signup M141 (2026-11-11): `signupMismatchCorrectionKeepsKeyboardOpenAfterFirstCharacter`
reproduce la pérdida de foco al quitar el error y verifica su corrección manteniendo estable el
slot de supporting text de confirmación, sin forzar foco por cada tecla.

Revisión TalkBack M141 (2026-11-23): banners y superficies de estado de `SafeCubeFeedback`
agrupan etiqueta/título/mensaje y eliminan la descripción de variante redundante. Se mantienen
live regions dinámicas, opt-out estático de Welcome y acciones independientes. Evidencia:
`ComposeDesignSystemFeedbackTest`, variantes y cuadros retryable/terminal.

### Componentes reutilizables SCDK-M139 — 2026-11-03

Fuente de las APIs y estados: [catálogo v1](../design/component-catalog-v1.md).
Resultados reproducibles y estado de cada AC: [agent report M139](agent-reports/SCDK-M139.md).

| Requisito | Implementación M139 | Evidencia |
| --- | --- | --- |
| `FR-UI-003` | Componentes públicos en `core/ui/.../component`; catálogo compuesto en `app/src/debug` | Previews `DesignSystemCatalogScreenshotTest`, tests `ComposeDesignSystem*Test` |
| `NFR-UI-003` | Targets de 48dp, roles, labels, foco, errores y feedback no dependiente del color | Assertions semánticas y catálogo claro/oscuro |
| `NFR-UI-004` | Recursos de componentes y catálogo EN/ES | `DesignSystemContractTest`, previews con locale explícito |
| `NFR-UI-005` | Referencias mediante adaptador existente, sin nuevos comandos públicos | `verifyVisualRegression`, revisión PNG; resultados en report |
| `SEC-UI-001` | Enmascarado por defecto y reveal efímero; addendum aprobado de ADR-0003 | `ComposeDesignSystemSecretTest`, política de fuentes y fixtures sin datos reales |

Revisión de mantenibilidad — 2026-11-09: los previews de desarrollo viven junto al catálogo en
`app/src/debug`, con ocho familias en claro/oscuro y EN/ES y cinco casos de adaptación/estado.
El gate selecciona 22 goldens de componentes y tres de infraestructura/tokens (25 en total),
en lugar de convertir automáticamente cada preview en una imagen de referencia. La
[matriz de cobertura visual](../testing/visual-regression-testing.md) justifica cada selección.
Se conservan los tests semánticos y los bytes de las referencias seleccionadas; las capturas
redundantes se retiran sin regenerar píxeles ni modificar las políticas de secretos.

Correcciones de revisión — 2026-11-09: `SafeCubeItemRow` conserva el estado visible y lo expone
una sola vez mediante `stateDescription`; `ComposeDesignSystemStructureTest` exige el título y
supporting text exactos en el texto merged, sin duplicar el estado. El campo secreto memoriza el
texto enmascarado por valor y delega la opacidad disabled del icono a Material. Se mantienen el
contrato de edición, las acciones IME y el lifecycle de reveal de ADR-0003.

Esta evidencia se limita a primitives. M140–M145 conservan la adopción por pantallas y M147 la
verificación agregada de la spec; no se promueven esos requisitos globales solo por M139.

### Evidencia transversal de cierre SCDK-M130 — 2026-09-26

- Matriz canónica: `docs/testing/phase-7-resilience-matrix.md`.
- Instrumentación añadida: `../../app/src/androidTest/java/com/miguelrodriguez19/safecube/ResilienceInstrumentedTest.kt` y `../../app/src/androidTest/java/com/miguelrodriguez19/safecube/ResilienceUiStateTest.kt`.
- Evidencia reutilizada: `MainActivitySmokeTest.activeWindowRejectsScreenshotsAndRecentsThumbnails` y `QuickUnlockDeviceCredentialTest.activityRecreationKeepsLiveSessionAndRemoteProcessStartsLocked`.
- Suite canónica: `./gradlew --no-daemon :app:pixel2Api30DebugAndroidTest -Pandroid.testoptions.manageddevices.emulator.gpu=swiftshader_indirect` → `PASS`, 16/16 tests, 1m55s.
- Gates: `./gradlew ciVerify` → `PASS`, 746 tareas, 14s; `./gradlew releaseVerify` → `PASS`, 883 tareas, 4s.
- El job de PR consume la misma tarea managed-device completa desde `.github/workflows/kotlin-ci-reusable.yml`, sin allowlist ni secrets.
- Exclusiones y follow-ups de Fase 8, Fase 9 y Fase 10 están enumerados de forma explícita en la matriz; no son gaps de Fase 7.

### Evidencia de implementación de SCDK-M132 — 2026-08-27

- **Spec y requisito:** `SPEC-HARDENING-V1` / `SEC-CRYPTO-002`.
- **Decisiones y contrato:** `ADR-0002-PASSPHRASE-REWRAP` (addendum CAS ACCEPTED) y
  `SPEC-OPENAPI-VAULT-KEY-MATERIAL`, con `ADR-0001-VAULT-AUTO-LOCK` como relación para la
  invalidación de quick unlock de `SCDK-M131`.
- **Entrega backend:** `SCDK-B55` define GET fresco, ETag fuerte opaco entre comillas,
  `If-Match` literal, `200` con ETag nuevo, `412` como conflicto y CAS atómico.
- **Contrato y red:** el `OpenAPI.json` local es semánticamente idéntico al `/v3/api-docs`
  entregado; la API generada conserva `Response<T>`, `If-Match` y los headers de respuesta.
- **Runtime:** el dominio usa el snapshot remoto versionado, valida la credencial contra él,
  persiste solo el wrapper confirmado y reconcilia `412` o respuestas inciertas sin reemitir PUT.
- **Evidencia:** tests de contrato OpenAPI, Retrofit/MockWebServer, matriz de reconciliación y carrera
  concurrente de dos clientes; `verifyKover` y la ejecución única final de `ciVerify` pasan.

### Corrección de regresión de bootstrap — SCDK-M132 — 2026-08-28

`getKeyMaterial()` queda separado de `getVersionedKeyMaterial()`: el bootstrap posterior al login
acepta un `200` con material válido sin depender de `ETag`, mientras que el cambio de passphrase y
su reconciliación siguen exigiendo un único `ETag` fuerte, opaco y entrecomillado. La cobertura está
en `RemoteVaultKeyMaterialDataSourceTest` y
`RemoteVaultKeyMaterialDataSourceIntegrationTest`; `./gradlew :core:vault:testDebugUnitTest` pasa.

### Explicación de lock concurrente en Unlock — SCDK-M132 — 2026-08-28

El lock por tercer wrapper transporta una causa sanitizada process-local hasta Unlock. La pantalla
la consume una sola vez y explica que la passphrase cambió en otro dispositivo; una reconciliación
indeterminada usa un mensaje distinto que no atribuye un ganador. En ambos casos la sesión de
cuenta sigue activa, el aviso precede quick unlock y los locks ordinarios no muestran el diálogo.
La evidencia está en `VaultSessionManagerImplTest`, `ChangeVaultPassphraseUseCaseTest` y
`UnlockVaultViewModelTest`.

## Reglas de mantenimiento

- Sustituir cada marcador `PENDING` por el ID real de Trello cuando se cree la card.
- Añadir fila para cada requisito nuevo antes de implementarlo.
- Añadir paths de código y tests exactos al cerrar una task.
- Marcar `GAP` cuando falta cobertura y enlazar una tarea de seguimiento.
- No marcar `VERIFIED` sin evidencia reproducible.

### Evidencia añadida por SCDK-M128

- `SEC-PRIVACY-001`: M128 retiró inicialmente `HttpLoggingInterceptor`; la decisión del owner de
  2026-08-28 lo repone solo en builds locales debug hasta Fase 9. Release/benchmark continúan sin
  logger HTTP y los errores mostrables descartan bodies y mensajes crudos.
- Evidencia reproducible: tests de network/auth/vault, validación del cliente OpenAPI durante su postprocesado, `./gradlew releaseVerify`, `./gradlew :app:assembleRelease` y `./gradlew :app:assembleBenchmark`.
- R8: `app/proguard-rules.pro` conserva únicamente la excepción `-dontwarn com.google.errorprone.annotations.**`, justificada por anotaciones de compilación referenciadas por Tink.
- La retirada definitiva del logger debug y su sustitución por observabilidad redactada quedan como
  gate obligatorio de Fase 9; el cierre M128 se conserva para release, benchmark y R8.
