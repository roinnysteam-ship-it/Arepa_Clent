# Arquitectura de Arepa Client

## Objetivo

Mantener el cliente modular, configurable y ligero para Minecraft 1.21.1, Fabric y Java 21. La lógica de cada módulo debe permanecer separada de las pantallas y del renderizado del HUD.

## Estructura actual y objetivo

    src/main/java/com/arepa/client/
    ├── ArepaClient.java       # Punto de entrada y composición de servicios
    ├── module/                # Contrato, categorías y registro
    ├── config/                # Persistencia JSON versionada
    ├── hud/                   # Widgets y renderizado del HUD
    ├── ui/                    # Pantallas, futura ClickGUI y editor visual
    ├── arepita/               # Futura mascota, animaciones e interacción
    └── util/                  # Utilidades reutilizables cuando hagan falta

Los paquetes futuros se crean cuando exista una implementación concreta; no se mantienen clases vacías como marcadores.

## Reglas de arquitectura

1. **Separación:** los módulos exponen estado y ciclo de vida; el renderizador HUD se encarga de dibujar.
2. **Registro único:** ModuleManager registra módulos por un identificador estable y evita IDs duplicados.
3. **Configuración independiente:** cada módulo tendrá ajustes propios; los perfiles guardarán y restaurarán esos valores.
4. **Sin dependencias innecesarias:** preferir APIs de Minecraft/Fabric y Java antes que bibliotecas pesadas.
5. **Rendimiento:** evitar trabajo costoso por tick y renderizados cuando un módulo esté desactivado o no sea visible.
6. **Compatibilidad:** mantener Minecraft 1.21.1, Fabric y Java 21 hasta que exista una razón probada para cambiar.
7. **Legitimidad:** limitarse a HUD, visualización, comodidad y personalización; no implementar cheats.

## Base implementada

- ArepaClient.java: entrypoint Fabric, registro de Right Shift, acceso al ModuleManager, registro de módulos HUD y carga/guardado de configuración.
- ArepaHudScreen.java: pantalla inicial básica; todavía no es una ClickGUI.
- ModuleCategory.java: categorías PVP, OPTIMIZATION, VISUAL, INVENTORY, UTILITIES, AREPITA, SETTINGS y HUD.
- Module.java: identidad, descripción, categoría, ciclo de activación y registro ordenado de ajustes tipados con IDs únicos.
- ModuleManager.java: registro único, búsqueda, filtrado por categoría y consulta de módulos activos.
- ModuleConfigStore.java: schema 2 persiste estados y ajustes booleanos, numéricos y colores ARGB. Lee/migra schema 1 (estados booleanos), valida todo antes de aplicar, rechaza versiones fraccionarias y valores inválidos, intenta rollback de ajustes y estados ante fallos de hooks, y usa reemplazo atómico cuando está disponible.
- CoordinatesHudModule.java y FpsHudModule.java: módulos de coordenadas y FPS, activos por defecto; cada uno expone ajustes de escala, opacidad y color ARGB.
- ArepaHudScreen.java: permite activar/desactivar módulos y cambiar valores booleanos, numéricos y colores con controles cíclicos; la persistencia se realiza al guardar la configuración.
- HudRenderer.java: aplica escala, opacidad y color configurados al dibujar coordenadas y FPS.
- HudRenderer.java: renderizado centralizado con HudRenderCallback para Minecraft 1.21.1 / Fabric API 0.116.19; respeta la opción de ocultar el HUD vanilla.
- Pruebas JUnit 5 para registro, categorías, ciclo de vida, validación de ajustes, persistencia de valores, migración schema 1, JSON inválido y rollback.

## Pendiente

- Ajustes de teclas y opciones enumeradas, y perfiles múltiples.
- Editor HUD con posiciones, tamaños, escalas, colores y transparencias persistentes.
- Más widgets HUD y una ClickGUI completa.
- Integrar Arepita (mascota, animaciones e interacción).
- Probar el cliente dentro de una instancia Minecraft real; CI compila y prueba código, pero no sustituye esa validación manual.
- Resolver los términos de distribución; la metadata declara actualmente All-Rights-Reserved.

## Primeros widgets HUD

Los ajustes booleanos, numéricos y de color tienen contrato tipado, persistencia JSON y controles cíclicos iniciales. Los widgets de coordenadas y FPS consumen sus escalas, opacidades y colores. Aún falta el editor visual para arrastrar, redimensionar y ajustar transparencias avanzadas.
