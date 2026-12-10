# Arepa Client

Cliente Fabric para Minecraft 1.21.1, con identidad venezolana y herramientas legítimas de HUD, visualización y personalización.

## Entorno técnico

- Minecraft: 1.21.1
- Java: 21
- Yarn mappings: 1.21.1+build.3
- Fabric Loader: 0.20.1
- Fabric API: 0.116.19+1.21.1
- Fabric Loom: 1.12.7
- Gradle Wrapper: 8.14.8 (SHA-256 fijado)

## Compilar y probar

No necesitas instalar Gradle globalmente. La primera ejecución requiere conexión a Internet para descargar Gradle y las dependencias.

Windows (VS Code o terminal):

```bat
.\gradlew.bat clean build
.\gradlew.bat test
```

Linux/macOS:

```sh
./gradlew clean build
./gradlew test
```

La tarea `build` ya ejecuta las pruebas; `test` permite ejecutarlas por separado. El JAR se genera en `build/libs/`.

## Cimientos implementados

- Entry point Fabric y tecla Right Shift para abrir la pantalla inicial.
- Registro central `ModuleManager`, accesible desde `ArepaClient.getModuleManager()`.
- Contrato `Module` con transición de estado segura ante fallos en los hooks.
- Persistencia JSON versionada en `config/arepa-client.json` para estados habilitados.
- Carga al iniciar y guardado al cerrar; el guardado usa un archivo temporal y reemplazo atómico cuando está disponible.
- Pruebas JUnit para registro, categorías, ciclo de vida y persistencia.

## Pendiente

- Primeros módulos HUD funcionales: coordenadas XYZ y FPS, activos por defecto y controlados por el registro central.
- Ajustes tipados por módulo, perfiles múltiples e importación/exportación.
- Renderizador HUD inicial con coordenadas y FPS; pendientes editor visual, posiciones/colores configurables y más widgets.
- ClickGUI y experiencia visual completa.
- Mascota Arepita, animaciones e interacción.
- Prueba de arranque y funcionamiento dentro de un cliente Minecraft real.

## Licencia

`fabric.mod.json` declara `All-Rights-Reserved`. No se ha elegido una licencia abierta para el proyecto; no debe asumirse permiso para reutilizar o redistribuir su código.
