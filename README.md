# 💊 mydose

An **Android-only**, **offline** app to track your daily supplement and medication doses, review history and statistics, and get local reminders when it's time to take them. No accounts, no APIs, no analytics — all data stays on your device.

## 🚀 The Path Forward
Due to the evolving complexities of Google Play's policies, I have decided to take a different path for **mydose**. Instead of a traditional closed-source Play Store release, I am opening the project to the developer community. My goal is to foster collaboration, allowing developers to contribute their expertise to create a better, more robust app that anyone can easily build and install on their Android devices.

---

## ✅ Features

* 💊 **Log doses** – Record supplement or medication name, amount, unit, time, and optional notes
* 📅 **Today-focused home** – Defaults to today's doses, with optional single-day or date-range filtering
* ⚡ **Quick-log bubbles** – Tap shortcuts for frequent supplements; customize your own in Settings
* 📋 **Dose history** – Browse, edit, and remove past entries on a dedicated History screen
* 📊 **Statistics** – Averaged consumption metrics across daily, weekly, monthly, and yearly periods
* 🔔 **Dose reminders** – Scheduled local notifications with snooze (15 min) and quick "Log dose" actions; Reminder Health card shows notification and exact-alarm status
* 💾 **Backup & restore** – Export and import doses, reminders, and custom quick-log bubbles as versioned JSON (import replaces existing data after confirmation)
* 🌓 **Light and dark theme** – Sage green Material 3 UI that follows your system theme

---

## 🛠️ Installation & Contribution

## 🧰 Requirements

* Android Studio (Ladybug or newer)
* JDK 17
* Android SDK (via Android Studio or CLI tools)
* Android device or emulator (API 26+)

> **Note:** This project targets **Android only**. It is fully offline with no backend. Web, iOS, and desktop platforms are not maintained.

---

## ⚙️ Setup

1. Install [Android Studio](https://developer.android.com/studio) with the Android SDK.

2. Clone the repository:

   ```bash
   git clone https://github.com/ralvanos/mydose.git
   cd mydose
   ```

3. Open the project in Android Studio and let Gradle sync.

4. Build a debug APK:

   ```bash
   ./gradlew assembleDebug
   ```

   Windows: `gradlew.bat assembleDebug`

   Debug APK output: `app/build/outputs/apk/debug/`

5. Release build (R8 minification enabled):

   ```bash
   ./gradlew assembleRelease
   ```

   Release APK output: `app/build/outputs/apk/release/`

**CI**: GitHub Actions runs `assembleDebug`, lint, and unit tests on push/PR. Dependabot opens weekly Gradle dependency update PRs.

## 📂 Project Structure

* `app/src/main/java/.../MainActivity.kt` – App entry point and navigation
* `app/src/main/java/.../ui/screens/` – Home, History, Stats, Reminders, Settings, Support
* `app/src/main/java/.../data/` – Room database, DataStore preferences, JSON backup
* `app/src/main/java/.../notifications/` – AlarmManager scheduling, boot/timezone receivers
* `app/src/main/java/.../stats/` – Consumption statistics
* `app/src/main/java/.../viewmodel/` – ViewModels for doses, reminders, and settings
* Local data stored using **Room** (dose logs, reminders) and **DataStore** (preferences)

### For Developers
I welcome any constructive feedback, bug reports, or feature ideas. If you're interested in collaborating, sharing ideas, or brainstorming future improvements, I'd love to connect!
1. Clone the repository: `git clone https://github.com/ralvanos/mydose.git`
2. Open the project in **Android Studio (Ladybug or newer)**
3. `cd mydose`
4. `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`)
5. Debug APK is under `app/build/outputs/apk/debug/`

## 📱 How It Works

1. Log doses from the home screen using quick-log bubbles or the add flow
2. Filter today's list by single day or date range as needed
3. Review and manage your full log on the History screen
4. Set per-supplement reminders; the Reminder Health card helps you grant notification and exact-alarm permissions
5. When a reminder fires, snooze it or log the dose directly from the notification
6. View long-term consumption trends on the Stats screen
7. Export a JSON backup from Settings and restore it on another install when needed

---

## 🔒 Privacy

* **Local-only** — dose logs, reminders, and preferences are stored on your device via Room and DataStore
* **No network** — the app does not declare `INTERNET` permission or call remote APIs
* **No analytics** — no tracking, crash reporting SDKs, or advertising
* **Optional export** — JSON backup files are written only when you choose export

See [PRIVACY.md](PRIVACY.md) for a short policy suitable for Play Store prep.

---

## ✅ Manual testing checklist

Before releasing or sharing a build, spot-check:

- [ ] Add, edit, and delete doses; home filters (today, single day, date range) work correctly
- [ ] Quick-log bubbles and custom bubbles in Settings log doses as expected
- [ ] History screen shows, edits, and removes past entries
- [ ] Stats screen shows consumption metrics for logged supplements
- [ ] Create, edit, enable/disable, and delete reminders; duplicate time/name is rejected
- [ ] Reminder Health card reflects notification and exact-alarm permission status
- [ ] Grant notification permission; reminder notifications fire at scheduled time
- [ ] Snooze and "Log dose" notification actions work
- [ ] Deny notification permission; app still works; health card prompts when enabling reminders
- [ ] Reboot device; scheduled reminders still reschedule (boot receiver)
- [ ] Export JSON backup and import on a fresh install; replace confirmation and data restore correctly
- [ ] Import invalid JSON; clear error message, no crash
- [ ] Release APK builds with `./gradlew assembleRelease`

---

## 📬 Feedback & Support
Questions, ideas, or bug reports are always welcome.

- **Email**: [ralvanos@protonmail.com](mailto:ralvanos@protonmail.com)

### Support the App
**mydose** is designed to be fully free and ad-free for everyone. Donations are completely voluntary and always appreciated. If you choose to contribute and would like recognition, I will gladly feature your name within the app.

> *"Doubt kills more dreams than failure ever will"* - Suzy Kassem

#### 💰 Voluntary Donations
- **Bitcoin**: `bc1qm0pwaxjyd809v7d606duklmcujn9sygnkgyunx`
- **Monero**: `82sVJnuXRSRGv8RnZGPhpQYssmSAQXT8aXu81CB9iifMB73HKmuMcGNWxmV5s8ELUoaHtJeY13akB7m5f6DMjCDW1mFjtKV`

---

## 📄 License
This project is open-source. Please refer to the LICENSE file for more details. (Default: MIT)
