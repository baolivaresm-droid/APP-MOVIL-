# App Móvil de Terreno - Induztek

Aplicación móvil desarrollada en **Jetpack Compose** (Android) para técnicos de terreno de **Induztek Ingeniería SpA**, que permite registrar y emitir los **protocolos de ensayo e inspección de equipos eléctricos** (transformadores, relés, celdas, baterías) directamente en la instalación del cliente, sin volver a la oficina a llenar el protocolo en Excel u Office.

> **Caso base:** "Digitalización del protocolo de pruebas eléctricas en terreno" — DSY1105 Desarrollo de Aplicaciones Móviles.

---

## Integrantes

| Nombre | Correo institucional |
|---|---|
| Bastian Olivares | ba.olivaresm@duocuc.cl |
| Pablo Pastenes | pa.pastenes@duocuc.cl |

---

##  Roles y flujo de trabajo

La app tiene dos perfiles con permisos distintos:

| Rol | Qué puede hacer |
|---|---|
| **Administrador** | Aprueba o rechaza las cuentas de los técnicos, registra las empresas clientes y sus sucursales, asigna a cada técnico las empresas y sucursales donde puede trabajar, registra la maquinaria disponible y valida la maquinaria que los técnicos proponen en terreno. Además revisa el historial de protocolos emitidos. |
| **Técnico** | Inicia sesión, ve solo las empresas y sucursales que le asignó el administrador, registra la medición de los equipos con foto de evidencia, propone maquinaria nueva y emite el protocolo PDF para enviarlo al cliente. |

**Flujo típico:** el técnico se registra → queda *pendiente de aprobación* → el administrador lo aprueba → el técnico entra → ve sus empresas asignadas → elige la sucursal → mide el equipo con foto → genera y comparte el protocolo PDF → el protocolo queda en el historial del administrador.

El acceso de administrador **no se puede registrar desde la app**: la cuenta se crea directamente en la base de datos al instalar, de modo que solo el personal autorizado accede al panel de gestión.

---

##  Funcionalidades implementadas

### Pantallas principales (9) + panel de administración con 4 secciones

1. **Login** — selector de acceso (Técnico / Administrador) con validación de correo y contraseña. El ViewModel (con las validaciones del `Validaciones`) valida el rol **y** el estado de aprobación.
2. **Registro** — alta de cuenta de técnico con validaciones por campo (nombre, correo, teléfono, contraseña segura y confirmación). La cuenta queda *pendiente de aprobación*.
3. **Panel de Administración** — 4 secciones en pestañas:
   - *Técnicos*: listar, aprobar y rechazar cuentas; ver cuántas sucursales tiene asignadas cada técnico.
   - *Empresas*: alta de clientes y, al entrar a cada uno, sus sucursales con la opción de **asignar la empresa completa a un técnico** o sucursal por sucursal.
   - *Maquinaria*: validar la maquinaria propuesta por los técnicos y registrar equipos por sucursal.
   - *Informes*: historial de protocolos emitidos, **ordenado por empresa y sucursal**, con la opción de volver a compartir el PDF.
4. **Mis Empresas** (Home del técnico) — solo las empresas que el administrador le asignó.
5. **Sucursales de la empresa** — solo las sucursales asignadas a ese técnico, con dirección, comuna y teléfono.
6. **Detalle de Sucursal** — maquinaria agrupada por categoría (Transformadores, Relés, Celdas, Baterías) con la imagen de referencia de cada categoría. El técnico puede proponer equipos nuevos, que quedan *pendientes* hasta su validación.
7. **Formulario de Medición** — valores de la prueba, observaciones, **valor del trabajo** (opcional), **foto del equipo al momento de la medición** (obligatoria) y **condiciones ambientales** obtenidas desde Open-Meteo según la comuna de la sucursal. Muestra el historial de pruebas anteriores del equipo.
8. **Informe del Protocolo** — tabla comparativa entre la lectura actual y la histórica, datos del cliente, la sucursal, el técnico responsable y las condiciones ambientales de la medición; genera el **PDF** para compartir por WhatsApp o correo.
9. **Perfil** — edición de la zona/base de operaciones y foto de perfil (cámara o galería).

