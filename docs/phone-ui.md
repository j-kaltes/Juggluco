# Juggluco on a phone

[Deutsch](telefon.md) · [Back to the README](../README.md)

Open any image for a closer look. Options depend on the Android version, build and hardware.

## Check a reading and look back

The phone opens on the graph. To show the controls, tap the left quarter of the graph and open **Settings → Display**. Select **Lock portrait** for an upright phone or enable **Graph controls** separately in landscape.

<a href="phone-ui/history-header.png"><img src="phone-ui/history-header.png" alt="Example latest value, trend, time and the highlighted Now button" width="370"></a>

*Example with a simulated reading. The time next to the trend belongs to the reading. The graph below can be showing a different day.*

| Task | On the graph |
| --- | --- |
| Check the latest reading | The header shows a recent reading for a single visible sensor, the unit, trend when available and sample time. It stays in place while you pan. |
| Review yesterday | Tap **Time → Day back**, or choose **Date**. For a closer look select **3 h**, **6 h**, **12 h** or **24 h**. Pinch still works. To use the presets, keep **Display → Manually scale → Time** checked. |
| Return to the present | Tap **Now** or the reading. **Now** is highlighted while the displayed interval is away from the present. |
| Record something now | Tap **Add entry**, choose a category, enter the amount and check the time. **Save** records it. **Cancel** returns to the graph. |
| Add an earlier entry | In **Add entry**, tap the date and time fields. The existing long press on a graph row for an amount can also prefill its time and category. |
| Review entries | Tap **Logbook** for the existing list. **Statistics** opens the existing report when there is enough data. |

A dash replaces the headline when no single recent value can be shown, for example during warm-up or with several active sensors. Tap **Now** to see the individual readings and status messages on the graph.

| Look back in portrait | Open the Time menu | Add an entry |
| :---: | :---: | :---: |
| <a href="phone-ui/comparison/portrait-graph.png"><img src="phone-ui/comparison/portrait-graph.png" width="207" alt="Latest sample and trend above a 12-hour view of Saturday"></a> | <a href="phone-ui/comparison/portrait-time.png"><img src="phone-ui/comparison/portrait-time.png" width="207" alt="Time menu with shortcuts to a date, day or week"></a> | <a href="phone-ui/comparison/portrait-entry.png"><img src="phone-ui/comparison/portrait-entry.png" width="207" alt="An unsaved Walk entry in the existing editor"></a> |

*These examples use an offline Android 11 emulator with simulated glucose history. The value above the graph belongs to the latest sample, even when the graph shows the previous day.*

<details>
<summary>Graph, time menu and entry editor without a paired sensor</summary>

<p>
<a href="phone-ui/graph.png"><img src="phone-ui/graph.png" alt="Portrait graph without an active sensor" width="226"></a>
<a href="phone-ui/time.png"><img src="phone-ui/time.png" alt="Time menu with date, day and week navigation" width="226"></a>
<a href="phone-ui/entry.png"><img src="phone-ui/entry.png" alt="An unsaved entry with date, time and keypad" width="226"></a>
</p>

</details>

**☰** opens the left menu. Tap **Juggluco ▾** for all menu groups, the gear for settings or **Curves** for the displayed series. The four tap areas on the graph still work. In a short window a menu may use the whole screen until you close it.


## Use portrait mode

The lock is off by default. Landscape gives the time axis more room when you review a long history. Portrait makes it easier to reach menus and enter an amount with one hand.

1. Tap the left quarter of the graph in landscape. Choose **Menus** for the full menu, or open **Settings** directly.
2. Open **Settings → Display** and select **Lock portrait**. The graph keeps time on the horizontal axis. With the standard font size, the menu in this example uses two columns. A narrow screen or larger text can switch the layout to a single column.
3. Clear **Lock portrait** to return to the previous rotation settings. The lock only applies to Juggluco.

**Graph controls** follows **Lock portrait** until you change it separately. Turn it off to use the whole screen for the graph. The controls also make room for the graph in very small windows and when the original rotation keeps the time axis along the long edge of an upright phone.

<p>
<a href="phone-ui/menu.png"><img src="phone-ui/menu.png" alt="Menu with independent original and calibrated series" width="235"></a>
<a href="phone-ui/settings.png"><img src="phone-ui/settings.png" alt="Settings grouped by action" width="235"></a>
<a href="phone-ui/portrait.png"><img src="phone-ui/portrait.png" alt="Lock portrait enabled under Display" width="235"></a>
</p>

