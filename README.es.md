# PetRescue · App Android

[English](README.md) · **Español** · [📄 Ver documentación técnica](docs/DOCUMENTACION.md)

PetRescue es una app Android para reportar y encontrar mascotas perdidas en Puebla. La comunidad reporta avistamientos con foto y ubicación en un mapa, y cada usuario puede registrar sus mascotas y marcarlas como perdidas.

Proyecto académico en equipo de 2 personas para la materia Temas Selectos 2, UDLAP (marzo – mayo 2026). El sitio web y las notificaciones automáticas están en [PetRescue-Page](https://github.com/santiagobarroso-code/PetRescue-Page).

![Inicio de sesión de la app y registro de una mascota en la versión móvil del sitio](docs/screenshots/03.webp)

## Tecnología

Kotlin · Coroutines/Flow · Google Maps SDK · Play Services Location · Firebase Authentication · Cloud Firestore · Firebase Storage · Firebase Cloud Messaging · Glide · ViewBinding

## Cómo correrlo

1. Abre el proyecto en Android Studio.
2. Crea un proyecto en Firebase, registra la app con el paquete `com.petrescue.app` y pon tu `google-services.json` en `app/`.
3. Activa **Authentication** (correo/contraseña), **Cloud Firestore**, **Storage** y **Cloud Messaging**.
4. Agrega tu llave de Google Maps en `local.properties`:

   ```properties
   MAPS_API_KEY=tu_llave
   ```

5. Sincroniza Gradle y corre la app (Android 7 o mayor).

## Equipo

Proyecto en equipo de 2 personas; los dos trabajamos como desarrolladores full stack (app, sitio web y Cloud Functions).

- **Santiago Barroso:** desarrollador full stack. · [Portafolio](https://santiagobarroso-code.github.io/projects/petrescue)

---

© 2026 Equipo de PetRescue. Todos los derechos reservados. Este código se comparte solo como muestra de trabajo.
