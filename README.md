# Vesta

Aplicación Android de gestión de gastos y facturas. Proyecto de fin de curso.

## Funcionalidades

- Panel con presupuesto mensual, barra de progreso y gráfico de gastos (por día / por semana)
- CRUD de facturas con líneas de producto opcionales
- Búsqueda por cliente, descripción o producto
- Ajustes: meta mensual, moneda (EUR/USD), color de marca, idioma (ES/EN), facturas recientes
- Datos de demo en la primera instalación (base de datos vacía)

## Requisitos

- Android Studio Ladybug o superior
- JDK 17
- Android SDK 35
- Dispositivo o emulador con **API 26+** (Android 8.0)

## Cómo ejecutar

1. Abre la carpeta del proyecto en Android Studio.
2. Espera a que Gradle sincronice las dependencias.
3. Selecciona la configuración **app**.
4. Pulsa **Run** (▶) en un emulador o dispositivo físico.

## Cómo generar el APK

En Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

El APK debug queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Stack técnico

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- Room (SQLite)
- ViewModel + StateFlow

## Estructura del proyecto

```
app/src/main/java/com/vesta/app/
├── data/          # Room, repositorio, validación, gráficos
├── ui/            # Pantallas, componentes, tema, navegación
└── MainActivity.kt
```

## Tests

Tests unitarios del agregado del gráfico:

```bash
./gradlew testDebugUnitTest
```

(Si no tienes `gradlew`, usa **Run tests** desde Android Studio en `ExpenseChartAggregatesTest`.)

## Notas para la defensa

- Los importes se almacenan en euro; la conversión a dólar es solo visual (tipo de cambio fijo en ajustes).
- El presupuesto del panel usa la **suma total** de gastos registrados (no filtra por mes).
- El gráfico sí filtra por mes según la fecha de cada factura.
