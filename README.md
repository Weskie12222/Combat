# Viking Combat (Fabric, Minecraft 26.2)

Needs Fabric Loader and Fabric API. Build with `./gradlew build` (JDK 25), or with
the GitHub workflow. The jar appears as `build/libs/vikingcombat-1.0.0.jar`.

| Style | Weapons | Third hit in a row |
|---|---|---|
| Sword | any sword | cleaves nearby monsters |
| Axe | any axe | staggers (slow and weak) |
| Heavy | mace, pickaxe, shovel, hoe | launches the target |
| Fists | empty hand | short stun-slow |

- Each style has a 3-swing combo, seen in first and third person.
- A finisher needs 3 charged hits, each within 2.5 seconds of the last.
- Killing a monster gives 5 seconds of Strength and Speed, with a war horn.
- Spears, bows and shields keep their normal animations.
- Items: Viking Sword, Bearded Axe, Dane Axe (Creative "Combat" tab).
- In first person, bare fists punch with the main arm only.
- Edit the swings in `tools/make_assets.py`, then run it.
