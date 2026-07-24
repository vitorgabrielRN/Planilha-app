# 🤖 AI Agent Guidelines & Context — Planilha App

This document provides machine-readable rules, architectural constraints, and operational context for AI agents working on this codebase.

---

## 🏛️ Project Architecture Rules

### 1. Module Hierarchy
- **`:app`**: Minimal entry shell. Contains ONLY `PlanilhaApplication.kt`, AndroidManifest, and application-level configuration. DO NOT put UI code or ViewModels here.
- **`:servicos`**: Main feature and service module. Contains all UI (`screen`, `theme`, `activity`), Navigation (`AppNavHost`, `navcomposables`), ViewModel (`viewmodel`), Repositories (`repository`), Room DB (`database`), Remote Services (`remote`), DataStore (`config`), and Koin DI (`di`).

### 2. Architecture Constraints
- **NO UseCases**: Do NOT introduce UseCase/Interactor classes. `PlanilhaViewModel` MUST inject `PlanilhaRepository` directly.
- **NO Hilt**: Hilt has been completely removed. Use **Koin** for all Dependency Injection (`servicosModule`).
- **Stateless Screens**: Composables inside `ui/screen/` MUST be stateless. They receive data models and lambda callbacks. They MUST NOT call `koinViewModel()` or `viewModel()` directly.
- **NavComposables**: Routings inside `navigation/navcomposables/` wrap `koinViewModel()`, collect `StateFlow` states, and pass them to the stateless screens.

---

## 📂 Source Map & Key File Locations

| Purpose | File Location |
|---|---|
| Koin DI Setup | `servicos/src/main/java/br/com/planilha/servicos/di/ServicosModule.kt` |
| Navigation Host | `servicos/src/main/java/br/com/planilha/servicos/navigation/AppNavHost.kt` |
| Route Extensions | `servicos/src/main/java/br/com/planilha/servicos/navigation/navcomposables/PlanilhaNavComposable.kt` |
| UI Screen (Stateless) | `servicos/src/main/java/br/com/planilha/servicos/ui/screen/PlanilhaScreen.kt` |
| Main Activity | `servicos/src/main/java/br/com/planilha/servicos/ui/activity/MainActivity.kt` |
| ViewModel | `servicos/src/main/java/br/com/planilha/servicos/viewmodel/PlanilhaViewModel.kt` |
| Repository | `servicos/src/main/java/br/com/planilha/servicos/repository/PlanilhaRepository.kt` |
| Room Database | `servicos/src/main/java/br/com/planilha/servicos/database/AppDatabase.kt` |
| Room DAO | `servicos/src/main/java/br/com/planilha/servicos/database/ItemPlanilhaDao.kt` |
| Room Entity | `servicos/src/main/java/br/com/planilha/servicos/database/ItemPlanilhaEntity.kt` |
| DataStore | `servicos/src/main/java/br/com/planilha/servicos/config/PlanilhaConfigDataStore.kt` |
| Ktor Sheets Service | `servicos/src/main/java/br/com/planilha/servicos/remote/GoogleSheetsService.kt` |
| Domain Models | `servicos/src/main/java/br/com/planilha/servicos/model/` |

---

## 🛠️ Build & Tooling Requirements

1. **Gradle Build Verification**:
   Always verify changes using:
   ```bash
   ./gradlew :app:assembleHomologacaoDebug
   ```

2. **KSP Configuration**:
   - `gradle.properties` MUST include `ksp.useKSP2=false` to prevent KSP2 compiler issues with Room.

3. **XML File Formatting**:
   - `AndroidManifest.xml` files MUST start directly at **Line 1, Column 1** with `<?xml version="1.0" encoding="utf-8"?>`. No leading blank lines allowed.

4. **Version Consistency**:
   - Dependency versions are centrally managed in `gradle/libs.versions.toml`.
   - Current core versions: Kotlin `2.2.21`, KSP `2.2.21-2.0.5`, Ktor `3.1.3`, Room `2.6.1`, Koin `4.1.0`.
