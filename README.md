# Lytorbit

[![Maven Central](https://img.shields.io/maven-central/v/io.github.muhamadsyafii/lytorbit-compose?label=Maven%20Central)](https://central.sonatype.com/artifact/io.github.muhamadsyafii/lytorbit-compose)
![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web-28595a)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7151c9)
![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.12.2-3978c9)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

**Lightyear + Orbit.** Give a café menu depth, turn a ceramic mug through 360°, or let a single product photo tilt under a fingertip. Lytorbit renders ordinary images on the client with Kotlin and Compose Multiplatform. Bundled images work offline. For remote images, the app contacts the CDN or service you choose. There is no Lytorbit backend.

| Viewer | What to supply | What the shopper can do |
| --- | --- | --- |
| 3D perspective carousel | A composable card for each product | Drag through the shelf, fling, and settle on an item |
| 360° turntable | Ordered frames or a row-major sprite sheet | Drag or auto-rotate through the angles. Attach annotations to the displayed angle |
| 2.5D parallax | One image | Tilt with a drag or supported device motion |

**Try it.** Run `./gradlew :sample:webApp:wasmJsBrowserDevelopmentRun`, then open the local URL printed by Gradle. Select **Turntable → Sprite sheet** and enable auto-rotation to see how the cells in this atlas become a single rotating product.

[![Three rows of six views of the same stoneware mug](sample/composeApp/src/commonMain/composeResources/files/studio/mug_sheet.webp)](sample/composeApp/src/commonMain/kotlin/io/github/muhamadsyafii/lytorbit/showcase/StudioStage.kt)

<!-- Space for a recorded carousel and turntable demo. -->

## Install

### From this checkout

Run `./gradlew publishToMavenLocal`. The development version is `0.1.0-SNAPSHOT`. In the **consuming** project's `settings.gradle.kts`, add the following repositories. Google Maven supplies AndroidX dependencies.

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenLocal { content { includeGroup("io.github.muhamadsyafii") } }
        google()
        mavenCentral()
    }
}
```

For a public release, use the version shown on the Maven Central badge and remove the `mavenLocal` line. Add these entries to the consumer's `gradle/libs.versions.toml`.

```toml
[versions]
lytorbit = "0.1.0-SNAPSHOT"

[libraries]
lytorbit-core = { module = "io.github.muhamadsyafii:lytorbit-core", version.ref = "lytorbit" }
lytorbit-compose = { module = "io.github.muhamadsyafii:lytorbit-compose", version.ref = "lytorbit" }
lytorbit-xml = { module = "io.github.muhamadsyafii:lytorbit-android-xml", version.ref = "lytorbit" }
```

In an existing Compose Multiplatform module, add the viewer to `commonMain`. Gradle selects the Android, iOS arm64 (device or simulator), desktop JVM, JS, or Wasm/JS variant. For a headless client, use `libs.lytorbit.core` as the dependency instead.

```kotlin
kotlin {
    sourceSets.commonMain.dependencies {
        implementation(libs.lytorbit.compose)
    }
}
```

In an Android app (minimum SDK 24), add `implementation(libs.lytorbit.compose)` to `dependencies` for Compose, or `implementation(libs.lytorbit.xml)` for an XML layout. The XML wrapper brings in the viewer and core transitively. If loading HTTPS images, declare `android.permission.INTERNET` in the app manifest. For browser clients, configure your image host to allow cross-origin reads.

### From JitPack for Android or JVM

Once the desired revision containing the publishing configuration is on GitHub, add this repository alongside `google()` and `mavenCentral()` in the consuming project's settings. Pin the tag or commit you intend to test. Use `main-SNAPSHOT` to follow the branch.

```kotlin
maven("https://jitpack.io") {
    content { includeGroup("com.github.muhamadsyafii.lytorbit") }
}
```

```kotlin
dependencies {
    implementation("com.github.muhamadsyafii.lytorbit:lytorbit-compose:main-SNAPSHOT")
}
```

The [JitPack build](jitpack.yml) installs the KMP root metadata, Android and JVM variants, and the XML AAR. Use Maven Central or a full local publication for Apple and web targets.

## Build a product showcase

For the bundled examples, enable the Compose Multiplatform resources plugin (`org.jetbrains.compose`) and add `implementation("org.jetbrains.compose.components:components-resources:1.12.2")` in `commonMain.dependencies`. The following Kotlin examples belong in a Compose UI module. They use these imports. The bundle examples also use the consuming app's **own generated** Compose Resources `Res` class.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import io.github.muhamadsyafii.lytorbit.compose.*
import io.github.muhamadsyafii.lytorbit.domain.*
```

