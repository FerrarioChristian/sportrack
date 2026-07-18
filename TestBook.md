# SporTrack - Manual TestBook

This document contains manual test cases to ensure that all core functionalities (especially the recently developed features) of the SporTrack app work correctly and without regressions.

---

## 1. Module: AI Diet Generation
**Objective:** Verify that the generation of AI-based meal plans is smooth and successfully navigates to the correct detailed page.

### TC-1.1: Generate a new plan
1. Go to the **Diet History** section.
2. Click the `+` FAB to create a new plan. You will be routed to `AiChatFragment`.
3. Set the parameters:
   - Select a goal from the dropdown menu.
   - Use the slider to set the Calories (ensure the value turns red and disables the button if calories are out of an acceptable range, if applicable).
   - Select any allergies or preferences.
4. Click the **"Generate Plan"** button.
5. **Expected Result:**
   - The loading overlay (spinner) appears.
   - No raw JSON code is displayed on the screen during generation.
   - Upon completion, the app automatically navigates to the detailed view of the generated plan (`DietDetailFragment`), showing macros and foods properly formatted.

### TC-1.2: AI Feedback Validation
1. From a diet's detailed page (`DietDetailFragment`), scroll down to the Feedback card.
2. Click "Submit" without providing a star rating.
   - **Expected Result:** A Toast prompts you to provide a rating.
3. Enter a 1 to 5 star rating and an optional comment, then tap "Submit".
   - **Expected Result:** A thank-you Toast appears, the feedback is successfully saved, and the feedback card disappears from the UI.

---

## 2. Module: AI Plans Export & Import (Sharing)
**Objective:** Test the reliability of the JSON data saving and retrieval system.

### TC-2.1: Export and Save to Device
1. Open any AI Diet plan (newly generated or from history).
2. Click on the **Share** icon (bottom right corner).
3. From the dialog menu, select **"Save to Device"**.
4. Choose a folder on your device (e.g., "Downloads") and confirm the save operation.
5. **Expected Result:** The file is saved as `diet_plan_GOAL_NAME.json`. No crashes occur.

### TC-2.2: Export via Native Sharing (Share via App)
1. Click the **Share** icon and select **"Share via App"** from the dialog.
2. **Expected Result:** The native Android share sheet opens. You can select WhatsApp, Telegram, or other apps and successfully send the attached JSON file (which contains macros and food lists stripped of personal user data).

### TC-2.3: Import a plan from the File System
1. Go to **Diet History**.
2. Click on the new **Import** FAB (download arrow icon).
3. The system file picker will open: navigate to the exported file from TC-2.1 and select it.
4. **Expected Result:** A Toast confirms the action ("Plan imported successfully!"). The history list immediately updates to include the newly imported plan, which is clickable and fully readable.

---

## 3. Module: Settings & Persistence
**Objective:** Verify that toggles and saved preferences persist across app restarts.

### TC-3.1: Daily and Goal Notifications Toggles
1. Navigate to the **Settings** tab.
2. Tap directly on the notification option labels or use the switches on the right to toggle:
   - Daily Notifications (Workout/Meals)
   - 90-Day Goal Notifications
3. **Expected Result:** The switches toggle seamlessly without crashing the app. The Android `WorkManager` schedules or cancels background tasks accordingly.

### TC-3.2: Theme (Dark/Light) and Language Switch
1. From **Settings**, toggle the theme from Light to Dark (or vice-versa).
2. **Expected Result:** The theme applies immediately and the Activity smoothly recreates itself. (The previous `IllegalArgumentException` bug must not occur).
3. Change the application language.
4. **Expected Result:** App strings update instantly (e.g., changing from Italian to English).

### TC-3.3: Persistence upon Cold Boot
1. Ensure Dark Mode is enabled and Daily Notifications are disabled in Settings.
2. Force close the app (Kill it from the multitasking menu).
3. Re-open the app.
4. **Expected Result:** The app starts in Dark Mode and, when navigating to Settings, the Daily Notifications switch remains "Off".

---

## 4. Module: Navigation & Deep Links
**Objective:** Verify that native Deep Links prevent navigation crashes between different NavGraphs.

### TC-4.1: Navigation from Settings to other sections
1. Go to Settings (`SettingsFragment`).
2. Trigger navigation (via UI buttons or dismissing the view) towards the initial interview view or summary page.
3. **Expected Result:** The app navigates smoothly utilizing the `sportrack://interview` deep link or standard back-stack pop, entirely bypassing previous `NavController` crashes.

---

## 5. Module: User Authentication
**Objective:** Verify that users can securely sign up, log in, and log out using Firebase Authentication.

### TC-5.1: Email/Password Registration
1. Open the app and navigate to the Sign-Up screen.
2. Enter a valid email and a strong password.
3. Tap "Sign Up".
4. **Expected Result:** The account is created, and the user is redirected to the main dashboard.

### TC-5.2: Login and Logout
1. Log out from the current session via the app settings/profile menu.
2. Navigate to the Login screen.
3. Enter valid credentials and tap "Log In".
4. **Expected Result:** The app logs the user in and shows user-specific data.
5. Tap "Log Out" again to ensure the session is properly terminated.

---

## 6. Module: Workout Plan Management & Exercise Library
**Objective:** Verify that users can create, edit, and organize training schedules and exercises.

### TC-6.1: Create a Workout Plan
1. Navigate to the Workout/Schedule section.
2. Tap the button to create a new workout plan.
3. Enter a name and set the difficulty level or days per week.
4. **Expected Result:** The workout plan is successfully created and appears in the list.

### TC-6.2: Add Exercises to a Workout
1. Open an existing Workout Plan.
2. Search for an exercise from the Exercise Library and add it to a specific day.
3. Adjust sets, reps, and weights.
4. **Expected Result:** The exercise is correctly added to the plan and the details are saved securely.

---

## 7. Module: Nutrition & Diet Management
**Objective:** Verify manual entry and tracking of nutritional plans (apart from AI generation).

### TC-7.1: Add Custom Meal
1. Navigate to the Nutrition section.
2. Select a day and tap to add a custom meal.
3. Search for a food item in the local or remote database, or add a custom food item with its macros (Proteins, Fats, Carbs, Calories).
4. **Expected Result:** The food is added to the daily intake, and the total daily macros/calories progress bar updates correctly.

---

## 8. Module: Cloud Sync
**Objective:** Verify that data is synchronized correctly across devices using Firebase Realtime Database.

### TC-8.1: Real-time Data Synchronization
1. Log in with the same account on two different devices (or an emulator and a physical device).
2. Create a new workout plan or log a meal on Device A.
3. **Expected Result:** The changes should be reflected almost instantly on Device B without requiring a manual refresh or app restart.

---

> [!IMPORTANT]  
> During every manual test, keep an eye on the Android Studio logs (Logcat). If you spot any `NullPointerException` (e.g., related to bindings in `onDestroyView`), or unhandled exceptions (e.g., corrupted JSON during import), take note of the exact reproduction steps.
