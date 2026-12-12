# PulseChat

PulseChat is an Android real-time one-on-one messaging application built with Java and Firebase. Users can create an account, customize their profile, browse registered contacts, and exchange messages instantly.

## Project Overview

PulseChat provides a clean, lightweight mobile chat experience. It uses Firebase Authentication for user accounts, Firebase Realtime Database for contact discovery and live message synchronization, and Firebase Cloud Storage for profile avatars.

## Problem Statement

Many messaging demos tightly couple UI activities to raw database paths, duplicate list entries on data updates, or store sensitive fields such as plaintext passwords in the database. PulseChat solves this by organizing the app into clear layers (`model`, `data`, `util`, and `ui`) while keeping real-time chat fast and easy to follow.

## Objectives

- Provide secure email/password registration and sign-in via Firebase Authentication.
- Display a live, deduplicated list of other registered users.
- Support real-time one-on-one text messaging with message timestamps and per-user message deletion.
- Allow users to update their display name, status text, and profile photo without overwriting unrelated account fields.
- Keep the codebase modular, readable, and easy to maintain.

## Technologies Used

- **Language:** Java (Java 8 compatibility)
- **Platform:** Android (minSdk 21, targetSdk 33)
- **UI & Components:** AndroidX AppCompat, Material Components, ConstraintLayout, RecyclerView, CardView
- **Backend Services:** Firebase Authentication, Firebase Realtime Database, Firebase Cloud Storage
- **Third-Party Libraries:**
  - [Picasso](https://square.github.io/picasso/) (image loading and caching)
  - [CircleImageView](https://github.com/hdodenhof/CircleImageView) (circular profile avatars)
  - [SDP Android](https://github.com/intuit/sdp) (scalable density-independent dimensions)

## Features

- **Splash Routing:** Animated launch screen that routes signed-in users straight to the contacts list or to the login screen.
- **Account Authentication:** Email/password sign-in and registration with input validation and optional profile avatar upload.
- **Live Contacts List:** Displays registered users (excluding the current user) with their avatar and status text.
- **Real-Time 1-on-1 Chat:** Instant message delivery using dual-room storage (`<senderUid>_<peerUid>` and `<peerUid>_<senderUid>`), formatted timestamps, and long-press message deletion.
- **Profile Settings:** Edit display name, status message, and avatar image with partial database updates.
- **Sign-Out Confirmation:** Confirmation dialog before ending the Firebase session.

## Architecture and Working Flow

```text
com.pulsechat.app
├── data/
│   └── FirebaseRepository.java      # Centralizes Firebase Auth, DB, Storage, and room IDs
├── model/
│   ├── UserProfile.java             # Public user profile model (no password stored in DB)
│   └── ChatMessage.java             # Chat message model with messageId and timestamp
├── util/
│   ├── ValidationUtils.java         # Email, password, and non-empty text validation
│   └── TimeUtils.java               # Message timestamp formatting
└── ui/
    ├── auth/                        # SplashActivity, LoginActivity, RegisterActivity
    ├── main/                        # HomeActivity, ContactAdapter
    ├── chat/                        # ChatActivity, MessageAdapter
    └── settings/                    # ProfileSettingsActivity
```

### Execution Flow

1. `SplashActivity` plays the intro animation and checks `FirebaseRepository.getCurrentUser()`.
2. Unauthenticated users go to `LoginActivity` (or `RegisterActivity` to create an account and optionally upload an avatar to `avatars/<uid>`).
3. Authenticated users land on `HomeActivity`, which listens to `/users` in Realtime Database and renders all other users via `ContactAdapter`.
4. Tapping a contact opens `ChatActivity`, which subscribes to `/chats/<currentUid>_<peerUid>/messages` and writes new messages to both the sender's and receiver's room nodes.
5. Tapping the settings icon opens `ProfileSettingsActivity`, which updates `displayName`, `statusText`, and `avatarUrl` in `/users/<uid>`.

## Installation Instructions

1. **Prerequisites:**
   - Android Studio (Flamingo or newer recommended) with Android SDK 33 installed.
   - JDK 11 or JDK 17 configured in Android Studio Gradle settings.
2. **Firebase Setup:**
   - Create a project in the [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app with package name `com.pulsechat.app`.
   - Download `google-services.json` and place it in `PulseChat/app/google-services.json` (see `app/google-services.json.template` for reference).
   - Enable **Email/Password** under **Authentication > Sign-in method**.
   - Create a **Realtime Database** and **Cloud Storage** bucket with appropriate security rules.
3. **Open the Project:**
   - Open `c:\Users\LENOVO\Downloads\PulseChat` in Android Studio and let Gradle sync.

## Execution Instructions

- **Using Android Studio:** Select an Android emulator or connected physical device and click **Run (`app`)**.
- **Using Gradle CLI (with Android SDK & JDK 11/17 configured):**
  ```bash
  ./gradlew test
  ./gradlew assembleDebug
  ```
