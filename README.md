# AndroidMastery base architecture

A single Jetpack Compose screen demonstrates choosing one of three article sources: a Retrofit API, a Room database, or Kotlin sample data.

## Architecture

```mermaid
flowchart TD
    UI[Compose screen] --> VM[ArticlesViewModel / StateFlow]
    VM --> UC[Domain use cases]
    UC --> RI[ArticleRepository interface]
    RI -. implemented by .-> Repo[ArticleRepositoryImpl]
    Repo --> API[Retrofit ArticleApi]
    Repo --> DAO[Room ArticleDao]
    Repo --> Static[StaticArticles]
    DAO --> DB[(Room database)]
    API --> JSON[JSONPlaceholder posts API]
```

The domain package contains only Kotlin models, use cases, and the repository contract. Presentation observes `StateFlow` with `collectAsStateWithLifecycle()` and sends source/retry actions to the ViewModel. The data implementation maps DTO and entity values to the domain `Article` model. Remote and static calls are one-shot suspend operations; Room queries are a `Flow` so database changes reach the UI automatically.

## Package layout

- `domain/model`: article and selected-source types.
- `domain/repository`: data-access contract.
- `domain/usecase`: source-specific operations used by the ViewModel.
- `data/remote`: Retrofit API and DTO.
- `data/local`: Room entity, DAO, and database.
- `data/staticdata`: independent Kotlin sample list.
- `data/repository`: mapping and error translation.
- `di`: Hilt network, database, and repository providers.
- `presentation`: ViewModel, UI state, and Compose screen.

## Run and test

Open the project in Android Studio or run:

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

The debug app needs internet access for the Remote API source. Room and Static Data work offline. Local unit tests cover ViewModel state transitions, source selection/retry, and repository mapping/errors. `ArticleDaoTest` is an Android instrumentation test because it opens an in-memory Room database on Android; run it on an emulator or device with the last command.

## Extending it

Add a new domain operation behind `ArticleRepository`, implement its data access and mapping in the data package, and provide dependencies in Hilt. Keep source selection and loading/error transitions in the ViewModel, and expose immutable UI state to Compose. Add Room migrations when changing the persisted schema; the sample intentionally does not destructively discard existing data.

![img.png](img.png)