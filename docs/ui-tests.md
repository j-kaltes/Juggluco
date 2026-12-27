# Reviewing the phone UI

**Lock portrait** is off by default. Landscape gives the time axis more room for comparing a long history. The optional lock keeps time horizontal on an upright phone, so you can open a menu or enter an amount without turning the phone. Clearing it restores the previous rotation settings.

## What the optional controls call

The graph, its four tap areas and its long press still belong to [GlucoseCurve](../Common/src/main/java/tk/glucodata/GlucoseCurve.java). [GraphView](../Common/src/main/java/tk/glucodata/GraphView.java) puts controls around that surface. Its parent keeps the full window dimensions for dialogs. Lists, statistics and scan results regain the full surface. On small plots the compact menu can also use the full surface.

| Control | Code to inspect | Effect |
| --- | --- | --- |
| Latest | [graphpanel.hpp](../Common/src/main/cpp/curve/graphpanel.hpp) after the normal renderer step | Formats the most recent valid stream reading from the one visible active sensor. Uses the graph's unit, calibration helper, limits, trend threshold and age limit. Hides the value for ambiguity, warm-up, an expired or future sample, or no valid stream. |
| Time, Curves, ☰ | `graphmenu` in the same header and [appcurve.cpp](../Common/src/main/cpp/curve/appcurve.cpp) | Opens the corresponding native menu. The regular menu hit tests still select items. |
| Time ranges | `graphhours` → `JCurve::xscaleGesture` | Keeps the current time or the middle of history as the zoom focus, subject to the existing bounds. A locked time scale takes precedence. |
| Now | `Natives.settonow` | Returns to the same position as Now in the full menu. |
| Add entry | `Natives.staticnum` and [NumberView](../Common/src/main/java/tk/glucodata/NumberView.java) | Checks whether entries are allowed, then opens the existing editor and keyboard. The shortcut performs no save. |
| Logbook, Statistics | `Natives.makenumbers` and `getnumcontrol`, or `Natives.makepercentages` and `Stats.mkstats` | Opens the existing list or report. The statistics screen still depends on the native result. |
| Lock portrait, Graph controls | [MainActivity](../Common/src/main/java/tk/glucodata/MainActivity.java) and [Settings](../Common/src/main/java/tk/glucodata/settings/Settings.java) | Stores local display choices. Until explicitly set, Graph controls follows Lock portrait. |

The header uses the active set from the current frame. It avoids a second call to `showlastsstream`, which also handles sensor status and can register a viewed Libre 2 reading. It never uses the selected historical point as the latest value. The original graph continues to show sensor-specific details and status messages.

The header and shortcuts add UI code in Java and C++. On a narrow upright surface, [curve.cpp](../Common/src/main/cpp/curve/curve.cpp) stacks the current clock, date and optional IOB label when they would run off the edge. Sensor acquisition, the algorithms for calibration and alarms, record persistence, broadcasts, networking and upload implementations are outside the change. The phone manifests and scanner registration stay as they are upstream.


## Run the local checks

Use a checkout with working symbolic links, the Android SDK specified in [Common/build.gradle](../Common/build.gradle) and JDK 21. Gradle and Robolectric download dependencies on the first run. The local tests use Android resources and simulated native calls. You can run them without copying the sensor libraries required for a working APK.

Run these commands from the repository root. On Windows, use `gradlew.bat` in place of `./gradlew`.

```sh
# Check the portrait preference, graph orientation and full menu on one phone variant.
./gradlew :Common:testMobileLibre3SiDexNogoogleDebugUnitTest --tests tk.glucodata.OrientationTest
./gradlew :Common:testMobileLibre3SiDexNogoogleDebugUnitTest --tests tk.glucodata.GraphViewTest

# Run the five variants listed below. Limit parallel work on machines with less RAM.
./gradlew :Common:checkDebugUi --max-workers=2
```

For one variant, use `:Common:test<variant>DebugUnitTest` with a name from the table.

