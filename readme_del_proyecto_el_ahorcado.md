# El Ahorcado (Jetpack Compose)

### Hecho por Antonio Manuel Cadenas Ruzafa
Aplicación Android del juego clásico **El Ahorcado**, desarrollada en **Kotlin** y **Jetpack Compose** con **Material 3** para el módulo de *Programación Multimedia y Dispositivos Móviles (PMDM)* de **2º CFGS Desarrollo de Aplicaciones Multiplataforma**.

## Características principales

- **Interfaz declarativa con Jetpack Compose y Material 3** (sin layouts XML).
- **Flujo de juego completo** con:
  - Pantalla de inicio (`HomeScreen`) para introducir el nombre del jugador, elegir categoría y dificultad.
  - Pantalla de juego (`GameScreen`) con palabra oculta, entrada de letras (`OutlinedTextField` + botón *Probar*), aviso de letra repetida (`isError`), letras usadas, barra de progreso de intentos, pista opcional e imágenes del ahorcado según el número de fallos.
  - Pantalla de resultado (`ResultScreen`) con puntuación final, resumen de palabras jugadas en una `LazyColumn`, botón para compartir el resultado mediante `Intent.ACTION_SEND` y opción para volver a jugar.
  - Pantalla de ajustes (`SettingsScreen`) con tema claro/oscuro en vivo, número de palabras por partida (5 o 10), activación de pistas y opción para mostrar u ocultar la categoría durante la partida.
- **Navegación** con `Navigation Compose`, paso de argumentos entre pantallas y barra inferior (`NavigationBar`) de dos secciones: *Jugar* y *Ajustes*.
- **Gestión de estado** con `remember`, `rememberSaveable`, elevación del estado y `ViewModel` + `StateFlow` inmutable (sin perder la partida al rotar la pantalla).
- **Soporte multiidioma** (`values/` en español y `values-en/` en inglés) y **tema claro/oscuro**.

## Estructura del proyecto

```text
com.example.ahorcado
├── data
│   ├── model        # Category, Difficulty
│   ├── words        # AnimalWords.kt, ComputerWords.kt, SportWords.kt
│   └── GameConstants.kt
├── ui
│   ├── navigation   # AppRoutes.kt, AppNavHost.kt
│   ├── screens      # HomeScreen.kt, GameScreen.kt, ResultScreen.kt, SettingsScreen.kt
│   └── theme        # Color.kt, Shape.kt, Type.kt, Theme.kt
├── viewmodel        # GameUiState.kt, GameViewModel.kt, SettingsUiState.kt, SettingsViewModel.kt
└── MainActivity.kt
```

## Reglas del juego

1. Se selecciona al azar una palabra de la categoría elegida sin repetir palabras dentro de la misma partida.
2. El número de intentos depende de la dificultad:
   - **Fácil:** 8 intentos
   - **Normal:** 6 intentos
   - **Difícil:** 4 intentos
3. Adivinar una palabra suma `SCORE_INCREASE` puntos más un bono de **5 puntos** por cada intento sobrante.
4. Si las pistas están activadas en Ajustes, se puede revelar una letra a cambio de restar un intento.
5. La partida finaliza al completar el número de palabras configurado (5 o 10).

## Requisitos e instrucciones de ejecución

1. **Requisitos:**
   - Android Studio (versión reciente compatible con Jetpack Compose y Material 3).
   - JDK 17 (o el configurado por defecto en Android Studio).
   - Emulador Android o dispositivo físico.

2. **Pasos para ejecutar:**
   - Clona este repositorio:
     ```bash
     git clone <URL_DEL_REPOSITORIO>
     ```
   - Abre la carpeta del proyecto en **Android Studio**.
   - Espera a que finalice la sincronización de **Gradle**.
   - Selecciona un emulador o dispositivo físico y pulsa **Run (`app`)**.

## Tecnologías utilizadas

- **Kotlin**
- **Jetpack Compose** & **Material 3**
- **Navigation Compose**
- **ViewModel** & **StateFlow**
- **Android Studio**