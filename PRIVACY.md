# Privacy Policy

**Last updated:** July 4, 2026

**mydose** is a local-first Android app for tracking supplement and medication intake. This policy describes how the app handles your information.

## Summary

- All app data is stored **only on your device**.
- The app does **not** connect to the internet, use analytics, show ads, or share data with third parties.
- There are **no user accounts** and **no cloud sync**.

## Data Stored on Your Device

The app stores the following locally:

| Data | Storage | Purpose |
|------|---------|---------|
| Dose logs (name, amount, unit, time, notes) | Room database | Track what you have taken |
| Reminder schedules | Room database | Schedule local notifications |
| App preferences (e.g. custom quick-log bubbles) | DataStore | Personalize the app |

This data is used solely to provide app functionality. It is not transmitted off your device by the app.

## What We Do Not Collect

- No personal accounts or sign-in
- No analytics, crash reporting, or advertising SDKs
- No third-party tracking
- No cloud backup or sync operated by the app

The app does not declare the `INTERNET` permission and makes no network requests.

## Notifications & Reminders

Reminders are delivered through **local alarms** on your device. The app may request:

- **Notification permission** — to show reminder alerts
- **Exact alarm permission** — to fire reminders at the scheduled time (where required by Android)

Notification actions (e.g. snooze, log dose) operate locally. Reminders are rescheduled after reboot, timezone changes, and when the app starts.

## JSON Backup & Restore

You can export and import a JSON backup from Settings. This is **entirely user-initiated**:

- Backups are **plaintext JSON** and may contain your dose and reminder data.
- You choose where to save or load the file (e.g. Downloads, cloud storage, or another device).
- **Import replaces** existing doses, reminders, and custom quick-log bubbles in the app.
- You are responsible for securing backup files and choosing trustworthy storage locations.

## Android System Backup

App data (the Room database and DataStore preferences) is **excluded** from Android's automatic cloud backup and device-to-device transfer. Your dose and reminder data should not be included in Google/system backups managed by the OS.

## Contact

For privacy questions, feedback, or support:

- **Email**: [ralvanos@protonmail.com](mailto:ralvanos@protonmail.com)

## Open Source

**mydose** is open source under the [MIT License](LICENSE).

## Changes

This policy may be updated when app behavior changes. The "Last updated" date at the top will reflect the latest revision.
