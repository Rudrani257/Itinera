# Itinera Project Report

## Title
Itinera: Smart Travel. Better Journeys.

## Overview
Itinera is an Android application built in Kotlin using XML layouts in Android Studio. The project demonstrates a complete multi-screen travel planning app while covering all 18 MAD practicals in one project. The app includes splash navigation, user authentication, travel preference collection, dashboard actions, itinerary recommendation simulation, and a budget calculator.

## Objective
The goal of the project is to create a simple and functional Android application that:
- collects user travel preferences
- stores data using SQLite
- recommends travel places based on saved choices
- demonstrates core Android components and UI widgets
- fulfills all mandatory MAD practical concepts in a single app

## Tools And Technologies
- Android Studio
- Kotlin
- XML layouts
- SQLite
- Android SDK
- Material Components

## Module Flow
SplashActivity -> LoginActivity -> SignupActivity -> PreferenceActivity -> DashboardActivity -> ItineraryActivity -> CalculatorActivity

## Main Features
- Splash screen with branding and timed navigation
- Login and signup with SQLite-based credential storage
- Preference form for travel type, food, weather, place type, budget, health constraints, and travel pace
- Dashboard using Fragment and Popup Menu
- Itinerary screen with like/dislike recommendation simulation
- Budget calculator
- Notification support
- Local database support
- Camera intent with runtime permission
- Audio playback
- Text-to-speech
- Dummy service and broadcast receiver
- Sensor-based shake refresh on itinerary screen

## Database Design
The app uses a SQLite helper class named `DatabaseHelper`.

### User Table
- `id`
- `username`
- `password`

### Preferences Table
- `pref_id`
- `pref_username`
- `travel_type`
- `food`
- `weather`
- `place_type`
- `budget`
- `health`
- `pace`

### Itinerary Table
- `itinerary_id`
- `it_username`
- `place_name`
- `category`
- `cost`
- `feedback`

## Recommendation Logic
The itinerary logic is a simple RL-style simulation:
- if the user taps `Like`, the app moves toward similar categories
- if the user taps `Dislike`, the app switches to different categories
- if budget is `Low`, the app prioritizes lower-cost suggestions
- preferences such as place type and travel type influence the first shown options

## Implementation Of 18 MAD Practicals

### 1. Android Basics
Basic Android app structure, activity lifecycle, resources, manifest, and simple comments are included throughout the project.

### 2. Hello World Screen
The splash screen shows “Hello Traveler” as a beginner-friendly introduction.

### 3. Layouts
The project uses multiple layout types:
- `ConstraintLayout` in splash and signup
- `LinearLayout` across most screens
- `GridLayout` in dashboard fragment
- `TableLayout` in calculator

### 4. Notifications
DashboardActivity creates a notification channel and shows a local notification reminder.

