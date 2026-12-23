# Lytorbit

Lytorbit is a client-side Kotlin Multiplatform product showcase library for Android, iOS, Desktop (JVM), and Web/Wasm.

The project currently contains the library foundation and the KMP Wizard sample.

| Module | Role |
| --- | --- |
| `:lytorbit-core` | Public core library, backed by `:core:domain`, `:core:utils`, and `:core:data` |
| `:lytorbit-compose` | Compose Multiplatform library under `ui/compose` |
| `:sample:composeApp` | Shared sample UI and tests |
| `build-logic/convention` | Gradle conventions for platform targets, Compose, Android apps, and publishing |

* [/sample/iosApp](./sample/iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/sample/composeApp](./sample/composeApp/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./sample/composeApp/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./sample/composeApp/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./sample/composeApp/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :sample:androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :sample:desktopApp:hotRun --auto`
  - Standard run: `./gradlew :sample:desktopApp:run`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :sample:webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :sample:webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/sample/iosApp](./sample/iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :sample:composeApp:testAndroidHostTest`
- Desktop tests: `./gradlew :sample:composeApp:jvmTest`
- Web tests:
  - Wasm target: `./gradlew :sample:composeApp:wasmJsTest`
  - JS target: `./gradlew :sample:composeApp:jsTest`
- iOS tests: `./gradlew :sample:composeApp:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).
