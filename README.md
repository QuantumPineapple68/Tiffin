# Tiffin

## What I cut and why

This demo covers choosing a home kitchen and starting a simulated membership. Ordering, slot booking and payment processing are outside the four-hour scope. Members can read delivery windows. The Pune catalog is curated, so browsing works without GPS, an account or a network connection.

## Install the tested build

[Download the debug APK](https://raw.githubusercontent.com/QuantumPineapple68/Tiffin/demo-downloads/tiffin-debug.apk) · [Watch the 52-second Realme demo](https://raw.githubusercontent.com/QuantumPineapple68/Tiffin/demo-downloads/tiffin-realme-demo.mp4)

<img src="docs/realme-paywall.webp" alt="Tiffin trial screen on the Realme, with the steel lunch carrier and dated pricing timeline" width="270">

## Build and install

Tiffin is one Kotlin/Compose application module with minimum SDK 24. Use Android Studio with Android SDK Platform 37 and its bundled JDK 25, or point `JAVA_HOME` at a JDK 25 installation. The Gradle wrapper pins Gradle 9.6.0. The first build needs internet access to download dependencies.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n com.nachiket.tiffin/.MainActivity
```

On macOS or Linux use `./gradlew` for the same tasks. With a USB-debugging device or emulator attached, run `:app:connectedDebugAndroidTest` using the wrapper to execute the instrumented tests. Select the intended device with `ANDROID_SERIAL` when multiple devices are available.

## What to try

1. Start from a fresh test installation. Browse the 12 kitchens, open a kitchen, and read its two-day menu preview. Tap **Subscribe**, then press system Back to return to that kitchen.
2. Force-stop the app using `adb shell am force-stop com.nachiket.tiffin`, then launch it from the app drawer. Repeat once. The third cold process start automatically opens the offer. Rotation and returning to an existing process leave the counter unchanged.
3. Tap **Close** and continue browsing. Subsequent launches stay on the catalog. An unpaid **Subscribe** tap can still open the offer.
4. Tap **Start ₹1 trial**. The screen discloses ₹1 now and ₹249 per month beginning on the named local date 24 elapsed hours later. This purchase is simulated. After confirmation, open the full weekly menu and delivery slots. Force-stop and relaunch to verify membership persistence.

**Assumptions sent for clarification.** A launch means the first visible app entry in a new process. The third-launch offer is dismissible with Close or Back. Membership belongs to this app installation. The catalog’s full seven-day menu and delivery windows unlock immediately on successful trial confirmation.

## Verified on 2 December 2026

- A clean checkout built the debug APK and passed the three unit tests and Android lint. Lint reported warnings about template resources, labels and available dependency updates.
- All three instrumented tests passed on the physical Realme RMX3987 (Android 16, API 36) and the compact Android 7.0 emulator (API 24).
- On the Realme, rotation and background/foreground preserved launch one. Background process death restored the selected kitchen on launch two. Launch three opened the offer automatically. Close returned to browsing. On launch four, Subscribe reopened the offer and confirmation unlocked membership.
- The purchase timestamp remained identical after a force-stop and launch five. The seven-day menu and delivery slots were available. Launch six worked in airplane mode at 150% text scale. The original device settings were restored.
- On API 24, two rapid confirmation taps produced exactly one purchase event. A purchase made on launch one suppressed the automatic offer on launch three.
- The published APK matches the installed Realme package. SHA-256: `f197603b81cff29b29a32bb571db990e0d5d1c13ada702f58c9f77484c825da1`.

## Implementation

The catalog lives in `app/src/main/assets/kitchens.json`. Each entry references a local WebP food photo. The repository reads assets on an I/O dispatcher. The list can resolve to content, empty or retryable error. A missing photo shows the cook’s initial. The ViewModel owns navigation and exposes immutable state. Android saved state holds the selected kitchen and offer source. Preferences DataStore stores the cold-start count and purchase timestamp. Purchase confirmation writes to disk before the UI unlocks.

The single interface in `analytics.kt` logs four funnel moments through the `TiffinAnalytics` Logcat tag. `kitchen_opened` measures browsing intent, `subscribe_tapped` measures explicit interest, `paywall_viewed` identifies automatic and manual impressions, and `trial_started` records a successfully persisted purchase.

## Task 2 · Review of the generated list

| Problem | Consequence and correction |
|---|---|
| A fresh, ordinary mutable list is allocated during composition. | Compose cannot observe its mutations, so the user can see a blank list or lose loaded rows on recomposition. Render immutable state owned by a ViewModel. |
| The effect uses the mutable result list as its key. | Loading is coupled to composition and mutable contents. A redraw can replace the key and trigger more work. Load once in the ViewModel and retry on an explicit action. |
| The URL read blocks the UI dispatcher and has no failure path. | A slow or failed read can freeze or crash the list. Put I/O in the repository and expose loading, content, empty and retryable error states. |
| A service credential is embedded in the client and placed in a URL. | Anyone with the APK or URL logs could recover it and incur charges. Remove it, rotate an exposed real key, and keep privileged credentials on a server when a service is needed. This app reads its local catalog. |

A corrected list entry point using this project’s types:

```kotlin
@Composable
fun CatalogRoute(vm: KitchenViewModel) {
    val ui by vm.state.collectAsState()
    val listState = rememberLazyListState()
    val screen = Modifier.fillMaxSize()
    when {
        ui.loading -> StatusScreen(screen, "Opening the kitchens…", loading = true)
        ui.loadError -> StatusScreen(screen, "Couldn’t open the kitchen list", action = vm::load)
        ui.kitchens.isEmpty() -> StatusScreen(screen, "No kitchens available")
        else -> KitchenList(screen, ui.kitchens, listState, vm::openKitchen)
    }
}
```

## Task 3 · Release note

Before publishing, install the release candidate on an API 24 compact phone emulator and the Realme RMX3987 running Android 16. Check cold launches one through four, both dismissal paths, rotation on each screen, background process death, airplane mode and large text. Confirm trial pricing around midnight and a daylight-saving transition. Complete a purchase, force-stop, and reopen a kitchen to inspect its menu and slots.

The highest-impact regression is a paying user seeing another purchase prompt after a restart. For a production release, run a scheduled purchase-and-relaunch smoke test and alert if it sees the offer or loses the entitlement. The shipped demo records events locally. In production, also monitor paywall impressions following a confirmed purchase for the same entitled installation.

At 11 pm, halt the staged rollout, reproduce the failure against a copy of the affected state, and ship the last known-good logic with a higher version code. Verify that the update preserves an existing purchase before resuming rollout.

Next, in order: (1) integrate verified Play Billing, (2) restore purchases on reinstall and across devices, and (3) implement delivery-slot booking.

## Task 4 · AI use

I used Codex for essentially all the new Kotlin and test code. Android Studio supplied the starter project, and image generation supplied the food photos. I chose the local catalog, provided the paywall reference, and asked for the purchase flow to be tested on my Realme.

**My most useful prompt**, verbatim:

> Go ahead and build Tiffin as planned, install it on my Realme over USB, and test everything end to end, including the third-launch paywall and purchase persistence.

**A bug the device test caught.** On the redesigned screen, Logcat recorded a paywall impression, but the phone was already back on the kitchen detail. A Compose test also failed to find the Close button. In the drawing code, the dismiss callback shared the name `close` with `Path.close()`. Drawing the background called the dismiss callback. Renaming the callback to `onDismiss` fixed it. The test then passed on the Realme, and the recording shows the offer staying open until dismissal or purchase.

**What I wrote myself.** My contribution here was a design instruction. I let Codex implement the Kotlin. When the design still included Base64, I wrote:

> use the images from assets folder, no base64 as no db is required and evrything is local

That choice is visible in the APK: the catalog holds relative filenames, and each kitchen photo is a bundled WebP. It removed the database and image-encoding work from the assignment.
