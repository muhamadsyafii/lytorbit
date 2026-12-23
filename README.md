<p align="center">
  <a href="logo/logo_github.png"><img src="logo/logo_github_readme.png" width="224" alt="Lytorbit — 3D Rendering Library"></a>
</p>

<h1 align="center">Lytorbit</h1>
<p align="center"><strong>Turn product photos into a shelf you can browse, a product you can spin, or a card you can tilt.</strong></p>

<p align="center">
  <img alt="Kotlin Multiplatform" src="https://img.shields.io/badge/Kotlin-Multiplatform-7652BC?logo=kotlin&amp;logoColor=white">
  <img alt="Compose Multiplatform" src="https://img.shields.io/badge/Compose-Multiplatform-225B55?logo=jetpackcompose&amp;logoColor=white">
  <a href="https://github.com/muhamadsyafii/lytorbit/releases"><img alt="Release status — preview" src="https://img.shields.io/badge/release-preview-705290"></a>
  <a href="LICENSE"><img alt="Apache License 2.0" src="https://img.shields.io/badge/license-Apache_2.0-425C70"></a>
</p>

<p align="center">
  <a href="#installation">Installation</a> · <a href="#first-viewer">First viewer</a> · <a href="#product-shelf">Product shelf</a> · <a href="#image-sources">Image sources</a> · <a href="#viewer-controls">Viewer controls</a> · <a href="#android-xml">Android XML</a>
</p>

**Lytorbit** (*Lightyear + Orbit*) is a Kotlin Multiplatform library for interactive product displays on Android, iOS, desktop, and the web. It draws the experience on the shopper’s device. A café can ship an offline menu in its app, while a storefront can stream a product’s angles directly from its own CDN.

| Pick a viewer | What you give it | What the shopper sees |
| --- | --- | --- |
| 🛒 **Perspective carousel** | One Compose card per product | A shelf with depth and shadow. A swipe moves through the products and settles on a card. |
| 🔄 **360° turntable** | Ordered views of one product, or one sprite sheet | A product that follows a horizontal drag. Enable auto-rotation for an unattended display. |
| 🖼️ **Parallax card** | A single product image | A card that tilts under a finger or with supported device motion. The turntable selects this mode automatically for one frame. |

### Try a photographed product on Android

Run the **sample.androidApp** application module in Android Studio, or install the debug sample on a connected device with `./gradlew :sample:androidApp:installDebug` and open **Lytorbit**. The sample opens on **Turntable → Cordless drill**. Swipe across the drill to inspect its sides, tap a quarter-turn angle, or enable **Auto-rotate**. All 36 photographs are bundled in the APK, so this example works offline.

[![Side view of the Bosch cordless drill](sample/composeApp/src/commonMain/composeResources/files/studio/drill/00.webp)](sample/composeApp/src/commonMain/kotlin/io/github/muhamadsyafii/lytorbit/showcase/Catalog.kt)

