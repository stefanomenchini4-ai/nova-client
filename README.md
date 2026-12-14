# Nova Client (Fabric 1.20.1)

Cliente de utilidades **del lado del cliente** con ClickGUI, pensado para **singleplayer** y servers propios o de
amigos que estén de acuerdo. No incluye ningún método para evadir anticheats ni para saltarte permisos de un
server o las protecciones de terreno de otro jugador: en un server con anticheat los módulos de combate y
movimiento van a ser detectados, y nada de esto te deja tocar o entrar a algo que el server no te autoriza.

## Controles del ClickGUI

- **Right Shift**: abrir / cerrar (se puede cambiar en Controles de Minecraft).
- Pestañas a la izquierda (**Combat / Movement / Render / Player / World**) para cambiar de categoría.
- Buscador arriba: escribí el nombre de un módulo para filtrarlo entre todas las categorías.
- **Click izquierdo** sobre un módulo: activar / desactivar.
- **Click derecho** sobre un módulo: desplegar sus ajustes (sliders, casillas, listas).
- **Click medio** sobre un módulo: asignarle una tecla (ESC la borra).
- Dentro de un ajuste tipo lista: click izquierdo pasa a la siguiente opción, click derecho a la anterior.
- **Rueda del mouse**: scroll si hay más módulos de los que entran en pantalla.
- Arrastrá la barra morada de arriba ("NOVA") para mover toda la ventana.
- Todo se guarda en `config/nova.json` (teclas y ajustes).

## Módulos

### Combat
| Módulo | Qué hace |
|---|---|
| KillAura | Ataca a la entidad más cercana dentro del rango. |
| TriggerBot | Ataca solo cuando tu mira apunta a una entidad. |
| AutoTotem | Mantiene un tótem en la mano secundaria. |
| Hitbox | Agranda el área para apuntar a otras entidades. |
| AutoClicker | Mantiene el click izquierdo apretado al CPS elegido. |
| Criticals | Salta justo antes del golpe para ayudar al crítico (no lo garantiza). |
| AntiKnockback | Reduce el empuje que recibís al ser golpeado. |
| Aimbot | Gira la cámara hacia el enemigo más cercano (no ataca solo). |
| AutoArmor | Se pone la mejor armadura disponible en tu inventario. |
| AutoShield | Levanta el escudo cuando hay un enemigo cerca. |
| FastPlace | Coloca bloques en repetición mientras mantenés click derecho. |
| AutoPot | Bebe una poción de curación/regeneración del hotbar con poca vida. |
| Surround | Tapa los 4 costados a tu altura con bloques del hotbar (versión simple). |
| KeepSprint | El sprint no se corta al atacar. |
| Reach | Aumenta el alcance de golpe/interacción. Tope en **6 bloques** (el límite que acepta un server vanilla). |
| NoMissDelay | Quita la pausa de golpe cuando le erraste al aire. |
| AutoCrystal | Coloca cristales del End sobre obsidiana/bedrock y los rompe cuando el daño estimado al enemigo es suficiente y el tuyo bajo (ajustes: daño mín / daño propio máx). La estimación ignora armadura y bloques en medio. |
| AutoAnchor | Carga con glowstone y detona anclas de reaparición que ya estén puestas (no las coloca). No actúa en el Nether. |

### Movement
| Módulo | Qué hace |
|---|---|
| Fly | Volás libremente: espacio sube, shift baja. |
| Speed | Te movés más rápido. |
| AutoSprint | Corrés automáticamente al avanzar. |
| NoFall | Evita el daño por caída. |
| WaterWalk | Caminás sobre el agua en vez de hundirte. |
| NoClip | Atravesás paredes al moverte. **No te deja interactuar** con lo que atravesás si el server no te deja. |
| Timer | Acelera/ralentiza la velocidad del juego en tu cliente. En server vanilla se nota como "moved too quickly" si exagerás. |
| ClickTP | Shift + click derecho: te teletransporta al bloque que mirás (si hay lugar libre). |
| GuiMove | Seguís caminando/saltando con inventarios y menús abiertos (no en chat, carteles ni cajas de texto). |
| NoSlowdown | No te frena usar ítems, telarañas, arena de almas ni miel (cada uno se activa por separado). |
| SafeWalk | No te caés al borde de un bloque mientras caminás. |
| Freecam | Cámara libre separada de tu personaje (el personaje queda quieto). |

### Render
| Módulo | Qué hace |
|---|---|
| ESP | Marca entidades a través de paredes. Estilos combinables (todos salvo Glow empiezan **apagados**, activalos con click derecho → ajustes): Glow (contorno), Box (caja 3D), Tracers (líneas), Beacon/antena (línea vertical visible de lejos), Info (vida, arma en mano y armadura sobre su cabeza). |
| XRay | Oculta todo salvo las categorías de bloques que marques (minerales, cofres, spawners, nether). |
| Fullbright | Visión nocturna constante, solo en tu cliente. |
| Zoom | Acerca la vista (asignale una tecla). |
| Trails | Dibuja el camino reciente de enemigos (y animales/jugadores si los activás). |
| Finder | Busca un tipo de bloque en un radio y lo marca; el HUD muestra cuántos y a qué distancia está el más cercano. |
| Breadcrumbs | Dibuja el camino que vos mismo recorriste. |
| Tooltips | Agrega al tooltip de los ítems durabilidad, comida e ID interno. |

