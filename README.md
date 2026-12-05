# Monitoreo de Pacientes

App Android hecha en Kotlin con Jetpack Compose para la entrega de cierre de Desarrollo de Aplicaciones Móviles. Sigue el patrón MVVM y tiene tres pestañas: lectura del acelerómetro, registro local de pacientes con Room y consulta de reportes en una API REST con Retrofit.

- **Autor:** Daniel Santiago Cabrera Vela (trabajo individual)
- **Docente:** Andrés Mauricio Vélez Valencia
- **Universidad Tecnológica de Pereira**

<p align="center">
  <img src="docs/capturas/demo.gif" alt="Demostración de la app" width="300"/>
</p>

## Qué hace la app

En la pestaña de **Sensores** se ven en tiempo real los ejes X, Y y Z del acelerómetro y la magnitud total. Con esa magnitud la app indica si el paciente está en reposo, en movimiento o si hubo un movimiento brusco que podría ser una caída.

En **Pacientes** hay un formulario para registrar nombre, documento, edad y diagnóstico. Los registros quedan guardados en SQLite y se muestran en una lista donde cada uno se puede eliminar.

En **Reportes** la app descarga una lista de publicaciones desde JSONPlaceholder con un GET y permite publicar reportes nuevos con un POST. Mientras espera muestra un indicador de carga, y si no hay conexión muestra un mensaje de error con opción de reintentar.

## Tecnologías

Kotlin, Jetpack Compose con Material 3, Navigation Compose, ViewModel con StateFlow, Room con KSP, Retrofit con GsonConverterFactory, corrutinas de Kotlin y la API SensorManager de Android.

## Arquitectura

La vista no toca los datos directamente. Cada pantalla le avisa al ViewModel lo que hizo el usuario, el ViewModel consulta Room o Retrofit y devuelve el resultado como un `StateFlow` que la pantalla observa. Cuando el estado cambia, Compose vuelve a dibujar.

```mermaid
flowchart TB
    MA["MainActivity"] --> NAV["AppNavigation<br/>Scaffold + NavigationBar + NavHost"]

    subgraph VIEW["View - Jetpack Compose"]
        S["SensoresScreen"]
        P["PacientesScreen"]
        R["ReportesScreen"]
    end

    NAV --> S
    NAV --> P
    NAV --> R

    subgraph VM["ViewModel"]
        PVM["PacientesViewModel<br/>StateFlow con la lista de pacientes"]
        RVM["ReportesViewModel<br/>StateFlow de ReportesUiState"]
    end

    subgraph DATA["Data"]
        DAO["PacienteDao"] --> DB[("AppDatabase<br/>SQLite")]
        API["ApiService<br/>Retrofit + Gson"] --> NET[("JSONPlaceholder<br/>API REST")]
    end

    SM["SensorManager<br/>Acelerómetro"]

    S -->|"registra / libera con DisposableEffect"| SM
    SM -->|"SensorEvent: X, Y, Z"| S

    P -->|"eventos: guardar / eliminar"| PVM
    PVM -->|"estado: lista y formulario"| P
    PVM -->|"suspend insertar / eliminar"| DAO
    DAO -->|"Flow de la tabla pacientes"| PVM

    R -->|"eventos: recargar / publicar"| RVM
    RVM -->|"estado: Cargando, Exito o Error"| R
    RVM -->|"suspend GET / POST"| API
    API -->|"lista de reportes / reporte creado"| RVM
```

En la parte de pacientes, la consulta del DAO devuelve un `Flow`, así que después de insertar o borrar, Room emite la lista nueva sola y la pantalla se actualiza sin recargar nada. En reportes, el ViewModel pasa por los estados de una `sealed interface` (`Cargando`, `Exito` y `Error`) y la pantalla usa un `when` para decidir qué mostrar.

### Paquetes

```
com.dcsantiago567.monitoreopacientes/
├── MainActivity.kt
├── model/            LecturaSensor, Reporte
├── data/
│   ├── local/        PacienteEntity, PacienteDao, AppDatabase
│   └── remote/       ApiService, RetrofitClient
├── viewmodel/        PacientesViewModel, ReportesViewModel, ReportesUiState
├── view/             SensoresScreen, PacientesScreen, ReportesScreen, theme/
└── navigation/       Pantalla, AppNavigation
```

