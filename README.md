# Aurore Weather

![Aurore Weather](docs/storm.jpg)

**Vrai vent, vraies vagues et orages réalistes pour Minecraft.** Fabric · Minecraft 26.3 et 26.4 · par l'auteur d'[Aurore Ultra](https://modrinth.com/shader/aurore-ultra).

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

Le vent est calculé de la même façon par le mod et par le shader Aurore Ultra : les arbres, la pluie en biais, les vagues et les bateaux vont **tous dans le même sens**.

### Installation
1. Installez **Fabric Loader** pour Minecraft 26.4 ou 26.3.
2. Mettez `aurore-weather-1.0.0+26.4.jar` (ou `+26.3` pour Minecraft 26.3) dans le dossier `mods`.
3. Conseillé : [Iris](https://modrinth.com/mod/iris) + [Sodium](https://modrinth.com/mod/sodium) + le shader [Aurore Ultra](https://modrinth.com/shader/aurore-ultra) 1.1 ou plus, pour voir les vagues.

Pas besoin de Fabric API. En multijoueur, installez le mod aussi sur le serveur pour que le vent pousse les objets et les animaux ; sans lui, il agit seulement sur vous et votre bateau.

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

---

## 🇬🇧 English

**Real wind, real waves and realistic thunderstorms.**

- 💨 **Real wind** that slowly changes direction during the day: a light breeze in clear weather, stronger in rain, **very strong in thunderstorms**, with gusts.
- 🌊 **Water physics follow the weather**: wind pushes boats, swimmers and floating items. In storms, **waves lift and shove you** while swimming.
- 🚣 **Boats ride and tilt on the waves** (with the [Aurore Ultra](https://modrinth.com/shader/aurore-ultra) shader, which draws real waves).
- 🏹 Wind **drifts arrows**, thrown items and players gliding with elytra.
- ⚡ **Realistic thunder**: sound travels at 343 m/s. Close strikes crack right away; a strike 600 blocks away rumbles almost 2 seconds later, deeper and quieter, from the strike's direction.
- 🌩️ **Living storms**: far-away lightning on the horizon and flashes hidden inside the clouds.
- 🌫️ **Sea spray** blown off wave crests, 🍂 **leaves** torn off trees, 🔊 **wind sound** that follows the weather (quieter indoors).

The mod and the Aurore Ultra shader share the same wind formula, so trees, slanted rain, waves and boats all move the same way.

**Install:** Fabric Loader for Minecraft 26.4 or 26.3, drop the matching jar in `mods`. Recommended: Iris + Sodium + Aurore Ultra 1.1+. No Fabric API needed. On servers, install it server-side too so wind pushes items and mobs. Settings: `config/aurore-weather.json` (table above).

## License
[MIT](LICENSE) © Faissal
