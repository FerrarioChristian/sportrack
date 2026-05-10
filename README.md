# SporTrack

An Android application designed to help users create and customize their workout plans, add specific exercises, and track their progress over time. With an intuitive interface and advanced features, SporTrack is the ideal companion for anyone looking to optimize their training, achieve new goals, and stay motivated.

The application integrates an AI agent (powered by Gemini) capable of generating personalized nutrition plans based on user goals, target calories, and allergies.

## Architecture Overview

The application follows the **MVVM (Model-View-ViewModel)** architectural pattern to ensure a clean separation of concerns, easier testing, and robust state management.

- **Model**: Represents the data layer, including local persistence (Room Database) and remote data sources (Firebase, APIs). It is responsible for business logic and data handling.
- **View**: The UI layer consisting of Fragments and Activities. It observes data from the ViewModel and updates the user interface accordingly, without handling any business logic.
- **ViewModel**: Acts as a bridge between the Model and the View. It retrieves data from the Model, prepares it for the UI, and exposes it via observable data holders, ensuring that UI components survive configuration changes.

![MVVM Architecture](images/MVVM.png)

### AI Meal Plan Architecture

The AI meal plan generation feature leverages the **Firebase AI** SDK to interact with the **Gemini 2.5 Flash Lite** model, delivering real-time responses.

- **UI Layer (`AiChatFragment`)**: Collects user constraints (e.g., target calories, goals, allergies) and triggers the generation. It provides a callback to receive real-time streaming updates, giving immediate visual feedback to the user.
- **ViewModel (`RequestViewModel`)**: Acts as an intermediary, forwarding the user's request to the repository and managing the loading state.
- **Data Layer (`GeminiManager`)**: Uses the `FirebaseAI` instance to call the Gemini model via `generateContentStream()`. It utilizes Reactive Streams (`Publisher`/`Subscriber`) to process the response in chunks, streaming each text chunk back to the UI for a seamless typing-effect experience.

## Features

- **User Authentication**: Secure signup and login powered by Firebase Authentication (supports Google Sign-In).
- **Workout Plan Management**: Create, customize, and manage personalized training schedules.
- **Exercise Library**: Add and organize specific exercises within your workout plans.
- **Progress Tracking**: Monitor your workout consistency and track your progress over time.
- **Nutrition & Diet**: Manage and track nutritional plans.
- **AI Integration**: Smart generation of personalized dietary plans using Google's Gemini AI model.
- **Cloud Sync**: Data is synchronized securely using Firebase Realtime Database.

## Technical Stack

- **Language**: Java
- **Core Framework**: Android SDK
- **Architecture Pattern**: MVVM (Model-View-ViewModel)
- **Navigation**: Jetpack Navigation Component
- **Local Data Storage**: Room Database
- **Backend & Cloud Services**:
  - Firebase Authentication
  - Firebase Realtime Database
  - Firebase Analytics & App Check
- **Networking**: Retrofit 2, Gson, Jackson
- **UI & Styling**:
  - Material Design Components
  - ConstraintLayout
  - Glide (for image loading)
  - RecyclerView with SwipeDecorator
- **Build System**: Gradle (Kotlin DSL `build.gradle.kts`)

## Project Structure

A quick guide to navigating the codebase:

```text
app/src/main/java/it/unimib/icasiduso/sportrack/
│
├── adapters/       # RecyclerView adapters for displaying lists
├── data/           # Data layer: Repositories, DAOs, and API services
├── model/          # Data models and entities used across the app
├── ui/             # View layer: Fragments, Activities, and UI-related logic
│   ├── ai/         # AI feature screens
│   ├── auth/       # Authentication and login screens
│   ├── exercise/   # Exercise management screens
│   ├── nutrition/  # Nutrition and diet screens
│   └── schedule/   # Workout schedule screens
├── viewmodel/      # ViewModels handling business logic for the UI
└── utils/          # Utility classes, constants, and helper functions
```

### Other Important Directories

- `app/src/main/res/`: Contains Android resources such as XML layouts, strings, colors, and drawables.
- `docs/` & `documentation/`: Additional project documentation (e.g., PDF reports).
- `images/`: Static assets used in documentation.

## Getting Started

To get a local copy up and running, follow these steps.

### Prerequisites

- Android Studio
- JDK 17 or higher

### Installation

1. Clone the repository:
   ```sh
   git clone https://gitlab.com/c.ferrario30/sportrack.git
   ```
2. Open the project in **Android Studio**.
3. The project requires some local properties to compile. Create a `local.properties` file in the root directory of the project and add your API key for the AI services:
   ```properties
   api_key="YOUR_API_KEY_HERE"
   debug_mode=true
   ```
4. This project uses Firebase. You need to add the `google-services.json` file (generated from the Firebase Console) into the `app/` directory to enable Firebase Authentication, Realtime Database, and Analytics.
5. Sync the Gradle project and run the app on an emulator or physical device.
