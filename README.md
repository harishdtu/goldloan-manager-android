# GoldLoan Manager
Independent educational Android fintech demo. Not affiliated with Rupeek. Estimates are illustrative, not lending offers.

Native Kotlin / Jetpack Compose / Material 3. Five screens: dashboard, gold eligibility, EMI, fictional applications, history. AndroidViewModel manages local records persisted in SharedPreferences. No network or real loan processing. Gold price is manually entered and refers to 24K gold. LTV is a demo setting capped at 75%.

## Build
Install JDK 17, Android SDK 35 and Gradle 8.9, then run `gradle testDebugUnitTest lintDebug assembleDebug`. APK: `app/build/outputs/apk/debug/app-debug.apk`. Alternatively push to GitHub and run Android CI, then download the APK artifact. Install with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

## Status
Source provided; Android build and JUnit tests have not been executed in the authoring environment. No screenshots or published APK yet. Room, Retrofit and UI instrumentation tests are not implemented in this simplified offline MVP.
