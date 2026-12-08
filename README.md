# Práctica 4 – Consumo de API RESTful de Revistas Científicas UTEQ en Android con Kotlin

**Estudiante:** Moisés Panamá · mpanamam@uteq.edu.ec  
**Asignatura:** Aplicaciones Móviles – UTEQ 2026  
**Repositorio:** [Practica-4-revistas-uteq](https://github.com/AnthonyFast/Practica-4-revistas-uteq)

Aplicación Android nativa desarrollada en Kotlin para la **Práctica API REST UTEQ**. Consume los servicios web RESTful públicos de las revistas científicas de la Universidad Técnica Estatal de Quevedo (`https://revistas.uteq.edu.ec/ws/`) mediante **Volley**, renderiza tarjetas dinámicas con **RecyclerView** y **Material 3**, carga portadas con **Glide**, visualiza galeradas HTML en un **WebView** restringido y descarga artículos PDF con **DownloadManager**.

La interfaz fue rediseñada tomando como referencia visual la aplicación móvil institucional de la UTEQ: encabezado blanco con escudo y wordmark, acentos dorados, tarjetas con imagen protagonista, navegación inferior fija y una paleta verde institucional. En lugar de las secciones Noticias/Videos/Revista, la app adapta ese lenguaje visual al contenido académico real mediante tres pestañas: **Revistas**, **Ediciones** y **Artículos**.

## Estado del proyecto

* Compilación verificada con `.\gradlew.bat assembleDebug`.
* Instalación y ejecución verificadas en un emulador **Android API 37**.
* Flujo completo probado: catálogo de revistas → ediciones → artículos → resumen, lector HTML y descarga PDF.
* `minSdk 26`, `targetSdk 37`, `compileSdk 37`.

## Objetivo de la práctica

Aplicar los patrones de consumo de servicios web RESTful, modelado de datos JSON y navegación dinámica entre pantallas en Android nativo:

* Centralizar las peticiones HTTP GET asíncronas, limpieza de BOM, políticas de reintento y clasificación de errores de red mediante un cliente singleton (`Api`).
* Reutilizar una misma vista base (`activity_lista.xml`) y un configurador común (`Pantalla.kt`) con soporte de `WindowInsets`, encabezado institucional y navegación inferior.
* Deserializar arreglos y objetos JSON complejos (`authors`, `galeys`) en modelos Kotlin (`Revista`, `Issue`, `Publicacion`).
* Renderizar listas dinámicas mediante adaptadores independientes (`RecyclerView.Adapter`) y tarjetas con identidad visual UTEQ.
* Validar esquemas `https` y dominio institucional (`revistas.uteq.edu.ec`) antes de abrir contenido en `WebView` o iniciar descargas con `DownloadManager`.

## ¿Qué hace?

1. **Catálogo de Revistas (`RevistasActivity`):** Consulta `journals.php` y muestra las revistas científicas con su sigla, título, descripción limpia de etiquetas HTML y portada cargada con Glide. Cada revista se presenta como una tarjeta editorial de imagen completa. Al tocar una tarjeta se guarda la selección y se abre `IssuesActivity`.
2. **Ediciones Publicadas (`IssuesActivity`):** Recibe `journal_id`, consulta `issues.php?j_id={journal_id}` y lista los volúmenes y números publicados con portada, fecha formateada en español, DOI y acceso a los artículos. El diseño de cada edición imita la sección **Revista** del referente visual: portada a la izquierda e información a la derecha.
3. **Artículos Científicos (`PubsActivity`):** Recibe `issue_id`, consulta `pubs.php?i_id={issue_id}` y despliega cada artículo con su sección, título, autores, fecha, DOI y un extracto del resumen. Permite:
   * Tocar la tarjeta para leer el **resumen (`abstract`)** en un `AlertDialog`.
   * Pulsar **Descargar PDF** para transformar `/article/view/` en `/article/download/` y descargar el documento con `DownloadManager`.
   * Pulsar **Leer en línea** para abrir la galerada HTML en `HtmlActivity`, con JavaScript y acceso a archivos deshabilitados.

## Navegación

La app usa una **barra inferior persistente** con tres destinos. La selección de revista y edición se conserva en `SharedPreferences`, de modo que el usuario puede volver a las pestañas sin perder el contexto.

```text
┌─────────────────────────────────────────────────────────────┐
│  RevistasActivity ──► GET /ws/journals.php                  │
│          │ Intent: journal_id + título                      │
│          ▼                                                  │
│  IssuesActivity   ──► GET /ws/issues.php?j_id={journal_id}   │
│          │ Intent: issue_id + título                        │
│          ▼                                                  │
│  PubsActivity     ──► GET /ws/pubs.php?i_id={issue_id}       │
│          ├── Resumen  ──► AlertDialog                       │
│          ├── PDF      ──► Enlaces.descargar()               │
│          └── HTML     ──► HtmlActivity (WebView seguro)     │
└─────────────────────────────────────────────────────────────┘
        ▲                 ▲                    ▲
        │                 │                    │
   [Revistas]        [Ediciones]          [Artículos]
```

## Funcionalidades

* [x] Cliente RESTful centralizado (`Api.kt`) con `RequestQueue` única, eliminación de BOM UTF-8, `DefaultRetryPolicy` y mensajes de error tipificados.
* [x] Interfaz compartida (`activity_lista.xml` + `Pantalla.kt`) con:
  * Encabezado blanco con escudo oficial UTEQ, wordmark y subtítulo dinámico.
  * Etiquetas de sección doradas y chip de estado interactivo para recargar.
  * Barra inferior con iconos vectoriales y estado activo en verde.
  * Soporte de `WindowInsets` y modo edge-to-edge.
* [x] Persistencia de la revista y edición seleccionadas en `SharedPreferences`.
* [x] Parseo JSON seguro en modelos Kotlin (`Revista.kt`, `Issue.kt`, `Publicacion.kt`) con extracción dinámica de autores y galeradas (`PDF` / `HTML`).
* [x] Fechas ISO convertidas a formato legible en español (`Fechas.kt`).
* [x] Carga asíncrona de portadas con **Glide** y placeholders institucionales.
* [x] Visor web aislado (`HtmlActivity.kt`) con `javaScriptEnabled = false`, `allowFileAccess = false`, bloqueo de navegación fuera de `revistas.uteq.edu.ec`, controles de zoom y encabezado institucional.
* [x] Descarga controlada de documentos PDF (`Enlaces.kt`) mediante `DownloadManager` con notificación del sistema al completar.
* [x] Tema claro institucional con barra de estado transparente y navegación inferior verde suave.

## Tecnologías

| Tecnología | Uso en el proyecto |
| --- | --- |
| Kotlin | Lenguaje principal de la aplicación y funciones de extensión. |
| Android Studio | Entorno de desarrollo integrado. |
| Volley (`1.2.1`) | Peticiones HTTP GET asíncronas y manejo de cola única. |
| Glide (`4.16.0`) | Carga y caché en memoria de portadas de revistas y ediciones. |
| RecyclerView (`1.4.0`) | Listas dinámicas eficientes con adaptadores independientes. |
| Material Components (`1.14.0`) | Tema `Theme.Material3.Light.NoActionBar`, tarjetas y componentes visuales. |
| WebView & DownloadManager | Lectura segura de galeradas HTML y descarga de archivos PDF. |
| Android SDK 37 / minSdk 26 | Compilación y compatibilidad nativa Android. |

## Requisitos

* Android Studio instalado.
* JDK configurado por Gradle (el proyecto incluye su toolchain de daemon).
* Emulador o dispositivo físico con Android 8.0 o superior y conexión a Internet para consultar `https://revistas.uteq.edu.ec/ws/`.

## Estructura del proyecto

```text
Practica-4-revistas-uteq/
├── app/src/main/
│   ├── java/com/uteq/apprevistauteq/
│   │   ├── Api.kt                   # Cliente singleton Volley y manejo de errores
│   │   ├── Enlaces.kt               # Validación HTTPS/host y descarga con DownloadManager
│   │   ├── Fechas.kt                # Formato de fechas ISO a español
│   │   ├── HtmlActivity.kt          # Visor WebView seguro con encabezado compacto
│   │   ├── Issue.kt                 # Modelo de edición
│   │   ├── IssueAdapter.kt          # Adaptador de ediciones
│   │   ├── IssuesActivity.kt        # Pantalla de ediciones por revista
│   │   ├── Pantalla.kt              # Encabezado, barra inferior, navegación y preferencias
│   │   ├── Publicacion.kt           # Modelo de artículo y galeradas
│   │   ├── PublicacionAdapter.kt    # Adaptador de artículos (PDF/HTML/Resumen)
│   │   ├── PubsActivity.kt          # Pantalla de artículos por edición
│   │   ├── Revista.kt               # Modelo de revista
│   │   ├── RevistaAdapter.kt        # Adaptador de revistas
│   │   └── RevistasActivity.kt      # Pantalla principal (LAUNCHER)
│   ├── res/
│   │   ├── drawable/                # Escudo UTEQ, iconos vectoriales y fondos
│   │   ├── layout/
│   │   │   ├── activity_lista.xml   # Layout compartido de las tres pantallas
│   │   │   ├── layout_app_header.xml# Encabezado institucional
│   │   │   ├── layout_bottom_nav.xml# Barra de navegación inferior
│   │   │   ├── activity_html.xml    # Lector HTML
│   │   │   ├── item_revista.xml     # Tarjeta editorial de revista
│   │   │   ├── item_issue.xml       # Tarjeta de edición tipo revista
│   │   │   └── item_pub.xml         # Tarjeta de artículo científico
│   │   └── values/
│   │       ├── colors.xml           # Paleta institucional UTEQ
│   │       ├── strings.xml
│   │       └── themes.xml           # Tema claro edge-to-edge
│   └── AndroidManifest.xml
├── evidencias/                      # Capturas del rediseño
├── gradle/libs.versions.toml        # Catálogo centralizado de dependencias
├── build.gradle.kts
└── README.md
```

## Cómo ejecutar

1. Clona el repositorio:

   ```bash
   git clone https://github.com/AnthonyFast/Practica-4-revistas-uteq.git
   ```

2. Abre la carpeta del proyecto en Android Studio.
3. Espera a que Gradle sincronice las dependencias (`Volley`, `Glide`, `RecyclerView`, `Material 3`).
4. Selecciona un emulador o dispositivo con Android 8.0 o superior y ejecuta con **Run ▶**.

También puedes compilar e instalar el APK de depuración desde la terminal:

```bash
# Windows
.\gradlew.bat assembleDebug

# Linux / macOS
./gradlew assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Evidencias del rediseño

Capturas de la aplicación ejecutándose en un emulador Android API 37.

### 1. Catálogo de revistas – pestaña Revistas

![Catálogo de revistas UTEQ](evidencias/rediseno_01_revistas.png)

### 2. Ediciones publicadas – pestaña Ediciones

![Ediciones publicadas por revista](evidencias/rediseno_02_ediciones.png)

### 3. Artículos científicos – pestaña Artículos

![Artículos científicos de la edición](evidencias/rediseno_03_articulos.png)

### 4. Resumen del artículo científico

![Resumen del artículo científico](evidencias/rediseno_04_resumen.png)

## Alcance de la práctica

* La aplicación realiza consultas de solo lectura (`GET`) a los endpoints públicos de la UTEQ (`journals.php`, `issues.php`, `pubs.php`).
* Todas las URLs externas de galeradas y descargas pasan por la validación de dominio (`https://revistas.uteq.edu.ec`).
* La navegación inferior conserva la última revista y edición seleccionadas, pero siempre permite volver al catálogo.
