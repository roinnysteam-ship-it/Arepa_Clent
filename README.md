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

## Estado del desarrollo

La base técnica incluye el punto de entrada Fabric, la pantalla inicial, las categorías de módulos, el ciclo de activación y el registro central de módulos. Hay pruebas automatizadas para el ciclo de vida y el registro.

GitHub Actions ejecuta `clean build` al recibir cambios. El commit `4dcfecb4b0331cb60fd3026768b84b72c6ed6c5a` completó correctamente la compilación y publicó un artefacto JAR. Los cambios posteriores deben superar su propia ejecución de CI antes de considerarse validados.

**Pendiente:** conectar el registro de módulos al inicializador, implementar configuración y perfiles, crear módulos HUD reales y probar el mod dentro de Minecraft 1.21.1.
