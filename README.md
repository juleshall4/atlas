<div align="center">

<img src="assets/icon.png" width="112" alt="Atlas app icon">

### Atlas

![Version 2.1.0](https://img.shields.io/badge/version-2.1.0-111111?style=flat-square)

**A toolkit to power up your Unihertz Titan 2 Elite!**

</div>

Atlas is an open-source toolkit for the Unihertz Titan 2 Elite. Each feature works independently. You can turn each setting on or off, so you use only the features that you want. More features are always in development.

## Features

### Swipe typing

<p align="center">
  <img src="assets/demo.gif" height="290" alt="Swiping across the Titan 2 Elite's physical keys to type">
  <img src="assets/demos/swipe.gif" height="290" alt="Swiping 'What a time to be alive' across the keys, with a light tap for 'a'">
  <img src="assets/screenshots/saved-words.png" height="290" alt="Saved words list with everyday words Atlas has learned">
</p>

The Titan 2 Elite's keys double as a touchpad, so you can swipe words without pressing them, on-device with FUTO's models.

- **Alternative words:** Tap another word on the strip to replace a swipe.
- **Tap keys:** Lightly tap chosen keys to type words like "a" and "I" without breaking your swipe flow.
- **Personal dictionary:** Learns your words, which you can edit, export and import.

> **Languages:** Swipe typing supports only English. Each new language needs its own trained models and a lot of testing, which is a very large task.

### Speech to text

<p align="center">
  <img src="assets/demos/speech.gif" height="290" alt="Pressing Fn twice, speaking while a waveform moves in the strip, then 'Running ten minutes late, see you at the station.' appears">
</p>

Press Fn twice and speak. Atlas types what you say. It works without the internet, so everything you say stays on your phone.

Download a speech model from the [guide](https://apps.julian-hall.com/atlas/downloads/speech/), then add it in **Keyboard**. Some models understand more than 20 European languages, as well as English.

### Keyboard

<p align="center">
  <img src="assets/demos/typing.gif" height="290" alt="Typing 'i dont think pineapple belongs on pizza' with corrections, suggestions and a double-space full stop">
  <img src="assets/demos/details.gif" height="290" alt="Typing 'Email me at sam.' and touching the saved email address in the strip, then typing '0770' and touching the saved phone number">
</p>

<p align="center">
  <img src="assets/demos/emoji.gif" height="290" alt="Pressing Sym, swiping down to hands and across two pages to add 🤙 to 'Call me later'">
  <img src="assets/demos/cursor.gif" height="290" alt="Moving the cursor with the space bar to add a word mid-sentence">
</p>

Atlas also improves normal typing on the physical keys, with or without swipe typing.

- **Word suggestions:** Suggestions as you type, and predictions for the next word.
- **Spelling corrections:** British or American English.
- **Auto-capitalisation:** Capitals at the start of each sentence.
- **Auto-punctuation:** Fixes "i" to "I", "dont" to "don't" and stray spaces before punctuation.
- **Auto-suggestions:** Save up to 3 email addresses and a phone number. Atlas suggests them in forms and as you start to type them.
- **Emoji:** Press Sym, then type a word to search.
- **Cursor control:** Rest on the space bar, then slide left or right.

### Shortcuts

Use the physical keys to open apps and edit text. Set them up in **Shortcuts**.

- **Quick open:** Give each app a letter, then hold Fn and press it to open the app. You can also tap Fn, then press the letter within a second.
- **Actions:** Hold Alt and press a key to undo, redo, copy, cut, paste and more.

### Audio

Atlas can also make the Titan 2 Elite's loudspeaker sound better. Open **Audio**.

- **Better media:** The speaker sounds fuller and clearer for music, video and games, with no distortion at high volume. Headphones and Bluetooth stay as they are.
- **Clearer calls:** Clearer voices in WhatsApp and other app calls on the speaker. This needs one adb command:

  ```sh
  adb shell pm grant com.atlas android.permission.DUMP
  ```

For details on each feature, read the [guide](https://apps.julian-hall.com/atlas/).

## Requirements

- Unihertz Titan 2 Elite
- Android 14 or later

## Install

The latest APK is in [releases](https://github.com/juleshall4/atlas/releases).

I recommend that you install Atlas with [Obtainium](https://github.com/ImranR98/Obtainium). Then you receive each update.

1. Install [Obtainium](https://github.com/ImranR98/Obtainium/releases).
2. In Obtainium, touch **Add App**.
3. Paste this URL as the app source, then touch **Add**:

   ```text
   https://github.com/juleshall4/atlas
   ```

4. Touch **Install**.

## Privacy

All data stays on your device. Atlas does not connect to the internet. Nobody, including me, can see your data.

Atlas does not learn words from password, email, URL or private fields.

Atlas uses the microphone only for speech to text. It changes your speech to text on your phone and does not keep the recording.

Atlas shows over other apps only to read touches on the Titan 2 keys. It never reads the screen. You can turn off the silent notification that Android shows for this.

The adb permission for calls lets Atlas find app calls in `dumpsys audio`. It reads nothing else from it.

## Contributing

Thank you for your interest in Atlas! All help is welcome. Before you write code, please read the [contributing guide](CONTRIBUTING.md).

1. **Open an issue.** Tell me about bugs, ideas and questions in an issue.
2. **Use a template.** Select **Bug** or **Feature**. The template adds the label for you.
3. **Wait for a reply.** I read each issue. If I approve it, we agree who does the work.
4. **Test on a Titan 2 Elite.** Please test each pull request on a real device.
5. **Open a pull request.** Link it to the approved issue.

Not a developer? You can still help! To send a bug report or an idea, open **Send feedback** in Atlas.

## Credits

Atlas uses these projects:

- [Ink](https://github.com/No-Scrolling/ink): the app framework, an awesome tool built by my best friend, [vandamd](https://github.com/vandamd) (MIT)
- [FUTO Swipe](https://gitlab.futo.org/keyboard/swipe-library): swipe recognition (GPL-3.0)
- [FUTO Keyboard](https://github.com/futo-org/android-keyboard): word prediction (FUTO Source First)
- [FUTO Swipe models](https://huggingface.co/futo-org/futo-swipe): swipe typing models (FUTO Model Weights)
- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx): speech recognition (Apache 2.0)
- [ONNX Runtime](https://onnxruntime.ai): runs the speech models, part of sherpa-onnx (MIT)
- [Apache Commons Compress](https://commons.apache.org/proper/commons-compress/): unpacks speech models (Apache 2.0)
- [AOSP dictionaries](https://codeberg.org/Helium314/aosp-dictionaries/src/branch/main/dictionaries/main_en_gb.dict): British English dictionary (Apache 2.0)
- [Inter](https://github.com/rsms/inter): typeface (SIL Open Font Licence)
- [Remix Icon](https://github.com/Remix-Design/RemixIcon): icons (Apache 2.0)

Speech model credits are on the [downloads page](https://apps.julian-hall.com/atlas/downloads/speech/).

## License

This project uses the GNU General Public License v3.0 (GPL-3.0-only). For more information, see the [LICENSE](LICENSE) file.
