# Arepa Client

Cliente Fabric para Minecraft 1.21.1, con identidad venezolana y herramientas legítimas de HUD y personalización.

## Entorno objetivo y versiones verificadas para la actualización
- Java: 21
- Minecraft: 1.21.1
- Yarn mappings: 1.21.1+build.3
- Fabric Loader (compilación): 0.20.1
- Fabric Loom: 1.12.7
- Gradle Wrapper: 8.14.8 (SHA-256 verificado)
- Fabric API: 0.116.19+1.21.1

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

## Compilación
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

El commit anterior compiló correctamente en CI. Esta actualización de Gradle, Loom, Loader y Fabric API debe pasar una nueva ejecución de GitHub Actions antes de considerarse verificada. Una compilación CI tampoco sustituye una prueba de arranque dentro de Minecraft.

## Estado funcional real
- Implementado: inicializador Fabric, tecla Right Shift, pantalla inicial básica, `ModuleManager` conectado al entrypoint, abstracción `Module`, categorías y pruebas unitarias JUnit para el registro y ciclo de vida.
- Pendiente: registrar módulos funcionales, ajustes tipados, persistencia JSON/perfiles, renderizador HUD, editor HUD, ClickGUI y funciones de Arepita.
- La ejecución dentro de un cliente Minecraft real aún necesita prueba manual.

## Licencia
`fabric.mod.json` declara `All-Rights-Reserved`. No se ha elegido una licencia abierta para el proyecto. Hasta que se tome esa decisión, no se debe asumir permiso para reutilizar o redistribuir su código.
