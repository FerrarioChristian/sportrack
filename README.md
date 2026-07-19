# SporTrack

[![Platform](https://img.shields.io/badge/Platform-Android%20%28SDK%2026--34%29-3DDC84.svg?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Java-ED8B00.svg?style=flat-square&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%7C%20Jetpack-4285F4.svg?style=flat-square)](https://developer.android.com/topic/architecture)
[![Database](https://img.shields.io/badge/Persistence-Room%20Database-blue.svg?style=flat-square)](https://developer.android.com/training/data-storage/room)
[![Backend](https://img.shields.io/badge/Cloud-Firebase%20Auth%20%7C%20Realtime%20DB-FFCA28.svg?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com/)
[![AI](https://img.shields.io/badge/AI-Google%20Gemini%202.5%20Flash%20Lite-8E75B2.svg?style=flat-square&logo=googlegemini&logoColor=white)](https://ai.google.dev/)
[![Quality](https://img.shields.io/badge/Quality-Checkstyle%20%7C%20PMD%20%7C%20JaCoCo-brightgreen.svg?style=flat-square)]()
[![Status](https://img.shields.io/badge/Status-Academic%20Project%20%2F%20Completed-success.svg?style=flat-square)]()

A native Android mobile application designed to help fitness enthusiasts organize custom workout routines, track physical exercise progress, and manage diet targets. SporTrack integrates an AI meal planner powered by **Google Gemini** that generates personalized nutrition plans via real-time reactive streaming based on target caloric intake, macro splits, and allergen constraints.

Developed by **Christian Ferrario** for the mobile development coursework at the **University of Milano-Bicocca**.

> [!TIP]
> **Original Repository & Releases:** The original project repository—including the active CI/CD pipeline and compiled APK releases—is hosted on GitLab at **[gitlab.com/c.ferrario30/sportrack](https://gitlab.com/c.ferrario30/sportrack)**.

---

## Architecture Overview

SporTrack strictly adheres to the modern Android **MVVM (Model-View-ViewModel)** architectural pattern, ensuring separation of concerns, testability, and state survival across configuration changes.

```mermaid
flowchart TD
    subgraph ViewLayer["UI Layer (View)"]
        ACT["Activities & Fragments<br/>(AiChatFragment, WorkoutFragment)"]
        NAV["Jetpack Navigation SafeArgs"]
    end

    subgraph ViewModelLayer["ViewModel Layer"]
        VM["RequestViewModel / WorkoutViewModel<br/>(LiveData, State Management)"]
    end

    subgraph DomainDataLayer["Data & Domain Layer"]
        REPO["Repository Layer"]
        ROOM[("Local Room Database (SQLite)")]
        FIREBASE[("Firebase Realtime DB & Auth")]
        GEMINI["Firebase AI SDK (Gemini 2.5 Flash Lite)"]
    end

    ACT <-->|Observes LiveData| VM
    VM <-->|Requests & Streams| REPO
    REPO <--> ROOM
    REPO <--> FIREBASE
    REPO <-->|Reactive Publisher/Subscriber| GEMINI
```

### AI Meal Plan Streaming Architecture
- **UI (`AiChatFragment`):** Captures constraints (caloric goal, dietary restrictions, allergies) and renders streamed token chunks with a smooth typing effect.
- **ViewModel (`RequestViewModel`):** Mediates between UI and repository while maintaining asynchronous loading states.
- **Data Layer (`GeminiManager`):** Invokes `FirebaseAI.generateContentStream()` using Reactive Streams (`Publisher`/`Subscriber`), processing tokens as they arrive without blocking the UI thread.

---

## Key Features

- **Personalized Workout Management:** Create custom weekly training schedules, split workouts by muscle group, and log target sets and repetitions.
- **Exercise Library:** Comprehensive catalog of physical exercises with detailed execution notes and muscle focus tags.
- **Progress Tracking & Metrics:** Monitor workout consistency and weight progression over time.
- **Nutrition & Diet Tracker:** Plan daily meals and verify macro nutritional distribution.
- **Streaming AI Nutritionist:** Generates bespoke dietary recommendations tailored to fitness targets using Google Gemini.
- **Cloud Synchronization & Auth:** Secure user login via Firebase Authentication (email/password and Google Sign-In) with automated multi-device cloud synchronization via Firebase Realtime Database.
- **Offline-First Storage:** Local caching using Room Database ensures immediate responsiveness even in low-connectivity gym environments.

---

## Technical Stack

- **Platform & Language:** Android SDK (API 26–34), Java 17.
- **UI & Layouts:** Material Design 3, ConstraintLayout, Jetpack Navigation Component with SafeArgs, RecyclerView with custom `ItemTouchHelper` swipe decorators.
- **Persistence:** Android Jetpack Room Database (SQLite abstraction layer).
- **Cloud & Auth:** Firebase Authentication, Firebase Realtime Database, Firebase App Check & Analytics.
- **Networking & Serialization:** Retrofit 2, OkHttp 3, Gson, Jackson.
- **AI Integration:** Firebase AI SDK with Google Gemini 2.5 Flash Lite.
- **Quality Assurance & Build:** Gradle Kotlin DSL (`build.gradle.kts`), Checkstyle, PMD static analysis, JaCoCo code coverage, Dokka documentation generator.

---

## Project Structure

```text
app/src/main/java/it/unimib/icasiduso/sportrack/
│
├── adapters/          # RecyclerView adapters and ViewHolders
├── data/              # Repositories, DAOs, Room database, Firebase clients
├── model/             # Domain entities and POJOs
├── ui/                # UI Layer (Fragments, Activities, Dialogs)
│   ├── ai/            # Gemini AI meal plan generation screens
│   ├── auth/          # Authentication and registration screens
│   ├── exercise/      # Exercise catalog and execution views
│   ├── nutrition/     # Diet tracking and meal detail screens
│   └── schedule/      # Workout routine and calendar screens
├── viewmodel/         # Android Jetpack ViewModels
└── utils/             # Converters, string formatters, reactive helpers
```

---

## Getting Started

### Prerequisites
- **Android Studio** (Ladybug or newer recommended).
- **JDK 17** configured as the Gradle JDK.
- An Android device or emulator running API 26 or higher.

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/FerrarioChristian/sportrack.git
   cd sportrack
   ```

2. **Open in Android Studio:**
   Import the project as a Gradle project.

3. **Configure API Keys:**
   Create a `local.properties` file in the root directory (if not already present):
   ```properties
   api_key="YOUR_GEMINI_API_KEY_HERE"
   google_search_api_key="YOUR_CUSTOM_SEARCH_API_KEY"
   google_search_cx="YOUR_CUSTOM_SEARCH_ENGINE_ID"
   debug_mode=true
   ```

4. **Add Firebase Configuration:**
   Place your `google-services.json` file inside the `app/` directory (configured with Firebase Auth and Realtime Database).

5. **Build & Run:**
   Sync Gradle and deploy to an emulator or connected device via Android Studio (`Run 'app'`).

---

## Code Quality & Testing

Run automated code inspection and coverage reports directly via Gradle:

```bash
# Run Checkstyle static code analysis
./gradlew checkstyle

# Run PMD static bug finder
./gradlew pmd

# Run Unit Tests and Generate JaCoCo Coverage Report
./gradlew test jacocoTestReport

# Generate Dokka API documentation
./gradlew dokkaHtml
```

---

## Status & Disclaimer

> [!NOTE]
> **Academic Project — Completed & Archived.**
> Developed for coursework at the University of Milano-Bicocca. Preserved for technical portfolio review and architectural reference.

---