# Documento de Sustentación: 3 Procesos de Negocio (No CRUD)
## Sistema Gym TobyFit (Spring Boot JPA + Angular)

* **Enlace de la aplicación (Interfaz Web):** [http://localhost:4200/](http://localhost:4200/)

---

## Roles y Credenciales de Acceso

| Rol | Correo | Contraseña | Permisos |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin.jwt@tobyfit.local` | `DemoAdmin2026!` | CRUD completo en membresías, productos, promociones, rutinas y gestión de usuarios; además de la ejecución de procesos de negocio (inscripciones y asignaciones). |
| **USUARIO** | `usuario.jwt@tobyfit.local` | `DemoUsuario2026!` | Consulta de catálogos y rutinas públicas, más simulación y verificación de descuentos en promociones. |

---

## Conexión a la Base de Datos y Comunicación con la Interfaz

### 1. Conexión de Spring Boot con MySQL
* **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `resources` -> `application.properties`
* **CÓDIGO (Líneas 5 a 8):**
```properties
5: spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/gym_tobyfit}
6: spring.datasource.username=${DB_USER:root}
7: spring.datasource.password=${DB_PASSWORD:}
8: spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

### 2. Conexión de la Interfaz Angular con el Backend Spring Boot
> **Aclaración técnica:** Spring Boot no tiene interfaz visual propia; es una API REST que expone endpoints JSON. La interfaz visual está construida al 100% en Angular. Angular se conecta al backend enviando peticiones HTTP mediante la ruta base definida en su servicio central.

* **RUTA:** `frontend` -> `src` -> `app` -> `services` -> `gym-api.service.ts`
* **CÓDIGO (Línea 10):**
```typescript
10: private readonly api = 'http://localhost:8081/api';
```

---

## Implementación de los 3 Procesos de Negocio (No CRUD)

---

### Proceso #1: Inscripción y Activación de Membresías de Socios

* **¿Por qué cumple como proceso de negocio (no CRUD)?**  
  No es un registro plano. Ejecuta lógica de negocio transaccional con `@Transactional`: consulta el historial de membresías del cliente, actualiza de forma automática a estado `VENCIDA` aquellas que hayan caducado por fecha, valida que el socio no posea ya una membresía activa vigente (regla anti-solapamiento) y calcula automáticamente la `fechaVencimiento` sumando la duración en días a la fecha actual (`LocalDate.now()`).

#### A. Ubicación en el Backend (Spring JPA):
* **Lógica del Proceso y Cálculos:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `services` -> `InscripcionService.java`
  * **LÍNEAS:** `32` a `90`
* **Controlador REST:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `controllers` -> `api` -> `InscripcionApiController.java`
  * **LÍNEAS:** `41` a `58`
* **Entidad Modelo JPA:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `models` -> `Inscripcion.java`
  * **LÍNEAS:** `1` a `91`
* **Repositorio Spring Data JPA:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `repositories` -> `InscripcionRepository.java`
  * **LÍNEAS:** `1` a `15`

#### B. Ubicación en la Interfaz (Angular):
* **Servicio HTTP (Conexión con el Endpoint):**
  * **RUTA:** `frontend` -> `src` -> `app` -> `services` -> `gym-api.service.ts`
  * **LÍNEAS:** `111` a `117`
* **Lógica del Componente:**
  * **RUTA:** `frontend` -> `src` -> `app` -> `app.ts`
  * **LÍNEAS:** `412` a `427` (método `guardarInscripcion()`)
* **Formulario y Tabla Visual:**
  * **RUTA:** `frontend` -> `src` -> `app` -> `app.html`
  * **LÍNEAS:** `231` a `299`

#### C. Cómo se conecta con la interfaz:
1. El usuario en el navegador entra al módulo **Inscripciones** en `http://localhost:4200/`.
2. Selecciona un socio y una membresía del formulario.
3. Al pulsar *Registrar inscripción*, Angular ejecuta `guardarInscripcion()` en `app.ts` y envía una petición `POST` mediante `gym-api.service.ts` a la URL del backend `/api/inscripciones`.
4. Spring Boot procesa las validaciones y el cálculo de fechas, guarda en MySQL y devuelve el resultado a Angular, el cual actualiza de inmediato la tabla de inscripciones en pantalla.

```
[ INSERTAR AQUÍ CAPTURA DE PANTALLA: MÓDULO DE INSCRIPCIONES EN ANGULAR ]
```

---

### Proceso #2: Asignación y Control de Rutinas de Entrenamiento

* **¿Por qué cumple como proceso de negocio (no CRUD)?**  
  Implementa una regla de elegibilidad por rol (valida que únicamente usuarios con rol `USUARIO` puedan recibir rutinas de entrenamiento) y una regla anti-duplicados mediante una consulta derivada de Spring Data JPA (`existsByUsuarioIdAndRutinaIdAndEstado`) para impedir que un cliente tenga asignada la misma rutina más de una vez en estado `ACTIVA`.

