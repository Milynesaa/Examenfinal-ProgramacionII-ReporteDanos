🚨Reporte Daños – Aplicación Android Nativa (Offline-First)
Reporte Ciudadano es una aplicación Android nativa diseñada bajo el enfoque offline-first, permitiendo a los usuarios reportar incidencias urbanas de forma rápida, resiliente y organizada. Utiliza prácticas modernas de desarrollo y arquitectura para asegurar escalabilidad, mantenibilidad y un rendimiento óptimo.
 📑 Índice
1.	Visión General y Funcionalidades
2.	Arquitectura del Software (MVVM)
3.	Stack Tecnológico y Librerías
4.	Estructura del Proyecto
5.	Instalación y Configuración
6.	Flujos de Usuario Detallados
 🎯 1. Visión General y Funcionalidades
La aplicación convierte a los ciudadanos en actores activos para mejorar su entorno urbano mediante reportes claros y geolocalizados.
 ⭐ Funcionalidades Clave
 ✔ Creación de Reportes Offline
* Los reportes se almacenan inmediatamente en Room.
* No se pierde información aun sin conexión.
 ✔ Captura de Fotografía
* Usa la cámara del dispositivo.
* Manejo seguro de archivos mediante FileProvider.
 ✔ Geolocalización Automática
* Obtiene latitud/longitud usando FusedLocationProviderClient.
* Alta precisión y bajo consumo energético.
 ✔ Sincronización Inteligente
* Envío masivo de reportes pendientes a un backend vía API REST (Retrofit).
* Gestión de estado: Pendiente / Sincronizado.
 ✔ Lista Dinámica de Reportes
* Pantalla principal con lista reactiva mediante RecyclerView + LiveData.
* Indicadores visuales del estado de sincronización.
 ✔ Mapa Interactivo
* Mapa basado en OpenStreetMap (OSMDroid).
* Iconos personalizados según categoría (baches, semáforos, etc.).
 ✔ Tema Claro/Oscuro Adaptativo
* Detecta configuración del sistema.
* Opción manual para cambiar de tema.
 ✔ Pantalla de Logs
* Accesible desde un FAB.
* Muestra eventos importantes (sincronización, errores).
* Facilita depuración y soporte.
 🏗️ 2. Arquitectura del Software (MVVM)
La aplicación se organiza bajo el patrón Model-View-ViewModel, garantizando separación de responsabilidades y código mantenible.
```
View (Activities/Fragments)
 | - Dibuja UI
 | - Observa LiveData
 | - Delegación total al ViewModel
        ↑
        |
ViewModel (ReporteViewModel)
 | - Lógica de UI
 | - Expone LiveData
 | - Persiste ante rotaciones
        ↑
        |
Repository (ReporteRepository)  ←  Single Source of Truth
 | - Gestiona origen de datos
 | - Decide Local vs Remote
       /        \
Room (Local)    Retrofit API (Remote)
```
 Componentes
 View
* MainActivity, AgregarReporteActivity, etc.
* No contienen lógica de negocio.
 ViewModel
* Expone LiveData observable.
* Orquesta datos y lógica de la UI.
 Repository
* Interfaz entre UI y datos.
* Abstrae completamente las fuentes locales y remotas.
 Data Sources
* Local: `ReporteDao`, `LogEventoDao` (Room)
* Remote: `ApiClient`, `ApiService` (Retrofit)
 🛠️ 3. Stack Tecnológico y Librerías
 ✔ Android Jetpack
* Room – persistencia local.
* LiveData – datos reactivos.
* ViewModel – manejo de estado.
* Material Components – UI moderna.
 ✔ Interfaz de Usuario
* RecyclerView + CardView – listas eficientes.
* ConstraintLayout – diseño flexible.
 ✔ Networking
* Retrofit 2 – API REST.
* Gson – serialización JSON.
* OkHttp Logging Interceptor – debugging de red.
 ✔ Mapas y Geolocalización
* OSMDroid – mapas OpenStreetMap.
* OSMBonusPack – marcadores, clusters.
* Google Play Services (Location) – obtener ubicación.
 ✔ Imágenes
* Glide – carga, cache y transformación de imágenes.
 📁 4. Estructura del Proyecto
```
com.example.reportedanos
│
├── data/
│   ├── local/
│   │   ├── LogEventoDao.java
│   │   ├── ReporteDao.java
│   │   └── AppDatabase.java
│   └── network/
│       ├── ApiClient.java
│       └── ApiService.java
│
├── model/
│   ├── LogEvento.java
│   └── Reporte.java
│
├── repository/
│   └── ReporteRepository.java
│
├── utils/
│   └── ImageHelper.java
│
├── view/
│   ├── adapter/
│   │   └── ReporteAdapter.java
│   ├── AgregarReporteActivity.java
│   ├── DetalleReporteActivity.java
│   ├── MainActivity.java
│   └── MapaReportesActivity.java
│
└── viewmodel/
    └── ReporteViewModel.java
```
 🚀 5. Instalación y Configuración
 1. Clonar el Repositorio
```bash
git clone https://[URL-DE-TU-REPOSITORIO].git
```
 2. Configurar el Endpoint de la API
Editar `ApiClient.java`:
```java
public class ApiClient {
    private static final String BASE_URL = "https://tu-servidor-api.com/api/";
    // ...
}
```
 🌊 6. Flujos de Usuario Detallados
 ✔ Creación de un Reporte
1.	Usuario toca "Nuevo Reporte".
2.	Se abre AgregarReporteActivity.
3.	Completa formulario (descripción + categoría).
4.	Toca "Tomar Foto" → se abre la cámara.
5.	Foto guardada en archivo temporal → mostrada en ImageView.
6.	Toca "Guardar" → ViewModel llama al Repository.
7.	Se inserta el reporte en Room con estado Pendiente.
 ✔ Sincronización de Reportes
1.	Usuario toca "Sincronizar".
2.	MainActivity muestra diálogo de confirmación.
3.	ViewModel → `sincronizarTodosPendientes()`.
4.	Repository obtiene reportes Pendientes de Room.
5.	Envia cada reporte via Retrofit.
6.	Si la API responde OK → cambia estado a Sincronizado.
7.	UI se actualiza automáticamente gracias a LiveData.
