# Reviewing the phone UI

**Lock portrait** is off by default. Landscape gives the time axis more room for comparing a long history. The optional lock keeps time horizontal on an upright phone, so you can open a menu or enter an amount without turning the phone. Clearing it restores the previous rotation settings.

## Run the local checks

Use a checkout with working symbolic links, the Android SDK specified in [Common/build.gradle](../Common/build.gradle) and JDK 21. Gradle and Robolectric download dependencies on the first run. The local tests use Android resources and simulated native calls. You can run them without copying the sensor libraries required for a working APK.

Run these commands from the repository root. On Windows, use `gradlew.bat` in place of `./gradlew`.

```sh
# Check the portrait preference, graph orientation and full menu on one phone variant.
./gradlew :Common:testMobileLibre3SiDexNogoogleDebugUnitTest --tests tk.glucodata.OrientationTest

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

## Check the curve on a device

[OrientationTest](../Common/src/testMobile/java/tk/glucodata/OrientationTest.java) checks the flags sent to the native renderer and the request to refresh the graph geometry. It cannot judge the readability of a rendered glucose history. Use a test device with sample history for the following checks.

1. With the lock off, note the landscape side and rotation options. Choose a section of the graph with several events close together.
2. Select **Settings → Display → Lock portrait**. Check that the time axis runs from left to right, the labels are upright and readable, and the system bars leave room for the first and last labels.
3. Pan, zoom and select a known point. Check that the selection matches your touch. Open the full menu and an amount entry, then cancel. Confirm that the graph stays upright.
4. Reopen the app and check that the lock persists. Clear it and verify the original rotation settings. Repeat with the opposite landscape side and with auto-rotate enabled.
5. Check tablets and open foldables separately. [Android 16 can ignore orientation requests on large displays](https://developer.android.com/about/versions/16/behavior-changes-16).

These local checks do not exercise live sensors, uploads, alarm delivery, watch faces or complications. Use a device to review the edges of round watch menus and the return from the camera scanner.
