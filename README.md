# PetFinder

PetFinder is an Android app built to help users register pets and manage pet-related information. It includes a clean form-based interface for entering pet details and is designed with modern Android architecture patterns.

## Features

- Add new pets with details like name, breed, age, owner contact, and address
- Clean form layout with input validation for phone, numeric age, and text fields
- Modern UI components for a polished mobile experience
- Designed for smooth state handling across orientation changes

## What’s Included

- `activity_add_pet.xml` — registration form layout for pet details
- ViewModel-based data handling for state retention
- Material-inspired UI architecture for consistent design
- Lightweight structure suitable for extension into a full pet management app

## Technical Details

- Android language: Java / Kotlin compatible
- Minimum SDK: API 21 (Android 5.0)
- Target SDK: API 34/35
- Core libraries:
  - `androidx.appcompat` for compatibility
  - `androidx.lifecycle` for ViewModel / LiveData support
  - `androidx.constraintlayout` and `LinearLayout` for responsive layouts
  - `androidx.cardview` for modern card-style UI elements

## Project Structure

```
PetFinder/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/petfinder/
│   │   │   │   ├── AddPetActivity.java
│   │   │   │   ├── PetViewModel.java
│   │   │   │   └── PetAdapter.java
│   │   │   └── res/
│   │   │       ├── layout/
│   │   │       │   └── activity_add_pet.xml
│   │   │       └── values/
│   └── build.gradle.kts
└── README.md
```

## Installation

1. Open Android Studio.
2. Clone or import the project.
3. Sync Gradle to download dependencies.
4. Run the app on an emulator or a physical device (API 21+).

## Notes

This README focuses only on the `PetFinder` app documentation. The repository may contain other files and scripts that are not covered here.

---

Developed by Charles Pura.
