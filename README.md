# Brick Blast

**Brick Blast** is a block-puzzle brain-training game for Android. You drag blocks onto an 8×8 board and fill full rows or columns to clear them. Clearing several lines at once gives a **combo**, and clearing on moves in a row builds a **streak**. Players can save their matches, track progress in their match history, and compete on a live online leaderboard.

> CS02310 – Mobile Application Development · Semester Project

## Team

| Name | SAP ID |
|------|--------|
| Muhammad Faaiz | 70145565 |
| Wasif Ul Rahman | 70146971 |

## Screenshots

| Splash | Login | Sign Up | Home |
|---|---|---|---|
| ![](docs/screenshots/01_splash.png) | ![](docs/screenshots/02_login.png) | ![](docs/screenshots/03_signup.png) | ![](docs/screenshots/04_home.png) |

| Game | How to play | Match history | Leaderboard |
|---|---|---|---|
| ![](docs/screenshots/05_game.png) | ![](docs/screenshots/06_how_to_play.png) | ![](docs/screenshots/07_history_empty.png) | ![](docs/screenshots/08_leaderboard.png) |

| Profile | Settings | Feedback |
|---|---|---|
| ![](docs/screenshots/09_profile.png) | ![](docs/screenshots/10_settings.png) | ![](docs/screenshots/11_feedback.png) |

## Main features

- **Game:** smooth drag with a ghost preview, highlighting of the lines that will clear, and 35+ block shapes.
- **Scoring:**
  - 1 point per square placed
  - combos: 10 × N × N points for N lines cleared in one move
  - streaks of up to ×5 for clears on moves in a row
  - a +100 bonus for a perfect clear (empty board)
- **Feedback effects:** animations, sound effects and vibration, with on/off switches saved in SharedPreferences.
- **Accounts:** Sign Up and Login with Firebase Authentication, input validation, forgot password, logout, and delete account.
- **Match history (main CRUD, Room/SQLite):**
  - Create: save a match from the Game Over screen.
  - Read: view matches in a list.
  - Update: edit a match's title and note.
  - Delete: remove a match after a confirmation dialog.
  - Search by title, sort by newest or top score, and an empty-list message.
- **Live leaderboard (Firestore):** the top 20 players by best score, which updates instantly with `addSnapshotListener`.
- **Profile (Firestore CRUD):** profile created on sign-up, shown live, nickname editable, and deletable.
- **Feedback (Realtime Database):** a star rating and message saved under `feedback/`.
- **Themes:** 4 colour themes chosen in Settings and saved in SharedPreferences:
  - **Night** (default): dark olive
  - **Olive**: light cream with olive green
  - **Sage**: cool, misty green
  - **Sand**: warm beige with terracotta
- **Design:**
  - minimal Material 3 look with the bundled **Poppins** font
  - Material vector icons
  - custom adaptive launcher icon
  - wave header on the login and sign-up screens

## Tools and database

- Android Studio, Java, minSdk 24 / targetSdk 35, View Binding
- **Room (SQLite):** match history, the main CRUD
- **Firebase:**
  - Authentication (email/password)
  - Cloud Firestore (user profiles and leaderboard)
  - Realtime Database (feedback)
- **Glide:** loads online avatar images (DiceBear)
- **Material Components:** BottomNavigationView, CardView, TextInputLayout, Chips, dialogs
- **JUnit:** unit tests for the game logic (`app/src/test/.../GameLogicTest.java`)

## Lab coverage (Lab 1 to Lab 12)

