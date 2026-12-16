 <div align="center">

# 📚 StudyPlanner

**Plan smarter. Study better.**

An Android study management application built with Java and XML, designed to help students organize tasks, manage study sessions, and maintain personal study notes.

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/language-Java-ED8B00?logo=openjdk&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-blue)
![Target SDK](https://img.shields.io/badge/targetSdk-37-blue)
![Database](https://img.shields.io/badge/database-SQLite-003B57?logo=sqlite&logoColor=white)

[Features](#-features) · [Quick Start](#-quick-start) · [App Flow](#-application-flow) · [Project Structure](#-project-structure)

</div>

---

## ✨ Features

### Authentication & User Management

| Feature | Description |
|---|---|
| Welcome Screen | Introduction with Get Started navigation |
| Registration | Account creation with input validation |
| Login | Authentication using locally stored credentials |
| Password Recovery | Forgot and reset password functionality |
| Dashboard | Central screen with study module navigation |
| Profile | View profile information and logout |

### Assignment 3 – Data Management & Navigation

| Feature | Implementation |
|---|---|
| Custom Adapters | TaskAdapter, NoteAdapter, SessionAdapter |
| SQLite Integration | Separate databases for tasks, notes, and study sessions |
| Task Management | Add, view, edit, delete and update task status |
| Notes Management | Create, view, edit, copy and delete notes |
| Study Schedule | Add, view, edit and delete study sessions |
| Options Menu | About, Refresh Tasks and Logout |
| Context Menu | Item-specific actions for tasks, notes and sessions |
| Popup Menu | Additional item management options |
| Tab Navigation | All Tasks, Pending and Completed |
| Navigation Drawer | Home, My Tasks, My Profile, About and Logout |
| Data Display | ListView with custom adapters and XML item layouts |

## 🗄️ Data Source Integration

StudyPlanner uses SQLite as its local database solution to store and retrieve application data.

| Database Helper | Responsibility |
|---|---|
| `TaskDatabaseHelper` | Task records and completion status |
| `NotesDatabaseHelper` | Notes and their content |
| `ScheduleDatabaseHelper` | Study session records |

The application supports CRUD operations (Create, Read, Update and Delete) for its data management modules.

Data is retrieved from SQLite and displayed through custom ArrayAdapter implementations.

No external backend or cloud database is required.

## 🚀 Quick Start

**Requirements:**
- Android Studio
- Android SDK 24 or higher
- Android emulator or physical Android device
- Java and Gradle support

### Installation

```bash
# 1. Clone the repository
git clone <your-repository-url>

# 2. Open the project directory
cd StudyPlanner

# 3. Build the application
./gradlew assembleDebug

# 4. Install on a connected device
./gradlew installDebug
```

Alternatively, open the `StudyPlanner` project in Android Studio, allow Gradle synchronization to complete, and click **Run ▶**.

### Try the Application

1. Open StudyPlanner and tap Get Started.
2. Register a new account.
3. Log in and explore the Dashboard.
4. Open My Tasks to create and manage study tasks.
5. Use tabs to filter All Tasks, Pending and Completed tasks.
6. Open the item menus to manage individual records.
7. Explore My Notes and Study Schedule.
8. Use the Navigation Drawer to move between application sections.

## 🧭 Application Flow

```text
MainActivity (Welcome)
    |
    └── LoginActivity
          |
          ├── RegisterActivity
          |
          ├── ForgotPasswordActivity
          |       └── ResetPasswordActivity
          |
          └── DashboardActivity
                  |
                  ├── MyTasksActivity
                  |      ├── TaskAdapter
                  |      ├── SQLite Database
                  |      └── All / Pending / Completed Tabs
                  |
                  ├── NotesActivity
                  |      ├── NoteAdapter
                  |      └── SQLite Database
                  |
                  ├── ScheduleActivity
                  |      ├── SessionAdapter
                  |      └── SQLite Database
                  |
                  ├── ProgressActivity
                  |
                  └── ProfileActivity
```

## 🧩 Menus & Navigation

**Options Menu**
- About
- Refresh Tasks
- Logout

**Context Menus**
- Tasks: Mark as Completed and Delete Task.
- Notes: Copy Note and Delete Note.
- Sessions: Edit Session and Delete Session.

**Popup Menus**
- Tasks: View Details, Mark as Completed, Edit Task and Delete Task.
- Notes: Additional note actions.
- Sessions: Additional session actions.

**Tab Navigation**

The My Tasks screen provides three tabs:
- All Tasks
- Pending
- Completed

**Navigation Drawer**

Provides navigation to:
- Home
- My Tasks
- My Profile
- About
- Logout

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java | Application development |
| XML | User interface design |
| Android Studio | Development environment |
| SQLite | Local data storage |
| ListView | Displaying application records |
| ArrayAdapter | Custom data adapters |
| Material Components | Tabs and UI components |
| Navigation Drawer | Application section navigation |
| Gradle | Project build system |
| SharedPreferences | Local user credential storage |

**Package:** `com.example.studyplanner`

## 📁 Project Structure

```text
StudyPlanner/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/studyplanner/
│           │   ├── MainActivity.java
│           │   ├── LoginActivity.java
│           │   ├── RegisterActivity.java
│           │   ├── ForgotPasswordActivity.java
│           │   ├── ResetPasswordActivity.java
│           │   ├── DashboardActivity.java
│           │   ├── ProfileActivity.java
│           │   ├── MyTasksActivity.java
│           │   ├── NotesActivity.java
│           │   ├── ScheduleActivity.java
│           │   ├── ProgressActivity.java
│           │   ├── Task.java
│           │   ├── TaskAdapter.java
│           │   ├── TaskDatabaseHelper.java
│           │   ├── Note.java
│           │   ├── NoteAdapter.java
│           │   ├── NotesDatabaseHelper.java
│           │   ├── StudySession.java
│           │   ├── SessionAdapter.java
│           │   └── ScheduleDatabaseHelper.java
│           │
│           ├── res/
│           │   ├── layout/
│           │   ├── drawable/
│           │   ├── menu/
│           │   └── values/
│           │
│           └── AndroidManifest.xml
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
└── README.md
```

## ⚠️ Known Limitations

- Application data is stored locally using SQLite; there is no cloud synchronization.
- User credentials are stored locally using SharedPreferences.
- Passwords are stored in plain text in the current prototype and should be securely hashed for production use.
- Password recovery does not include email or OTP verification.
- User login sessions are not persisted between application launches.
- Progress tracking is currently a separate application module and does not provide the same SQLite-backed CRUD functionality as Tasks, Notes and Schedule.

## 📄 License

No license specified yet. Add a license before distributing the project.

---

<div align="center">

### 🎯 Small steps every day lead to big results.

**StudyPlanner – Organize your learning, one session at a time.**

If you find this project useful, give it a ⭐

</div>
