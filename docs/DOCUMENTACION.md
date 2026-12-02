# PetRescue App · Documentación técnica

[← Volver al README](../README.es.md) · [English version](DOCUMENTATION.md)

## Funcionalidades

| Función | Pantallas |
|---|---|
| Bienvenida, inicio de sesión y registro con Firebase Auth | `SplashActivity`, `OnboardingActivity`, `AuthActivity` |
| Mapa de reportes con filtros por tipo: perdido, avistado o encontrado | `MapActivity`, `AvistamientoAdapter` |
| Reportar un avistamiento con foto de la cámara, ubicación GPS y dirección automática (Geocoder) | `ReportActivity` |
| Registrar mascotas propias y marcarlas como perdidas | `MainActivity`, `AddPetActivity`, `PetAdapter` |
| Recibir notificaciones push | `PetRescueMessagingService` |

Las notificaciones las envían las Cloud Functions del repositorio [PetRescue-Page](https://github.com/santiagobarroso-code/PetRescue-Page) a **todos los usuarios que tienen las alertas activadas**; no se filtran por distancia.

## Arquitectura

```
Activities (UI + ViewBinding)
     ↕
FirebaseRepository (Flow y suspend fun con Coroutines)
     ↕
Firebase Auth · Cloud Firestore · Storage · Cloud Messaging
```

`FirebaseRepository` concentra la autenticación, la lectura y escritura en Firestore y la subida de fotos a Storage.

## Datos en Firestore

| Colección | Campos |
|---|---|
| `usuarios` | Perfil del usuario, `notifActivas` y `fcmToken` (para las alertas) |
| `mascotas` | `uid`, `nombre`, `especie`, `raza`, `edad`, `descripcion`, `fotoUrl`, `estado` (`en_casa` o `perdido`), `creadoEn` |
| `avistamientos` | `uid`, `tipo` (`perdido`, `avistado` o `encontrado`), `descripcion`, `telefono`, `lat`, `lng`, `direccion`, `fotoUrl`, `reportadoPor`, `creadoEn` |

El sitio web usa las mismas colecciones, así que la app y la web pueden compartir datos si se configuran con el mismo proyecto de Firebase.

## Estructura

```
app/src/main/java/com/petrescue/app/
├── ui/
│   ├── auth/          Splash e inicio de sesión
│   ├── onboarding/    Bienvenida
│   ├── map/           Mapa y reporte de avistamientos
│   └── dashboard/     Mis mascotas
├── data/
│   ├── model/         Pet, Avistamiento
│   └── repository/    FirebaseRepository
└── service/           PetRescueMessagingService (push)
```

## Configuración

1. Abre el proyecto en Android Studio.
2. Crea un proyecto en Firebase y registra la app con el paquete `com.petrescue.app`.
3. Descarga `google-services.json` y ponlo en `app/`. Está en el `.gitignore`: cada quien usa el suyo.
4. Activa **Authentication** (correo/contraseña), **Cloud Firestore**, **Storage** y **Cloud Messaging**.
5. Crea una llave de Google Maps en Google Cloud Console (Maps SDK for Android) y restríngela a tu app (paquete + huella SHA-1).
6. Agrégala en `local.properties`, en la raíz del proyecto. Ese archivo no se sube a git:

   ```properties
   MAPS_API_KEY=tu_llave
   ```

   `app/build.gradle` la lee y la pone en el `AndroidManifest.xml` al compilar.
7. Sincroniza Gradle y corre la app (minSdk 24, Android 7 o mayor). Para probar el reporte, en el emulador puedes fijar una ubicación en Puebla desde **Extended controls → Location**.
