# TracksClient – REST Client in Android (DSA)

App Android (Java) que consume el servicio **Tracks** del backend del curso
([rest-example](https://github.com/EETAC-ENTEL-DSA/rest-example)) mediante **Retrofit**.

## Funcionalidades

1. **Listado de canciones** del servicio en un `RecyclerView` (`GET /tracks`).
2. **Añadir canciones** con el botón "Añadir canción" (`POST /tracks`).
3. **Editar**: al tocar una canción de la lista se abre `TrackActivity` con sus campos editables (`PUT /tracks`).
4. **Eliminar** una canción desde `TrackActivity` (`DELETE /tracks/{id}`).

Además:
- **Loader** ("Cargando…") mientras se hace la petición.
- **Pantalla de error** con botón "Reintentar" si no hay conexión o el servidor responde con error.
- La lista se recarga al volver de la pantalla de detalle (`onResume`).
- Solo orientación vertical (portrait).
- **OkHttp** con `HttpLoggingInterceptor`: cada petición y respuesta aparece en el Logcat.

## Estructura

```
app/src/main/java/edu/upc/dsa/tracksclient/
├── MainActivity.java      Lista (RecyclerView), loader, error, botón añadir
├── TrackActivity.java     Crear / editar / eliminar una canción
├── TrackAdapter.java      Adapter + ViewHolder del RecyclerView
├── api/
│   ├── ApiClient.java     Retrofit + OkHttp (Singleton). BASE_URL = http://10.0.2.2:8080/dsaApp/
│   └── TrackService.java  Interfaz Retrofit con las 4 rutas
└── models/
    └── Track.java         id, title, singer
app/src/main/res/layout/
├── activity_main.xml
├── activity_track.xml
└── item_track.xml         Una fila de la lista
```

Las dependencias están en el Gradle **de la app** (`app/build.gradle`), con `implementation`:
appcompat, recyclerview, retrofit, converter-gson, okhttp y logging-interceptor.

## Cómo ejecutarlo

1. Arrancar el backend: abrir `rest-example` en IntelliJ y ejecutar `Main.java`
   (Swagger en http://localhost:8080/swagger/).
2. Abrir este proyecto en Android Studio y ejecutarlo en el emulador.
   El emulador accede al `localhost` del ordenador con la IP `10.0.2.2`.
   En un móvil real hay que cambiar `BASE_URL` en `ApiClient.java` por la IP del ordenador.

## Estado

- Probado en el emulador (Pixel 7, Android 15): listar, editar y eliminar canciones contra el backend,
  validación de campos vacíos, loader, pantalla de error y "Reintentar".
- Añadir canción implementado con `POST /tracks` (mismo flujo que editar).
- Problemas encontrados:
  - En Android 15 (targetSdk 35) la barra de título tapaba el contenido: se ha desactivado el modo
    edge-to-edge forzado en `res/values-v35/themes.xml`.
  - El backend del ejemplo responde `201` también en los `GET` y no devuelve
  cuerpo en `PUT`/`DELETE` (por eso esas llamadas son `Call<Void>`).
- Pendiente: nada de lo pedido en la tarea.

## Capturas

| Lista de canciones | Editar canción | Error sin conexión |
|---|---|---|
| ![](capturas/01-lista-de-tracks.png) | ![](capturas/02-editar-track.png) | ![](capturas/03-error-sin-conexion.png) |