The Android app and web showcase both use the same `Lytorbit360Turntable` with ordered resource keys. Each photograph covers a 10° step. Photos by Karldmartini, adapted under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). [Original spin photography](https://commons.wikimedia.org/wiki/File:BOSCH_PSR_14,4_cordless_drill.gif).

### One mug, eighteen angles

| What you supply | What the shopper can explore |
| :---: | :---: |
| <img src="sample/composeApp/src/commonMain/composeResources/files/studio/mug_sheet.webp" width="340" alt="The same mug photographed at eighteen angles, arranged in three rows of six"> | <img src="docs/media/mug-turntable.gif" width="180" alt="Animated preview of the stoneware mug rotating through the eighteen angles"> |
| One **3 × 6** sheet, in rotation order | One continuous turn, with the handle visible from either side |

The [sample showcase](sample/composeApp/src/commonMain/kotlin/io/github/muhamadsyafii/lytorbit/showcase) uses these same images. Its turntable lets you switch between bundled frames, remote URLs, and the sheet while keeping the product and gestures the same.

## Installation

**Release status:** Lytorbit is in preview. The first Maven Central release is pending. Android and desktop JVM projects can request a preview build from JitPack using the pinned GitHub revision below. For iOS, JS, and Web/Wasm, follow [GitHub Releases](https://github.com/muhamadsyafii/lytorbit/releases) for the first public multiplatform dependency.

**1. Add the repository** to the consuming app’s `settings.gradle.kts`.

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io") {
            content { includeGroup("com.github.muhamadsyafii.lytorbit") }
        }
    }
}
```

**2. Add the viewer** to the module that owns your UI. For an Android Compose app or a Kotlin/JVM desktop app, put this in `build.gradle.kts`.

```kotlin
dependencies {
    implementation("com.github.muhamadsyafii.lytorbit:lytorbit-compose:2e11772312")
}
```

For a Compose Multiplatform module targeting **Android and desktop JVM**, place that same `implementation(...)` inside `kotlin { sourceSets.commonMain.dependencies { … } }`. The version pins the [preview revision](https://github.com/muhamadsyafii/lytorbit/commit/2e11772312ffd4dbdd2b16183e0ea5cd42e7279a). JitPack builds revisions on demand.

| Module | Choose it when… |
| --- | --- |
| `lytorbit-compose` | You want the carousel, turntable, parallax, or hotspots. The frame engine and default Coil 3 loader are included. |
| `lytorbit-android-xml` | You inflate Android layouts and want a viewer you can bind from a Fragment or Activity. Includes the Compose module. |
| `lytorbit-core` | You render your own UI and only need media contracts, frame selection, preloading, and caching. |

<details>
<summary>Maven Central coordinates for the first stable release</summary>

Once a release appears on Maven Central, keep `google()` and `mavenCentral()` in your repositories and use the release version in your version catalog. The following entry shows the public coordinate for all Compose targets, including iOS arm64 devices and simulators.

```toml
# gradle/libs.versions.toml
[versions]
lytorbit = "<released-version>"

[libraries]
lytorbit-compose = { module = "io.github.muhamadsyafii:lytorbit-compose", version.ref = "lytorbit" }
```

```kotlin
kotlin {
    sourceSets.commonMain.dependencies {
        implementation(libs.lytorbit.compose)
    }
}
```

</details>

Android requires **API 24+**. If the app loads remote images, declare `android.permission.INTERNET` in its manifest. For browser deployments, the image host must allow cross-origin reads. Bundled media works offline on every target.

## First viewer

Start with a product detail screen that already has a list of image URLs. Pass a **nonempty list of views of the same product**, in rotation order, with the front first. This complete composable handles drag, decoding, and the single-image fallback.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.muhamadsyafii.lytorbit.compose.Lytorbit360Turntable
import io.github.muhamadsyafii.lytorbit.domain.ProductMediaSource

@Composable
fun ProductViewer(name: String, imageUrls: List<String>) {
    if (imageUrls.isEmpty()) return
    val media = remember(imageUrls) { ProductMediaSource.ImageUrls(imageUrls) }

    Lytorbit360Turntable(
        media = media,
        contentDescription = name,
        autoRotateDegreesPerSecond = 24.0,
    )
}
```

At **24° per second**, a full turn takes 15 seconds of uninterrupted auto-rotation. Omit the speed for drag-only interaction. With **one URL**, the same call displays a tilting photo. Keep the camera, lighting, framing, and direction of rotation consistent across the sequence so the product stays in place under the shopper’s finger.

## Product shelf

A carousel slot is an ordinary composable. This café shelf supplies four bundled images and a readable label for each product. You can put your own price, availability, or tap target in the same slot.

<img src="sample/composeApp/src/commonMain/composeResources/files/studio/burger.png" width="52" alt="Burger"> <img src="sample/composeApp/src/commonMain/composeResources/files/studio/coffee.png" width="52" alt="Coffee"> <img src="sample/composeApp/src/commonMain/composeResources/files/studio/salad.png" width="52" alt="Salad"> <img src="sample/composeApp/src/commonMain/composeResources/files/studio/tea.png" width="52" alt="Milk tea">

Place the [four sample PNGs](sample/composeApp/src/commonMain/composeResources/files/studio) under `src/commonMain/composeResources/files/menu/`. Use Compose Resources in your UI module and import **your app’s generated `Res` class**. The examples below use the following imports as needed.

