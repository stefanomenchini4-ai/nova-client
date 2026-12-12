# Nova Client (Fabric 1.20.1)

Cliente de utilidades **del lado del cliente** con ClickGUI, pensado para **singleplayer** y servers propios o de amigos.
No incluye ningún método para evadir anticheats: en servers que tengan uno, los módulos de movimiento y combate van a ser detectados.

## Módulos

| Categoría | Módulos |
|-----------|---------|
| Combat    | KillAura, TriggerBot, AutoTotem, Hitbox |
| Movement  | Fly, Speed, AutoSprint, NoFall |
| Render    | ESP, XRay, Fullbright, Zoom |
| Player    | Creative (`/gamemode`, requiere trucos u OP), AutoRespawn |

## Controles

- **Right Shift**: abrir / cerrar el ClickGUI (se puede cambiar en Controles).
- **Click izquierdo** sobre un módulo: activar / desactivar.
- **Click derecho** sobre un módulo: mostrar sus ajustes (sliders y casillas).
- **Click medio** sobre un módulo: asignarle una tecla (ESC la borra).
- Arrastrá el título de un panel para moverlo; click derecho en el título lo pliega.
- Teclas y ajustes se guardan en `config/nova.json`.

## Compilar

Necesitás un **JDK 21 o superior** y conexión a internet (Gradle baja todo solo).

```
./gradlew build        (Linux / Mac)
gradlew.bat build      (Windows)
```

El `.jar` queda en `build/libs/nova-client-1.0.0.jar` (no uses el que dice `-sources`).

Si no querés instalar nada: subí esta carpeta a un repo de GitHub y el workflow de `.github/workflows/build.yml`
compila el jar por vos (pestaña *Actions* → *Artifacts*).

## Instalar con TLauncher

1. Instalá una versión **Fabric para 1.20.1** (TLauncher la ofrece en el selector de versiones; también sirve el instalador oficial de Fabric).
2. Copiá a la carpeta `mods` (`.minecraft/mods`): el jar de Nova Client y **Fabric API para 1.20.1** (0.92.x).
3. Abrí el juego con ese perfil y apretá Right Shift dentro de un mundo.

## Notas

- **Fly / Speed en servers propios**: poné `allow-flight=true` en `server.properties`, si no el server te kickea.
- **Creative**: solo funciona donde tengas permiso para usar `/gamemode`. En singleplayer activá los trucos al crear el mundo.
- **XRay**: usa el renderer de Minecraft sin mods; con Sodium / OptiFine / shaders puede no funcionar. Combinalo con Fullbright.
- Si algo no compila o el juego se cierra al abrir, mandá el error completo (consola de Gradle o `latest.log`).
