# Changelog

## 1.4.0 — Dec 28 2026 (faster, cleaner workout screen)
- **Type the weight and reps once:** they apply to the current set and the ones still to do. Done sets, sets you changed on their own, and drop sets keep theirs.
- **One cat face per set:** tap = done, and the rest timer starts. Hold it to change only that set: weight, reps, type, RPE, note or delete.
- **Drawings you can read:** start and end positions, big, on the open exercise, and smaller on the ones that follow. Tap a drawing to see it move, with how to do it.
- **Only one exercise is open at a time.** When you finish it, the app asks once how heavy it felt (RPE; you can skip it) and opens the next one. In a superset it goes back and forth between the two.
- **First time with an exercise:** ticking the first set asks for the weight and uses it for all.
- The rest timer is a low bar at the bottom. Manual rest and Discard moved to the ⋮ menu.
- **Fixed:** clock and battery icons were white on a light background when the phone was in dark mode; the plan title hid the day; un-ticking a set now also stops its rest; the rest timer no longer waits for a superset partner that has no sets left.
- The database didn't change.

## 1.3.0 — Dec 28 2026 (new muscle map + timeline)
- **New muscle map:** a real body drawing, man or woman (from your profile), front and back, instead of ovals. Free drawing under the MIT license (react-native-body-highlighter, by Hicham ELABBASSI). It still colors the same 18 muscles by this week's sets.
- **Timeline:** when you finish a workout you can publish it with a phrase (or one of 7 ideas) and a photo. Edit or delete posts any time. You can also publish past workouts, cardio, stretching and classes from their detail screen. Open it from Progress.
- **Motivation on Home:** shows one of your own posts, a different one each day.
- Everything stays on the phone (no internet), and posts and their photos are part of the backup.
- **Fixed:** progress photos taken with the camera could end up lying on their side. New ones are saved upright.
- **Database version 2:** adds one table (`posts`). Your data stays as it was. Older backups still restore, with an empty timeline.

## 1.2.0 — Dec 28 2026 (more pictures + more routines)
- **Pictures for 293 of 304 exercises** (before: 93). 272 show the same movement; 21 show a close one and say so. New sources: Workout Guide and Open Exercise Art (CC BY-SA 4.0) and Open Exercise Illustrations (CC0). Each picture shows its credit.
- **12 special 12-week plans:** glutes (gym / dumbbells), wide back and shoulders, chest and arms, core and posture, first pull-up, run 5K, 20 minutes, kettlebell, bands, mobility, and push/pull/legs 6 days.
- **14 quick routines** for one day, with a filter by equipment. Start one now or copy it to "My routines".
- **Fixed 39 exercise texts** that described a different movement (for example, single-leg hip thrust had the squat text).
- The whole-plan screen shows a small picture next to each exercise.
- Cardio minutes now follow the plan instead of repeating last time's.
- The database didn't change.

## 1.1.0 — Dec 28 2026 (12-week plans + drawings)
- **24 twelve-week plans:** women / men × strength, muscle, fat loss, fitness × gym, dumbbells, body weight. Level sets the days (3, 4 or 5) and sets. Three 4-week blocks, a light week at the end of each, 30–45 min days. See `docs/PLANS_12_WEEKS.md`.
- **In the app:** filters with a suggested plan, the whole plan before you start, week and block on Home and Routines, pause and continue where you were, a summary (days, weight per week, first day against now) and a new badge for doing at least 75 % of the days.
- **First questions:** now suggest the 12-week plan that fits your answers. The 4 simple programs are still there.
- **Weights:** when a block changes the reps, the starting weight is recalculated. After any light workout, the next one starts from your last normal weight (before, it kept the light one).
- **Drawings:** 93 exercises show a moving two-step drawing (Everkinetic, CC BY-SA 4.0). In a workout, tap the picture to see how it's done.
- Fixed four how-to texts that described a different version: dumbbell floor press, dumbbell pullover, dumbbell hip thrust and HIIT.
- The database didn't change: your data and backups work as before.
- Checks: `tools/tests/run_plans_check.sh` compiles `core/` with the real Kotlin compiler and tests all 72 versions of the plans.

## 1.0.7 — Nov 7 2026 (type any number)
- Every − value + control now lets you **tap the number and type it** (underlined = tappable): onboarding days, height, weight; Settings profile, weekly goal, rest times, reminder time; routine sets, reps, minutes, seconds, rest; cardio intervals; stretch seconds; per-exercise rest; plate calculator target. (Workout set cards already worked this way.)
- Typed values follow the units shown (kg/cm when metric) and are kept inside the same limits as the buttons.
- Times accept `1:30` or plain seconds (`90`); the reminder accepts `18:30` or just the hour (`7`).
- The number box opens with the keyboard up and the old value selected, so you just type.

## 1.0.6 — Nov 7 2026 (first run on a phone)
- **Unreadable first screens:** with the phone in dark mode, onboarding drew light text on the phone's light window color. Every screen now sits on the palette background (light or dark to match the text).
- Onboarding no longer slides under the status bar (safe-area padding), and titles and questions are centered.
- **Welcome step:** pick the language (phone / English / Español) and units (lb · in · mi or kg · cm · km). Choosing kg also turns on kg plates.
- Body step shows height and weight in cm/kg when metric is on (steps of 1 cm and 0.5 kg; still saved in in/lb).
- **Settings → Language:** same three choices. Android 13+ uses the phone's per-app language (also listed in Android's app settings); Android 10–12 remembers it in the app.