<details>
<summary>Show Kotlin imports</summary>

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import io.github.muhamadsyafii.lytorbit.compose.*
import io.github.muhamadsyafii.lytorbit.core.FrameEngineConfig
import io.github.muhamadsyafii.lytorbit.core.FrameState
import io.github.muhamadsyafii.lytorbit.domain.*
// Also import Res from your app's generated Compose Resources package.
```

</details>

```kotlin
@Composable
fun CafeShelf() {
    val menu = remember {
        listOf("Burger" to "burger.png", "Espresso" to "coffee.png",
               "Garden salad" to "salad.png", "Milk tea" to "tea.png")
    }
    val loader = rememberCoilFrameLoader { key -> Res.readBytes("files/menu/$key") }
    val engine = rememberLytorbitFrameEngine(loader)

    Lytorbit3DCarousel(itemCount = menu.size) { index ->
        val (label, file) = menu[index]
        val media = remember(file) { ProductMediaSource.DrawableResource(file) }
        Column {
            LytorbitProductImage(media, contentDescription = null, engine = engine)
            BasicText(label)
        }
    }
}
```

Each card gets its own image. Sharing the engine across the shelf limits concurrent decodes across all cards. The visible label names the product for accessibility.

## Image sources

Choose the source that matches where your catalog already lives. Each of these values can be passed to `Lytorbit360Turntable(media = …)`.

| Your catalog contains | Use |
| --- | --- |
| Ordered HTTPS image URLs | `ProductMediaSource.ImageUrls(urls)` |
| Files downloaded to app-readable paths on Android, iOS, or desktop | `ProductMediaSource.LocalFiles(paths)` |
| Keys for packaged app assets | `ProductMediaSource.DrawableResource(keys)` with a bundle resolver |
| Encoded PNG, JPEG, or WebP bytes from a database or file picker | `ProductMediaSource.RawBytes(bytes)` for one image or `RawBytes(frames)` for a sequence |
| Several views in one grid image | `ProductMediaSource.SpriteSheet(source, rows, cols, totalFrames)` |

**Bundled turntable.** Copy the sample’s `mug_sheet.webp` to `src/commonMain/composeResources/files/catalog/`. This viewer can show all 18 angles offline.

```kotlin
@Composable
fun OfflineMug() {
    val loader = rememberCoilFrameLoader { key -> Res.readBytes("files/catalog/$key") }
    val media = remember {
        ProductMediaSource.SpriteSheet(
            source = ImageSource.Resource("mug_sheet.webp"),
            rows = 3,
            cols = 6,
        )
    }
    Lytorbit360Turntable(media, "Forest stoneware mug", engine = rememberLytorbitFrameEngine(loader))
}
```

Cells are read **left to right, then top to bottom**. If the last row is partly empty, set `totalFrames` to the number of populated cells. For a CDN-hosted sheet, use `ImageSource.Url(sheetUrl)` with the default loader. For separate bundled images, pass the ordered list of asset keys to `DrawableResource` and reuse the bundle resolver above.

**Single-photo promotion.** If your screen always shows one photo, use the dedicated parallax card. Drag works on desktop as well as touchscreens. Device tilt depends on sensor availability and, on some browsers, permission requested by the host app.

```kotlin
@Composable
fun PromoCard(title: String, photo: ByteArray) {
    val media = remember(photo) { ProductMediaSource.RawBytes(photo) }
    Lytorbit25DCard(media = media, contentDescription = title)
}
```

Supply encoded image bytes and keep each array unchanged while it is displayed.

## Viewer controls

| What you want | Public API |
| --- | --- |
| Start on a particular side | `rememberLytorbitRotationState(initialDegrees = 90.0)`, passed as `state` |
| Jump to the front from a button | Call `state.rotateTo(0.0)` in its click handler. Read `state.degrees` for the current angle. |
| Pause or reverse auto-rotation | Pass `0.0` to pause. A negative `autoRotateDegreesPerSecond` reverses direction. |
| Show loading or unavailable content | Supply the viewer’s `placeholder` slot. If another angle is already cached, the viewer can keep that angle visible. |
| Label a detail as it rotates into view | Use the `annotation` slot with `LytorbitHotspot`. It follows the angle of the image actually on screen. |

<details>
<summary><strong>📍 Add a hotspot to a product detail</strong></summary>

```kotlin
@Composable
fun AnnotatedMug(media: ProductMediaSource) {
    Lytorbit360Turntable(
        media = media,
        contentDescription = "Stoneware mug",
        placeholder = { frame ->
            BasicText(if (frame is FrameState.Unavailable) "Photo unavailable" else "Loading mug…")
        },
        annotation = { angle ->
            LytorbitHotspot(azimuthDegrees = 90.0, displayedDegrees = angle, heightFraction = 0.5f) {
                BasicText("Glazed handle")
            }
        },
    )
}
```

Set the azimuth to the angle where the detail faces the camera. Height runs from `0f` at the top to `1f` at the bottom of the fitted image. The hotspot hides when the detail rotates to the back.

</details>

<details>
<summary><strong>🔑 Use private media or your own image loader</strong></summary>

For an authenticated catalog, keep credentials in your app’s existing image client. This example lets the host fetch encoded bytes for an asset key, then lets Coil decode them at the requested size. The callback runs when the viewer requests the asset.

```kotlin
@Composable
fun PrivateProduct(keys: List<String>, readAsset: suspend (String) -> ByteArray) {
    if (keys.isEmpty()) return
    val media = remember(keys) { ProductMediaSource.DrawableResource(keys) }
    val loader = rememberCoilFrameLoader { key -> readAsset(key) }
    Lytorbit360Turntable(media, "Product preview", engine = rememberLytorbitFrameEngine(loader))
}
```

If your app already decodes images, inject its suspend function directly:

```kotlin
@Composable
fun CustomViewer(media: ProductMediaSource, decode: suspend (FrameRequest) -> DecodedFrame<Painter>) {
    val loader = remember(decode) { LytorbitImageLoader<Painter> { request -> decode(request) } }
    Lytorbit360Turntable(media, "Product preview", engine = rememberLytorbitFrameEngine(loader))
}
```

The decoder receives the selected frame, optional sprite cell, viewport size, and byte limit. Return the decoded painter and its retained byte count. Bound allocations before decoding and let cancellation propagate when the viewer leaves the screen.

</details>

<details>
<summary><strong>📦 Tune memory on a kiosk or a dense catalog screen</strong></summary>

The first frame and key angles load first. The engine then fills a window around the selected angle. By default each collection caches up to **12 frames or 16 MiB**, each decoded frame is limited to **4 MiB**, and each engine permits **3 concurrent decodes**. Several visible viewers can each own a cache, even when they share one engine.

```kotlin
@Composable
fun KioskViewer(media: ProductMediaSource) {
    val engine = rememberLytorbitFrameEngine(config = FrameEngineConfig(
        cacheBytes = 8L * 1024 * 1024,
        maxFrameBytes = 2L * 1024 * 1024,
        maxCachedFrames = 6,
        parallelism = 2,
    ))
    Lytorbit360Turntable(media, "Product preview", engine = engine)
}
```

For a sprite sheet, the backing atlas must fit the frame budget. Individual frames are a better fit when a large atlas would need so much downsampling that fine details disappear.

</details>

## Android XML

Use the `lytorbit-android-xml` artifact with the same group and version as the Compose preview. Add the view to a layout:

```xml
<io.github.muhamadsyafii.lytorbit.xml.LytorbitProductView
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/productViewer"
    android:layout_width="match_parent"
    android:layout_height="280dp"
    android:contentDescription="@string/product_name" />
```

With View Binding enabled, bind the ordered product URLs after inflation:

```kotlin
binding.productViewer.apply {
    autoRotateDegreesPerSecond = 18.0
    showTurntable(ProductMediaSource.ImageUrls(frameUrls))
}
```

Use `showCarousel(products)` for a shelf. You can supply a custom `imageLoader` on the same view.

## License and credits

Lytorbit is developed by **Muhamad Syafii** and distributed under the [Apache License 2.0](LICENSE). The café illustrations and rotating mug preview use the [sample artwork and its original credits](sample/composeApp/src/commonMain/composeResources/files/studio/ASSET-NOTICES.txt).
