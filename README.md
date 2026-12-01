# TunningAPP

A free, open-source **guitar and bass** tuner and **metronome** for Android. No ads, no subscription, no account,
no internet permission. Audio is analysed on the device and never recorded or sent anywhere.

## Features

- **Guitar (6 and 7 strings) and bass (4 and 5 strings)**, each with many tunings:

  | Instrument | Tunings |
  |------------|---------|
  | Guitar 6 | Standard (EADGBE), Half step down, Standard D, Drop D, Drop C#, Drop C, Drop B, Open G, Open D, Open E, DADGAD |
  | Guitar 7 | Standard (BEADGBE), Half step down, Drop A, Standard A |
  | Bass 4 | Standard (EADG), Half step down, Standard D, Drop D, Drop C |
  | Bass 5 | Standard (BEADG), Half step down, Drop A |

- **Auto mode**: works out which string you're playing (the one closest in cents).
- **Manual mode**: tap a string to lock it as the target (useful when a string is far off); tap it again for auto.
- **External microphone**: pick the input from the 🎤 menu:
  - *Automatic*: the phone mic, or a wired headset if one is plugged in (Android's default).
  - **Wired (3.5 mm jack)** headset or mic adapter.
  - **USB / USB-C**: USB-C headsets, USB-C to jack adapters and USB audio interfaces for guitar.
  - **Bluetooth** headsets (classic and LE Audio, Android 12+). Bluetooth mics carry voice-quality
    audio, so low bass notes can be weak; for bass, a wired or USB input works better.
  - The list updates live when you plug or connect a device. If the selected one disconnects, the app goes back to Automatic.
- **Color palettes** from the 🎨 menu: System (Material You), Dark, Dark blue, Red, Dark red, Purple night, **Neon**, **Neon green**,
  **Neon blue**, **Green Neo**, Light.
  *Neon* is a dark violet background with electric-green accents, neon-blue outlines and violet selections. *Neon green*
  (lime on near-black), *Neon blue* (cyan on midnight blue) and *Green Neo* (terminal phosphor green on pure black, with green
  text) are dark too. On all four neon palettes the gauge needle and the metronome glow.
  The palettes are built for contrast: text keeps at least 4.5:1, "in tune" is always green and "off" is orange
  (or red on Light). Your choice is remembered.
- **Noise filter** (toggle, remembered): for noisy rooms. It ignores background noise (louder gate,
  stricter pitch check) and drops wrong readings such as octave jumps (median of the last 5 readings).
  The cost is about 0.1 s more delay, and you need to pluck a bit harder.
- **Reference tone**: tap *🔊 Reference tone* to hear the target note as a **plucked string**, so you can tune by ear.
  It plays the locked string (if none is locked, it locks the current or lowest string); tap another string to change the note.
  The note is synthesized on the device with [Karplus–Strong](https://en.wikipedia.org/wiki/Karplus%E2%80%93Strong_string_synthesis)
  plucked-string synthesis (no recorded samples) and re-plucked every 2.5 s. It sounds like a real guitar or bass string,
  stays within 1 cent of the target, and its overtones keep low bass notes audible on the phone speaker.
  It stops when you unlock the string or leave the app.
- **Input level meter** under the gauge: the signal level the tuner is analysing, in dBFS (0 dBFS = the loudest the input can take).
  The bar turns green while a pitch is detected and red (*Too loud*) when the input clips. Use it to place the phone
  or set the gain on an external interface: aim for roughly −30 to −10 dBFS while a string rings.
- Needle gauge (±50 cents) with a green in-tune zone (±5 cents), note name, cents offset and frequency.
- The screen stays on while the tuner is open, and the microphone is released when the app goes to the background.
- **Metronome tab** (next to *Tuner*). The microphone is off on this tab and only starts again when you go back to the tuner.
  - **Time signature**: 2/4, 3/4, 4/4, 2/8, 3/8, 4/8, 2/16, 3/16, 4/16.
  - **30–300 BPM**: the BPM counts the beat unit of the time signature (quarter notes in x/4, eighths in x/8, sixteenths in x/16).
    Set it with the slider, fine-tune with − / +, or tap the number and type it (Done/Enter or tap away to apply).
  - **Note value** (what each click is): Whole (redonda), Half (blanca), Quarter (negra), Eighth (corchea),
    Triplet (tresillo), 16th (semicorchea), Sextuplet (seisillo). Only the values that line up with the beats are shown
    (for example no half notes in 3/4); if a new time signature doesn't fit the current value, it switches to the beat note.
  - Three accents: a high click on beat 1 of the bar, a medium click on every beat, and a soft click on the subdivisions.
  - **Animation**: a ball sweeps left to right across the bar, pulses on every click, and lights up the ticks it passes
    (tall ticks are beats). It follows the audio output clock, so it stays in step with what you hear.
  - Changes made while it plays (BPM, time signature, note value) restart it from beat 1, and the animation keeps running.
  - The screen stays on while it plays, and it stops when the app goes to the background.

## How it works

| Layer | File | Role |
|-------|------|------|
| Audio | `audio/MicPitchSource.kt` | `AudioRecord` at 44.1 kHz float, 4096-sample sliding window, a new estimate every 2048 samples (~46 ms), exposed as a Kotlin `Flow` of pitch + RMS level. Routes to the chosen input device. |
| Audio | `audio/InputDevices.kt` | Live list of external inputs (wired, USB, Bluetooth) via `AudioDeviceCallback`. |
| Audio | `audio/ReferenceTone.kt` | `AudioTrack` playback of the reference pluck, re-plucked every 2.5 s, 20 ms fade on stop. |
| DSP | `dsp/PluckedString.kt` | Karplus–Strong plucked string with an all-pass for the fractional period, so the pitch is exact. |
| DSP | `dsp/MedianFilter.kt` | Running median used by the noise filter. |
| DSP | `dsp/PitchDetector.kt` | [YIN](http://audition.ens.fr/adc/pdf/2002_JASA_YIN.pdf) pitch detection with parabolic interpolation. Detects down to ~21 Hz (Drop A on 5-string bass is 27.5 Hz). |
| Model | `model/Pitch.kt`, `model/Tuning.kt` | Equal-temperament math (A4 = 440 Hz), note names, tunings and closest-string lookup. |
| Audio | `audio/AudioOut.kt` | Shared mono float `AudioTrack` builder for generated sound. |
| Audio | `audio/MetronomePlayer.kt` | Streams the click track and exposes the playback position that drives the animation. |
| DSP | `dsp/ClickTrack.kt` | Sample-accurate click timing (fractional period, no drift), bar/beat/subdivision accents, click synthesis. |
| Model | `model/Subdivision.kt`, `model/Meter.kt` | Metronome note values and time signatures (which values fit, clicks per bar). |
| UI | `ui/MainScreen.kt` | Tuner / Metronome tabs and the color menu. Only the visible tab is composed. |
| UI | `ui/TunerScreen.kt`, `ui/components/` | Jetpack Compose / Material 3 screen, tuning picker, gauge, level meter, string selector, input and color menus. |
| UI | `ui/MetronomeScreen.kt`, `ui/components/BeatBar.kt` | Metronome controls and the bar animation. |
| Theme | `ui/theme/Theme.kt`, `ui/theme/Glow.kt` | Color palettes, and the neon glow drawn by the gauge and metronome. |

## Run it on your PC (emulator)

1. In Android Studio, open **Tools → Device Manager** and click **+ → Create Virtual Device**.
2. Pick a phone (e.g. *Pixel 9 Pro*), choose a recent system image (download it if asked) and click **Finish**.
3. Select the virtual device in the toolbar device menu and press **Run ▶**.
4. To let the emulator hear your PC microphone, open the emulator's **⋯ (Extended controls) → Microphone**
   and turn on **"Virtual microphone uses host audio input"**. You have to turn it on again each time the emulator starts.
   Then play a note near your PC mic, or play a tuning-note video or tone generator on another device.

The emulator is fine for checking the screens and colors. Tuning accuracy and external mics (USB/Bluetooth) need a real phone.

## Install on your phone without a USB cable

### Option A: build the APK and send it as a file

1. In Android Studio: **Build → Generate App Bundles or APKs → Generate APKs** (older versions: *Build → Build Bundle(s) / APK(s) → Build APK(s)*).
   Or from a terminal in the project folder: `./gradlew assembleDebug`.
2. When it finishes, click **locate** in the notification, or open
   `app/build/outputs/apk/debug/app-debug.apk`.
3. Send the file to your phone in one of these ways:
   - **Quick Share** (Google's Windows app, Bluetooth/Wi-Fi): right-click the APK → *Send with Quick Share*.
   - **Google Drive**: upload it, then open it from the Drive app on the phone.
   - **Email**: attach it. Some mail services block `.apk` attachments; if that happens, zip it or use Drive.
   - Plain **Bluetooth** from Windows: *Settings → Bluetooth → Send or receive files*.
4. On the phone, open the APK. Android asks you to allow installs from that app (Files, Drive, Gmail…):
   tap **Settings → Allow from this source**, go back and tap **Install**.
   Play Protect may warn because the app isn't from the Play Store; choose **Install anyway**.

To update, install a new APK on top. Your settings are kept as long as the APK is built on the **same PC**,
because it's signed with that PC's debug key. An APK built on another PC needs the old app uninstalled first.

### Option B: wireless debugging (run straight from Android Studio over Wi-Fi)

1. Phone and PC on the same Wi-Fi.
2. On the phone, enable Developer options: *Settings → About phone → tap **Build number** 7 times*.
3. *Settings → System → Developer options → **Wireless debugging*** → turn it on.
4. In Android Studio, open the device menu → **Pair Devices Using Wi-Fi** and scan the QR code shown, with
   *Wireless debugging → Pair device with QR code* on the phone.
5. The phone now shows up as a device; press **Run ▶** as with a cable.

## Build & tests

Requirements: Android Studio (recent), Android SDK Platform 37.2 (Gradle downloads it automatically
when the SDK licenses are accepted), a device with Android 8.0+ (API 26).
Main libraries: Jetpack Compose BOM 2026.11.01, Material 3, Lifecycle 2.11.1, Activity 1.13.0, Kotlin Compose plugin 2.4.21, AGP 9.5.3.
Bluetooth input needs Android 12+.

- Build: `./gradlew assembleDebug`
- Unit tests (pitch detector, noise filter, level and note math, plucked reference pitch accuracy, metronome timing, accents and time signatures): `./gradlew testDebugUnitTest`

## Tips

- In a noisy room, turn on the **Noise filter**. Otherwise, pluck one string at a time. The reading is steadiest just after the attack.
- If the level meter stays grey and low, move the phone closer or raise the interface gain. If it shows *Too loud*, back off.
- Low bass notes need ~0.1 s to be detected, so let the string ring.
- For the most accurate bass tuning, use a wired/USB input or the phone mic close to the amp or body, not Bluetooth.

## Roadmap ideas

- Custom A4 reference (e.g. 432–446 Hz) and custom user tunings

## Inspiration

Open-source tuners that served as references: [thetwom/Tuner](https://github.com/thetwom/Tuner)
and [rohankhayech/Choona](https://github.com/rohankhayech/Choona). No code was copied from them.

## License

[MIT](LICENSE) © 2026 Juan Vazquez