### Otros detalles

- **Offline-first**: todo el flujo funciona sin red con Room. La sincronización con `BackendInduztek` es explícita desde el panel de administración.
- **Tema claro / oscuro** con persistencia en DataStore, disponible tanto para el técnico como para el administrador.
- **Mensajes de estado vacío** en cada listado.
- **Evidencia fotográfica**: la foto del equipo se guarda en el almacenamiento interno, se adjunta al PDF y se conserva al editar la medición.
- **Condiciones ambientales**: se consultan con Open-Meteo usando la comuna de la sucursal; si la red falla, la medición se puede guardar sin bloquear el flujo.

---

##  Recursos nativos utilizados

| Recurso | Uso | Permiso |
|---|---|---|
| **Cámara (CameraX embebida)** | Captura de la foto de evidencia del equipo y de la foto de perfil sin salir de la app | `CAMERA` (runtime) |
| **Galería / PhotoPicker** | Selección de imágenes sin acceso amplio al almacenamiento | — |
| **PDF nativo** (`PdfDocument`) | Generación del protocolo formal en el dispositivo | — |
| **Compartir** (`FileProvider` + `ACTION_SEND`) | Envío del protocolo por WhatsApp, correo u otra app | — |
| **Vibración háptica** | Confirmación háptica al guardar una medición | `VIBRATE` |
| **Almacenamiento local** | Room (SQLite) para empresas, sucursales, maquinaria, mediciones, asignaciones e informes | — |
| **DataStore** | Persistencia del tema claro/oscuro | — |

---

##  Arquitectura

MVVM con ViewModels. `repository.data` contiene Room/KSP; `retrofit` contiene Retrofit/OkHttp, `OpenMeteoRepository`, `SyncManager`, `SyncViewModel` y DTOs. Room sigue siendo la fuente local offline-first:

```
app/src/main/java/com/example/appmovil/
├── MainActivity.kt        Activity + AppTheme (tema claro/oscuro desde DataStore)
├── repository/
│   ├── data/              AppDatabase (singleton + seed + migraciones) y los 8 DAOs
│   │                      (Usuario, Empresa, Sucursal, Maquina, Medicion,
│   │                       Asignacion, Informe y SyncMap)
│   └── models/            Usuario, Empresa, Sucursal, Maquina, Medicion,
│                          Asignacion, Informe, SyncMap y CondicionesAmbientales
├── retrofit/              ApiClient, InduztekApi, OpenMeteoApi, OpenMeteoRepository,
│                          SyncManager, SyncViewModel y DTOs sin rutas locales
├── viewmodels/            Login, Registro, Admin, Asignacion, Empresa, Sucursal,
│                          Maquina, Medicion, Informe y Tema (AndroidViewModel)
│   └── Validaciones.kt    Validaciones centralizadas
├── navegations/
│   └── AppNavigation.kt   Routes, drawer por rol y NavHost con animaciones
└── view/
    ├── theme/             Tema de Material 3
    ├── utils/             CameraCapture (CameraX), PhotoBox, Animations,
    │                      InformePdf y EstadoDataStore
    └── ui/                Login, Registro, Home, Admin, AdminEmpresa,
                           TecnicoEmpresa, SucursalDetail, MedicionForm,
                           Informe y Perfil
```

**Modelo de datos (Room v11):**

```
Usuario (rol + estado)
   └─ Asignacion ──> Sucursal ──> Maquina ──> Medicion
                        │             (estado)     (precio)
                        └──> Empresa
   Informe (protocolo emitido, con empresa, sucursal, equipo y PDF)
   SyncMap (id local <-> id remoto del backend)
```

