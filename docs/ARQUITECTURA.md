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

## Base implementada

- module/ModuleCategory.java: las siete categorías oficiales.
- module/Module.java: identidad, descripción, categoría y ciclo de activación.
- module/ModuleManager.java: registro, búsqueda y filtrado de módulos.

## Pendiente

- Conectar el registro al inicializador Fabric.
- Crear los primeros módulos reales.
- Implementar configuración JSON y perfiles.
- Construir widgets HUD y editor visual.
- Añadir pruebas automatizadas para el registro y los cambios de estado.

La estructura es incremental: no se crean clases vacías para todos los paquetes hasta que cada sistema vaya a implementarse.
