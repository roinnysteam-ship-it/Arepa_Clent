# Investigación técnica de GitHub para Arepa Client

Fecha de revisión: 2026-12-10

## Objetivo

Encontrar referencias públicas que ayuden a construir una base Fabric client-side para Minecraft 1.21.1 y Java 21. La prioridad del proyecto sigue siendo estabilidad y compilación reproducible; esta investigación no autoriza añadir dependencias por moda ni copiar código sin revisar su licencia y compatibilidad.

## Estado verificado del repositorio Arepa Client

Repositorio: https://github.com/roinnysteam-ship-it/Arepa_Clent
Rama revisada: `main`

La estructura actual contiene configuración Gradle/Fabric, workflow de GitHub Actions, dos clases Java (`ArepaClient` y `ArepaHudScreen`), metadata Fabric y traducciones. Todavía no contiene un sistema de módulos, gestor de configuración, HUD editor ni ClickGUI completos.

Hallazgos de construcción:
- Minecraft 1.21.1, Java 21, Yarn 1.21.1+build.3, Fabric Loader 0.16.10, Fabric API 0.115.6+1.21.1 y Loom 1.9.2.
- El workflow actual usa Gradle 8.11.1 y completó correctamente `clean build` en el run https://github.com/roinnysteam-ship-it/Arepa_Clent/actions/runs/48558903323.
- Ese run subió un artefacto JAR. Esto confirma compilación en CI para ese commit; no confirma todavía que el mod se haya probado dentro de Minecraft.
- No aparece Gradle Wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper`) en el árbol actual. El README solicita `gradle build`, lo que depende de que Gradle esté instalado globalmente.
- `build.gradle` intenta incluir un archivo `LICENSE` en el JAR, pero no se observa un archivo `LICENSE` en el árbol actual. Conviene resolver la licencia del propio proyecto antes de distribuirlo.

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
4. Resolver el Gradle Wrapper para que VS Code/Windows pueda compilar sin depender de una instalación global de Gradle.
5. Mantener CI como comprobación automática, pero distinguir siempre entre compilación CI y prueba dentro del juego.
6. Antes de distribuir el JAR, elegir y añadir una licencia explícita para Arepa Client y revisar los avisos de terceros.

## Próximo paso único

Consolidar una compilación reproducible local/CI con wrapper Gradle, versiones compatibles fijadas y una prueba de arranque del cliente de desarrollo. No empezar aún el ClickGUI ni los módulos.
