# Arepa Client

Cliente Fabric para Minecraft 1.21.1, con identidad venezolana y herramientas legítimas de HUD y personalización.

## Entorno objetivo
- Java: 21
- Minecraft: 1.21.1
- Fabric Loader: 0.16.10
- Fabric Loom: 1.9.2
- Gradle Wrapper: 8.11.1
- Fabric API: 0.115.6+1.21.1

## Compilar en Windows

Abre la carpeta raíz del proyecto en una terminal y ejecuta:

```bat
.gradlew.bat clean build
```

El JAR instalable se genera en `build/libs/arepa-client-0.1.0.jar`. El archivo `-sources.jar` contiene código fuente y no se instala como mod. No necesitas instalar Gradle globalmente. La primera compilación necesita Internet para descargar Gradle y dependencias.

## Controles dentro del juego
- **Shift derecho:** abrir/cerrar la pantalla de Arepa Client.
- **F8:** activar/desactivar el HUD de coordenadas.
- El HUD muestra las coordenadas XYZ del jugador en la esquina superior izquierda.

Los controles pueden reasignarse desde el menú de Controles de Minecraft.

## Estado del desarrollo

La base incluye el punto de entrada Fabric, registro central de módulos, ciclo de activación con recuperación ante errores, pantalla inicial y el primer módulo visual funcional: Coordenadas HUD. Hay pruebas automatizadas para el ciclo de vida y el registro de módulos.

GitHub Actions ejecuta `clean build` y publica los JAR como artefactos descargables. Una compilación correcta confirma que el código compila; todavía es necesario probarlo dentro de Minecraft para validar el comportamiento en ejecución.

## Próximas etapas
- Sistema de configuración persistente por módulo y perfiles.
- Más widgets HUD (FPS, reloj y dirección) con opciones individuales.
- Interfaz visual para administrar módulos y personalizar posiciones, colores y tamaños.
- Mascota Arepita con animaciones e interacciones variadas.
- Pruebas dentro del juego en Minecraft 1.21.1.

El proyecto se mantiene enfocado en HUD, visualización, comodidad y personalización; no implementa cheats.