- El `Usuario` tiene `rol` (ADMIN / TECNICO) y `estado` (PENDIENTE / APROBADO / RECHAZADO).
- La tabla `asignaciones` relaciona usuarios con sucursales: de ahí se deduce qué empresas ve cada técnico.
- La `Maquina` tiene `estado` (PENDIENTE cuando la propone un técnico) y `creadoPor`.
- La `Medicion` guarda el `precio` opcional del trabajo, `fotoPath` local y `condiciones` ambientales.
- La `Informe` registra cada protocolo emitido, con `pdfPath`/`fotoPath` locales y condiciones ambientales.
- La migración `MIGRATION_10_11` agrega columnas `cond_*` y `sync_map` sin borrar datos; no se usa migración destructiva.
- `pdfPath` y `fotoPath` se usan solo en el dispositivo; no se envían al backend.

**Navegación:** `AppNavigation.kt` define rutas, drawer por rol, transiciones y paso de ViewModels; la navegación usa eventos explícitos sobre `NavHostController`.

---

##  Stack tecnológico

- Kotlin 2.0.21 · Jetpack Compose (BOM 2026.02.01) · Material Design 3
- Navigation Compose · ViewModel + StateFlow · Kotlin Coroutines
- Room 2.6.1 (KSP) · DataStore Preferences · Coil (carga de imágenes)
- Retrofit 2.11.0 · OkHttp 4.12.0 · Gson 2.11.0
- API externa **Open-Meteo** (`api.open-meteo.com`) + geocodificación (`geocoding-api.open-meteo.com`), sin API key
- Backend propio **BackendInduztek** (`http://10.0.2.2:8080/` desde el emulador)
- JaCoCo para cobertura unitaria

---

##  Backend `BackendInduztek` y sincronización

La app funciona offline-first con Room. Para sincronizar con el servidor Spring Boot:

```text
APP-MOVIL-  (Retrofit, Room)  --->  BackendInduztek  (Spring Boot 4.2.0 + MySQL)
```

- Backend: `../BackendInduztek`, Java 21, Maven, MySQL `induztek_db`.
- Emulador Android: `API_BASE_URL=http://10.0.2.2:8080/`. En teléfono físico usar la IP del PC en la LAN.
- Sincronización manual desde **Panel de Administración → Sincronización con BackendInduztek → Sincronizar**.
- Se suben usuarios, empresas, sucursales, máquinas, mediciones, informes y asignaciones con `POST`/`PUT`; los borrados llaman `DELETE`.
- `SyncMap` guarda `entidad + localId -> remoteId`; no se cambian las PK locales Room.
- **No se envía `pdfPath` ni `fotoPath`.** El PDF y las fotos quedan en el dispositivo. `MedicionDto`/`InformeDto` excluyen esos campos.
- `CondicionesAmbientales` se envía anidada (`condiciones`) y se guarda en Room como `cond_*`.

Ejecutar backend:

```bash
cd ../BackendInduztek
mvnw.cmd spring-boot:run        # Windows, requiere MySQL en localhost:3306
# DB_USER=... DB_PASSWORD=...   # opcional
```

Prueba sin MySQL (H2 + test classpath):

```bash
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=test -Dspring-boot.run.testClasspath=all
```

Prueba que simplemente arranca contexto y termina (H2):

```bash
mvnw.cmd test
```

---

##  Pruebas y cobertura

### Pruebas unitarias existentes

Las pruebas están en `app/src/test/java/com/example/appmovil/` y usan JUnit 4 con `kotlinx-coroutines-test`, dependencias que ya incluía el proyecto. No necesitan emulador ni Internet: las llamadas a Open-Meteo se reemplazan por dobles de prueba.

| Archivo | Pruebas | Qué valida |
|---|---:|---|
| `ValidacionesTest.kt` | 7 | Contraseña segura, RUT chileno, medición del protocolo, precio numérico/opcional/negativo, montos chilenos y código de máquina. |
| `CondicionesAmbientalesTest.kt` | 3 | Disponibilidad de las condiciones, resumen para pantalla/PDF y advertencias por humedad, condensación y viento. |
| `RemoteDtosTest.kt` | 2 | Que `MedicionDto` e `InformeDto` no envíen rutas locales (`fotoPath`, `pdfPath`) al backend. |
| `OpenMeteoRepositoryTest.kt` | 3 | Geocodificación y mapeo de la respuesta, sucursal sin comuna y respuesta sin datos actuales. |
| `ExampleUnitTest.kt` | 1 | Prueba base de suma incluida por la plantilla. |
| **Total** | **16** | **16 pruebas aprobadas, 0 fallos.** |

