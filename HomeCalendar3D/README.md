# Home Calendar 3D

Android Studio starter project for a customizable home-screen calendar widget.
Default Panchang location: **Varanasi, Uttar Pradesh, India**.

## Included
- Five home-screen widgets: Current Special Day, Upcoming Events, Date & Time, Month & Year, Weekly Calendar.
- Emerald/teal gradient widget background with a raised border treatment.
- Settings for main text size, text color, background color, and font family (Sans / Serif / Monospace).
- Automatic system date/time refresh and periodic widget refresh (Android launcher controls exact timing).
- Event data file at `app/src/main/assets/events.json`.

## Important Panchang limitation
This starter project does **not** calculate real Hindu tithi, nakshatra, sunrise, or festival dates. It deliberately displays `तिथि डेटा उपलब्ध नहीं` if no tithi value exists. Accurate Varanasi Panchang requires a trusted Panchang/astronomy data provider or a properly licensed astronomical calculation library, plus timezone and sunrise handling. Do not publish this as an authoritative Panchang until that part is implemented and tested against a trusted Varanasi calendar.

## Add/edit events
Edit `app/src/main/assets/events.json`. Dates use `DD-MM` format and each item can include:
- `festival`
- `jayanti`
- `day`
- `tithi`
- `name` (used by the upcoming-events widget)

The included January 1 entry is only a sample format, not a Hindu festival calendar. Replace or remove it with verified event data.

## Build APK
1. Install Android Studio and the Android SDK Platform 35.
2. Open this folder in Android Studio.
3. Allow Gradle sync to finish. Use JDK 17.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.
6. For distribution, create a signed release APK using **Build > Generate Signed Bundle / APK** and keep the signing key private and backed up.

## Add widgets
After installing, long-press an empty area of the phone home screen, open **Widgets**, find **Home Calendar 3D**, and add the widget you want. Resize it using the launcher's resize handles.

## Current limitations
- Android home-screen widgets are not unrestricted 3D scenes. They use system widget views, so this project provides a 3D-inspired gradient/glass look, not free 3D rotation or real-time animation.
- Widget updates are controlled by Android and the launcher to protect battery. The 30-minute periodic refresh is not a guaranteed exact schedule.
- Text/background/font settings are global and apply to all widget types. Per-widget independent themes, icon size controls, animated event ticker, and a verified full-year Hindu calendar are not implemented in this starter.
- The Month widget shows month/year rather than a full month grid; the Week widget shows the current weekday/date rather than seven separate date cells.