#### A. Ubicación en el Backend (Spring JPA):
* **Lógica del Proceso y Validaciones:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `services` -> `AsignacionRutinaService.java`
  * **LÍNEAS:** `32` a `66`
* **Controlador REST:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `controllers` -> `api` -> `AsignacionRutinaApiController.java`
  * **LÍNEAS:** `41` a `57`
* **Entidad Modelo JPA:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `models` -> `AsignacionRutina.java`
  * **LÍNEAS:** `1` a `47`
* **Repositorio Spring Data JPA:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `repositories` -> `AsignacionRutinaRepository.java`
  * **LÍNEAS:** `1` a `14`

#### B. Ubicación en la Interfaz (Angular):
* **Servicio HTTP (Conexión con el Endpoint):**
  * **RUTA:** `frontend` -> `src` -> `app` -> `services` -> `gym-api.service.ts`
  * **LÍNEAS:** `119` a `125`
* **Lógica del Componente:**
  * **RUTA:** `frontend` -> `src` -> `app` -> `app.ts`
  * **LÍNEAS:** `447` a `463` (método `guardarAsignacionRutina()`)
* **Formulario y Tabla Visual:**
  * **RUTA:** `frontend` -> `src` -> `app` -> `app.html`
  * **LÍNEAS:** `301` a `367`

#### C. Cómo se conecta con la interfaz:
1. El usuario hace clic en **Asignaciones** en el menú superior de Angular.
2. Selecciona un socio y una rutina en el formulario.
3. Al hacer clic en *Asignar rutina*, Angular ejecuta `guardarAsignacionRutina()` en `app.ts` y envía una petición `POST` con `{ usuarioId, rutinaId }` a `/api/asignaciones-rutinas`.
4. Spring Boot comprueba el rol del socio y verifica con JPA que no esté duplicada. Si todo es correcto, la guarda y Angular refresca automáticamente la tabla de rutinas asignadas en la vista.

```
[ INSERTAR AQUÍ CAPTURA DE PANTALLA: MÓDULO DE ASIGNACIONES EN ANGULAR ]
```

---

### Proceso #3: Verificación, Cálculo y Liquidación de Promociones / Descuentos

* **¿Por qué cumple como proceso de negocio (no CRUD)?**  
  Es un motor de evaluación y cálculo financiero en tiempo real. Valida la vigencia temporal entre fechas (`inicio` <= `hoy` <= `fin`), verifica que el estado de la campaña esté activo, corrobora que la tarifa promocional sea menor al precio base y ejecuta cálculos con `BigDecimal` y redondeo comercial (`RoundingMode.HALF_UP`) calculando el ahorro monetario exacto y el porcentaje (%) descontado para el cliente.

#### A. Ubicación en el Backend (Spring JPA):
* **Lógica del Proceso y Cálculos Financieros:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `services` -> `PromocionService.java`
  * **LÍNEAS:** `40` a `103` (método `validar()`)
* **Controlador REST:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `controllers` -> `api` -> `PromocionApiController.java`
  * **LÍNEAS:** `48` a `62`
* **DTO de Respuesta:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `dto` -> `ValidarPromocionResponse.java`
  * **LÍNEAS:** `1` a `15`
* **DTO de Petición:**
  * **RUTA:** `gym-tobyfit-vs` -> `gym-tobyfit` -> `src` -> `main` -> `java` -> `com` -> `gym` -> `gym_tobifit` -> `dto` -> `ValidarPromocionRequest.java`
  * **LÍNEAS:** `1` a `6`

#### B. Ubicación en la Interfaz (Angular):
* **Servicio HTTP (Conexión con el Endpoint):**
  * **RUTA:** `frontend` -> `src` -> `app` -> `services` -> `gym-api.service.ts`
  * **LÍNEAS:** `127` a `134`
* **Lógica del Componente:**
  * **RUTA:** `frontend` -> `src` -> `app` -> `app.ts`
  * **LÍNEAS:** `364` a `392` (método `validarYAplicarPromocion()`)
* **Simulador y Desglose Visual:**
  * **RUTA:** `frontend` -> `src` -> `app` -> `app.html`
  * **LÍNEAS:** `474` a `515`

#### C. Cómo se conecta con la interfaz:
1. En la pestaña **Promociones** de Angular, el usuario se ubica en la sección *Simulador y Verificador de Descuentos*.
2. Elige una oferta del catálogo e ingresa el precio regular del producto o plan.
3. Presiona el botón *Validar y calcular descuento*. Angular ejecuta `validarYAplicarPromocion()` en `app.ts` y envía una petición `POST` con `{ precioOriginal }` a `/api/promociones/{id}/validar`.
4. Spring Boot comprueba las fechas, calcula el ahorro neto y porcentaje con `BigDecimal` y retorna el DTO.
5. Angular recibe los datos y dibuja en pantalla cuatro tarjetas interactivas con el precio regular, precio promocional, monto de ahorro y porcentaje de descuento.

```
[ INSERTAR AQUÍ CAPTURA DE PANTALLA: SIMULADOR DE DESCUENTOS EN ANGULAR ]
```
