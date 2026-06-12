# Vesta

**Vesta** es una aplicación Android nativa para gestionar gastos y facturas personales. Permite registrar compras con detalle de productos, visualizar el presupuesto mensual, analizar tendencias de gasto y personalizar la experiencia (idioma, moneda y tema).

Proyecto de portfolio desarrollado con **Kotlin** y **Jetpack Compose**, pensado para demostrar buenas prácticas de arquitectura, persistencia local y UI moderna en Android.

---

## Características principales

- **Dashboard** con resumen del presupuesto mensual (objetivo, gastado y restante)
- **Gráfico de gastos** con vista diaria o semanal y navegación por mes
- **CRUD completo de facturas**: crear, editar, consultar y eliminar
- **Líneas de producto** por factura (nombre, cantidad y precio unitario)
- **Búsqueda** por cliente, notas y productos
- **Ajustes personalizables**: meta mensual, color de marca, moneda de visualización e idioma
- **Internacionalización** (inglés y español) con cambio de idioma en tiempo de ejecución
- **Conversión de moneda** para visualización (EUR / USD)
- **Datos de demostración** automáticos en el primer arranque para explorar la app sin configuración manual

---

## Stack tecnológico

| Área | Tecnología |
|------|------------|
| Lenguaje | Kotlin 2.0 |
| UI | Jetpack Compose, Material 3 |
| Arquitectura | MVVM + Repository |
| Navegación | Navigation Compose |
| Persistencia | Room (KSP) |
| Concurrencia | Coroutines, Flow, StateFlow |
| Build | Gradle Kotlin DSL, Android Gradle Plugin 8.7 |
| SDK | `minSdk 26` · `targetSdk 35` |
| Tests | JUnit 4 (lógica de agregación de gráficos) |

---

## Arquitectura

La app sigue una separación clara por capas:

```
UI (Compose Screens + Components)
        ↓
ViewModels (estado y acciones de pantalla)
        ↓
Repository (reglas de negocio y validación)
        ↓
Room DAOs + Entities (persistencia local)
```

**Decisiones de diseño destacadas:**

- **Estado reactivo** con `StateFlow` y `Flow` para listas y búsquedas
- **Validación centralizada** de facturas, productos, fechas y ajustes antes de persistir
- **Sanitización de búsquedas** para consultas seguras en base de datos
- **Transiciones de navegación** consistentes entre pantallas
- **Almacenamiento en EUR** con conversión solo en capa de presentación
- **Seed en background** al arrancar la app, sin bloquear el hilo principal

---

## Estructura del proyecto

```
app/src/main/java/com/vesta/app/
├── data/
│   ├── chart/          # Agregación de datos para gráficos
│   ├── dao/            # Acceso a Room
│   ├── database/       # AppDatabase
│   ├── entity/         # Modelos de persistencia
│   ├── model/          # DTOs y enums de dominio
│   ├── repository/     # InvoiceRepository
│   ├── sample/         # Datos de demostración
│   ├── util/           # Conversión de moneda, filtros numéricos
│   └── validation/     # Validadores y resultados
├── ui/
│   ├── components/     # Componentes reutilizables (cards, gráficos, dialogs)
│   ├── navigation/     # NavHost y rutas
│   ├── screens/        # Dashboard, Invoices, Form, Detail, Settings
│   ├── theme/          # Material Theme y design tokens
│   ├── util/           # Formato de moneda e idioma
│   └── viewmodel/      # ViewModels y factories
├── MainActivity.kt
└── VestaApplication.kt
```

---

## Requisitos

- Android Studio Ladybug o superior (recomendado)
- JDK 17
- Dispositivo o emulador con **Android 8.0 (API 26)** o superior

---

## Cómo ejecutar el proyecto

1. Clona el repositorio:

```bash
git clone git@github.com:ariandasilvaperez/vesta-app.git
cd vesta-app
```

2. Abre el proyecto en Android Studio y espera a que Gradle sincronice.

3. Ejecuta la app en un emulador o dispositivo físico (**Run ▶**).

### Build desde terminal

Debug (desarrollo):

```bash
./gradlew :app:assembleDebug
```

APK listo para instalar en móvil (copia a `app/dist/`):

```bash
./gradlew :app:apkParaMovil
```

Release para presentación:

```bash
./gradlew :app:apkPresentacion
```

### Tests unitarios

```bash
./gradlew :app:testDebugUnitTest
```

---

## Pantallas

| Pantalla | Descripción |
|----------|-------------|
| **Dashboard** | Vista general del mes, gráfico de gastos y facturas recientes |
| **Invoices** | Listado completo con búsqueda en tiempo real |
| **Form** | Alta y edición de facturas con líneas de producto |
| **Detail** | Detalle de factura con acciones de editar y eliminar |
| **Settings** | Meta mensual, moneda, idioma, color de marca y preferencias |

---

## Qué demuestra este proyecto (para reclutadores)

- Desarrollo **Android nativo moderno** con Compose y Material 3
- Diseño **MVVM** con separación UI / lógica / datos
- Persistencia **offline-first** con Room y relaciones entre entidades
- Manejo de **estado asíncrono** con corrutinas y flows reactivos
- **Internacionalización** y personalización de tema en runtime
- **Validación de entrada** y capa de repositorio como punto único de negocio
- **Tests unitarios** sobre lógica de agregación (sin dependencias de Android)
- Configuración de **build reproducible** con tareas Gradle personalizadas para entrega de APK

---

## Autor

**Arian Da Silva Pérez**  
GitHub: [@ariandasilvaperez](https://github.com/ariandasilvaperez)

---

## Licencia

Proyecto de portfolio con fines educativos y demostrativos. Consultar con el autor antes de reutilizar el código en otros contextos.