### 1. Put four products on a 3D shelf

Copy the four sample PNGs to `src/commonMain/composeResources/files/studio/`. Import your generated `Res` and let Coil resolve each bundle key through Compose Resources. The item slot accepts any composable, so prices and labels can use your app's typography.

```kotlin
@Composable
fun CafeShelf() {
    val files = remember { listOf("burger.png", "coffee.png", "salad.png", "tea.png") }
    val loader = rememberCoilFrameLoader { Res.readBytes("files/studio/$it") }
    val engine = rememberLytorbitFrameEngine(loader)
    Lytorbit3DCarousel(itemCount = files.size) { index ->
        val file = files[index]
        val media = remember(file) { ProductMediaSource.DrawableResource(file) }
        LytorbitProductImage(media, file.substringBefore('.'), engine = engine)
    }
}
```

### 2. Spin one product from HTTPS frames

Supply a nonempty sequence ordered by rotation angle, starting at the front. This is the 18-frame set used by the sample. Set the speed to `0.0` for drag only. The default viewer uses Coil 3.

```kotlin
@Composable
fun MugViewer() {
    val media = remember {
        val base = "https://raw.githubusercontent.com/ahmettasdemirusa/spin360/" +
            "047906f3f4be745162dbf531f319d7f34284218e/demo/frames/forest"
        ProductMediaSource.ImageUrls(List(18) { "$base/${(it * 2).toString().padStart(2, '0')}.webp" })
    }
    Lytorbit360Turntable(media, "Forest stoneware mug", autoRotateDegreesPerSecond = 24.0)
}
```

### 3. Switch to bundled frames, a local file sequence, or a sprite sheet

Copy the [sample media](sample/composeApp/src/commonMain/composeResources/files/studio) to the same `files/studio/` directory. This viewer accepts either all 18 frame names or one 3 × 6 atlas. The atlas is read from left to right across each row. For a partly filled final row, pass the number of populated cells as `totalFrames`.

```kotlin
@Composable
fun OfflineMug(useSheet: Boolean) {
    val loader = rememberCoilFrameLoader { Res.readBytes("files/studio/$it") }
    val media = remember(useSheet) {
        if (useSheet) {
            ProductMediaSource.SpriteSheet(ImageSource.Resource("mug_sheet.webp"), rows = 3, cols = 6)
        } else {
            ProductMediaSource.DrawableResource(List(18) { "mug_${it.toString().padStart(2, '0')}.webp" })
        }
    }
    Lytorbit360Turntable(media, "Forest stoneware mug", engine = rememberLytorbitFrameEngine(loader))
}
```

For files already downloaded to an app-readable directory on Android, iOS or desktop, pass `ProductMediaSource.LocalFiles(orderedPaths)` to the same viewer. A remote atlas uses `ImageSource.Url(sheetUrl)`. For database or user-selected files, pass encoded image bytes with `ProductMediaSource.RawBytes(frames)`. Keep those byte arrays unchanged while the viewer uses them.

### 4. Tilt a single image

The turntable automatically switches to parallax when the source has exactly one frame. With the sample's `coffee.png` bundled, this works offline. A dedicated promo screen can also call `Lytorbit25DCard` directly.

```kotlin
@Composable
fun CoffeePromo() {
    val media = remember { ProductMediaSource.DrawableResource("coffee.png") }
    val loader = rememberCoilFrameLoader { Res.readBytes("files/studio/$it") }
    Lytorbit360Turntable(media, "House espresso", engine = rememberLytorbitFrameEngine(loader))
}
```

### 5. Bring an authenticated image loader

Implement `LytorbitImageLoader<Painter>` to own transport or decoding. Here the app supplies a suspending `readPrivateAsset` function that fetches a known catalog key from its own service with its session's Authorization header. Have that function bound the encoded response size and propagate cancellation. The adapter delegates viewport sizing, the decoded-byte budget, and sprite slicing to Coil. Public URLs and other sources still use their usual loader.

