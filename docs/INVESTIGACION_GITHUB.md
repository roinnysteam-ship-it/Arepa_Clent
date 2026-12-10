# Investigación técnica de Arepa Client

Fecha de actualización: 2026-12-10  
Repositorio: https://github.com/roinnysteam-ship-it/Arepa_Clent  
Rama de trabajo: maintenance/sync-docs-hud-category (PR #1)

## Objetivo y alcance

Construir un cliente Fabric legítimo para Minecraft 1.21.1 y Java 21, centrado en HUD, visualización, comodidad y personalización. Esta investigación orienta decisiones técnicas; no autoriza copiar código ni redistribuir mods de terceros sin revisar licencias, avisos y compatibilidad.

## Estado real del código en esta rama

- El entrypoint ArepaClient registra Right Shift, el ModuleManager único y los módulos HUD de coordenadas y FPS.
- Module y ModuleManager proporcionan ciclo de vida, categorías, búsqueda y rechazo de IDs duplicados.
- CoordinatesHudModule y FpsHudModule se registran antes de cargar la configuración.
- HudRenderer presenta ambos widgets mediante HudRenderCallback. Las posiciones y colores todavía están fijos.
- ModuleConfigStore persiste estados habilitados en config/arepa-client.json, con schemaVersion 1, validación previa, IDs desconocidos ignorados y reemplazo mediante archivo temporal.
- La carga intenta revertir estados anteriores si falla un hook. El esquema exige versión entera; JSON inválido y versiones fraccionarias se rechazan.
- ArepaHudScreen sigue siendo una pantalla inicial sencilla, no una ClickGUI ni un editor HUD.
- No hay autenticación Arepa, backend, cuentas ni gestión propia de tokens.
- No se ha realizado una prueba manual de arranque dentro de Minecraft.

## Toolchain objetivo

- Minecraft 1.21.1
- Java 21
- Yarn 1.21.1+build.3
- Fabric Loader 0.20.1
- Fabric API 0.116.19+1.21.1
- Fabric Loom 1.12.7
- Gradle Wrapper 8.14.8, con checksum SHA-256 fijado

Fabric publica la versión 0.116.19+1.21.1 para Minecraft 1.21.1: https://modrinth.com/mod/fabric-api/version/0.116.19%2B1.21.1. La página oficial de desarrollo de Fabric permite consultar las versiones recomendadas por versión de Minecraft: https://fabricmc.net/develop/.

La documentación Javadoc de HudRenderCallback para la línea 0.116.x muestra el callback con DrawContext y RenderTickCounter: https://maven.fabricmc.net/docs/fabric-api-0.116.17%2B1.21.1/net/fabricmc/fabric/api/client/rendering/v1/HudRenderCallback.html. Para este objetivo 1.21.1 se mantiene el callback disponible en la API fijada. No copiar HudElementRegistry de ramas de Minecraft posteriores sin migrar y probar el stack completo.

Minecraft 26.1 y versiones posteriores cambian ampliamente el entorno de modding, incluyendo Java 25 y el reemplazo de HudRenderCallback. Esos cambios no se deben aplicar a esta rama 1.21.1: https://www.fabricmc.net/2026/03/14/261.html.

## Referencias externas evaluadas

### Aura Client
https://github.com/CookieShualon/aura-client

Referencia conceptual para registro/categorías, ajustes tipados, JSON, ClickGUI, editor HUD y separación de responsabilidades. No se ha copiado código fuente ni añadido como dependencia.

### HudFabric
https://github.com/abcnova/HudFabric

Referencia de experiencia para widgets movibles/escalables, perfiles, colores por módulo e importación/exportación. Se utiliza como inspiración de UX, no como dependencia runtime.

### EasyGUI
https://github.com/stormcoph/EasyGUI

No adoptar por ahora: su licencia PolyForm Noncommercial 1.0.0 y dependencias adicionales no encajan con una decisión de distribución todavía no tomada.

### qLibs
https://modrinth.com/mod/qlibs/

Referencia secundaria. Revisar licencia LGPL-3.0-only, dependencias y madurez antes de considerar cualquier adopción.

### Fabric Example Mod y documentación oficial
https://github.com/FabricMC/fabric-example-mod  
https://docs.fabricmc.net/

Fuentes preferidas para estructura, entrypoints, metadata y APIs específicas de Fabric.

## Buenas prácticas de HUD

- Salir temprano si no hay jugador/mundo, si el HUD vanilla está oculto o si el módulo está desactivado.
- Mantener lógica y estado fuera del callback de renderizado.
- Evitar trabajo costoso y asignaciones innecesarias por frame; actualizar datos en ticks cuando sea razonable.
- Usar dimensiones GUI escaladas, no resoluciones fijas.
- Permitir ajustar posición, escala, color y opacidad por widget.
- No afirmar "cero impacto" sin mediciones reproducibles.

## Mods externos: política de compatibilidad y distribución

Los mods externos deben seguir siendo descargas separadas y opcionales. No empaquetar JARs de terceros dentro de Arepa Client sin permiso y cumplimiento de licencias, dependencias y avisos.

Referencias para futuras comprobaciones:
- Sodium: https://modrinth.com/mod/sodium
- ImmediatelyFast: https://modrinth.com/mod/immediatelyfast
- Entity Culling: https://modrinth.com/mod/entityculling
- More Culling: https://modrinth.com/mod/moreculling
- ModernFix: https://modrinth.com/mod/modernfix
- Lithium: https://modrinth.com/mod/lithium
- AppleSkin: https://modrinth.com/mod/appleskin
- Sodium Extra: https://modrinth.com/mod/sodium-extra
- Mod Menu: https://modrinth.com/mod/modmenu
- Dynamic FPS: https://modrinth.com/mod/dynamic-fps
- FerriteCore: https://modrinth.com/mod/ferrite-core

No se afirma que estos mods estén probados juntos ni que todas las builds actuales sean compatibles con 1.21.1. Antes de recomendar un conjunto se debe fijar versión exacta, loader, dependencias y licencia de cada uno.

## Seguridad y distribución

- No implementar captura de contraseñas Microsoft ni almacenar tokens de sesión de Minecraft.
- No añadir autenticación propia hasta que exista una función online que la necesite.
- No guardar secretos en archivos JSON de configuración ni imprimirlos en logs.
- La metadata actual declara All-Rights-Reserved y el repositorio no tiene un archivo LICENSE. No asumir que el código es reutilizable o redistribuible.
- Decidir licencia y avisos antes de distribuir públicamente el JAR.

## Validación continua

La CI del PR ejecuta Java 21, Gradle Wrapper, clean build, pruebas y empaquetado del JAR. La ejecución #48 del commit 334ffbf603e9be610e88348c6065b0fdda9ad355 terminó correctamente: https://github.com/roinnysteam-ship-it/Arepa_Clent/actions/runs/48567985081.

La ejecución #48 valida ese commit, no los commits posteriores que endurecen la validación del número de esquema. Esos cambios requieren una ejecución CI nueva. Una CI verde no sustituye la prueba manual dentro de Minecraft.

## Próximos pasos técnicos

1. Ajustes tipados y validados: booleanos, números, colores y opciones.
2. Persistir ajustes por módulo y después perfiles múltiples.
3. Editor HUD con posiciones, escala, opacidad y previsualización.
4. ClickGUI accesible desde Right Shift.
5. Más widgets legítimos y mascota Arepita.
6. Pruebas de arranque, compatibilidad con otros mods y rendimiento.
7. Definir licencia y política de distribución.
