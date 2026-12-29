# Gym Cat 🐱🏋️ — v1.3.0

Android workout tracker and companion to **Gym & Ñam**. Kotlin + Jetpack Compose, with the same tech stack and versions as Gym & Ñam. English and Spanish (it follows the phone's language).

## Open and build
1. Unzip, then in Android Studio choose **File → Open** and select the `GymCat` folder.
2. If Android Studio asks to create the Gradle wrapper, accept (Gradle 8.11.1). The zip doesn't include `gradle-wrapper.jar` because it couldn't be downloaded here.
3. Wait for sync, then **Run ▶** on a phone with Android 10 or newer.
4. If it shows errors, copy the first red error lines and send them to me.

> ⚠️ **1.2.0 and 1.3.0 have not been built in Android Studio yet** (1.0.7 builds and runs). Here, the code that changed passed the Kotlin compiler against stand-ins for Android, plus the checks in `tools/`. The first real build is yours.

## What's inside
- **Workouts:** free logging plus routines and programs; big set cards with − / +; prefill from last time; RPE suggestion; set types; RPE; notes; supersets; swap, skip and reorder exercises; automatic and manual rest timer; plate calculator (lb, or kg in Settings); Epley and Brzycki 1RM; automatic warm-ups; deload suggestion; missed-day prompt.
- **Library:** 304 exercises (176 strength, 72 calisthenics, 18 cardio, 30 stretches), each with muscles, equipment, an original how-to and common mistakes. You can add your own or copy and edit a built-in one. Favorites, search and filters.
- **12-week plans:** 24 plans for women and men, by goal (strength, muscle, fat loss, fitness) and equipment (gym, dumbbells, body weight), with 3, 4 or 5 days a week by level. Week progress, full plan, filters and a final summary.
- **Special plans:** 12 more plans of 12 weeks with one aim (glutes, V-shape, core, first pull-up, run 5K, kettlebell, bands, mobility…).
- **Quick routines:** 14 one-day routines, ready to start or copy.
- **How-to drawings:** 293 of 304 exercises have a picture; most of them move between start and end.
- **Simple programs:** beginner full body, dumbbell full body (home), calisthenics ladders, and cardio + stretch. Plus 7 skill ladders (push-up, pull-up, squat → pistol, core, handstand, dip, muscle-up) where the app suggests the next step and you confirm.
- **Cardio:** manual entry, timer, interval timer with beeps and voice cues, and GPS runs (offline route line and mile splits). Also guided stretching, and classes and sports.
- **Progress:** calendar, workouts per week, per-exercise 1RM chart, sets per muscle, weekly volume, body weight from Health Connect, records, 31 badges, and the full history.
- **Timeline:** publish each finished workout with a phrase or a photo. Private, on the phone only. Home shows one of your own posts each day.
- **Body:** front and back muscle map (man or woman), measurements with Navy body-fat %, and progress photos kept private in the app with side-by-side compare.
- **Gamification:** weekly streak with earned freezes (up to 2), badges, and a share image card with the cat.
- **Sharing:** routine as a `.gymcat` file or a QR code, with no accounts and no servers.
- **Settings:** 4 palettes, dark mode, metric display, profile, rest defaults, sounds, vibration, meows, voice cues, Health Connect, PIN or fingerprint lock, reminders, backup and restore, and weekly auto-backup.
- **Widgets:** small (streak) and medium (next workout with a Start button).

## Privacy
No internet permission, no accounts, no analytics, no ads, and `allowBackup=false`. Health Connect, the lock, reminders and auto-backup are all **off** until you turn them on. Location is asked for only when you start a GPS run, and the camera only for QR scanning and photos.

## Docs
- `docs/CODE_GUIDE.md`: layers, folder map, Kotlin cheat sheet, a "how do I…" table, and where each formula lives.
- `docs/ASSETS_GUIDE.md`: exact file names for your cat images and meows.
- `docs/PROJECT_MEMORY.md`: project memory (in Spanish): decisions, architecture, formulas, version history, build errors and their causes, lessons learned, and open items.
- `docs/PLANS_12_WEEKS.md`: how the 12-week plans are built, formulas and sources (in Spanish).
- `docs/DRAWINGS_LICENSE.md`: where the pictures come from and their licenses.
- `THIRD_PARTY_NOTICES.md`: sources and licenses.
- `CHANGELOG.md`.
