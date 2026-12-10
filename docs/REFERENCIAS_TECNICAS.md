# Referencias técnicas públicas

Estas referencias se consultaron para orientar la arquitectura de Arepa Client. Se adaptan patrones concretos; no se incorporan dependencias ni código ajeno sin revisar versión y licencia.

## Plantilla base Fabric

- Proyecto: https://github.com/FabricMC/fabric-example-mod
- Licencia del repositorio consultado: CC0-1.0.
- Uso en Arepa Client: referencia para el punto de entrada Fabric, metadatos del mod, estructura de recursos y separación entre configuración Gradle y código.
- Nota de compatibilidad: la rama consultada ya apunta a una versión de Minecraft y Java más recientes. Por eso no se copiaron sus versiones actuales de Loom, Minecraft ni Java; Arepa conserva Minecraft 1.21.1 y Java 21.

## Patrón de tecla y apertura de pantalla

- Archivo consultado: https://github.com/ShoreSMP/ShoreMod-Client/blob/8c5b8e7295839e59fbc5d61a28f78be548fe1081/fabric/src/main/java/net/shoresmp/fabric/ShoreClient.java
- Patrón adaptado: registrar teclas con `KeyBindingHelper.registerKeyBinding`, consumirlas en `ClientTickEvents.END_CLIENT_TICK` y abrir una pantalla con `client.setScreen(...)`.
- Adaptación propia: Shift derecho abre la pantalla inicial de Arepa Client. La pantalla no pausa el juego.

## Criterio de reutilización

- Se priorizan APIs oficiales de Fabric y ejemplos que correspondan a la versión exacta del juego.
- Las licencias se revisan antes de copiar código.
- No se copian módulos completos de otros clientes ni funciones de combate injustas.
- Toda integración debe compilar en CI antes de considerarse terminada.


## Referencias adicionales: arquitectura de módulos y HUD

### Aura Client

- Repositorio: https://github.com/CookieShualon/aura-client
- Referencia de diseño para separar `Module` de `HudModule`/`OverlayModule`, recorrer módulos desde un único renderizador HUD y mantener estado/configuración por ID.
- Su configuración JSON persiste estado habilitado, expansión, posición HUD y valores de ajustes. Su ClickGUI ofrece ajustes booleanos y numéricos.
- Es una referencia de arquitectura; sus versiones actuales de Loom/Loader no se copian a nuestro stack 1.21.1.

### HudFabric

- Repositorio: https://github.com/abcnova/HudFabric
- Licencia declarada: MIT (consultar y conservar aviso de copyright si se reutiliza código).
- Referencia de experiencia de usuario: widgets movibles y escalables, colores, perfiles, restablecimiento individual y exportación/importación de configuración.
- No se añade como dependencia ni se copia código en esta fase.

### Decisión para Arepa Client

Adoptar los patrones conceptuales, no importar código a ciegas: gestor central, clase especializada para HUD, configuración por ID, editor con límites de pantalla y opciones por widget. Mantener implementación propia y validar cada API contra Fabric API 0.116.19+1.21.1.