| Lab | Topic | Where it is used in the app |
|---|---|---|
| 1 & 2 | Java OOP | Model classes with constructors, getters and setters: `Block`, `Match`, `UserProfile`, `Feedback`, `MoveResult`. `ArrayList` holds all shapes (`Block.SHAPES`) and `HashMap` holds the feedback data (`Feedback.toMap()`). `try-catch` wraps the Room database calls (`MatchRepository`) and the network write (`FeedbackActivity`). |
| 3 | First app, layouts, findViewById | XML layouts with TextView, EditText and Button. `findViewById` + `setOnClickListener` are used in `SplashActivity`, `HomeFragment`, `GameOverActivity` and `InstructionsActivity`. Toasts appear after every action. |
| 4 | ImageView, Intent, Lifecycle, Wave UI | `BaseActivity.onResume()` redraws a screen when the theme was changed. Local logo image (`ic_logo`) and an online avatar loaded with **Glide** (`ProfileFragment`, `LeaderboardAdapter`). Intents handle navigation, with back buttons. `onResume` refreshes the history list, best score and match details. A wave background (`bg_wave`) is on the Login and Sign Up screens. |
| 5 | Splash, App icon, Intent data, SignUp & SignIn | Animated `SplashActivity` and a custom adaptive `ic_launcher`. `SignUpActivity` and `LoginActivity` validate input. The nickname is sent with `putExtra()` and read in `MainActivity` with `getStringExtra()`. |
| 6 | Bottom Navigation & Fragments | `BottomNavigationView` with vector icons loads 4 fragments (Home, History, Leaderboard, Profile) through the `FragmentManager` (`MainActivity`). |
| 7 | RecyclerView & ScrollView | `HistoryFragment` and `LeaderboardFragment` use a RecyclerView (model, Adapter, ViewHolder) with item clicks and `MaterialCardView` items. The forms and detail screens use a ScrollView. |
| 8 | Intent data passing & SharedPreferences | The selected match id goes to `MatchDetailActivity` and `EditMatchActivity` through an Intent. SharedPreferences store the session (`SessionManager`), sound, vibration and colour theme settings (`SettingsManager`) and the high score (`ScoreManager`). |
| 9 | Firebase Realtime Database | Gradle setup, `google-services.json` and the INTERNET permission. `FeedbackActivity` writes to `feedback/` with `push().setValue()`. |
| 10 | Firestore setup & data | The nickname from the EditText is saved to Firestore `users/{uid}` and read back on the Profile screen. `addSnapshotListener` gives live updates on the Leaderboard and Profile screens. |
| 11 | Firebase Authentication | Register and login with email and password. `SplashActivity` checks `getCurrentUser()` at app start. Logout is on the Profile screen, and profile data is stored in Firestore. |
| 12 | Firestore CRUD | `UserRepository` covers create (sign up), read (profile and leaderboard), update (edit nickname and score after each game) and delete (delete account, after an AlertDialog). The query is `orderBy("bestScore", DESC).limit(20)`. |

## Project structure

```
app/src/main/java/com/example/brickblast/
├── model/      Block, Match (Room entity), MoveResult, UserProfile, Feedback
├── game/       GameLogic (rules + scoring), BoardView & BlockView (custom drawing), BlockPainter, BlockColors
├── data/       AppDatabase, MatchDao, MatchRepository (Room) · UserRepository (Firestore)
├── utils/      ScoreManager, SettingsManager, SessionManager (SharedPreferences), SoundManager, VibrationHelper, InsetsHelper
└── ui/
    ├── auth/        SplashActivity, LoginActivity, SignUpActivity
    ├── home/        MainActivity (bottom nav), HomeFragment, InstructionsActivity
    ├── game/        GameActivity, GameOverActivity
    ├── history/     HistoryFragment, MatchAdapter, MatchDetailActivity, EditMatchActivity
    ├── leaderboard/ LeaderboardFragment, LeaderboardAdapter
    └── profile/     ProfileFragment, SettingsActivity, FeedbackActivity
```

## How to run

1. Clone the repo and open the folder in **Android Studio**.
2. Wait for Gradle sync to finish. `app/google-services.json` is already included.
3. Press **Run** on an emulator or a phone (Android 7.0+).
4. Sign up with any email and a password of at least 6 characters, then press **Play**.

Run the unit tests with `./gradlew testDebugUnitTest`.

## Credits

- Font: [Poppins](https://fonts.google.com/specimen/Poppins) (SIL Open Font License)
- Icons: Material Design icons
- Avatars: [DiceBear](https://www.dicebear.com/) "bottts" style
