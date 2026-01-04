# Mejoro Cada Día

Una aplicación Android nativa para el seguimiento de metas personales con una filosofía única: **las metas se cumplen por defecto; solo registras cuando fallas.**

![API](https://img.shields.io/badge/API-26%2B-brightgreen.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.20-blue.svg)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202023.10.01-green.svg)

## 📋 Tabla de Contenidos

- [Filosofía](#-filosofía)
- [Características](#-características)
- [Arquitectura](#-arquitectura)
- [Stack Tecnológico](#-stack-tecnológico)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Modelo de Datos](#-modelo-de-datos)
- [Widget](#-widget)
- [Instalación y Build](#-instalación-y-build)
- [Tests](#-tests)
- [Decisiones de Diseño](#-decisiones-de-diseño)

---

## 🎯 Filosofía

**Mejoro Cada Día** no es un to-do tradicional ni una app de gamificación.

- **Las metas se cumplen por defecto**: Solo interactúas cuando fallas
- **Sin dopamina artificial**: No hay puntos, sonidos ni recompensas
- **Medición honesta**: Tus estadísticas reflejan la realidad
- **Diseño sobrio**: Tema oscuro, minimalista, enfocado

> "Solo registras cuando fallas. Lo demás es silencio y responsabilidad."

---

## ✨ Características

### Metas Diarias
- Se repiten automáticamente todos los días
- Activas hasta la fecha de fin (por defecto 31-dic)
- Un toque para marcar incumplimiento

### Metas Anuales
- Objetivos de largo plazo
- Estados: Pendiente, Completada, Abandonada
- Sin progreso diario, solo estado final

### Confirmación Consciente
- Paso obligatorio antes de activar metas
- Snapshot inmutable de compromisos
- Historial de confirmaciones

### Widget Android
- Vista rápida de metas diarias
- Marcar incumplimiento con un toque
- Diseño oscuro y minimalista

### Estadísticas
- Porcentaje de cumplimiento anual
- Streaks (rachas sin fallos)
- Heatmap tipo calendario
- Comparación mensual
- Export a CSV

---

## 🏗 Arquitectura

El proyecto sigue **Clean Architecture** con las siguientes capas:

```
┌─────────────────────────────────────────────┐
│                    UI                        │
│  (Compose, ViewModels, Navigation)          │
├─────────────────────────────────────────────┤
│                  Domain                      │
│  (Use Cases, Models, Repository Interfaces) │
├─────────────────────────────────────────────┤
│                   Data                       │
│  (Room, DAOs, Repository Implementations)   │
└─────────────────────────────────────────────┘
```

### Flujo de datos

```
UI (Compose) 
    ↓ eventos
ViewModel (StateFlow)
    ↓ invoca
UseCase 
    ↓ llama
Repository Interface
    ↓ implementado por
Repository Impl 
    ↓ accede
DAO (Room)
    ↓ persiste
SQLite DB
```

---

## 🛠 Stack Tecnológico

| Categoría | Tecnología |
|-----------|------------|
| Lenguaje | Kotlin 1.9.20 |
| UI | Jetpack Compose |
| Navegación | Navigation Compose |
| Persistencia | Room (SQLite) |
| DI | Hilt |
| Async | Coroutines + Flow |
| Widget | Glance (Compose-based) |
| Background | WorkManager |
| Preferences | DataStore |
| Testing | JUnit, MockK, Espresso |

---

## 📁 Estructura del Proyecto

```
app/src/main/java/com/mejorocadadia/
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt
│   │   ├── Converters.kt
│   │   └── entities/
│   │       ├── GoalEntity.kt
│   │       ├── DailyRecordEntity.kt
│   │       └── ConfirmationLogEntity.kt
│   ├── dao/
│   │   ├── GoalDao.kt
│   │   ├── DailyRecordDao.kt
│   │   └── ConfirmationLogDao.kt
│   ├── repository/
│   │   ├── GoalRepositoryImpl.kt
│   │   ├── DailyRecordRepositoryImpl.kt
│   │   └── ConfirmationRepositoryImpl.kt
│   └── mapper/
│       ├── GoalMapper.kt
│       ├── DailyRecordMapper.kt
│       └── ConfirmationLogMapper.kt
├── domain/
│   ├── models/
│   │   ├── Goal.kt
│   │   ├── DailyRecord.kt
│   │   ├── ConfirmationLog.kt
│   │   └── Statistics.kt
│   ├── repository/
│   │   ├── GoalRepository.kt
│   │   ├── DailyRecordRepository.kt
│   │   └── ConfirmationRepository.kt
│   └── usecase/
│       ├── goal/
│       ├── record/
│       ├── confirmation/
│       └── statistics/
├── ui/
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Type.kt
│   │   └── Theme.kt
│   ├── components/
│   │   ├── GoalCard.kt
│   │   └── CommonComponents.kt
│   ├── screens/
│   │   ├── DashboardScreen.kt
│   │   ├── GoalsScreen.kt
│   │   ├── CreateGoalScreen.kt
│   │   ├── ConfirmationScreen.kt
│   │   ├── StatisticsScreen.kt
│   │   └── SettingsScreen.kt
│   ├── viewmodel/
│   │   ├── DashboardViewModel.kt
│   │   ├── GoalsViewModel.kt
│   │   ├── ConfirmationViewModel.kt
│   │   └── StatisticsViewModel.kt
│   └── navigation/
│       ├── NavRoutes.kt
│       └── MejoroNavHost.kt
├── widget/
│   ├── MejoroWidget.kt
│   ├── MejoroWidgetReceiver.kt
│   └── WidgetActionReceiver.kt
├── di/
│   ├── DatabaseModule.kt
│   └── RepositoryModule.kt
├── MejoroCadaDiaApp.kt
└── MainActivity.kt
```

---

## 📊 Modelo de Datos

### GoalEntity

```kotlin
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,           // UUID
    val title: String,
    val description: String?,
    val type: GoalType,                   // DAILY | ANNUAL
    val startDate: String,                // YYYY-MM-DD
    val endDate: String?,
    val priority: Priority,               // LOW | MEDIUM | HIGH
    val expectedFulfilled: Boolean,       // siempre true
    val confirmed: Boolean,
    val state: AnnualGoalState,          // PENDING | COMPLETED | ABANDONED
    val targetDate: String?,
    val createdAt: String,               // ISO timestamp
    val updatedAt: String
)
```

### DailyRecordEntity

```kotlin
@Entity(
    tableName = "daily_records",
    indices = [Index(value = ["goalId", "date"], unique = true)]
)
data class DailyRecordEntity(
    @PrimaryKey val id: String,
    val goalId: String,
    val date: String,                    // YYYY-MM-DD
    val fulfilled: Boolean,              // siempre false cuando existe
    val createdAt: String
)
```

**Lógica clave**: Solo existen registros cuando hay incumplimiento. La ausencia de registro para una fecha = meta cumplida.

### ConfirmationLogEntity

```kotlin
@Entity(tableName = "confirmation_logs")
data class ConfirmationLogEntity(
    @PrimaryKey val id: String,
    val snapshotJson: String,            // JSON inmutable
    val confirmedAt: String
)
```

---

## 📱 Widget

El widget utiliza **Glance** (Jetpack Compose para Widgets) en lugar de RemoteViews tradicional.

### ¿Por qué Glance?

1. **Sintaxis declarativa** similar a Jetpack Compose
2. **Menos boilerplate** que RemoteViews
3. **Mejor manejo de estado**
4. **Soporte oficial** de Google

### Flujo del Widget

```
1. Usuario toca meta en widget
        ↓
2. MarkGoalFailedAction se ejecuta
        ↓
3. ActionCallback accede a Room (Dispatchers.IO)
        ↓
4. Crea DailyRecordEntity con fulfilled=false
        ↓
5. MejoroWidget.update() refresca la UI
```

### Idempotencia

La operación de marcar como fallido es idempotente:
- Usa `INSERT IGNORE` en Room
- Si ya existe registro, no crea duplicado
- Protección contra doble-click

---

## 🚀 Instalación y Build

### Requisitos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 34
- Gradle 8.4

### Clonar y abrir

```bash
git clone <repo-url>
cd mejoro-diario-app
```

Abrir en Android Studio.

### Build Debug

```bash
./gradlew assembleDebug
```

APK generado en: `app/build/outputs/apk/debug/app-debug.apk`

### Build Release

```bash
./gradlew assembleRelease
```

**Nota**: Requiere configurar signing en `app/build.gradle.kts`:

```kotlin
signingConfigs {
    create("release") {
        storeFile = file("keystore.jks")
        storePassword = "password"
        keyAlias = "alias"
        keyPassword = "password"
    }
}
```

### Bundle (AAB) para Play Store

```bash
./gradlew bundleRelease
```

AAB generado en: `app/build/outputs/bundle/release/app-release.aab`

---

## 🧪 Tests

### Tests Unitarios

```bash
./gradlew test
```

Tests incluidos:
- `MarkGoalFailedUseCaseTest`
- `CreateGoalUseCaseTest`
- `ConfirmGoalsUseCaseTest`
- `DailyRecordRepositoryImplTest`

### Tests de Instrumentación (Espresso)

```bash
./gradlew connectedAndroidTest
```

Tests incluidos:
- `DashboardScreenTest`
- `CreateGoalFlowTest`

**Nota**: Requiere emulador o dispositivo conectado.

### Configurar Test Runner para Hilt

En `app/build.gradle.kts`:

```kotlin
android {
    defaultConfig {
        testInstrumentationRunner = "com.mejorocadadia.HiltTestRunner"
    }
}
```

---

## 🎨 Paleta de Colores

| Color | Hex | Uso |
|-------|-----|-----|
| Background | `#0B1220` | Fondo principal |
| Card | `#0F3B6D` | Tarjetas y contenedores |
| Accent | `#2A6FAF` | Elementos interactivos |
| Text Primary | `#E6EEF8` | Texto principal |
| Text Secondary | `#9FB7D6` | Texto secundario |
| Error | `#E74C3C` | Incumplimientos |
| Success | `#2ECC71` | Cumplimientos |

---

## 🔧 Decisiones de Diseño

### 1. Solo registrar incumplimientos

**Decisión**: La tabla `daily_records` solo contiene registros de fallos.

**Justificación**: 
- Reduce almacenamiento significativamente
- Simplifica queries (ausencia de registro = cumplimiento)
- Alineado con la filosofía de la app

### 2. Glance vs RemoteViews

**Decisión**: Usar Glance para el widget.

**Justificación**:
- API moderna y declarativa
- Consistencia con Compose
- Menos código de mantenimiento

**Trade-offs aceptados**:
- Requiere API 26+
- Menos control granular

### 3. Confirmación obligatoria

**Decisión**: Las metas deben confirmarse antes de activarse.

**Justificación**:
- Compromiso consciente del usuario
- Snapshot inmutable para auditoría
- Evita metas "fantasma"

### 4. Cálculos on-the-fly

**Decisión**: Las estadísticas no se almacenan, se calculan en tiempo real.

**Justificación**:
- Datos siempre actualizados
- Sin complejidad de sincronización
- Menos almacenamiento

**Trade-off**: Mayor uso de CPU al calcular (aceptable para datasets pequeños).

### 5. Fechas en formato ISO String

**Decisión**: Almacenar fechas como strings ISO (YYYY-MM-DD).

**Justificación**:
- Portable y legible
- Fácil de ordenar alfabéticamente
- Sin problemas de timezone

---

## 📤 Exportación de Datos

### CSV

Desde la pantalla de Estadísticas, toca el icono de descarga.

El archivo se guarda en: `/Downloads/mejoro_cada_dia_YYYY_YYYYMMDD_HHmmss.csv`

Formato del CSV:
```csv
Resumen del Año 2024

Estadísticas Generales
Métrica,Valor
Cumplimiento Total,95.2%
Días Esperados,365
Incumplimientos,18
...

Estadísticas por Meta
Meta,Cumplimiento,Días,Incumplimientos
"Ejercicio",98.5%,365,5
...
```

### PDF (Opcional)

La exportación a PDF está preparada pero no implementada completamente. Para implementarla:

1. Usar `android.graphics.pdf.PdfDocument`
2. O el Print Framework de Android

---

## 🔜 Roadmap

- [ ] Notificaciones de recordatorio
- [ ] Backup en la nube
- [ ] Modo offline completo
- [ ] Exportación a PDF
- [ ] Widgets de diferentes tamaños
- [ ] Estadísticas avanzadas

---

## 📄 Licencia

Este proyecto es privado. Todos los derechos reservados.

---

## 🙏 Créditos

Desarrollado con ❤️ siguiendo los principios de:
- Clean Architecture
- Material Design 3
- Jetpack Compose Best Practices

---

**Mejoro Cada Día** - Una app seria, personal y transformadora.