Pruebas agregadas en esta versión final:

- `precioRechazaValoresNegativos`: comprueba que `-1`, `-85000` y `-85.000,50` se rechacen con el mensaje "El valor no puede ser negativo", y que `0` sí sea válido.
- `precioVacioEsValidoPorqueElCampoEsOpcional`: comprueba que un precio vacío o con espacios sea válido y que `precioNumero("")` devuelva `null`.
- `sucursalSinComunaFallaSinConsultarOpenMeteo`: comprueba que una comuna vacía devuelva `Result.failure` con `IllegalArgumentException` y que no se llame a la geocodificación ni al clima.
- `respuestaSinDatosActualesFallaConMensajeClaro`: simula una respuesta con `current = null` y comprueba el mensaje "Open-Meteo no devolvio condiciones actuales".

### Corrección monetaria

`precioNumero()` ahora interpreta el formato chileno: el punto separa miles y la coma separa decimales. Si no hay coma, un punto con grupos de tres dígitos se considera separador de miles (`85.000`); un único punto con otra cantidad de dígitos se acepta como decimal para no romper valores que provienen de `Double.toString()` (`85000.5`). Los textos y separadores inválidos devuelven `null`.

| Entrada | Resultado |
|---|---|
| `85000` | `85000.0` |
| `85.000` | `85000.0` |
| `1.250.000` | `1250000.0` |
| `85.000,50` | `85000.50` |
| `85000,50` | `85000.50` |
| `85000.5` | `85000.5` (valor decimal existente) |
| `-85.000,50` | Rechazado por `precio()`: "El valor no puede ser negativo" |
| `""` o `"   "` | Válido: el precio es opcional |
| `texto`, `85.000.50`, `85,00,50`, `85 000` | Rechazados: `precioNumero()` devuelve `null` y `precio()` indica "Ingresa un valor numérico" |

La prueba `precioNumeroInterpretaMontosEnFormatoChileno` reproduce el fallo original —`85.000` se interpretaba como `85.0`— y valida la corrección. Los casos de precio negativo y vacío se mantienen cubiertos por `precioRechazaValoresNegativos` y `precioVacioEsValidoPorqueElCampoEsOpcional`.

Además, `precioParaEdicion()` entrega el precio con coma decimal, sin separadores de miles y sin notación científica. `MedicionFormScreen` y `AdminScreen` lo usan al cargar una medición o un informe existente, en lugar de depender directamente de `toString()`. `AdminScreen` también usa `precioNumero()` al guardar la edición para no reinterpretar mal los montos.

### Ejecutar las pruebas

Desde **Android Studio**:

1. Abrir `app/src/test/java/com/example/appmovil/`.
2. Clic derecho sobre la carpeta o sobre una clase de prueba → **Run 'Tests in ...'**.
3. También se pueden ejecutar desde **Gradle → app → verification → testDebugUnitTest**.

Desde **PowerShell**, en la raíz del proyecto Android:

```powershell
# Todas las pruebas unitarias
.\gradlew.bat :app:testDebugUnitTest

# Solo una clase, por ejemplo ValidacionesTest
.\gradlew.bat :app:testDebugUnitTest --tests "com.example.appmovil.ValidacionesTest"
```

Si Gradle no encuentra un JDK 17, definir `JAVA_HOME` antes de ejecutar:

```powershell
$env:JAVA_HOME = "C:\ruta\al\jdk-17"
.\gradlew.bat :app:testDebugUnitTest
```

Desde **PowerShell**, en la carpeta del backend:

```powershell
cd ..\BackendInduztek-FINAL
.\mvnw.cmd test
```

El backend usa Spring Boot/H2: **6 pruebas aprobadas**. Su cobertura se consulta en `target/site/jacoco/index.html` (medición: 40,2 % de líneas, 227/565).