### 5. Activity Lifecycle Logs
`BaseActivity` logs `onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, and `onDestroy` using `Log.d`.

### 6. APK Generation
Steps are documented in comments inside the project notes:
- Build > Generate Signed Bundle / APK
- choose APK
- select keystore
- choose release build
- generate APK

### 7. AndroidManifest
The manifest includes:
- all activities
- service
- receiver
- camera permission
- notification permission

### 8. Widgets
Widgets used:
- TextView
- EditText
- Button
- ImageView
- CheckBox
- RadioButton
- Spinner

### 9. Multiple Activities And Intents
All screens are connected using explicit intents.

### 10. Login Page
LoginActivity validates username and password from SQLite.

### 11. Calculator
CalculatorActivity calculates travel expenses using transport, stay, food, and misc costs.

### 12. Layout Variations
A separate landscape layout is provided for the calculator screen.

### 13. Alert Dialog
Logout confirmation is implemented in DashboardActivity.

### 14. Popup Menu
DashboardActivity includes a three-dot popup menu with preferences, notification, and logout.

### 15. Android Components
The project demonstrates:
- Intent
- Fragment
- Service
- BroadcastReceiver
- Camera intent
- Audio playback
- Text-to-Speech
- Sensor

### 16. Camera With Runtime Permission
ItineraryActivity requests camera permission before opening the camera.

### 17. Audio Playback
ItineraryActivity plays a notification sound using MediaPlayer.

### 18. SQLite Database
SQLite is used to store user credentials, travel preferences, and itinerary feedback.

## File Highlights
- `BaseActivity.kt`: lifecycle logs
- `DatabaseHelper.kt`: SQLite operations
- `SplashActivity.kt`: splash flow
- `LoginActivity.kt`: login validation
- `SignupActivity.kt`: user registration
- `PreferenceActivity.kt`: preference form
- `DashboardActivity.kt`: app bar, popup menu, notification
- `DashboardFragment.kt`: dashboard action buttons
- `ItineraryActivity.kt`: recommendations, TTS, audio, camera, sensor
- `CalculatorActivity.kt`: budget calculator
- `TravelBackgroundService.kt`: dummy background service
- `BatteryReceiver.kt`: battery and power event receiver

## Testing Summary
The project was verified with a successful `assembleDebug` build. The app is ready to run from Android Studio using an emulator or physical Android device.

## Conclusion
Itinera successfully combines academic practical requirements with a realistic travel-planning use case. The app is simple, functional, and suitable for demonstration, viva, and submission.

---

# Viva Explanation

## 1. What is Itinera?
Itinera is a travel planning Android application that helps users save preferences, view suggested travel places, and calculate their travel budget.

## 2. Why did you use Kotlin?
Kotlin is modern, concise, safer than Java, and officially recommended for Android development.

## 3. Why did you use XML instead of Jetpack Compose?
The requirement was XML-based UI, and XML is also important for understanding traditional Android layouts in MAD practicals.

## 4. Why is SQLite used?
SQLite is lightweight, built into Android, and ideal for storing small local data such as users and preferences.

## 5. How does login work?
The app stores user credentials in the SQLite `users` table. During login, the entered username and password are matched with the database.

## 6. How are preferences stored?
PreferenceActivity collects user travel choices and stores them in the SQLite `preferences` table.

## 7. What is the use of the dashboard fragment?
The fragment demonstrates modular UI design and allows dashboard actions like planning trips and opening the calculator.

## 8. How does itinerary recommendation work?
The app uses preference-based filtering and a simple feedback simulation:
- like keeps similar categories
- dislike changes the category
- low budget filters cheaper options

## 9. Which Android components are used?
Activities, intents, fragment, service, broadcast receiver, notifications, SQLite, camera intent, sensor handling, audio playback, and text-to-speech.

## 10. Why did you create BaseActivity?
BaseActivity reduces duplicate code and provides lifecycle logging for all screens.

## 11. What is the purpose of the service?
The service is a dummy background service used to demonstrate Android Service practical implementation.

## 12. What does the broadcast receiver do?
It listens for battery-low and power-connected events and shows a toast message.

## 13. How is runtime permission handled?
Before opening the camera, the app checks whether camera permission is granted. If not, it requests permission at runtime.

## 14. Why is MediaPlayer used?
MediaPlayer is used to demonstrate audio playback by playing a system notification sound.

## 15. Why is Text-to-Speech included?
It improves usability by reading itinerary text aloud and also demonstrates an additional Android component.

## 16. What is the use of the sensor in this project?
The accelerometer detects a shake gesture and refreshes itinerary suggestions.

## 17. What practical UI concepts are shown?
Card-based design, multiple layout types, spacing, themed colors, navigation flow, and landscape layout variation.

## 18. What improvements can be added later?
- real destination API integration
- map integration
- hotel and transport booking
- cloud login
- profile image upload
- stronger recommendation engine

## 19. What is the main learning outcome of this project?
The project teaches Android UI design, SQLite storage, navigation, permissions, components, and complete application structuring in Kotlin.

## 20. Final Viva Closing Line
This project is a complete Android MAD practical application that demonstrates both academic concepts and a useful real-world travel planning workflow.
