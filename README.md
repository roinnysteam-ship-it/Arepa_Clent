# Arepa Client

Cliente Fabric para Minecraft 1.21.1, con identidad venezolana y herramientas legítimas de HUD y personalización.

## Entorno objetivo
- Java: 21
- Minecraft: 1.21.1
- Fabric Loader: 0.20.1 (entorno de compilación)
- Fabric Loom: 1.12 (última línea compatible con Gradle 8)
- Gradle Wrapper: 8.14.8
- Fabric API: 0.115.6+1.21.1

## Compilar en Windows (VS Code)
Abre la carpeta raíz del proyecto en VS Code. En la terminal integrada ejecuta:

```bat
.\gradlew.bat --version
.\gradlew.bat clean build
```

El JAR se genera en `build/libs/`.

No necesitas instalar Gradle globalmente. La primera ejecución del Wrapper necesita conexión a Internet para descargar Gradle 8.14.8 y las dependencias. Después de una compilación correcta, puedes probar:

```bat
.\gradlew.bat --offline build
```

El modo offline solo funciona si las dependencias necesarias ya están en la caché local.

## Compilación verificada
El repositorio incluye Gradle Wrapper 8.14.8 (`gradlew` y `gradlew.bat`). No necesitas instalar Gradle globalmente.

En Windows:

```bat
.\gradlew.bat --version
.\gradlew.bat clean build
```

En Linux/macOS:

```sh
./gradlew --version
./gradlew clean build
```

GitHub Actions completó correctamente la compilación y empaquetado del commit `50d5ccff990cbe69f296012c3d568c9987142bd0` con Java 21 y el Wrapper incluido. El artefacto se publicó en la ejecución [#19](https://github.com/roinnysteam-ship-it/Arepa_Clent/actions/runs/48562690719). Esto verifica CI, no una prueba de arranque dentro de Minecraft.

## Estado funcional real
- Implementado: inicializador Fabric, tecla Right Shift, pantalla inicial básica, abstracción `Module`, categorías y `ModuleManager`.
- Pendiente: conectar y registrar módulos reales, persistencia JSON/perfiles, ajustes tipados, renderizador HUD, editor HUD, ClickGUI y funciones de Arepita.
- La ejecución dentro de un cliente Minecraft real aún necesita prueba manual.

## Licencia
`fabric.mod.json` declara `All-Rights-Reserved`. No se ha elegido una licencia abierta para el proyecto. Hasta que se tome esa decisión, no se debe asumir permiso para reutilizar o redistribuir su código.
