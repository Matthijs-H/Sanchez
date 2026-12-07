# Android project conventions

Use these conventions for modular Android apps built with Jetpack Compose.

## Architecture

| Module | Owns | Depends on |
| --- | --- | --- |
| `:app` | `Application`, Koin startup, thin MainActivity, launcher manifest, build configuration | `:presentation`, `:data`, `:domain` |
| `:presentation` | Compose screens, Navigation 3, ViewModels, UI models and resources | `:domain`, `:designsystem` |
| `:designsystem` | Compose theme, spacing, atoms, molecules, organisms, and templates | No project modules |
| `:domain` | Kotlin domain models, repository interfaces, and use cases | No project modules |
| `:data` | Repository implementations, DTOs, entities, mappers, network and storage | `:domain` |

- Keep `:domain` plain Kotlin. Android APIs, Android-specific Koin wiring, and dependencies on other project modules belong outside it.
- Map source data to domain models inside repositories before returning or emitting it.
- ViewModels access repository-backed data only through injected use cases. A use case can depend on at most one repository. Compose separate use cases when an operation spans repositories.
- Keep Android resource IDs out of ViewModels and UI models. Resolve resources in Compose. Emit typed screen errors and map them to localized copy in Compose.
- Only `:presentation` directly depends on `:designsystem`. Keep design-system components ready for Compose Multiplatform. Pass localized strings, Compose painters, and callbacks. Keep Android resource IDs and navigation controllers in the consuming app code. Keep reusable screen infrastructure under `presentation.base`.

## Navigation

- `AppRoot` in `:presentation` owns one Navigation 3 back stack, created with `rememberNavBackStack(startRoute)`. It renders the stack with `NavDisplay` and uses entry decorators for saveable state and entry-scoped ViewModels.
- Define each route as an `@Serializable` `NavKey` in its screen file. In the same file, define a `NavigationEntryScope` extension that registers the route and renders the screen. Call that extension in `AppRoot`'s `entryProvider`.
- Have screens emit typed actions. In the entry, map those actions to `NavigationEntryScope.push(destination)` or `goBack()`. These callbacks run only while the entry is resumed. System Back uses `popBackStack()`, which keeps the root entry in place.
- Each screen defines its own toolbar title and actions using `AppScaffold` and `AppTopBar`.

## Create a screen

1. **Define state.** Add a feature package such as `presentation.feature` with `FeatureScreen`, `FeatureContentUiModel : ScreenContentUiModel`, and a typed `FeatureErrorUiModel : ScreenErrorUiModel`. Keep the UI models resource-free.
2. **Wire loading.** For repository-backed screens, use an `@KoinViewModel` such as `FeatureViewModel : StatefulViewModel<FeatureContentUiModel, FeatureErrorUiModel>`. Inject the required use cases, map their results in `getRefreshData(forceRefresh)`, and map exceptions in `getRefreshError`. For fixed screens, use `BaseViewModel` with an initial model if a ViewModel is needed.
3. **Render state.** Resolve the ViewModel with `koinViewModel()` and pass its `refreshableUiModelHolder` to `StatefulScreen`. It collects state with the lifecycle and refreshes on resume with `forceRefresh = false`. Render content in a separate composable. Use the shared loading and error UI or supply slots that resolve feature-specific copy from resources in Compose.
4. **Compose the UI.** Keep feature state and strings in `:presentation`. For design-system components with more than one non-modifier input, declare a top-level `<Component>UiModel` data class beside the top-level composable in the same file. Accept only that model and `Modifier`, for example `PrimaryButton(uiModel = PrimaryButtonUiModel(text, onClick))`. Keep simpler signatures for components with at most one non-modifier input. Apply `AppTheme` at the presentation root and reuse `Spacing`, typography such as `H2Text` and `BoldText`, and actions such as `PrimaryButton` and `Footer`. Use `InfoScreenTemplate` for image, heading, body, primary action, and optional secondary action.
5. **Preview and verify.** In `:designsystem`, keep component previews beside their composables with `@ComponentPreview`. Use `@PagePreview` for full-screen templates. Both cover light and dark mode at 100%, 130%, and 200% font scale. Keep preview composables internal and add one named test per preview in the component's `SnapshotTest` file. Use `PreviewSnapshots` to capture all six variants. For screen snapshots, render `StateAsScreen` with explicit states and the same content and slots as production.

## Naming

- Group Kotlin files by feature under `src/main/kotlin`. Use lowercase package names and match directories to packages.
- Use PascalCase for types, filenames, and composables, lowerCamelCase for functions and properties, UPPER_SNAKE_CASE for constants, and lower_snake_case for resources.
- Use `FeatureScreen`, `FeatureViewModel`, `FeatureContentUiModel`, and `FeatureErrorUiModel` as examples. End every use-case class name with `UseCase`, such as `GetUserUseCase`. Use `UserRepository` for the interface and `UserRepositoryImpl` for the implementation.
- Match test packages to the code under test. Name files `GetUserUseCaseTest` or `FeatureScreenSnapshotTest` and name cases for the behavior they check.

## Koin and build variants

- Use constructor autowiring with Koin annotations. Each module that owns bindings declares one `@Module` and `@ComponentScan` at its package root, such as `DataModule`. Apply KSP there and load its generated `.module` from `:app`.
- Use `@KoinViewModel`, `@Single`, or `@Factory` for components and explicit `binds` for interface bindings. Use annotated providers for custom construction and `@InjectedParam` for caller inputs.
- Keep contracts in `src/main` and variant implementations in `src/debug` or `src/release`. Each variant provides its own implementation of the same interface. Use `debugImplementation` for debug-only dependencies.
- Keep new dependency versions in `gradle/libs.versions.toml`. Keep credentials, signing keys, and machine-specific files out of source control.

## Tests

- Mark each unit test with `// Arrange`, `// Act`, and `// Assert` in that order. Run the operation under test in its own step.
- Use MockK for collaborators, with `coEvery` and `coVerify` for suspend calls. Use a fresh Easy Random generator seeded with the same fixed value across environments, such as `EasyRandom(EasyRandomParameters().seed(42L))`.
- Name Paparazzi test classes with the `SnapshotTest` suffix so the unit-only run can skip them. Use fixed device settings and explicit UI states. Review and store reference images under each module's `src/test/snapshots`. Record intentional visual changes locally and verify in CI when configured.

```sh
./gradlew test -PunitTestsOnly=true
./gradlew :presentation:recordPaparazziDebug :designsystem:recordPaparazziDebug
./gradlew :presentation:verifyPaparazziDebug :presentation:verifyPaparazziRelease
./gradlew :designsystem:verifyPaparazziDebug :designsystem:verifyPaparazziRelease
./gradlew :designsystem:verifyPaparazziDebug --tests '*PrimaryButtonSnapshotTest.rendersPreview'
```

On Windows use `gradlew.bat`. Compile both app variants after changing source-set or Koin wiring.
