# WordSpark - Ethical Primary School Vocabulary App

**Module:** CP3406 Mobile Computing - Assessment 3  
**Student Name:** Wu Buqing  
**Student ID:** 14758965

## Overview
WordSpark is an Android educational application built with Kotlin and Jetpack Compose for primary school students to learn English vocabulary through accessible flashcards, pronunciation playback, and short interactive quizzes. Its design directly translates ethical commitments regarding **student privacy** and **digital accessibility** into software architecture.

## Core Screens
1. **Landing Page (`LandingScreen`)**: Welcoming entry point displaying a daily learning snapshot (word bank count, mastered words, words needing review), quick-access buttons, and a transparent local-storage privacy notice.
2. **Activity Screen (`ActivityScreen`)**: Interactive learning hub featuring word definitions, example sentences, online dictionary word lookup, audio pronunciation playback, and multiple-choice comprehension quizzes with multi-modal feedback.
3. **User Statistics Screen (`StatisticsScreen`)**: Displays private quiz accuracy, correct/incorrect counts, mastery progress, and a dynamically filtered list of words needing extra practice—deliberately avoiding public leaderboards to protect student privacy.
4. **Settings Screen (`SettingsScreen`)**: Allows students and parents to adjust vocabulary difficulty (`All`, `Easy`, `Medium`), toggle **Enlarged Text Mode**, enable **Text-Only Learning Path**, review plain-language privacy information, and permanently delete all local learning records.

## Technical Architecture & Implementation
- **UI & Design**: Built 100% with **Jetpack Compose** and **Material Design 3**, implementing `Scaffold`, `TopAppBar`, `NavigationBar`, `ElevatedCard`, and responsive scrolling layouts.
- **Architecture (MVVM + Repository)**: Strictly separated into `data`, `di`, `navigation`, `viewmodel`, and `views` packages using unidirectional data flow (`StateFlow` / `collectAsStateWithLifecycle`).
- **Dependency Injection**: Managed via **Koin** (`appModule` initialized in `WordSparkApplication`) to decouple `Retrofit`, `RoomDatabase`, `WordRepository`, and `WordViewModel`.
- **Networking**: Integrates **Retrofit**, **OkHttp**, **Kotlinx Serialization**, and **Kotlin Coroutines (`Dispatchers.IO`)** to fetch real-time definitions, phonetics, and audio URLs from the Free Dictionary API (`https://api.dictionaryapi.dev/api/v2/entries/en/`).
- **Local Persistence**: Uses **Jetpack Room** (`WordDatabase`, `WordProgressEntity`, `WordProgressDao`) with exported JSON schemas to persist word mastery and missed-word metrics offline.
- **Navigation**: Implemented with **Jetpack Navigation Compose** (`NavHost`, `NavController`, and a `Screens` sealed class).
- **Testing**: Includes non-GUI unit tests (`WordViewModelTest`) using `StandardTestDispatcher` and a fake repository, alongside Compose UI tests (`WordSparkUiTest`) using `createComposeRule`.

## Ethical & Accessible Design Highlights
- **Data Minimisation & Local Storage**: Requires no real-name login, location, contacts, or microphone permissions. Learning records remain strictly inside app-private Room storage with `android:allowBackup="false"` configured in `AndroidManifest.xml`.
- **User Autonomy**: Provides a one-tap **Delete All Learning Records** action with a confirmation dialog in Settings.
- **Accessibility & Inclusion**: Enforces minimum `48dp x 48dp` touch targets, semantic headings (`semantics { heading() }`), descriptive icon `contentDescription` labels, non-colour-only quiz feedback (combining icons, text, and colour), enlarged text scaling, and a text-only learning mode.