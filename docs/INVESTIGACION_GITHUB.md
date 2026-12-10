# Investigación técnica de GitHub para Arepa Client

Fecha de revisión: 2026-12-10

## Objetivo

Encontrar referencias públicas que ayuden a construir una base Fabric client-side para Minecraft 1.21.1 y Java 21. La prioridad del proyecto sigue siendo estabilidad y compilación reproducible; esta investigación no autoriza añadir dependencias por moda ni copiar código sin revisar su licencia y compatibilidad.

## Estado verificado del repositorio Arepa Client

Repositorio: https://github.com/roinnysteam-ship-it/Arepa_Clent
Rama revisada: `maintenance/sync-docs-hud-category` (PR #1)

La estructura actual contiene configuración Gradle/Fabric, workflow de GitHub Actions, Gradle Wrapper 8.14.8, inicializador y pantalla inicial, abstracción de módulos (`Module`), `ModuleCategory` y `ModuleManager`, metadata Fabric y traducciones. ModuleManager ya está conectado al entrypoint mediante ArepaClient.getModuleManager(), y ya registra dos módulos HUD funcionales: coordenadas y FPS. Ya existe persistencia JSON básica de estados habilitados; siguen pendientes ajustes tipados, perfiles, HUD editor y ClickGUI.

Hallazgos de construcción:
- Minecraft 1.21.1, Java 21, Yarn 1.21.1+build.3, Fabric Loader 0.20.1 (mínimo declarado también actualizado), Fabric API 0.116.19+1.21.1 y Loom 1.12.7.
- El workflow actual usa el Gradle Wrapper 8.14.8 incluido y completó correctamente `clean build` con Java 21 en el run https://github.com/roinnysteam-ship-it/Arepa_Clent/actions/runs/48562690719 (run #19, commit `50d5ccff990cbe69f296012c3d568c9987142bd0`).
- Ese run subió un artefacto JAR. Esto confirma compilación en CI para ese commit; no confirma todavía que el mod se haya probado dentro de Minecraft.
- El Gradle Wrapper sí está presente: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` y `gradle/wrapper/gradle-wrapper.properties`. El README documenta el uso del Wrapper en Windows y Linux/macOS; no hace falta una instalación global de Gradle.
- `build.gradle` contenía una regla para empaquetar `LICENSE`, pero el archivo no existe. Se ha retirado esa regla inoperante; `fabric.mod.json` mantiene `All-Rights-Reserved`. La licencia abierta o los términos de distribución siguen pendientes de decisión antes de publicar el proyecto.

## Referencias evaluadas

### 1. Aura Client — referencia principal de arquitectura
https://github.com/CookieShualon/aura-client

- Proyecto MIT, client-side Fabric para Minecraft 1.21.1 y Java 21.
- Incluye registro/categorías de módulos, ajustes tipados, configuración JSON, ClickGUI, editor HUD, pipeline HUD y keybind Right Shift.
- Es una referencia de arquitectura y separación de responsabilidades muy cercana al objetivo de Arepa Client.
- Su configuración actual usa Loom 1.15.5 y Loader 0.18.2; no se deben copiar esas versiones al proyecto sin una actualización deliberada y una prueba de compatibilidad.
- Decisión: estudiar patrones y adaptar únicamente lo necesario, conservando nombres, identidad y diseño propios de Arepa Client. No se ha copiado código fuente.

### 2. HudFabric — referencia de HUD configurable
https://github.com/abcnova/HudFabric

- Proyecto MIT, client-side Fabric.
- Aporta ideas de widgets movibles/escalables, perfiles locales, colores y escalas por módulo, exportación/importación JSON y editor HUD.
- Publica un artefacto beta 1.1.0-SNAPSHOT para Minecraft 1.21–1.21.1; debe tratarse como referencia beta y no como dependencia garantizada.
- El proyecto tiene varias carpetas/versiones; verificar siempre la carpeta y el target exactos antes de reutilizar cualquier implementación.
- Decisión: usarlo como referencia de UX y pruebas del editor HUD; no añadirlo como dependencia runtime ni copiar código por ahora.

### 3. EasyGUI — no adoptar por ahora
https://github.com/stormcoph/EasyGUI

- Biblioteca visual para Fabric/NeoForge 1.21.1 con widgets, animaciones, HUD overlays y configuración JSON.
- Su licencia es PolyForm Noncommercial 1.0.0, no una licencia permisiva estándar como MIT. Limita el uso a propósitos no comerciales.
- También introduce Architectury y una superficie de API adicional.
- Decisión: no incorporarla a Arepa Client. Mantener una UI propia ligera con APIs de Minecraft/Fabric evita una restricción de licencia y dependencia innecesaria.

### 4. qLibs — no adoptar por ahora
https://modrinth.com/mod/qlibs/

- Biblioteca para Minecraft 1.21.1 con configuración, HUD/render, partículas y utilidades.
- Licencia LGPL-3.0-only y dependencia adicional que requiere revisar distribución, versión y madurez.
- Decisión: dejar como referencia secundaria; no añadir durante la fase de compilación base.

### 5. Fabric Example Mod y documentación oficial
https://github.com/FabricMC/fabric-example-mod
https://docs.fabricmc.net/

- Fuente de referencia para estructura, entrypoints, metadata y convenciones Fabric.
- Decisión: preferir documentación y ejemplos oficiales para APIs de Fabric y Minecraft, especialmente para evitar errores por cambios de versión.

## Decisiones técnicas actuales

1. Mantener Minecraft 1.21.1 y Java 21.
2. No añadir EasyGUI, qLibs ni otra biblioteca de UI en esta etapa.
3. Mantener el proyecto pequeño hasta terminar la base y comprobar la ejecución real.
4. Mantener el Gradle Wrapper 8.14.8 verificado para que Windows/VS Code y CI usen la misma versión sin instalación global.
5. Mantener CI como comprobación automática, pero distinguir siempre entre compilación CI y prueba dentro del juego.
6. Antes de distribuir el JAR, elegir y añadir una licencia explícita para Arepa Client y revisar los avisos de terceros.

## Estado de las decisiones y próximos pasos

La compilación anterior en main funcionó con Gradle Wrapper 8.11.1 y Java 21. La rama de mantenimiento actualiza a Gradle 8.14.8, Loom 1.12.7, Loader 0.20.1 y Fabric API 0.116.19. El gestor central ya está conectado al entrypoint y se añadieron pruebas JUnit 5 para registro, categorías, snapshots inmutables y ciclo de vida. La ejecución completa de clean build y test de esta rama debe quedar confirmada por CI. El siguiente trabajo es implementar ajustes tipados y persistencia de configuración; la prueba de arranque dentro de Minecraft sigue pendiente.


## Investigación adicional: HUD, rendimiento y comunidad

Revisión complementaria: 2026-12-10.

### API exacta de HUD para nuestra versión

- La documentación oficial de Fabric para Minecraft 1.21.1 enseña `HudRenderCallback` como punto de entrada de renderizado del HUD: https://github.com/FabricMC/fabric-docs/blob/main/versions/1.21.1/develop/rendering/hud.md.
- La documentación Javadoc de la dependencia exacta del proyecto, Fabric API `0.116.19+1.21.1`, confirma `HudRenderCallback.EVENT` y la firma con `DrawContext` y `RenderTickCounter`: https://maven.fabricmc.net/docs/fabric-api-0.116.19%2B1.21.1/net/fabricmc/fabric/api/client/rendering/v1/HudRenderCallback.html.
- En Fabric API `0.116` y documentación de versiones posteriores, `HudRenderCallback` aparece deprecated y se recomienda el nuevo sistema de capas HUD. No debemos copiar ese código nuevo sin actualizar y probar el stack completo.
- Decisión: para Minecraft 1.21.1 usar `HudRenderCallback` con `DrawContext` y `RenderTickCounter`, sabiendo que está deprecated. No migrar a `HudElementRegistry`, que no corresponde a 1.21.1.

### Buenas prácticas de rendimiento y experiencia

- El HUD se dibuja por frame; por eso los widgets deben salir temprano cuando estén desactivados, no haya jugador/mundo o no deban mostrarse.
- Evitar cálculos, búsquedas de inventario y creación de objetos pesados en cada frame. Actualizar datos en eventos de tick y dejar el render para presentar el estado ya preparado, cuando sea posible.
- No dibujar módulos ocultos ni ejecutar trabajo de módulos desactivados.
- Usar dimensiones GUI escaladas para posicionar elementos; no asumir una resolución fija.
- Permitir ocultar widgets, ajustar opacidad/escala/posición y guardar esos cambios. Esto coincide con la dirección de HUD configurable y poco intrusivo de Arepa Client.
- Referencia técnica complementaria de patrones HUD y rendimiento: https://github.com/vvs1off/fabric-skills/blob/main/skills/fabric-client-rendering/SKILL.md. Es material comunitario, no sustituye al Javadoc de la versión exacta.

### Señales de la comunidad (foros y Reddit)

Estas publicaciones son experiencias de usuarios/desarrolladores, no especificaciones oficiales:

- En discusiones de HUD configurables se valora poder apagar iconos, reducir o eliminar fondos y ajustar la opacidad para que el HUD no tape el juego: https://www.reddit.com/r/feedthebeast/comments/1qfr6ws/release_fps_overlay_a_minimalist_zero_lag_hud_for/.
- En una conversación sobre rendimiento del HUD, usuarios señalan el coste potencial de renderizar demasiados elementos por frame y mencionan ImmediatelyFast/Exordium como referencias de optimización; es una observación comunitaria, no una medición que debamos tomar como garantía: https://www.reddit.com/r/Minecraft/comments/1o0qwho.
- Las listas comunitarias de mods client-side mencionan Sodium, Lithium, FerriteCore, Dynamic FPS, AppleSkin y Shulker Box Tooltip como herramientas conocidas, pero la compatibilidad debe comprobarse individualmente para Minecraft 1.21.1 y Fabric: https://www.reddit.com/r/fabricmc/comments/10xxg05/some_clientside_mods/.

### Qué cambia en nuestro plan

1. Mantener Minecraft 1.21.1, Java 21 y Yarn 1.21.1+build.3; actualizar Loader, Loom, Gradle y Fabric API solo dentro de versiones compatibles con esta rama.
2. Implementar el HUD propio con `HudRenderCallback` para Minecraft 1.21.1 y documentar su deprecación.
3. Mantener la lógica y el estado de los módulos fuera del renderizado por frame.
4. Añadir mediciones y pruebas de rendimiento cuando haya widgets reales; no afirmar que un HUD es "cero impacto" sin medirlo.
5. Auditar compatibilidad y dependencias de cada mod externo antes de empaquetarlo o recomendarlo como incluido.


## Auditoría preliminar de los 11 mods externos seleccionados

Esta revisión no instala ni empaqueta mods. Confirma que hay builds para 1.21.1 en algunos casos y detecta obligaciones/dependencias que deben resolverse antes de distribuir un paquete. No significa que los 11 estén probados juntos.

- Sodium: hay una rama específica 1.21.1 mantenida; Modrinth muestra builds Fabric 0.8.12–0.8.14 para 1.21.1. Su propia política distingue 1.21.1 como rama mantenida, separada de las ramas actuales. Elegir versión tras revisar compatibilidad con Sodium Extra y el resto del stack. https://github.com/CaffeineMC/sodium/wiki/Support-Policy y https://modrinth.com/mod/sodium/version/89KWO2YP.
- ImmediatelyFast: existen builds Fabric 1.21.1; la ficha describe optimizaciones de renderizado inmediato, GUI/HUD y batching. Licencia LGPL-3.0-or-later. https://modrinth.com/mod/immediatelyfast/version/1.6.14%2B1.21.1-fabric.
- Entity Culling: existe build Fabric 1.21.1; licencia tr7zw Protective License. La ficha indica que no se redistribuya el JAR fuera de los canales permitidos por el autor. Tratarlo como descarga externa opcional, no incluir su JAR en nuestro instalador/cliente sin permiso y revisión de licencia. https://modrinth.com/mod/entityculling/version/AaC52CuD.
- More Culling: licencia GPL-3.0-only, requiere Cloth Config y el autor indica expresamente que no permite fusionar el mod dentro de clientes u otros mods sin permiso. No integrarlo dentro del JAR de Arepa Client. https://modrinth.com/mod/moreculling.
- ModernFix: la ficha contempla 1.21–1.21.1 y licencia LGPL-3.0-only. Mantener como mod separado y comprobar la build Fabric concreta. https://modrinth.com/mod/modernfix/.
- Lithium: hay builds específicas para 1.21.1; licencia LGPL-3.0-only. Sus optimizaciones afectan lógica del juego y pueden ser relevantes en cliente/servidor; no prometer mejoras de FPS en todos los equipos. https://modrinth.com/mod/lithium/version/mc1.21.1-0.15.4-fabric.
- AppleSkin: licencia Unlicense; es mayormente client-side, pero su propia ficha advierte que para mostrar valores exactos de saturación/agotamiento también se necesita en el servidor. https://modrinth.com/mod/appleskin/.
- Sodium Extra: existe build Fabric 1.21.1; licencia LGPL-3.0-only y es un addon de Sodium, por lo que hay que emparejar versiones compatibles. https://modrinth.com/mod/sodium-extra/version/mc1.21.1-0.9.4%2Bfabric.
- Mod Menu: cliente Fabric/Quilt, licencia MIT; permite acceder a pantallas de configuración de mods que exponen una. https://modrinth.com/mod/modmenu.
- Dynamic FPS: existe build Fabric 1.21–1.21.1; licencia MIT; reduce recursos cuando Minecraft está en segundo plano, inactivo o con batería. https://modrinth.com/mod/dynamic-fps/version/nGAANyOn.
- FerriteCore: pendiente de auditoría exacta de build, dependencias y licencia en la siguiente pasada; no asumir que está validado solo por estar en la lista.

### Decisión de distribución

Los mods externos deben permanecer como dependencias opcionales/descargas separadas, salvo que cada autor permita explícitamente redistribución y se cumplan todas las licencias, avisos y dependencias. No fusionar código ni incluir JARs de terceros en el JAR de Arepa Client por defecto. More Culling y Entity Culling tienen restricciones especialmente importantes. Crear más adelante un manifiesto de versiones compatibles, con enlaces oficiales y dependencias, y probar el conjunto en Minecraft antes de marcarlo como recomendado.


## Corrección de estado documental — 2026-12-10

Una revisión del árbol y de los archivos fuente encontró que varias notas anteriores estaban desactualizadas. Correcciones:

- El Gradle Wrapper sí está versionado y la compilación CI #19 terminó en éxito.
- Ya existen `Module`, `ModuleCategory` y `ModuleManager`; no deben describirse como inexistentes.
- El gestor ya está conectado al entrypoint; todavía no hay módulos funcionales registrados.
- La pantalla `ArepaHudScreen` es solo una pantalla inicial de prueba, no un editor HUD ni ClickGUI.
- No existe archivo `LICENSE`; el build no debe intentar empaquetar un archivo inexistente. La metadata conserva `All-Rights-Reserved` hasta decidir los términos de distribución.
- Las pruebas unitarias cubren el registro y ciclo de vida básico; CI confirma compilación y empaquetado, no el arranque ni el comportamiento dentro del juego.


## Actualización de cimientos — PR #1

- ArepaClient.getModuleManager() expone el registro central único para los subsistemas del cliente; se evita crear gestores paralelos.
- Module.setEnabled confirma el cambio de estado solo después de que onEnable/onDisable termine. Si el hook lanza una excepción, conserva el estado lógico anterior.
- Gradle configura JUnit 5 y useJUnitPlatform().
- ModuleManagerTest cubre registro/búsqueda, rechazo de IDs duplicados, filtros, snapshots inmutables, hooks idempotentes y fallo de activación.
- Aún no se registran módulos de ejemplo sin funcionalidad: el siguiente paso es implementar un módulo real y su configuración persistente.


## Persistencia de configuración — implementación inicial

- Archivo: config/arepa-client.json dentro del directorio de configuración de Fabric.
- Esquema versionado (schemaVersion 1) con estados booleanos por ID estable de módulo.
- La carga valida el documento completo antes de aplicar estados y omite IDs desconocidos para tolerar módulos eliminados o no instalados.
- El guardado escribe un temporal y reemplaza el archivo final mediante movimiento atómico cuando el sistema de archivos lo permite.
- ArepaClient carga al iniciar y guarda al cerrar. Los módulos funcionales deben registrarse antes de llamar a load para que sus estados se restauren.
- JUnit cubre restauración, IDs desconocidos, versión no compatible, JSON inválido y ausencia del archivo.
- Limitación actual: todavía no persiste ajustes tipados, posiciones HUD ni perfiles múltiples; tampoco hay módulos concretos registrados.


## Primeros módulos HUD implementados

- `coordinates_hud`: muestra XYZ del jugador.
- `fps_hud`: muestra FPS actuales.
- Ambos se registran durante `onInitializeClient` antes de cargar `arepa-client.json`; por tanto, la persistencia básica puede restaurar su estado habilitado/deshabilitado.
- `HudRenderer` dibuja los widgets mediante `HudRenderCallback`, no desde las clases de módulo, manteniendo separación entre lógica y presentación.
- Posición, color, escala y visibilidad por mundo todavía requieren ajustes tipados/editor; no están expuestos en la interfaz aún.