```kotlin
@Composable
fun PrivateMug(readPrivateAsset: suspend (String) -> ByteArray) {
    val coil = rememberCoilFrameLoader()
    val loader = remember(coil, readPrivateAsset) {
        LytorbitImageLoader<Painter> { request ->
            val source = request.frame.source
            if (source is ImageSource.Resource && source.key.startsWith("private/")) {
                val bytes = readPrivateAsset(source.key.removePrefix("private/"))
                val frame = request.frame.copy(source = ImageSource.Bytes(bytes))
                coil.load(request.copy(frame = frame))
            } else {
                coil.load(request)
            }
        }
    }
    val media = remember {
        ProductMediaSource.DrawableResource(List(18) { "private/mug-$it" })
    }
    Lytorbit360Turntable(media, "Members' edition mug", engine = rememberLytorbitFrameEngine(loader))
}
```

A fully custom decoder receives the viewport, byte limit and optional sprite cell in `FrameRequest`. Use `planDecode` after reading the encoded dimensions, then return a `DecodedFrame` with the actual retained byte count. For angle-aware overlays, `Lytorbit360Turntable(annotation = …)` supplies the angle of the **displayed** frame even during partial loading.

### Android XML

```xml
<io.github.muhamadsyafii.lytorbit.xml.LytorbitProductView
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/product"
    android:layout_width="match_parent"
    android:layout_height="280dp"
    android:contentDescription="@string/product_name" />
```

After inflation, call `binding.product.showTurntable(media)` or `binding.product.showCarousel(products)`. You can set `binding.product.imageLoader` and `binding.product.autoRotateDegreesPerSecond` from the host.

## How a frame reaches the screen

| Layer | Responsibility |
| --- | --- |
| `:core:domain` and `:core:utils` | Public media contracts, carousel and gesture math, decode planning, frame ordering. Published transitively as `lytorbit-domain` and `lytorbit-utils` |
| `:lytorbit-core` | Frame selection and streaming, shared decode permits, and an LRU cache per collection |
| `:lytorbit-compose` | Carousel, turntable, tilt, hotspots, lifecycle-aware state, Coil adapter and platform motion support |
| `:lytorbit-android-xml` | Android View interop for the Compose components |
| `:sample` and `build-logic` | Shared showcase with platform entry points, and conventions for targets and publication |

The engine starts with frame zero, prioritizes key angles, then preloads a window around the selected angle. If a frame fails, it can display the nearest cached angle. Cancelling the collection releases that session's cache and pending work. The defaults are a 16 MiB cache per collection, up to 12 cached frames, 4 MiB per decoded frame, and three simultaneous decodes per engine. Configure these with `FrameEngineConfig` when hosting several viewers on a small device. The sample shares one engine to cap concurrent work across cards.

## Run the sample and contribute

| Task | Command |
| --- | --- |
| Build the Android sample APK | `./gradlew :sample:androidApp:assembleDebug` |
| Run the desktop showcase | `./gradlew :sample:desktopApp:run` |
| Run the Web/Wasm showcase | `./gradlew :sample:webApp:wasmJsBrowserDevelopmentRun` |
| Run the core and viewer JVM tests | `./gradlew :lytorbit-core:jvmTest :lytorbit-compose:jvmTest` |
| Install the library in your local Maven repository | `./gradlew publishToMavenLocal` |

The iOS sample opens in [Xcode](sample/iosApp/iosApp.xcodeproj) on macOS. To contribute, branch from the latest `main`, run the relevant tests, and include the target and reproduction steps for viewer changes.

## Publishing a release

Local publication uses the development version from `gradle.properties` and requires no Central credentials. For a public release, the maintainer verifies the `io.github.muhamadsyafii` namespace in Central Portal and distributes the signing public key. Configure the repository secrets listed below.

| GitHub secret | Value |
| --- | --- |
| `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD` | Central Portal user-token username and password |
| `SIGNING_IN_MEMORY_KEY`, `SIGNING_IN_MEMORY_KEY_PASSWORD` | ASCII-armored private signing key and its passphrase |

Publishing a GitHub Release tagged `vX.Y.Z` triggers the [release workflow](.github/workflows/publish.yml). It runs the JVM tests on macOS, sets the Maven version to `X.Y.Z`, signs the publications, and submits them to Central Portal. Use a macOS host with Xcode for the full Apple release. See the [Central Portal publishing guide](https://vanniktech.github.io/gradle-maven-publish-plugin/central/) and [JitPack multi-module guide](https://docs.jitpack.io/building/#multi-module-projects).

## License

Copyright © 2026 Muhamad Syafii. Lytorbit is distributed under the [Apache License 2.0](LICENSE). Third-party sample images retain their [original licenses and credits](sample/composeApp/src/commonMain/composeResources/files/studio/ASSET-NOTICES.txt).