### Navegación

La barra inferior usa `NavigationBar` de Material 3 con un `NavHost`. Para no perder el estado al cambiar de pestaña, cada navegación guarda el estado de la pestaña que se deja y lo restaura al volver:

```kotlin
navController.navigate(pantalla.ruta) {
    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
```

Por eso, si dejo el formulario de pacientes a medio llenar y paso a otra pestaña, al regresar el texto sigue ahí. Lo mismo pasa con la lista de reportes, que no se vuelve a descargar.

## Pestaña 1: sensores

El acelerómetro se obtiene con `SensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)`. Para cuidar la batería, el listener se registra dentro de un `DisposableEffect` que además observa el ciclo de vida de la pantalla. Se registra en `ON_RESUME`, se libera en `ON_PAUSE` cuando la app se minimiza y se libera en `onDispose` cuando se cambia de pestaña. Así el sensor solo trabaja mientras la pestaña está visible.

<p align="center">
  <img src="docs/capturas/sensores.png" alt="Pestaña de sensores" width="280"/>
</p>

En Logcat se ve cómo el sensor se registra y se libera al entrar y salir de la pestaña:

![Logcat del sensor](docs/capturas/logcat_sensor.png)

## Pestaña 2: pacientes con Room

`PacienteEntity` define la tabla `pacientes`, con un id autogenerado y el documento marcado como único. `PacienteDao` tiene un `@Insert`, un `@Query` que devuelve `Flow<List<PacienteEntity>>` y un `@Delete`. `AppDatabase` crea la base de datos `monitoreo_pacientes.db` como singleton.

El ViewModel expone la lista con `stateIn` y valida el formulario antes de guardar: revisa campos vacíos, que la edad esté entre 0 y 120 y que el documento no esté repetido.

<p align="center">
  <img src="docs/capturas/pacientes_lista.png" alt="Lista de pacientes" width="280"/>
  &nbsp;&nbsp;
  <img src="docs/capturas/pacientes_validacion.png" alt="Validación de documento repetido" width="280"/>
</p>

Los datos guardados, vistos desde el Database Inspector de Android Studio:

![Database Inspector](docs/capturas/database_inspector.png)

## Pestaña 3: reportes con Retrofit

`RetrofitClient` configura Retrofit con `GsonConverterFactory` apuntando a `https://jsonplaceholder.typicode.com/`. En `ApiService` están las dos funciones suspendidas: `@GET("posts")`, que trae 20 reportes, y `@POST("posts")`, que publica uno nuevo. El ViewModel las llama dentro de `viewModelScope` y atrapa los errores de red (`IOException`) y de servidor (`HttpException`) para mostrarlos en pantalla.

JSONPlaceholder es una API de prueba. El POST responde con el reporte creado, siempre con id 101, pero no lo guarda en el servidor. Por eso la app agrega el reporte que devuelve la API al inicio de la lista local.

| Cargando | Éxito después del POST | Error |
|:---:|:---:|:---:|
| <img src="docs/capturas/reportes_cargando.png" width="220"/> | <img src="docs/capturas/reportes_exito.png" width="220"/> | <img src="docs/capturas/reportes_error.png" width="220"/> |

La petición POST en el Network Inspector, con respuesta 201:

![Network Inspector](docs/capturas/network_inspector.png)

## Cómo ejecutarlo

```bash
git clone https://github.com/DCSantiago567/MonitoreoPacientes.git
```

Se abre la carpeta en Android Studio, se espera a que Gradle sincronice y se ejecuta en un emulador o celular con Android 7.0 (API 24) o superior. Para mover el acelerómetro en el emulador están las opciones de Extended controls, en Virtual sensors. La pestaña de reportes necesita internet.

## Commits

```
feat: crear proyecto base con Jetpack Compose y estructura MVVM
feat: agregar navegación inferior con 3 pestañas
feat: agregar monitoreo del acelerómetro con DisposableEffect
feat: implementar gestión local de pacientes con Room
feat: consumir API de reportes con Retrofit y corrutinas
docs: agregar README con documentación y evidencias
```