| Variant | Local checks |
| --- | --- |
| `MobileLibre3SiDexNogoogle` | Phone suite and shared checks |
| `MobileLibre3SiDexGoogle` | Phone suite and shared checks |
| `WearLibre3SiDexGoogle` | Shared checks |
| `WearLibre3SiDexNogoogle` | Shared checks |
| `SmallLibreOldNosiNodexNogoogle` | Shared checks |

The [shared checks](../Common/src/test/java/tk/glucodata/VariantSettingsTest.java) open Settings, select mmol/L and mg/dL, open Display and check that the portrait lock appears only on phones.

The legacy phone target `MobileLibreOldNosiNodexNogoogle` is separate. Its upstream phone manifest uses `zxing_CaptureTheme`, which is only available to the scanner-enabled variants. Android resource linking can fail before that variant runs its unit tests. The UI changes keep the upstream manifests and dependencies for the scanner. All individual Gradle tasks remain available.

The [phone tests](../Common/src/testMobile/java/tk/glucodata/) use Robolectric on Android 15 (API 35). They cover rotation and restoration, original and calibrated series controls, menu layouts, system bars, amounts, search, alarms, export and data exchange. The layout tests vary language, font scale, window size and theme. Checks for clipped text, overlapping controls and small touch targets fail the test. Some tests also save previews for manual review.

Gradle writes the results under `Common/build/`. Each directory contains a folder named after the variant's test task.

- `reports/tests/` contains the HTML results.
- `test-results/` contains JUnit XML.
- `reports/juggluco-ui/` contains PNG previews from the phone tests.

## Review the new flows on a test phone

1. Enable **Graph controls** in **Settings → Display**. Check **Now**, **Time**, **Curves**, **☰** and the **Juggluco ▾** menu. Disable the controls and confirm that the plot fills the window again.
2. On a separate test device with one active test sensor, compare the header, time and trend with the native reading. Pan to yesterday. The header should stay on the latest sample. Tap **Now** and check the returned time. Repeat in both units and with calibration enabled.
3. Check missing, stale, warm-up and multiple-sensor states. An unavailable single reading must clear the headline and arrow. Check the original status messages in the graph. Background the app until a sample expires and bring it back.
4. Exercise each time range, then use a custom pinch zoom. Fix the time scale in Display and confirm that the shortcuts are disabled. Re-enable manual scaling.
5. Open **Add entry**, choose a category, edit the time and cancel. Check the list on a test device with entries. Check the read-only mirror case, statistics, search and the usual long press. Open the full menu while the time window shows history.
6. In **Curves** and the full menu, change original and calibrated series independently. Open a receiver list, cancel and confirm the prior selection. Check the Wear OS configuration button next to its switch.

The [GraphView tests](../Common/src/testMobile/java/tk/glucodata/GraphViewTest.java) substitute a plain view for the GL surface and mock JNI calls. They check the buttons, timestamp expiry, an unavailable reading, an undetermined trend, a locked scale and the return from a native view. The layout matrix exercises 21 languages, four phone sizes and three font scales. The guide captures the Android header separately so the stand-in plot is excluded.


## Check the curve on a device

[OrientationTest](../Common/src/testMobile/java/tk/glucodata/OrientationTest.java) checks the flags sent to the native renderer and the request to refresh the graph geometry. It cannot judge the readability of a rendered glucose history. Use a test device with sample history for the following checks.

1. With the lock off, note the landscape side and rotation options. Choose a section of the graph with several events close together.
2. Select **Settings → Display → Lock portrait**. Check that the time axis runs from left to right, the labels are upright and readable, and the system bars leave room for the first and last labels.
3. Pan, zoom and select a known point. Check that the selection matches your touch. Open the full menu and an amount entry, then cancel. Confirm that the graph stays upright.
4. Reopen the app and check that the lock persists. Clear it and verify the original rotation settings. Repeat with the opposite landscape side and with auto-rotate enabled.
5. Check tablets and open foldables separately. [Android 16 can ignore orientation requests on large displays](https://developer.android.com/about/versions/16/behavior-changes-16).

These local checks do not exercise live sensors, uploads, alarm delivery, watch faces or complications. Use a device to review the edges of round watch menus and the return from the camera scanner.
