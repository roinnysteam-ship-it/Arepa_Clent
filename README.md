# Arepa Client

Cliente Fabric para Minecraft 1.21.1, con identidad venezolana y herramientas legítimas de HUD y personalización.

## Entorno objetivo
- Java: 21
- Minecraft: 1.21.1
- Fabric Loader: 0.16.10
- Fabric Loom: 1.9.2
- Gradle: 8.11.1
- Fabric API: 0.115.6+1.21.1

## Compilar en Windows
Abre esta carpeta en VS Code y ejecuta en la terminal:

```bat
gradle --version
gradle build
```

El JAR se genera en `build/libs/`.

> La primera compilación necesita conexión a Internet para descargar las dependencias. Después Gradle puede reutilizar la caché y trabajar sin conexión con `gradle --offline build`.

## Estado
Base inicial del proyecto. La compilación automatizada está en proceso de verificación; la ejecución dentro de Minecraft todavía debe probarse en un cliente real.