### Dónde ver los resultados

- Reporte HTML: `app/build/reports/tests/testDebugUnitTest/index.html`
- Resultados XML: `app/build/test-results/testDebugUnitTest/`
- Cobertura JaCoCo (archivo de ejecución): `app/build/outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec`

### Cobertura JaCoCo

El proyecto ya aplica el plugin `jacoco` y activa `isTestCoverageEnabled` en `debug`, de modo que el comando de pruebas genera el archivo `.exec`:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Para esta medición, el informe HTML/XML se generó con una tarea temporal `JacocoReport` (sin modificar el proyecto) usando las clases de `app/build/tmp/kotlin-classes/debug` y el `.exec` anterior.

Medición del 2026-12-01 con las 16 pruebas unitarias:

| Ámbito | Cobertura de líneas |
|---|---|
| Proyecto completo (incluye UI Compose no ejecutada en JVM) | 4,1 % (202/4894) |
| `OpenMeteoRepository` | 88,9 % (8/9; clase interna principal 90,9 %) |
| `CondicionesAmbientales` | 74,5 % (35/47) |
| `Validaciones` | 72,1 % (62/86) |
| `MedicionDto` / `InformeDto` | 100 % |

La cobertura global de ramas es **2,3 %** (125/5491). El alcance incluye todas las clases compiladas de la app (UI Compose, ViewModels, DAOs, DTOs y utilidades), no solo la lógica con pruebas; por eso el porcentaje global es bajo. No se declara alcanzada la meta académica del 80 % global.

---

##  Firma del APK release

```bash
./gradlew :app:assembleRelease
```

- Firma local: `keystore.properties` + `keystore/induztek-release.jks`.
- `keystore.properties` y `keystore/` están ignorados por Git; **no commitear credenciales**.
- `app-release.apk` se genera en `app/build/outputs/apk/release/app-release.apk`.
- Verificar:

```bash
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
```

Certificado actual: `CN=Induztek, OU=Ingenieria, O=Induztek SpA, L=Santiago, ST=RM, C=CL`; firma **v2** verificada.

---

##  Credenciales de prueba

| Perfil | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@induztek.cl` | `Induztek2026!` |
| Técnico (demo) | `tecnico@induztek.cl` | `Induztek123!` |

La base local se crea con datos de ejemplo:

- Empresas **Jumbo** (Jumbo La Florida, Jumbo Las Condes) y **Líder** (Líder Quilpué).
- Maquinaria de ejemplo: TRA-001, REL-001, CEL-001 y BAT-001.
- Las tres sucursales están asignadas al Técnico Demo, que por eso ve las dos empresas.

> Para entrar como administrador, en la pantalla de login hay que cambiar el selector de **Técnico** a **Administrador**.

---

##  Cómo ejecutar el proyecto

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/baolivaresm-droid/APP-MOVIL-.git
   ```

2. Abrir el proyecto en **Android Studio** (versión Iguana o superior).

3. Sincronizar las dependencias de Gradle (`Sync Project with Gradle Files`).

4. Verificar la ruta del SDK en `local.properties` (`sdk.dir=...`).

5. Ejecutar en un emulador (API 24 o superior) o en un dispositivo físico con depuración USB:
   ```bash
   ./gradlew installDebug
   ```

6. Iniciar sesión con cualquiera de las credenciales de prueba.

---


## Repositorio del Backend
- Código fuente del microservicio Spring Boot: https://github.com/baolivaresm-droid/BackendInduztek

## Capturas del APK firmado y Keystore (.jks)

### Evidencia 1
![Evidencia 1](docs/evidencia.png)

### Evidencia 2
![Evidencia 2](docs/evidencia2.png)
##  Requisitos

- Android Studio Iguana o superior
- JDK 17 o superior
- Android SDK con `compileSdk 35`, `minSdk 24`
- Emulador o dispositivo Android (API 24+)

---

> Los datos de la app son **ficticios y sintéticos**, conforme a las restricciones del caso.
