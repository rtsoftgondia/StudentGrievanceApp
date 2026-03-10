# Student Grievance & Suggestions App — Setup Guide

## Prerequisites
- Android Studio Panda 1 (2024.2.1)
- JDK 17
- Firebase account (free tier is enough)

---

## Step 1: Open Project in Android Studio
1. Open Android Studio → **File → Open**
2. Select the `StudentGrievanceApp` folder
3. Wait for Gradle sync to complete

---

## Step 2: Create Firebase Project
1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Click **Add Project** → Name it `StudentGrievanceApp`
3. Disable Google Analytics (optional) → **Create Project**

---

## Step 3: Add Android App to Firebase
1. In Firebase Console → click the **Android icon** (</> or Android logo)
2. Enter Package name: `com.gpgondia.studentgrievance`
3. App nickname: `Student Grievance App`
4. Click **Register App**
5. **Download `google-services.json`**
6. Place it in: `app/google-services.json`
   (This file goes inside the `app/` folder, same level as `app/build.gradle`)

---

## Step 4: Enable Firebase Authentication
1. Firebase Console → **Authentication** → **Get Started**
2. Under **Sign-in method** tab → Enable **Email/Password**
3. Click **Save**

---

## Step 5: Set Up Firebase Realtime Database
1. Firebase Console → **Realtime Database** → **Create Database**
2. Choose your region (e.g., `asia-south1` for India)
3. Start in **Test mode** (you'll update rules next)
4. Copy the contents of `firebase_database_rules.json` into the **Rules** tab
5. Click **Publish**

---

## Step 6: Set Up Firebase Cloud Messaging (FCM)
1. Firebase Console → **Project Settings** → **Cloud Messaging**
2. No extra setup needed — FCM is enabled by default

---

## Step 7: Create Admin User Manually
After running the app and registering a student account:
1. Go to **Firebase Realtime Database**
2. Navigate to `users → {uid}`
3. Change the `role` field from `"student"` to `"admin"`
4. That account now has admin access

---

## Step 8: Build & Run
1. Connect an Android device (Android 7.0+) or use an emulator
2. In Android Studio → **Run → Run 'app'**
3. The app should build and launch

---

## Project Structure
```
StudentGrievanceApp/
├── app/
│   ├── google-services.json        ← PUT THIS FILE HERE (from Firebase)
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/gpgondia/studentgrievance/
│       │   ├── MyApplication.java
│       │   ├── activities/
│       │   │   ├── SplashActivity.java
│       │   │   ├── LoginActivity.java
│       │   │   ├── RegisterActivity.java
│       │   │   ├── StudentDashboardActivity.java
│       │   │   ├── SubmitSuggestionActivity.java
│       │   │   ├── MySubmissionsActivity.java
│       │   │   ├── SuggestionDetailActivity.java
│       │   │   ├── AdminDashboardActivity.java
│       │   │   └── AdminSuggestionDetailActivity.java
│       │   ├── adapters/
│       │   │   └── SuggestionAdapter.java
│       │   ├── models/
│       │   │   ├── User.java
│       │   │   └── Suggestion.java
│       │   └── utils/
│       │       ├── DateUtils.java
│       │       ├── NotificationUtils.java
│       │       └── MyFirebaseMessagingService.java
│       └── res/
│           ├── layout/             ← All XML layouts
│           ├── drawable/           ← Icons and shapes
│           ├── values/             ← strings, colors, themes
│           └── menu/               ← Toolbar menus
├── build.gradle
├── settings.gradle
├── gradle.properties
└── firebase_database_rules.json    ← Paste these into Firebase Rules tab
```

---

## Suggestion Status Flow
```
SUBMITTED → PENDING → REVIEWED → ACCEPTED
                              ↘ REJECTED
```

## Troubleshooting

| Issue | Fix |
|---|---|
| Gradle sync fails | Check JDK is set to 17: File → Project Structure → SDK Location |
| `google-services.json` not found | Ensure file is in `app/` folder |
| Firebase auth fails | Check Email/Password is enabled in Firebase Console |
| App crashes on launch | Check Logcat for errors; ensure internet permission is in Manifest |
| Admin role not working | Manually set `role: "admin"` in Realtime Database for that user's UID |
