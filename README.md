# PetRescue · Android app

**English** · [Español](README.es.md) · [📄 View technical documentation](docs/DOCUMENTATION.md)

PetRescue is an Android app to report and find lost pets in Puebla. The community reports sightings with a photo and location on a map, and each user can register their pets and mark them as lost.

Academic project by a team of 2 for the Selected Topics 2 course, UDLAP (March – May 2026). The website and the automatic notifications are in [PetRescue-Page](https://github.com/santiagobarroso-code/PetRescue-Page).

![App sign in and pet registration on the mobile version of the website](docs/screenshots/03.webp)

## Tech stack

Kotlin · Coroutines/Flow · Google Maps SDK · Play Services Location · Firebase Authentication · Cloud Firestore · Firebase Storage · Firebase Cloud Messaging · Glide · ViewBinding

## How to run it

1. Open the project in Android Studio.
2. Create a Firebase project, register the app with the package `com.petrescue.app` and put your `google-services.json` in `app/`.
3. Turn on **Authentication** (email/password), **Cloud Firestore**, **Storage** and **Cloud Messaging**.
4. Add your Google Maps key in `local.properties`:

   ```properties
   MAPS_API_KEY=your_key
   ```

5. Sync Gradle and run the app (Android 7 or later).

## Team

Team project with 2 members; we both worked as full stack developers (app, website and Cloud Functions).

- **Santiago Barroso:** full stack developer. · [Portfolio](https://santiagobarroso-code.github.io/projects/petrescue)

---

© 2026 PetRescue team. All rights reserved. This code is shared only as a work sample.
