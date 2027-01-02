# Reminders (Android)

A Kotlin / Jetpack Compose reminders app modelled on Apple Reminders (dark and light themes), built with one priority: **reminders must fire reliably in the background**. The release APK is about 1.4 MB.

## Install

Release build: `releases/Reminders-v0.1.apk` (also `app/build/outputs/apk/release/app-release.apk` right after a build).

Copy the APK to the phone and open it, or run `adb install -r releases/Reminders-v0.1.apk`. The release build is signed with the project keystore, so it installs over previous release builds without losing data. Debug and release builds have different signatures and cannot upgrade each other; uninstall first if you switch.

## One-time setup on the phone (matters for reliability)

When you first open the app it shows a banner until these are done:

1. **Allow notifications** (Android 13+).
2. **Alarms & reminders** – allow exact alarms. On Android 14+ this is off by default; without it reminders still fire but can be delayed by up to ~10 minutes in Doze.
3. **Battery** – set Reminders to *Not optimized* (on Xiaomi/Huawei/Oppo/Vivo also allow *autostart*).

Do not *force stop* the app in system settings: Android cancels all alarms for a force-stopped app until it is opened again. Swiping it away from recents is fine.

## How reminding works

* Every reminder with a time gets its own exact alarm (`setExactAndAllowWhileIdle`), request code = reminder id.
* When the alarm fires the app records `lastNotifiedAt`, posts a high-priority notification with a **Completed** action, and reschedules.
* Repeating reminders keep firing on every occurrence until completed; completing one advances it to the next occurrence instead of hiding it. The Repeat menu offers daily, weekly, monthly and yearly; **Custom…** sets any interval from minutes to years. A series can end on a date or after a number of occurrences.
* Notifications show only the reminder's title.
* Hold a reminder to copy its title; the list's menu reads *Hide Completed* while completed reminders are showing.
* Overdue and never-notified reminders (for example the phone was off) fire as soon as possible.
* All alarms are rescheduled on boot (also before first unlock, via a device-protected database), app update, time or time-zone change, and when the exact-alarm permission changes. A WorkManager job re-syncs every 6 hours as a safety net.
* All-day reminders (date without time) have no alarm and show as overdue after their day passes.

## Smart Lists

The home screen has four smart lists that update live across all lists: **Today** (due today, including overdue), **Scheduled** (anything with a date), **All** and **Completed**. Rows inside them support the same swipe actions as regular lists.

## Adding reminders

Tap **+** to open the full editor (title, notes, date, time, repeat, list). The time control works without scrolling: tap the hour or minute to type it, or use the arrows (hold for 5-minute steps); hour and minute never affect each other. **Repeat → Custom…** sets any interval (every 15 minutes, every 2 hours, every 3 days…) from a dropdown. Closing the editor with unsaved changes asks before discarding; tapping outside the sheet never closes it. Lists come in twelve colours. On the My Lists screen, **+** adds to your first list; in **Edit** mode, drag the ≡ handle (or tap it for *Move Up / Move Down*) to reorder lists, and the top bar stays pinned while you scroll.

## Testing a reminder quickly

1. Open *Schedule* (or any list), tap **+**, type a title.
2. Turn on **Date** and **Time**. Tap the minute number and type the minutes so the time is 2–3 minutes ahead; tap ✓. Check the row shows the time you expect.
4. Lock the phone and wait. The notification should arrive at the exact time with a sound.
5. Tap **Completed** in the notification, or open the app and swipe the reminder to the right.

Also worth trying: a daily reminder (complete it and confirm it moves to tomorrow), a reminder that falls due after a reboot, and changing the system time forward.

## Build

```
./gradlew :app:assembleRelease        # signed release APK
./gradlew :app:testDebugUnitTest      # scheduling and formatting tests
```

Requirements: JDK 17, Android SDK with platform 36. Release signing reads `keystore/signing.properties`; if that file is missing the release build is signed with the debug key instead.

### Keep the keystore safe

`keystore/` is gitignored. It contains `reminders-release.jks` and `signing.properties` (passwords). **Back it up**: without it, a future version cannot be installed over the current one, and the Play Store requires it for app updates.

### Publishing

The package name `com.reminders.app` is a placeholder; change `applicationId` and the package before publishing.

## Project layout

```
app/src/main/java/com/reminders/app
├── data/        Room entities, DAOs, repository, reminder draft
├── schedule/    Occurrence math, AlarmManager scheduling, boot/alarm receivers, watchdog
├── notify/      Notification channel and builder
└── ui/          Compose screens (my lists, list detail, search, reminder sheet), theme, components
app/src/test     JVM unit tests for occurrence logic and date formatting
```

The UI uses [Inter](https://github.com/rsms/inter) (SIL Open Font License, see `licenses/Inter-OFL.txt`), subsetted to Latin; other scripts fall back to the system font.

## Known gaps

* No snooze, no sub-tasks/priority/flag columns, no print.
* No app widget yet, no snooze.
