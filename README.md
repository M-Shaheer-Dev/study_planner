<div align="center">

# 📚 Study Planner

**Your study companion: organize your learning, one session at a time.**

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/language-Java-ED8B00?logo=openjdk&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-blue)
![Target SDK](https://img.shields.io/badge/targetSdk-37-blue)
![Status](https://img.shields.io/badge/status-in%20development-orange)

[Features](#-features) · [Quick Start](#-quick-start) · [App Flow](#-app-flow) · [Structure](#-project-structure) · [Roadmap](#-roadmap) · [Contributing](#-contributing)

</div>

---

## ✨ Features

| | Feature | Status |
|---|---------|:------:|
| 👋 | Welcome screen with "Get Started" | ✅ |
| 📝 | Registration with input validation | ✅ |
| 🔐 | Login with locally saved credentials | ✅ |
| 🔁 | Forgot and reset password | ✅ |
| 🏠 | Dashboard with study module cards | ✅ |
| 👤 | Profile screen with logout | ✅ |
| 🌙 | Light and dark theme resources | ✅ |
| ✅ | Task management | 🚧 UI only |
| 📅 | Study schedule | 🚧 UI only |
| 🗒️ | Notes | 🚧 UI only |
| 📊 | Progress tracking | 🚧 UI only |

## 🚀 Quick Start

**You need:** the latest Android Studio, plus an emulator or device running Android 7.0 (API 24) or higher.

```bash
# 1. Get the project
git clone <your-repo-url>
cd StudyPlanner

# 2. Build a debug APK
./gradlew assembleDebug

# 3. Or install straight onto a connected device or emulator
./gradlew installDebug
```

Or open the `StudyPlanner` folder in Android Studio, wait for Gradle sync, and press **Run ▶**.

### 🧪 Try it in 60 seconds

1. Tap **Get Started** on the welcome screen.
2. Tap **Register** and create an account (password needs at least 6 characters).
3. Log in with the same credentials and explore the **Dashboard**.
4. Open **My Profile** to see your details, then **Logout**.
5. Test recovery: **Forgot Password?** → enter your email → set a new password → log in again.

## 🗺️ App Flow

```
MainActivity (Welcome)
   └─ LoginActivity ──► DashboardActivity ──► ProfileActivity ──► Logout ──► LoginActivity
        ├─ RegisterActivity
        └─ ForgotPasswordActivity ──► ResetPasswordActivity
```

## 🛠️ Tech Stack

| | |
|---|---|
| **Language** | Java 11 |
| **Build** | Gradle (Kotlin DSL) |
| **SDK** | min 24 · target/compile 37 |
| **UI** | AppCompat, Material Components, ConstraintLayout |
| **Storage** | `SharedPreferences` (`UserData`) |
| **Package** | `com.example.studyplanner` |

## 📁 Project Structure

<details>
<summary><b>Click to expand</b></summary>

```
app/src/main/
├── java/com/example/studyplanner/
│   ├── MainActivity.java            # Welcome screen
│   ├── LoginActivity.java
│   ├── RegisterActivity.java
│   ├── ForgotPasswordActivity.java
│   ├── ResetPasswordActivity.java
│   ├── DashboardActivity.java
│   └── ProfileActivity.java
├── res/
│   ├── layout/                      # One XML layout per activity
│   ├── drawable/                    # Backgrounds and launcher assets
│   └── values, values-night/        # Strings, colors, themes
└── AndroidManifest.xml
```

</details>

## ⚠️ Known Limitations

<details>
<summary><b>Click to expand</b></summary>

- Only one account is supported; registering again overwrites the saved user.
- Passwords are stored in plain text in `SharedPreferences`. This is fine for a prototype but not for production.
- Password reset only checks that the email is registered. There is no email or OTP verification.
- The login session isn't persisted, so users log in again on each launch.
- Dashboard modules (Tasks, Schedule, Notes, Progress) have no functionality yet.

</details>

## 🤝 Contributing

Contributions are welcome!

1. Fork the repository
2. Create a branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "Add your feature"`
4. Push and open a Pull Request

Found a bug or have an idea? Open an issue.

## 📄 License

No license specified yet. Add one (for example MIT) before distributing.

---

<div align="center">

### 🎯 Small steps every day lead to big results.

If this project helps you, give it a ⭐ and happy studying! 📖

</div>
