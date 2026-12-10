# Arepa Client

Cliente Fabric para Minecraft 1.21.1, con identidad venezolana y herramientas legítimas de HUD y personalización.

## Entorno objetivo
- Java: 21
- Minecraft: 1.21.1
- Fabric Loader: 0.16.10
- Fabric Loom: 1.9.2
- Gradle Wrapper: 8.11.1
- Fabric API: 0.115.6+1.21.1

## Compilar en Windows (VS Code)
Abre la carpeta raíz del proyecto en VS Code. En la terminal integrada ejecuta:

```bat
.\gradlew.bat --version
.\gradlew.bat clean build
```

El JAR se genera en `build/libs/`.

No necesitas instalar Gradle globalmente. La primera ejecución del Wrapper necesita conexión a Internet para descargar Gradle 8.11.1 y las dependencias. Después de una compilación correcta, puedes probar:

```bat
.\gradlew.bat --offline build
```

El modo offline solo funciona si las dependencias necesarias ya están en la caché local.

## Estado
Base inicial del proyecto. GitHub Actions compila usando el mismo Gradle Wrapper incluido en el repositorio. La ejecución dentro de Minecraft todavía debe probarse en un cliente real.