To use the colors shown here, open **Settings → Display → Theme**, choose **Default** under **Dark** and tap **Apply**. The initial theme can vary.

## Choose the curves to display

In the full menu, **Scans**, **Stream** and **History** each have two independent checkboxes. **Original** shows the recorded series. **Calibrated** shows the corresponding calibrated series when available. Select both to compare them or clear both to hide them. These checkboxes only change visibility. If **All values** is enabled under **Calibration**, the calibrated series uses the original value wherever a calibrated value is missing.

<p>
<a href="phone-ui/menu-wide.png"><img src="phone-ui/menu-wide.png" alt="All four groups in landscape" width="725"></a>
</p>

The compact graph menu shows a second column when calibration data is available or **All values** applies to the displayed sensor. The **Calibrated** column uses round marks and **Original** uses square marks. In the example, both Stream curves are visible. Only the original History curve is selected. Both Scans checkboxes are clear.

<p>
<a href="phone-ui/compact.png"><img src="phone-ui/compact.png" alt="Calibrated and Original in the compact graph menu" width="160"></a>
</p>

## Choose a receiving app

Under **Settings**, an arrow opens another screen. A switch changes the option on that row. **Exchange data** separates receiving apps, services and devices.

1. Choose **EverSense Broadcast**, **Patched Libre**, **xDrip broadcast** or **Glucodata Broadcast**.
2. Select the apps that should receive that broadcast and press **Save**. **Cancel** keeps your previous selection. To disable a broadcast, clear all recipients and save.
3. **Active** means at least one recipient is selected. If no compatible apps are installed, Juggluco shows a message and clears that broadcast’s selection.

<p>
<a href="phone-ui/exchange.png"><img src="phone-ui/exchange.png" alt="Exchange data with status and navigation arrows" width="235"></a>
<a href="phone-ui/receivers.png"><img src="phone-ui/receivers.png" alt="Selecting the receiving apps for an xDrip broadcast" width="235"></a>
<a href="phone-ui/libreview.png"><img src="phone-ui/libreview.png" alt="LibreView account and sharing options" width="235"></a>
</p>

For **LibreView**, the status indicates whether sending is enabled. Open the row to review the account and sharing options. Delivery and network activity cannot be inferred from these labels. **Health Connect** has a direct switch.

<p>
<a href="phone-ui/exchange-wide.png"><img src="phone-ui/exchange-wide.png" alt="Exchange data in landscape" width="725"></a>
</p>

## Configure amounts

**LibreView → Send amounts** opens the category selection. The **Uploader** and **Web server** use the same category mapping for Nightscout. Each has its own setting, called **Send amounts** in the uploader and **Give Amounts** in the web server. Open the row to see the categories and the switch for that service.

**Dexcom Clarity** places **Send amounts** beside **Categories**. You can change the setting and open the categories separately.

<p>
<a href="phone-ui/clarity.png"><img src="phone-ui/clarity.png" alt="Dexcom Clarity with the switch beside Categories" width="235"></a>
<a href="phone-ui/uploader.png"><img src="phone-ui/uploader.png" alt="Uploader with Send amounts and its status" width="235"></a>
<a href="phone-ui/server.png"><img src="phone-ui/server.png" alt="Web server with Give Amounts and its status" width="235"></a>
</p>

## Watch and alarms

Open **Watch** from the full menu. Enabling **Wear OS** reveals its **Config** button on the same row. The web server has its own configuration button. **Kerfstok** shows its status button when enabled. The GadgetBridge test action appears in debug builds.

Open **Settings → Alarms** to find each alarm and its sound. Scroll to reach any controls below the visible area. The numbers in these examples are test data.

<p>
<a href="phone-ui/watch.png"><img src="phone-ui/watch.png" alt="Wear OS switch with its configuration button" width="235"></a>
<a href="phone-ui/alarms.png"><img src="phone-ui/alarms.png" alt="Alarms and separate sound options" width="235"></a>
<a href="phone-ui/more-alarms.png"><img src="phone-ui/more-alarms.png" alt="Additional alarms" width="235"></a>
</p>

## About the screenshots

The Android 11 emulator examples use simulated history or an empty graph, as indicated above. No physical sensor was paired. The standalone header uses a simulated reading. The Android header and dialog images come from Robolectric on Android 15 with simulated settings, placeholder accounts and example package names. The compact series menu was drawn separately with the native NanoVG code. These checks do not cover a physical glucose sensor, live uploads or alarm delivery.

