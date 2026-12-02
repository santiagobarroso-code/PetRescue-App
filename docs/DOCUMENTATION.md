# PetRescue App · Technical documentation

[← Back to README](../README.md) · [Versión en español](DOCUMENTACION.md)

## Features

| Feature | Screens |
|---|---|
| Welcome, sign in and sign up with Firebase Auth | `SplashActivity`, `OnboardingActivity`, `AuthActivity` |
| Report map with filters by type: lost, sighted or found | `MapActivity`, `AvistamientoAdapter` |
| Report a sighting with a camera photo, GPS location and automatic address (Geocoder) | `ReportActivity` |
| Register your own pets and mark them as lost | `MainActivity`, `AddPetActivity`, `PetAdapter` |
| Receive push notifications | `PetRescueMessagingService` |

Notifications are sent by the Cloud Functions in the [PetRescue-Page](https://github.com/santiagobarroso-code/PetRescue-Page) repository to **all users who have alerts turned on**; they are not filtered by distance.

## Architecture

```
Activities (UI + ViewBinding)
     ↕
FirebaseRepository (Flow and suspend fun with Coroutines)
     ↕
Firebase Auth · Cloud Firestore · Storage · Cloud Messaging
```

`FirebaseRepository` handles authentication, reading and writing in Firestore, and photo uploads to Storage.

## Data in Firestore

| Collection | Fields |
|---|---|
| `usuarios` | User profile, `notifActivas` and `fcmToken` (for alerts) |
| `mascotas` | `uid`, `nombre`, `especie`, `raza`, `edad`, `descripcion`, `fotoUrl`, `estado` (`en_casa` or `perdido`), `creadoEn` |
| `avistamientos` | `uid`, `tipo` (`perdido`, `avistado` or `encontrado`), `descripcion`, `telefono`, `lat`, `lng`, `direccion`, `fotoUrl`, `reportadoPor`, `creadoEn` |

The website uses the same collections, so the app and the website can share data if they are set up with the same Firebase project.

## Structure

```
app/src/main/java/com/petrescue/app/
├── ui/
│   ├── auth/          Splash and sign in
│   ├── onboarding/    Welcome
│   ├── map/           Map and sighting reports
│   └── dashboard/     My pets
├── data/
│   ├── model/         Pet, Avistamiento
│   └── repository/    FirebaseRepository
└── service/           PetRescueMessagingService (push)
```

## Setup

1. Open the project in Android Studio.
2. Create a Firebase project and register the app with the package `com.petrescue.app`.
3. Download `google-services.json` and put it in `app/`. It is in `.gitignore`: everyone uses their own.
4. Turn on **Authentication** (email/password), **Cloud Firestore**, **Storage** and **Cloud Messaging**.
5. Create a Google Maps key in Google Cloud Console (Maps SDK for Android) and restrict it to your app (package + SHA-1 fingerprint).
6. Add it to `local.properties`, in the project root. That file is not pushed to git:

   ```properties
   MAPS_API_KEY=your_key
   ```

   `app/build.gradle` reads it and puts it in `AndroidManifest.xml` at build time.
7. Sync Gradle and run the app (minSdk 24, Android 7 or later). To test reports on the emulator, you can set a location in Puebla from **Extended controls → Location**.
