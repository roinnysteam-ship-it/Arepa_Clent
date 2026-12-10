# Arquitectura de Arepa Client

## Objetivo

Mantener el cliente modular, configurable y ligero para Minecraft 1.21.1, Fabric y Java 21. La lógica de los módulos se separa de las pantallas y del renderizado.

## Estructura actual

    src/main/java/com/arepa/client/
    ├── ArepaClient.java
    ├── ArepaHudScreen.java
    └── module/
        ├── Module.java
        ├── ModuleCategory.java
        ├── ModuleManager.java
        └── impl/
            └── CoordinatesHudModule.java

## Reglas de arquitectura

1. **Separación:** Module define identidad y ciclo de vida; las implementaciones concretas contienen el comportamiento específico.
2. **Registro único:** ModuleManager registra módulos por identificador estable y evita IDs duplicados.
3. **Estado fiable:** si falla un callback de activación/desactivación, Module restaura el estado anterior.
4. **Configuración independiente:** cada módulo tendrá sus propios ajustes; los perfiles guardarán y restaurarán esos valores.
5. **Rendimiento:** los módulos desactivados deben salir pronto del callback de renderizado.
6. **Compatibilidad:** mantener Minecraft 1.21.1, Fabric y Java 21 mientras no exista una razón probada para cambiar.
7. **Legitimidad:** limitarse a HUD, visualización, comodidad y personalización; no implementar cheats.

## Base implementada

- `ArepaClient.java`: inicializa el registro, registra Coordenadas HUD y los atajos Shift derecho/F8.
- `ArepaHudScreen.java`: pantalla no pausante que muestra el número de módulos y el estado de Coordenadas HUD.
- `module/Module.java`: identidad, descripción, categoría y ciclo de activación con rollback.
- `module/ModuleManager.java`: registro por ID, búsqueda, filtrado por categoría y consulta de módulos activos.
- `module/impl/CoordinatesHudModule.java`: dibuja XYZ en pantalla mientras está activado.
- `ModuleTest` y `ModuleManagerTest`: pruebas automatizadas de ciclo de vida y registro.

## Pendiente

- Configuración JSON persistente, validación y perfiles.
- Opciones individuales para posición, color, tamaño y transparencia de cada HUD.
- Más módulos visuales y pantalla de gestión interactiva.
- Mascota Arepita con animaciones e interacciones variadas.
- Prueba manual dentro de Minecraft 1.21.1; CI no sustituye esa prueba.
