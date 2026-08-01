# PetRescue App

> App Android para localizar, reportar y dar seguimiento a mascotas perdidas o abandonadas en la calle.

PetRescue permite a la comunidad reportar avistamientos de mascotas perdidas o abandonadas en un mapa en tiempo real, marcar a sus propias mascotas como perdidas, y recibir alertas push cuando hay un reporte cerca.

Este repositorio contiene la app móvil (Android/Kotlin). El dashboard web complementario vive en [PetRescue-Page](https://github.com/santiagobarroso-code/PetRescue-Page) — ambos comparten el mismo backend de Firebase.

---

## Demo

<!-- Agrega capturas aquí -->
| Onboarding | Login | Mapa de avistamientos | Reportar avistamiento | Mis mascotas |
|------------|-------|-------------------------|--------------------------|---------------|
| ![onboarding](screenshots/onboarding.png) | ![login](screenshots/login.png) | ![mapa](screenshots/mapa.png) | ![reportar](screenshots/reportar.png) | ![dashboard](screenshots/dashboard.png) |

---

## Funcionalidades

- **Onboarding y autenticación** — flujo de bienvenida + login/registro con Firebase Auth (`OnboardingActivity`, `AuthActivity`, `SplashActivity`)
- **Mapa de avistamientos en tiempo real** — visualiza reportes de mascotas perdidas, avistadas o encontradas sobre Google Maps, con filtros por tipo (`MapActivity`)
- **Reportar un avistamiento** — captura foto con la cámara, obtiene ubicación GPS/dirección (Geocoder) y sube el reporte (`ReportActivity`)
- **Gestión de mascotas propias** — registrar mascotas y marcarlas como perdidas (`AddPetActivity`, `MainActivity`, `PetAdapter`)
- **Notificaciones push** — recibe alertas cuando se crea un nuevo avistamiento cercano (`PetRescueMessagingService`)

---

## Arquitectura

```
UI (Activities)
     ↕
FirebaseRepository (capa de acceso a datos)
     ↕
Firebase Auth · Cloud Firestore · Firebase Storage · Cloud Messaging
```

- Repositorio único (`FirebaseRepository`) que centraliza auth, lectura/escritura en Firestore y subida de imágenes a Storage, expuesto como `Flow`/`suspend fun` para consumo con coroutines.
- Integración con Google Maps SDK y Google Play Services Location para geolocalización.

---

## Stack Tecnológico

| Tecnología | Uso |
|---|---|
| Kotlin + Coroutines/Flow | Lenguaje y manejo de asincronía |
| Google Maps SDK (Android) | Mapa de avistamientos |
| Google Play Services Location | Obtener ubicación del usuario |
| Firebase Auth | Autenticación |
| Cloud Firestore | Base de datos de mascotas y avistamientos |
| Firebase Storage | Fotos de mascotas y reportes |
| Firebase Cloud Messaging | Notificaciones push |
| Glide | Carga de imágenes |
| ViewBinding | Acceso a vistas |

---

## Modelo de Datos

```
Pet            → id, uid, nombre, especie, raza, edad, descripcion,
                  fotoUrl, estado ("en_casa" | "perdido"), creadoEn

Avistamiento   → id, uid, tipo ("perdido" | "avistado" | "encontrado"),
                  descripcion, telefono, lat, lng, direccion,
                  fotoUrl, reportadoPor, creadoEn
```

---

## Estructura del Proyecto

```
PetRescue-App/
└── app/src/main/java/com/petrescue/app/
    ├── ui/
    │   ├── auth/         # Splash, Onboarding, Login/Registro
    │   ├── map/           # Mapa, reportar avistamiento
    │   └── dashboard/     # Mis mascotas
    ├── data/
    │   ├── model/         # Pet, Avistamiento
    │   └── repository/    # FirebaseRepository
    └── service/            # PetRescueMessagingService (push)
```

---

## Instalación y Configuración

**1.** Clona el repositorio:
```bash
git clone https://github.com/santiagobarroso-code/PetRescue-App.git
```

**2.** Abre la carpeta en Android Studio.

**3.** Crea tu propio proyecto en [Firebase Console](https://console.firebase.google.com/), registra la app con el applicationId `com.petrescue.app`, descarga tu `google-services.json` y colócalo en `app/`.

**4.** Habilita en Firebase Console:
- Authentication → Email/Password
- Cloud Firestore
- Storage
- Cloud Messaging

**5.** Agrega tu API key de Google Maps en el manifest/local.properties según la [documentación oficial](https://developers.google.com/maps/documentation/android-sdk/get-api-key).

**6.** Sincroniza Gradle y ejecuta la app.

## Notas

- Proyecto orientado a resolver un problema real de la comunidad (mascotas perdidas/abandonadas).
- Comparte backend de Firebase con el dashboard web [PetRescue-Page](https://github.com/santiagobarroso-code/PetRescue-Page).
