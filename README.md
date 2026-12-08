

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