### Player
| Módulo | Qué hace |
|---|---|
| Creative | Ejecuta `/gamemode creative` (necesitás trucos activados u OP: ver más abajo). |
| AutoRespawn | Reaparece automáticamente al morir. |
| FakePlayer | Crea un jugador falso **solo en tu cliente** para probar combate/daño. |
| POV | Ves el mundo desde la cabeza de la entidad más cercana (solo cámara). |

### World
| Módulo | Qué hace |
|---|---|
| Scaffold | Coloca bloques bajo tus pies mientras caminás. |
| Nuker | Rompe bloques cercanos automáticamente (alcance limitado). |
| TileBreaker | Mientras mantenés el click de golpe, rompe bloques cercanos del mismo tipo que el primero que picaste. |
| FastBreak | Acelera el picado de bloques (en server vanilla los rechaza si pasás el límite). |
| AirPlace | Colocás bloques en el aire donde apuntás, sin apoyo. |
| RandomPlace | Coloca bloques al azar alrededor tuyo. |

## Cambios de esta vuelta

- **ESP no mostraba líneas/caja/antena**: esos estilos arrancan **apagados** por diseño (para no saturar la
  pantalla apenas activás ESP). Si tildaste ESP y no viste nada nuevo, entrá con click derecho a sus ajustes y
  activá Box/Tracers/Beacon/Info ahí adentro; Glow (el contorno) es el único que viene activado de entrada.
- **NoClip volaba en vez de atravesar**: el juego resincroniza la bandera interna de "sin física" con el modo
  espectador en cada tick, así que si solo cambiábamos la velocidad (como Fly) la colisión normal te seguía
  frenando. Ahora mueve la posición directamente, sin pasar por el chequeo de colisión, así que si seguía sin
  atravesar algo contame qué bloque específico.
- **Nuevo: ESP → Info**: vida, arma en mano y armadura de cada objetivo, flotando sobre su cabeza.
- **Nueva categoría World** y 20 módulos nuevos: Reach, NoMissDelay, AutoCrystal, AutoAnchor, Timer, ClickTP,
  GuiMove, NoSlowdown, SafeWalk, Freecam, Breadcrumbs, Tooltips, FakePlayer, POV, Scaffold, Nuker, TileBreaker,
  FastBreak, AirPlace y RandomPlace. (Antes decía acá que no estaban; ahora sí.)
- Siguen los mismos límites: todo es del lado del cliente, **sin evasión de anticheat**, y Reach no pasa de 6
  bloques. En un server con anticheat Timer, ClickTP, FastBreak, NoSlowdown, Scaffold, etc. son trampa, se
  detectan y pueden darte ban: usalos en singleplayer o en servers donde esté permitido.
- Incluye los arreglos anteriores de AutoClicker (compilación) y AntiKnockback (crash al iniciar).

## Lo que a propósito NO está (y por qué)

- **"Creative" sin permiso del server**: el modo de juego lo controla y valida el server, no el cliente. Por eso
  este módulo solo ejecuta el comando normal — si no tenés permiso para usarlo ahí, el server lo va a rechazar
  igual, y no existe una forma honesta de evitarlo sin explotar el server.
- **Un módulo de "admin"/OP**: acceso no autorizado a un server que no es tuyo. No va a estar en este proyecto.
- **Bypass de protecciones de terreno** (WorldGuard, GriefPrevention, Lands, Towny, etc.): esas protecciones
  existen para que nadie entre o toque sin permiso. La forma real de conseguir acceso a la base de un amigo es
  que te agregue como miembro/trusted en esa protección — ahí vas a poder interactuar normalmente, con o sin
  este cliente.

## Compilar

Necesitás un **JDK 25** (lo pide el plugin Loom) y conexión a internet (Gradle baja el resto solo).

```
./gradlew build        (Linux / Mac)
gradlew.bat build      (Windows)
```

El `.jar` queda en `build/libs/nova-client-1.0.0.jar` (no el que dice `-sources`).

## Instalar con TLauncher

1. Instalá un perfil **Fabric para 1.20.1** desde TLauncher (o el instalador oficial de Fabric).
2. Copiá a la carpeta `mods` (`.minecraft/mods`): el jar de Nova Client y **Fabric API 0.92.x para 1.20.1**.
3. Abrí el juego con ese perfil y apretá Right Shift dentro de un mundo.

## Notas

- **Fly / Speed / NoClip en server propio**: poné `allow-flight=true` en `server.properties`.
- **XRay**: usa el renderer vanilla; con Sodium/OptiFine/shaders puede no andar igual.
- **Surround / Criticals**: son versiones simples, no siempre van a funcionar perfecto en todos los casos.
- Los módulos nuevos de render (ESP Box/Tracers/Beacon, Trails, Finder) usan una API de dibujo de Fabric que
  no pude verificar compilando contra Minecraft real en este entorno — son los que más chance tienen de dar un
  error de compilación. Si pasa, pasame el error completo (`gradlew build` lo muestra) y lo arreglo.
