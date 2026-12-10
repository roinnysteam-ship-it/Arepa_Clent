# Arquitectura de Arepa Client

## Objetivo

Mantener el cliente modular, configurable y ligero para Minecraft 1.21.1, Fabric y Java 21. La lógica de cada módulo debe permanecer separada de las pantallas y del renderizado del HUD.

## Estructura objetivo

    src/main/java/com/arepa/client/
    ├── ArepaClient.java       # Punto de entrada Fabric
    ├── core/                  # Inicialización y servicios compartidos
    ├── module/                # Contrato, categorías y registro
    │   └── impl/              # Implementaciones concretas
    ├── config/                # Configuración, perfiles y persistencia
    ├── hud/                   # Widgets y renderizado del HUD
    ├── ui/                    # Pantallas, ClickGUI y editor visual
    ├── arepita/               # Mascota, animaciones e interacción
    └── util/                  # Utilidades reutilizables

## Reglas de arquitectura

1. **Separación:** los módulos no dibujan directamente dentro de las pantallas de configuración. El HUD consume su estado y lo presenta.
2. **Registro único:** ModuleManager registra módulos por un identificador estable y evita IDs duplicados.
3. **Configuración independiente:** cada módulo tendrá sus propios ajustes; los perfiles guardarán y restaurarán esos valores.
4. **Sin dependencias innecesarias:** preferir APIs de Minecraft/Fabric y Java antes que bibliotecas pesadas.
5. **Rendimiento:** evitar trabajo costoso por tick y renderizados cuando un módulo esté desactivado o no sea visible.
6. **Compatibilidad:** mantener Minecraft 1.21.1, Fabric y Java 21 hasta que exista una razón probada para cambiar.
7. **Legitimidad:** limitarse a HUD, visualización, comodidad y personalización; no implementar cheats.

## Base implementada (estado revisado: 2026-12-10)

- `ArepaClient.java`: entrypoint Fabric, registro de Right Shift, apertura/cierre de `ArepaHudScreen` y acceso al `ModuleManager` central.
- `ArepaHudScreen.java`: pantalla inicial básica, no es todavía un ClickGUI.
- `module/ModuleCategory.java`: categorías PVP, OPTIMIZATION, VISUAL, INVENTORY, UTILITIES, AREPITA, SETTINGS y HUD.
- `module/Module.java`: identidad, descripción, categoría y ciclo de activación.
- `module/ModuleManager.java`: registro único, búsqueda, filtrado por categoría y consulta de módulos activos.
- `config/ModuleConfigStore.java`: persistencia JSON versionada de estados habilitados, validación antes de aplicar y reemplazo atómico del archivo.
- `ArepaClient.java`: carga de configuración al iniciar y guardado al cerrar el cliente.
- Pruebas JUnit 5 para registro, ciclo de vida y almacenamiento de configuración.
- Gradle Wrapper 8.14.8, workflow GitHub Actions y soporte JUnit Jupiter 5.11.4 / Platform Launcher 1.11.4 para pruebas unitarias.

## Pendiente

- Registrar módulos funcionales en `ModuleManager` (el servicio ya está conectado al entrypoint).
- Añadir ajustes tipados por módulo, perfiles múltiples e importación/exportación; la persistencia básica de estados habilitados ya está implementada.
- Implementar el pipeline HUD con `HudRenderCallback`, `DrawContext` y `RenderTickCounter`, la API correspondiente a Minecraft 1.21.1 aunque esté deprecated desde Fabric API 0.116.
- Construir widgets HUD, editor visual y ClickGUI.
- Integrar Arepita (mascota, animaciones e interacción).
- Ampliar pruebas automatizadas para configuración y módulos; probar el cliente de desarrollo dentro de Minecraft.
- Resolver la licencia de distribución del proyecto; `fabric.mod.json` actualmente declara `All-Rights-Reserved`.

La compilación CI exitosa no sustituye una prueba de ejecución dentro del juego.

La estructura es incremental: no se crean clases vacías para todos los paquetes hasta que cada sistema vaya a implementarse.


## Primeros widgets HUD

- `hud/CoordinatesHudModule.java`: módulo legítimo de coordenadas XYZ, activo por defecto.
- `hud/FpsHudModule.java`: módulo de FPS, activo por defecto.
- `hud/HudRenderer.java`: centraliza el dibujo mediante `HudRenderCallback`; consulta el estado de cada módulo en el registro central y respeta la opción de ocultar HUD de Minecraft.
- `ArepaClient` registra ambos módulos y el callback antes de cargar la configuración persistida, para que los estados guardados puedan aplicarse a los módulos existentes.
- El renderizado actual es una primera versión: posiciones y colores están fijos; falta editor HUD y ajustes persistentes por widget.