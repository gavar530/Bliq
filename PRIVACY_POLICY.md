# Privacy Policy for Bliq

**Effective Date:** December 5, 2026

**Bliq** ("the App") is a 100% offline Android application designed to display large text, numbers, and visual animations on your device screen.

## 1. Data Collection
Bliq **does not collect, transmit, sell, or share** any personal or non-personal user data.
- The App requests **no internet permission** (`android.permission.INTERNET` is not present in the manifest).
- The App contains **no advertisements, no analytics SDKs, and no third-party tracking libraries**.

## 2. Local Storage
All text history, pinned items, and display preferences (colors, animations, font styles) are stored **exclusively on your device** using Android's local Room SQLite database and Jetpack DataStore. You can delete individual items or clear your history at any time inside the App.

If you have Android's Auto Backup turned on, Android itself may include the App's local data in your own Google backup so it can be restored on a new phone. This is controlled by your device settings; the App does not send data anywhere.

## 3. Backup and Restore Files
The optional Backup (Export) / Restore (Import) feature writes or reads a file that **you choose** through Android's system file picker. The App has no access to any other file and needs no storage permission. What you do with the exported file is up to you.

## 4. Children's Privacy
Because Bliq collects zero data and operates completely offline, it is safe for users of all ages.

## 5. Contact
If you have questions about this Privacy Policy, please open an issue on the public GitHub repository where Bliq is hosted.
