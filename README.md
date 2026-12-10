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
.\\gradlew.bat clean build
```

Linux/macOS:

```sh
./gradlew clean build
```

La tarea build ejecuta las pruebas unitarias y genera el JAR en build/libs/. Para ejecutar solo las pruebas:

```sh
./gradlew test
```

## Cimientos implementados

- Entry point Fabric y tecla Right Shift para abrir la pantalla inicial.
- Registro central ModuleManager, accesible desde ArepaClient.getModuleManager().
- Módulos HUD de coordenadas XYZ y FPS, con activación independiente, escala, opacidad y color ARGB configurables.
- La pantalla de Arepa Client permite activar módulos y cambiar sus ajustes booleanos, numéricos y de color; los cambios se guardan con la configuración.
- Contrato Module con transición de estado segura ante fallos en los hooks.
- Persistencia JSON versionada en config/arepa-client.json para estados y ajustes tipados por módulo (booleanos, números con rango/paso y colores ARGB).
- Carga al iniciar y guardado al cerrar; el guardado usa un archivo temporal y reemplazo atómico cuando está disponible.
- Carga transaccional: valida estados y ajustes antes de aplicarlos e intenta revertirlos si falla un hook.
- Schema 2 para guardar ajustes; migra automáticamente configuraciones schema 1 que solo contenían estados de módulos.
- Validación estricta de schemaVersion entero; rechaza JSON mal formado, versiones fraccionarias, valores fuera de rango y esquemas no compatibles.
- Pruebas JUnit para registro, categorías, ciclo de vida, persistencia, rollback y entradas JSON inválidas.

## Pendiente

- Ajustes de teclas y opciones enumeradas; perfiles múltiples.
- Editor HUD con posiciones, transparencias avanzadas, arrastre y redimensionado; los widgets iniciales ya exponen escala, opacidad y color.
- Más widgets HUD y una interfaz ClickGUI completa.
- Mascota Arepita, animaciones e interacción.
- Prueba de arranque y funcionamiento dentro de un cliente Minecraft real.

## Licencia

fabric.mod.json declara All-Rights-Reserved. No se ha elegido una licencia abierta para el proyecto; no debe asumirse permiso para reutilizar o redistribuir su código.
