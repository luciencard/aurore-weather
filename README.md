# Aurore Weather

![Aurore Weather](docs/storm.jpg)

| Zombies | Énormes vagues / Huge waves |
|---|---|
| ![](docs/zombie-walk.jpg) | ![](docs/huge-wave.jpg) |

**Vrai vent, vraies vagues, orages réalistes et animations vivantes pour Minecraft.** Fabric · Quilt · NeoForge · Forge · Minecraft 26.3 et 26.4 · par l'auteur d'[Aurore Ultra](https://modrinth.com/shader/aurore-ultra).

**[Français](#-français)** · **[English](#-english)**

---

## 🇫🇷 Français

### Ce que fait le mod
- 💨 **Un vrai vent** : il change doucement de direction pendant la journée, souffle à peine par beau temps, plus fort sous la pluie, **très fort pendant l'orage**, avec des rafales.
- 🌊 **La physique de l'eau change avec la météo** : le vent pousse les bateaux, les nageurs et les objets qui flottent. Par temps calme presque rien, pendant l'orage le courant est fort. **Pendant la tempête les vagues vous soulèvent et vous bousculent** quand vous nagez.
- 🚣 **Les bateaux montent sur les vagues** et penchent avec elles (avec le shader [Aurore Ultra](https://modrinth.com/shader/aurore-ultra), qui dessine de vraies vagues).
- 🏹 **Le vent dévie** les flèches, les objets lancés et les joueurs qui planent avec des élytres.
- ⚡ **Tonnerre réaliste** : le son voyage à la vitesse du son (343 m/s). Un éclair proche claque tout de suite ; un éclair à 600 blocs gronde presque 2 secondes plus tard, plus grave et moins fort. Le son vient de la direction de l'éclair.
- 🌩️ **Orages vivants** : éclairs au loin sur l'horizon, éclairs cachés dans les nuages avec un grondement sourd.
- 🌫️ **Écume** arrachée au sommet des vagues pendant l'orage.
- 🍂 **Feuilles arrachées** aux arbres quand le vent est fort.
- 🔊 **Bruit du vent** qui monte avec la météo, plus faible à l'abri et sous terre.
- 🌊 **Énormes vagues au large** : sous la pluie, la mer au loin se soulève en grandes vagues longues (jusqu'à 3 blocs pendant l'orage), avec de l'écume. Seulement sur l'eau au niveau de la mer (océans, rivières), pas dans les petits bassins.

### Animations (nouveau en 1.1)
- 🧟 **Les zombies marchent comme des zombies** : bras tendus qui pendent et se balancent, tête penchée, dos voûté, une jambe raide qui traîne (zombies, husks, noyés, zombies villageois…).
- 🚶 **Joueurs et mobs plus vivants** : les hanches balancent, petit rebond à chaque pas, les épaules tournent, on se penche en avant en courant.
- 👊 **Coups de poing plus « punchy »** : les épaules tournent et le corps se penche avec le coup.
- 💥 **Recul quand on est touché**.
- 💀 **Mort réaliste** : au lieu de basculer toujours sur le côté, le corps s'affaisse puis tombe en avant, en arrière ou sur le côté, rebondit un peu au sol et soulève de la poussière ; les bras et les jambes deviennent mous.
- 🏖️ **Les pas soulèvent le sol** : sable, gravier, neige, terre et herbe volent sous les pieds (plus en courant), flocons dans la neige, **éclaboussures sur le sol mouillé** quand il pleut.
- 🪂 **Atterrissage** : nuage de poussière et petit écrasement du corps après un saut ou une chute ; la caméra plonge un peu quand vous tombez de haut.
- 🧱 **Casser un bloc** : des morceaux volent, un nuage de poussière de la couleur du bloc, et une petite secousse de caméra si c'est juste à côté de vous.
- 🐄 Les animaux hochent la tête en marchant et regardent autour d'eux.

Le vent est calculé de la même façon par le mod et par le shader Aurore Ultra : les arbres, la pluie en biais, les vagues et les bateaux vont **tous dans le même sens**.

### Installation
1. Installez **Fabric**, **Quilt**, **NeoForge** ou **Forge** pour Minecraft 26.4 ou 26.3.
2. Prenez le fichier qui correspond (`aurore-weather-1.1.0+fabric-26.4.jar`, `+neoforge-26.4`, `+forge-26.4`, ou `-26.3`…) et mettez-le dans le dossier `mods`. Quilt utilise le fichier Fabric.
3. Conseillé : [Iris](https://modrinth.com/mod/iris) + [Sodium](https://modrinth.com/mod/sodium) + le shader [Aurore Ultra](https://modrinth.com/shader/aurore-ultra) 1.1 ou plus, pour voir les vagues.

Pas besoin de Fabric API ni d'autre mod. En multijoueur, installez le mod aussi sur le serveur pour que le vent pousse les objets et les animaux ; sans lui, il agit seulement sur vous et votre bateau.

### Réglages
Le fichier `config/aurore-weather.json` est créé au premier lancement. Changez `true` en `false` pour couper un effet, puis relancez le jeu.

| Réglage | Effet |
|---|---|
| `waterCurrents` | le vent pousse ce qui flotte et nage |
| `windPush` | le vent dévie flèches, objets et élytres |
| `stormWaves` | les vagues bousculent les nageurs pendant l'orage |
| `waveRiding` | les bateaux montent sur les vagues d'Aurore Ultra |
| `windSound` | bruit du vent |
| `realisticThunder` | tonnerre à la vitesse du son |
| `distantLightning` | éclairs au loin et dans les nuages |
| `seaSpray` | écume sur les vagues |
| `blowingLeaves` | feuilles arrachées |
| `windStrength` | force du vent : 0 = aucun, 1 = normal, 3 = très fort |
| `oceanSwell` | énormes vagues au large sous la pluie |
| `animations` | marche, course et coups plus vivants |
| `zombieWalk` | démarche de zombie |
| `deathAnimations` | chute réaliste à la mort |
| `hurtFlinch` | recul quand on est touché |
| `footstepEffects` | sable, neige, terre sous les pieds, éclaboussures |
| `landingEffects` | poussière et écrasement à l'atterrissage |
| `breakEffects` | morceaux et poussière quand un bloc casse |
| `cameraShake` | petite secousse de caméra |

---

## 🇬🇧 English

**Real wind, real waves, realistic thunderstorms and lively animations.** Fabric, Quilt, NeoForge and Forge, Minecraft 26.3 and 26.4.

- 💨 **Real wind** that slowly changes direction during the day: a light breeze in clear weather, stronger in rain, **very strong in thunderstorms**, with gusts.
- 🌊 **Water physics follow the weather**: wind pushes boats, swimmers and floating items. In storms, **waves lift and shove you** while swimming.
- 🚣 **Boats ride and tilt on the waves** (with the [Aurore Ultra](https://modrinth.com/shader/aurore-ultra) shader, which draws real waves).
- 🏹 Wind **drifts arrows**, thrown items and players gliding with elytra.
- ⚡ **Realistic thunder**: sound travels at 343 m/s. Close strikes crack right away; a strike 600 blocks away rumbles almost 2 seconds later, deeper and quieter, from the strike's direction.
- 🌩️ **Living storms**: far-away lightning on the horizon and flashes hidden inside the clouds.
- 🌊 **Huge waves far out at sea** in the rain (up to 3 blocks in storms), only on sea-level water.
- 🧟 **Zombies shamble** with arms out, head tilted and a dragging leg; players and mobs sway, bounce, lean into sprints and **punch with their whole body**, **flinch** when hit and **fall forward, backward or sideways when they die**.
- 🏖️ **Footsteps kick up** sand, gravel, snow and dirt, splash on wet ground in the rain; **dust and squash when landing**, **debris and dust when blocks break**, small camera shake.
- 🌫️ **Sea spray** blown off wave crests, 🍂 **leaves** torn off trees, 🔊 **wind sound** that follows the weather (quieter indoors).

The mod and the Aurore Ultra shader share the same wind formula, so trees, slanted rain, waves and boats all move the same way.

**Install:** Fabric, Quilt, NeoForge or Forge for Minecraft 26.4 or 26.3, drop the matching jar in `mods` (Quilt uses the Fabric jar). Recommended: Iris + Sodium + Aurore Ultra 1.1+. No Fabric API needed. On servers, install it server-side too so wind pushes items and mobs. Settings: `config/aurore-weather.json` (table above).

## License
[MIT](LICENSE) © Faissal
