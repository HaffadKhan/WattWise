# WattWise – Smart Electricity Usage & Bill Analyzer

**WattWise** is an Android application built in Java as part of my 5th semester Software Construction & Development (SCD) project. It is my first complete Android app, developed from scratch to help Pakistani households understand their electricity usage and estimate their monthly K-Electric bill.

## Features
- Daily meter reading tracking with undo support
- Real K-Electric bill calculation (Fixed, slab rates, UQA, FCA, PHL, Duty, Sales tax, MUCT, late fee)
- Bill forecasting based on current usage and billing cycle
- Monthly budget ring with color-coded status
- High usage alerts and slab warnings via notifications
- Appliance-wise energy consumption with share comparison against meter units
- Monthly reports with a custom heatmap calendar, history, and PDF export
- Personalised and dynamic energy-saving tips
- Profile and settings management, including editable billing cycle day
- Light/Dark theme support with an in-app theme toggle

## Tech Stack
- **Language:** Java
- **Platform:** Android (min SDK 24, target SDK 37)
- **Storage:** SQLite (via SQLiteOpenHelper)
- **Architecture:** UI → Logic → Data (Repository pattern)
- **UI:** XML layouts, Material Components, custom views (`BudgetRingView`, `HeatmapView`)
- **PDF:** Android `PdfDocument` (A4) with `FileProvider`
- **Testing:** JUnit (29 unit tests, Test Suite)
- **Concepts demonstrated (LIS):** Multithreading, inter-thread synchronization (wait/notify), ReentrantLock & deadlock handling, generics, immutability, Abstract Data Types, exception handling, TDD, and clean code practices.

## Getting Started
1. Clone this repository.
2. Open the project in Android Studio.
3. Sync Gradle and run on an Android device (API 24+).

## Note
This app provides estimates only. Actual K-Electric bills may differ due to tariff updates, FCA months, and government taxes.

## Download
[Download APK v1.0](https://github.com/HaffadKhan/WattWise/releases/download/v1.0/app-debug.apk)
