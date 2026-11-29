<div align="center">

<img src="docs/img/icon.svg" width="84" alt="">

# Lock In Alarm

**An Android alarm that rings until you scan an NFC sticker or a printed QR code.**<br>
Put it in the bathroom. Now you're up.

[**Try to turn it off →**](https://aminechr54.github.io/lockin-alarm-android-app/) &nbsp;·&nbsp; [**Download the APK**](https://github.com/AmineChr54/lockin-alarm-android-app/releases/latest)

<a href="https://aminechr54.github.io/lockin-alarm-android-app/"><img src="docs/img/demo.webp" width="820" alt="The website's demo: the ringing phone is dragged onto the wrong tag, then onto the copper tag, and the sun comes up"></a>

</div>

Offline by design: no account, no server, **no internet permission**. Android 13+, with NFC or a camera.

| | | | |
|:-:|:-:|:-:|:-:|
| <img src="docs/img/alarms.webp" width="190" alt="List of alarms"> | <img src="docs/img/edit.webp" width="190" alt="Editing an alarm"> | <img src="docs/img/ring2.webp" width="190" alt="The alarm ringing"> | <img src="docs/img/stats.webp" width="190" alt="Statistics"> |
| Alarms | What stops it | Ringing | Your mornings |

## Features

**Getting you up**
- **Tags**: pair any NFC tag with a fixed ID (nothing is written to it), or a QR code: no NFC needed. Make one in the app and print it, or scan any printed one. Per alarm: any of its tags, a random one each morning, or all of them in order.
- **Shrinking snooze**: 5 → 3 → 1 min, optionally only by scanning a tag.
- **Awake check**: some minutes after the scan it asks "Still up?". No answer within 60 s and it rings again, without snoozes (up to 3 rounds).
- **Sunrise**: the screen brightens before the ring. Scan during it and it won't ring.
- **Sound build-up**: instant, 30 s, 60 s or 3 stages, with the volume forced to maximum if you like.
- **Escalate**: still ringing after a few minutes? The flashlight blinks, the vibration goes to full strength and the volume to max.

**Keeping you honest**
- **Commitment lock**: in the hours before it rings, an alarm can only get stricter (or up to 2 h earlier).
- **Slow way out**: lost the tag? After a minute of ringing you can type 11 sentences, about 5 min, while it keeps ringing.
- **Stats**: streaks and wake-up times, on the phone only.
- **Vacation mode**: no alarm rings until a day you pick. A locked alarm can't be paused.

**Reliability**
- **Bedtime check**: a notification tells you what would go wrong tonight (NFC or camera, notifications, Do Not Disturb, battery, volume, tag).
- **Reboot-proof**: rings before the first unlock, and up to 30 min late if the phone was off. Off for longer: a notification says it missed. The alarm volume goes back to what it was, even if the app was killed mid-ring.
- **Flexible**: several alarms, one time per weekday, skip once, another time just once, single dates. Own sound, photo and text.
- **Sharing**: send your setup as a `.lockin` file, without tags or stats.

**What it can't stop:** force-stopping the app, uninstalling it, or switching the phone off.

## Install

**[Download the latest APK](https://github.com/AmineChr54/lockin-alarm-android-app/releases/latest)** on your phone, open it, and allow installing from that app when Android asks. Updates install over it.

For automatic updates, add the repository URL to [Obtainium](https://obtainium.imranr.dev): it checks the releases here and offers each new version.

Then, on the phone:

1. Open it and go through **Before it works** (NFC or camera, notifications, full-screen alarm, Do Not Disturb access).
2. **Tags → Pair an NFC tag**, and hold the sticker to the back of the phone. NTAG213 or NTAG215 stickers work well. Pair a spare too.
   No NFC? **Tags → Make a QR code**, print it and tape it up. Don't keep a photo of it by the bed.
3. Create an alarm, choose its tag, and run **Test ring in 10 s** (silent) before you rely on it.

> Phone makers differ in how hard they kill background apps. If yours has a battery setting for single apps, allow Lock In Alarm to run unrestricted.

### Build it yourself

You need JDK 17+, the Android SDK (platform 37) and a phone with USB debugging.

```sh
git clone https://github.com/AmineChr54/lockin-alarm-android-app
cd lockin-alarm-android-app
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Set `ANDROID_HOME`, or put `sdk.dir=/path/to/Android/sdk` into `local.properties`. Your build is signed with your own debug key, so uninstall the downloaded APK before switching to it.

## Code

Kotlin and Jetpack Compose. Beyond AndroidX (including CameraX) and coroutines, only [ZXing](https://github.com/zxing/zxing) for reading and drawing QR codes; all of it works offline.

| | |
|---|---|
| `Model` `Schedule` `Session` `Lock` `Stats` `Pack` `Qr` | Pure Kotlin, unit-tested. `Session` holds the `Wake` state machine: (session, event, time) → what happens |
| `Engine` | Connects the rules to Android. Every edit goes through it, so the lock can't be bypassed |
| `AlarmService` `AlarmActivity` `Notify` | Sound, the full-screen alarm, the NFC reader and the QR camera |
| `Store` | Device-protected storage, readable before the first unlock |
| `ui/` | Screens |

```sh
./gradlew testDebugUnitTest
```

GitHub Actions runs the tests and builds the APK on every push. Pushing a `v*` tag builds a signed release and attaches the APK.

Debug builds have adb hooks for trying things without waiting for morning, see `MainActivity.debugHooks`. Faked tags and rings work on an emulator only:

```sh
adb shell am start -n app.lockinalarm/.MainActivity --es add_tag t1 --ei ring_in 1   # rings at the next full minute
adb shell am start -n app.lockinalarm/.MainActivity --es tag t1                      # "scan" it
```

## Website

`docs/` is the [site](https://aminechr54.github.io/lockin-alarm-android-app/): plain HTML, CSS and JavaScript without a build step. The phone, the tags and the sky are modelled in code with [three.js](https://threejs.org), which is bundled in `docs/vendor`. Nothing is loaded from other servers.

```sh
cd docs && python -m http.server
```

## License

[MIT](LICENSE). The bundled fonts and three.js keep their own licenses:

[Instrument Serif](https://github.com/Instrument/instrument-serif) and [Inter](https://github.com/rsms/inter) (SIL Open Font License), [three.js](https://github.com/mrdoob/three.js) (MIT), [ZXing](https://github.com/zxing/zxing) (Apache 2.0). The alarm tone is synthesized by `design/gen_tone.py`.
