# HexKey 🏆✨ ![Android](https://img.shields.io/badge/Android-181717?style=flat&logo=android&logoColor=green) ![Kotlin](https://img.shields.io/badge/Kotlin-181717?style=flat&logo=kotlin&logoColor=C81AEE)  <a href="https://kotlinlang.org" target="_blank"><img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/kotlin/kotlin-original.svg" height="30" alt="Kotlin" /><a href="https://isocpp.org" target="_blank"><img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/cplusplus/cplusplus-original.svg" height="30" alt="C++" /></a>


**HexKey** es una aplicación avanzada para Android desarrollada en **Kotlin** y **Jetpack Compose**, con procesamiento nativo en **C++ (NDK)** mediante shaders y procesamiento de imágenes en tiempo real a más de 30 FPS.

---

## 🚀 Características Principales

- **Shader Dorado en Tiempo Real**: Aplicación de un filtro y color grading metálico dorado cinematográfico a nivel global sobre el flujo de la cámara o imágenes cargadas.

- **Efectos Dinámicos Modulares**:
  - **Modo ONDA**: Ondulaciones de luz basadas en coordenadas de píxeles.
  - **Modo ÁTOMO**: Patrones radiales concéntricos pulsantes.

- **Modo Croma (Chroma Key)**: Aislamiento y detección precisa de colores basados en un color HEX objetivo y tolerancia ajustable.

- **Procesamiento Nativo C++ (`jnigraphics`)**: Alto rendimiento optimizado con NDK para manipulación directa de píxeles en bitmaps.

- **Cámara en Tiempo Real con CameraX**: Análisis de fotogramas continuos a través de `ImageAnalysis`.

- **Explorador de Imágenes**: Carga y procesamiento instantáneo de cualquier imagen desde la galería del dispositivo.

- **Muestreo Táctil**: Toca cualquier punto de la previsualización para extraer su color HEX al instante.

---

## 🛠️ Arquitectura del Proyecto

El proyecto sigue una estructura limpia y modularizada:

```text
com.jaylizapp.hexkey/
│
├── MainActivity.kt        # Punto de entrada y gestión de permisos
├── engine/
│   └── HexKeyEngine.kt    # Módulo de motor Shader / JNI
└── ui/
    ├── MainScreen.kt      # Interfaz de usuario (Jetpack Compose, Drawer, Sliders)
    └── HexKeyTheme.kt     # Tema oscuro y paleta de colores con degradado dorado
```

---

## ⚙️ Tecnologías y Librerías

- **Jetpack Compose & Material 3**: UI moderna y declarativa.

- **CameraX (1.4.1)**: Captura y análisis de fotogramas (`ImageAnalysis`).

- **Android NDK & CMake**: Procesamiento nativo en C++ de alta velocidad.

- **Kotlin Coroutines**: Gestión concurrente de eventos y estados.

---

## 📦 Compilación y Ejecución

1. Abre el proyecto en **Android Studio** (versión recomendada con soporte AGP 9.x y Kotlin 2.1+).

2. Sincroniza Gradle (`Gradle Sync`).

3. Conecta un dispositivo físico o emulador Android (con soporte de cámara).

4. Ejecuta la aplicación (`Run 'app'`).