[Review the controls and run the checks](ui-tests.md)

<details>
<summary>Compare the original and updated phone screens</summary>

The left image in each pair shows upstream `81f59687`. The right image shows the same task in this branch. Both graphs show the same simulated Saturday readings. The updated view also shows Sunday’s latest sample and its time. The example uses **Graph controls** in landscape.

| Task | Before | After |
| :---: | :---: | :---: |
| Find the right action | <a href="phone-ui/comparison/menu-before.png"><img src="phone-ui/comparison/menu-before.png" width="282" alt="Four columns of controls with three unlabeled checkboxes beside Scans, Stream and History"></a> | <a href="phone-ui/menu-wide.png"><img src="phone-ui/menu-wide.png" width="282" alt="Named groups for Juggluco, Glucose, Display and Time, with labels for each series"></a> |
| Look back without losing the latest reading | <a href="phone-ui/comparison/history-before.png"><img src="phone-ui/comparison/history-before.png" width="282" alt="Saturday’s glucose curve filling the display with no separate latest reading"></a> | <a href="phone-ui/comparison/history-after.png"><img src="phone-ui/comparison/history-after.png" width="282" alt="Saturday’s curve beside the latest sample of 126 mg/dL, rising, with Now highlighted"></a> |
| Identify original and calibrated readings | <a href="phone-ui/comparison/curves-before.png"><img src="phone-ui/comparison/curves-before.png" width="141" alt="Display menu with checkmarks and brackets beside Scans, Stream and History"></a> | <a href="phone-ui/comparison/curves-after.png"><img src="phone-ui/comparison/curves-after.png" width="141" alt="Compact menu with columns labeled Calibrated and Original"></a> |
| Open settings or change a switch | <a href="phone-ui/comparison/settings-before.png"><img src="phone-ui/comparison/settings-before.png" width="201" alt="Settings with buttons and checkboxes mixed throughout the screen"></a> | <a href="phone-ui/settings.png"><img src="phone-ui/settings.png" width="201" alt="Settings grouped by task, with arrows for submenus and switches for direct changes"></a> |
| Check where data is shared | <a href="phone-ui/comparison/exchange-before.png"><img src="phone-ui/comparison/exchange-before.png" width="201" alt="Receiver checkboxes and service buttons together on Exchange data"></a> | <a href="phone-ui/exchange.png"><img src="phone-ui/exchange.png" width="201" alt="Receiving apps, services and devices grouped separately with xDrip and LibreView marked active"></a> |
| Edit an amount | <a href="phone-ui/comparison/entry-before.png"><img src="phone-ui/comparison/entry-before.png" width="282" alt="Carbs editor with date and time separated by the meal button"></a> | <a href="phone-ui/comparison/entry-after.png"><img src="phone-ui/comparison/entry-after.png" width="282" alt="Carbs editor with adjacent date and time, separate keypad and a prominent Save button"></a> |
| Search for a reading | <a href="phone-ui/comparison/search-before.png"><img src="phone-ui/comparison/search-before.png" width="282" alt="Search filters with gray direction and Cancel buttons"></a> | <a href="phone-ui/comparison/search-after.png"><img src="phone-ui/comparison/search-after.png" width="282" alt="Aligned filters, hours and direction buttons with a separate keypad"></a> |
| Choose what to export | <a href="phone-ui/comparison/export-before.png"><img src="phone-ui/comparison/export-before.png" width="282" alt="Days field and data types above instructions and Help and Close"></a> | <a href="phone-ui/comparison/export-after.png"><img src="phone-ui/comparison/export-after.png" width="282" alt="Export options in a single panel with a separate keypad and highlighted Close"></a> |
| Review alarms | <a href="phone-ui/comparison/alarms-before.png"><img src="phone-ui/comparison/alarms-before.png" width="282" alt="Alarm thresholds and ringtone buttons spread across the view"></a> | <a href="phone-ui/comparison/alarms-after.png"><img src="phone-ui/comparison/alarms-after.png" width="282" alt="Each alarm is aligned with its threshold and ringtone, with the audio mode below"></a> |
| Configure a watch | <a href="phone-ui/comparison/watch-before.png"><img src="phone-ui/comparison/watch-before.png" width="282" alt="GadgetBridge with a generic Test button and two Config buttons for connections"></a> | <a href="phone-ui/comparison/watch-after.png"><img src="phone-ui/comparison/watch-after.png" width="282" alt="Named GadgetBridge test and grouped connections with separate Config buttons"></a> |

</details>
