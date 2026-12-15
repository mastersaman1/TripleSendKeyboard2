# TripleSend Keyboard 1.1

Android input method with a dark Persian/English keyboard and a user-triggered three-send helper.

## Build

Requires JDK 17, Android SDK 35, Gradle 8.9, and Android Gradle Plugin 8.7.3.

```bash
gradle --no-daemon assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install and enable

1. Install `TripleSend-Keyboard-v1.1.apk`.
2. Open TripleSend Keyboard and enable it in Android keyboard settings.
3. Choose TripleSend from the keyboard picker.
4. Open Android Accessibility settings and enable **TripleSend ارسال سه‌باره**.
5. In a test chat, type a short message and tap **ارسال ۳ پیام** once.

## What changed in 1.1

- Redesigned dark keyboard keys and row spacing.
- Standard Persian key order and English QWERTY layout.
- Numeric/symbol layout and language toggle.
- Improved send-button lookup by checking clickable parent controls.
- Added short retries and clearer stop messages if a send control or text field cannot be found.
- Increased app version code so it can update an earlier 1.0 installation.

## Compatibility and safety

The Accessibility service only starts after the user's explicit tap on **ارسال ۳ پیام**. It looks for a visible, enabled, clickable control with a send-related label (for example `Send`, `ارسال`, or `ارسال پیام`). Messaging apps may expose different labels or custom controls, so compatibility with Telegram, Rubika, and Soroush Plus is not guaranteed until tested on the exact app versions and device.

If the send control is not identified or text cannot be reinserted, the sequence stops. The app does not use a blind screen-coordinate tap. Text is read from the active input field and is not sent to any server by this keyboard.