## 1.0.5 — Nov 7 2026 (first compile fixes)
- QR scanner: added Guava (`guava 33.3.1-android`, same as Gym & Ñam). CameraX returns a `ListenableFuture`, which lives in Guava.
- Library: muscle names (translated text) were looked up inside `joinToString { }`, where screen code isn't allowed. Now they're looked up first with `map { }`.
- Feedback: moved the meow lookup into its own function (the `@SuppressLint` note can't be placed on a `by lazy` value).

## 1.0.4 — Nov 7 2026 (first-build fix)
- Android Studio stopped with "connect-client 1.1.0 requires compileSdk 36 and AGP 8.9.1". Updated to **AGP 8.9.1** and **compileSdk 36**, matching Gym & Ñam. minSdk (29) and targetSdk (35) are unchanged, so the same phones can install it and it behaves the same.

## 1.0.3 — Nov 7 2026 (cat images added)
- **39 cat images** added to `res/drawable-nodpi/` (512 × 512, transparent, 1.42 MB total). Every name the app uses is found.
- New `tools/images/prepare_cats.py`: trims, squares (6% margin), shrinks and compresses images. It keeps full quality when 256 colors would change the look (4 images: freeze, empty, leg press, lat pulldown).
- **Dark mode:** the navy outlines disappeared on dark cards. Cats now sit on a light rounded tile in dark mode, in the app and on the share card.
- **Badges:** the badge frame image covered the badge emoji. New `BadgeIcon` draws the emoji inside the frame (Progress screen).
- Checks: static checks pass, deep check 0 failures, 60 mirror tests pass, assets 39/39.

## 1.0.2 — Nov 6 2026 (3 extra check passes + confirmation pass)
- **Pass 1 (automated):** new `tools/deep_check.py` checks call parameters against function definitions, database queries against tables, crash patterns, placeholders, drawables and manifest classes. Result: 0 failures. All 40 empty-list warnings were reviewed and are already guarded.
- **Pass 2 (manual read), fixes:**
  - "Skip it" on a missed program day never hid the card. Programs now remember the skip day (also in backups).
  - The deload suggestion had no way to dismiss it. Added "Not now", which hides it for 7 days.
  - GPS: Stop before the first GPS fix left the background service running with no way to close it.
  - Backup and restore ran on the screen thread and stopped if you left Settings. They now run in the background and show an error if saving fails.
  - Saving progress photos froze the screen for about 1 s. They now save in the background.
  - The routine editor briefly showed the previous routine.
  - Button rows could be cut off on small phones. They now scroll sideways.
- **Pass 3 (copyright + edge cases):**
  - Scanned all 2,598 texts for brands, ©/®/™ symbols and URLs: none found (14 false alarms such as "espinilla" and "spine"). All 304 exercises have their own Spanish text.
  - Rewrote vague how-to text for 9 core exercises (mountain climber, flutter kicks, heel taps, side plank dip, stir the pot, Russian twist, Pallof press ×2, woodchop).
  - Spanish decimal comma ("62,5") was rejected in every number field. Fixed with `Fmt.cleanDecimal`.
  - Rotating the phone re-locked the app. The lock state now lives in the ViewModel.
  - With the lock off, turning it on in Settings locked you out immediately.
  - Deleting a routine during its workout and then choosing "save changes" saved invisible orphan items. It now creates a new routine instead.
- **Confirmation pass:** every changed line was re-read against v1.0.1. Static checks pass, deep check has 0 failures, and 60 mirror tests pass.

## 1.0.1 — Nov 6 2026 (copyright + code review)
- Copyright: renamed "Spin bike / Spin class" to "Indoor cycling" (Spinning® trademark). Notices now cover exercise names, AI images, emoji and Material Icons.
- Fix: "Save changes to routine" ran at the same time as Finish and could save sets you didn't do. Now it runs after Finish.
- Fix: a workout with no ticked sets is no longer saved (it inflated the streak). A message explains why.
- Fix: the app could flash open for a moment before the lock screen while settings loaded.
- Fix: after re-locking, unlocking now returns you to the same screen (for example, your workout) instead of Home.
- Fix: the timer notification restarts if the app was closed mid-workout.
- Fix: in kg mode the − / + buttons snap to 2.5 kg steps (no more 63.7 kg).
- Fix: "Save as routine" decided hold/cardio by distance; it now uses the exercise type.
- Fix: plate calculator menu used an unsafe null check.
- New: Library button on the Routines tab. System Back from "choose exercise" now clears choose mode.
- Mirror tests: 55 (added weight-step snapping).

## 1.0.0 — Nov 6 2026 (built in one session, all features)
- First complete version: every feature from the 4 question rounds.
- Audit:
  - Push-up body-weight shares corrected to Ebben et al. 2011, Table 1: regular 0.64, knees 0.49, hands elevated 12 in 0.55, feet elevated 12 in 0.70.
  - Martial arts/boxing class MET set to 7.8 (boxing sparring).
  - All other MET values double-checked against the 2011 Compendium.
  - Navy formula coefficients double-checked.
  - Health Connect `Metadata` factory signatures checked against the Android docs.
- Not yet compiled; waiting for the first Android Studio build.
