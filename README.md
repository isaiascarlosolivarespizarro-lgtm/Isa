# Pasajero 🚕

Aplicación Android nativa (Kotlin) de **solicitud de viajes** estilo Uber / DiDi,
enfocada exclusivamente en el **pasajero**. Funciona en **modo DEMO** (sin backend),
y queda preparada para una futura integración con **Firebase** y con las apps
**Chofer** y **Central**.

## Características

- **Autenticación**: pantalla de bienvenida animada, inicio de sesión con Google
  (con _fallback_ DEMO automático), sesión persistente y cierre de sesión.
- **Mapa principal** con **Geoapify** (tiles claro/oscuro), ubicación actual,
  marcador del pasajero y botón para centrar.
- **Barra "¿A dónde vas?"** que abre un _bottom sheet_ elegante con:
  origen, destino, **autocompletado Geoapify**, accesos rápidos (Casa / Trabajo)
  y destinos recientes.
- **Solicitud de viaje**: cálculo de **ruta**, **distancia** y **tiempo estimado**
  con la Routing API de Geoapify; lista de **conductores simulados** cercanos con
  selección manual o automática y confirmación.
- **Estados del viaje** (paneles flotantes animados):
  1. Buscando conductor
  2. Conductor asignado
  3. Conductor en camino
  4. Conductor llegó
  5. Viaje iniciado
  6. Viaje finalizado
- **Material Design 3**, modo claro/oscuro, esquinas redondeadas, sombras suaves
  y animaciones fluidas. Diseño responsive (teléfonos y tablets).

## Tecnologías

Kotlin · Material 3 · MVVM · Navigation Component · LiveData · Coroutines ·
Retrofit · Google Sign-In · osmdroid (tiles Geoapify) · Geoapify
(Geocoding / Autocomplete / Routing / Reverse).

## Arquitectura (MVVM)

```
ui/            Activities, Fragments, BottomSheets, Adapters
  ride/        RideViewModel (estado del flujo) + DestinationSheet
  map/         MapFragment (mapa + paneles de viaje)
  auth/, main/ Welcome / Main / Splash / Menu
data/
  model/       GeoPoint, Place, Driver, Route, Trip(+TripState), UserAccount
  remote/      Retrofit (GeoapifyApi) + DTOs
  repository/  GeoapifyRepository, AuthRepository, DemoRepository
  SessionManager (sesión en SharedPreferences)
util/          Resource, extensiones, GeoapifyTileSource
```

## Cómo abrir

1. Abre el proyecto en **Android Studio** (Get from Version Control o abre la carpeta).
2. Android Studio generará `local.properties` con la ruta de tu SDK.
3. Ejecuta la configuración **app** en un emulador o dispositivo (minSdk 24).

## Clave de Geoapify

La clave se define en `app/build.gradle` como `GEOAPIFY_API_KEY` (BuildConfig).
Reemplázala por la tuya para producción.

## Google Sign-In real

Por defecto la app corre en **modo DEMO**. Para activar Google Sign-In real,
configura `GOOGLE_WEB_CLIENT_ID` en `app/build.gradle` con el Web Client ID de tu
proyecto de Google Cloud / Firebase.

## Estado

Modo DEMO — sin Firebase todavía. Datos de conductores, vehículos, ubicaciones,
recientes e historial de estados son simulados.
