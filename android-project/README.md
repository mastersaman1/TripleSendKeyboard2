# TripleSend Keyboard 2.0

Android IME with Persian/English layouts and a user-triggered triple-send helper.

## Build

Requires JDK 17, Android SDK 35, Gradle 8.9, Android Gradle Plugin 8.7.3.

```bash
gradle --no-daemon assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install and enable

1. Install the APK.
2. Open TripleSend Keyboard and enable/select the keyboard.
3. Enable **TripleSend ارسال سه‌باره** under Android Accessibility settings.
4. In a test chat, type a short message and tap **ارسال ×۳** once.

## Important compatibility note

The Accessibility service only clicks a visible, enabled, clickable control whose text or content description is one of: `Send`, `ارسال`, `ارسال پیام`, `فرستادن`, `Send message`, or `ارسال پیامک`. Messaging apps can expose different labels or non-standard UI controls. Therefore compatibility with Telegram, Rubika and Soroush Plus is not guaranteed until tested on the exact app versions/device. If the send control is not identified or text cannot be reinserted, the sequence stops rather than blindly tapping the screen.

The service starts only from the user's explicit tap on the keyboard button. It does not send messages in the background or to a selected recipient without the user's action.
