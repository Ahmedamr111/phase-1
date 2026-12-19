# RecipeApp — Mobile Computing Project (Phase 1 & Phase 2)

Android recipe management application built with **Kotlin** and **Jetpack Compose**, featuring an **Agentic Gemini LLM Controller**, **Room SQLite Database**, **JUnit 4 / Mockito / UI Automated Tests**, and a companion **Flutter Cross-Platform App**.

---

## Key Features

### Phase 1 & Online Recipes API — Core Android Application
- **TheMealDB Online Recipes REST API (Retrofit + Gson):** Fetches live international and Egyptian recipes (`search.php`, `random.php`) with real food photos, ingredients, instructions, and YouTube links — no API key required for recipes.
- **Coil Image Loading (`AsyncImage`):** Displays high-resolution food photography on every recipe card, detail header, and gallery picker preview.
- **Jetpack Compose & Material 3 UI:** Declarative screens with light/dark theme support persisted via **Preferences DataStore**.
- **Room Local Database:** Full CRUD operations (`@Entity`, `@Dao`, `@Database`) backed by Kotlin Coroutines and reactive `Flow`, pre-populated with Egyptian and international recipes.
- **Navigation Compose:** Single-activity architecture (`MainActivity`) with bottom navigation and typed route arguments.
- **Implicit Intents:** Share recipes (`Intent.ACTION_SEND` + `Intent.createChooser`), open recipe web sources (`Intent.ACTION_VIEW`), and pick gallery photos (`ActivityResultContracts.GetContent`).

### Phase 2 — Agentic LLM, Testing & Flutter Companion
- **Agentic AI Chef Support (Google Gemini + OkHttp3):**
  - Uses `OkHttpClient` to communicate with Gemini (`gemini-2.5-flash`) and persists multi-turn chat history in `SharedPreferences` (`JSONArray`).
  - Gives the LLM real agentic control over the app via structured `Reply||ACTION=VALUE` commands parsed by `AgentCommandParser` and executed by `AgentActionExecutor`:
    - Switch app theme (`||THEME=DARK` / `||THEME=LIGHT`)
    - Navigate across tabs (`||NAVIGATE=HOME|FAVORITES|SEARCH|SETTINGS`)
    - Search recipes (`||SEARCH=keyword`)
    - Toggle favorites in Room DB (`||FAVORITE=recipe`)
    - Insert new recipes directly into Room DB (`||ADD_RECIPE=...`)
- **Automated Testing (JUnit 4 + Mockito + Instrumented UI Tests):**
  - `RecipeValidatorTest.kt`: JUnit 4 unit tests covering recipe form validation, ingredient scaling, and agent command parsing.
  - `RecipeServiceMockitoTest.kt`: Isolated Mockito unit tests (`@Mock`, `@InjectMocks`, `when/thenReturn`, `verify`) testing `RecipeManagerService` without hitting SQLite.
  - `RecipeAppInstrumentedTest.kt`: Android instrumented & Compose UI tests (`AndroidJUnit4`, `createComposeRule`).
- **Flutter Outside Companion Project (`flutter_recipe_app/`):**
  - Standalone cross-platform Flutter app written in Dart (`StatelessWidget`, `StatefulWidget`, `ListView.builder`, `TextEditingController`, `Navigator.push` / `Navigator.pop`), plus widget tests (`flutter test`).

---

## Project Structure

```text
phase_1/
├── app/
│   └── src/
│       ├── main/java/com/example/recipeapp/
│       │   ├── agent/              # GeminiAgentService, AgentCommandParser, AgentActionExecutor
│       │   ├── data/               # Room Entity, DAO, AppDatabase, DataStore, RecipeRepository
│       │   ├── domain/             # RecipeValidator, RecipeManagerService
│       │   └── ui/                 # Theme, Reusable Components, Navigation, Compose Screens
│       ├── test/                   # JUnit 4 & Mockito unit tests
│       └── androidTest/            # AndroidJUnit4 & Compose UI instrumented tests
├── flutter_recipe_app/             # Standalone Flutter companion project (Dart)
│   ├── lib/
│   │   ├── main.dart
│   │   ├── models/recipe.dart
│   │   └── screens/                # home_screen.dart, detail_screen.dart, add_recipe_screen.dart
│   └── test/widget_test.dart
└── docs/
    └── abstract.tex                # Academic abstract (ACM format)
```

---

## Running & Testing

### 1. Android App & Unit Tests
```bash
# Build debug APK
./gradlew assembleDebug

# Run JUnit 4 + Mockito unit tests
./gradlew testDebugUnitTest
```
*(Optional)* To connect live cloud Gemini responses instead of local demo mode, paste a Google AI Studio API key in **Settings -> Agentic LLM Configuration** or tap the key icon in the **AI Chef** tab.

### 2. Flutter Companion Project
Open `flutter_recipe_app` as a standalone folder in VS Code or Android Studio:
```bash
cd flutter_recipe_app
flutter pub get
flutter test
flutter run
```

---

## Team Members — Ain Shams University (FCIS)

| Name | Student ID | Academic Email | Phase 1 & Phase 2 Role |
| :--- | :---: | :---: | :--- |
| **Ahmed Amr Elsayed** | 2022170545 | 2022170545@cis.asu.edu.eg | Implicit Intents, Detail/Add-Edit Screens, `RecipeValidator` & JUnit 4 Unit Tests |
| **Mohamed Diaa Eldin Saad** | 2022170747 | 2022170747@cis.asu.edu.eg | Room Database, DAO, Repository, `RecipeManagerService` & Mockito Unit Tests |
| **Omar Ahmed Mohamed Ali** | 2022170267 | 2022170267@cis.asu.edu.eg | Material 3 Theme, Reusable Components, `AiAssistantScreen` UI & Instrumented UI Tests |
| **Ahmed Mohamed Ramadan** | 2023170055 | 2023170055@cis.asu.edu.eg | Navigation Compose, Home/Search Screens, `AgentCommandParser` & `AgentActionExecutor` |
| **Ali Mohamed Ali Ahmed** | 2022170260 | 2022170260@cis.asu.edu.eg | Favorites & Settings Screens, DataStore & `GeminiAgentService` (OkHttp3 + Chat History) |
| **Ahmed Ibrahim Elsayed** | 2022170009 | 2022170009@cis.asu.edu.eg | Standalone Flutter Project (`flutter_recipe_app`), Widget Tests & Academic Documentation |
