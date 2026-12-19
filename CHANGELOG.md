## 1.2.0

- Android: the keyboard listener is registered again whenever there is both an activity and a Dart listener, in either order. An activity attached again (a configuration change, another activity taking the engine) or a stream listened to before the activity was attached used to report nothing.
- Android: each registration reports the keyboard's current state at once; `onCancel` and engine detach unregister the layout listener.
- iOS: Swift Package Manager support (`ios/keyboard_utils_plugin/Package.swift`); the CocoaPods podspec reads the same sources and ships the privacy manifest.

## 1.1.2

- Flutter Android build update, flutter 3.38.5 base

## 1.1.0

- Flutter swift plugin fix

## 1.0.0

- fork keyboard_utils_fork 1.0.1
