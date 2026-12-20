# Goddess of Death

**English** · [Русский](README.ru.md)

A boss mod for **Minecraft Forge 1.19.2** (Forge 43.x, Java 17). No other mods are required: the model and
animations use the vanilla keyframe system, the same one the Warden uses.

She is a veiled, six-armed marionette almost four blocks tall, hung from threads that fade into the dark above
her, with a halo of independently moving eyes behind her head.

## Summoning

- **Mourning Effigy**: craft it and use it on the ground of [her Stage](#her-stage). Anywhere else she does not
  answer; `stage.effigyOnlyOnStage = false` in the config lets it call her anywhere, as it did before 1.5.0.

  ```
  C   C      C = Chain             R = Wither Rose
  R S R      S = Wither Skeleton Skull
  E O E      E = Eye of Ender      O = Crying Obsidian
  ```

- Creative: the **Goddess of Death Spawn Egg**, or `/summon deathgoddess:goddess_of_death`.

She drops an **Eye of Oblivion**, chains and wither roses.

## Death magic

Everything she does follows the same three rules.

- **Players** (and other bosses) take damage. It is magic: armour does not reduce it, Protection and Resistance do.
- **Every other living thing dies at once.** Sheep, cows, villagers, golems, pets and hostile mobs caught in an
  attack are simply taken. So is anything that wanders within a few blocks of her.
- **Vegetation withers.** Grass, podzol, mycelium, moss and farmland turn to bare dirt; plants die back to dead
  bushes, a few flowers to wither roses; leaves fall, leaving bare trunks. This follows the `mobGriefing` game rule.

## The fight

900 health, 12 armour and 6 toughness (all configurable), immune to fire, knockback, wither and poison. No
single hit takes more than 22 health off her, and if the fight is abandoned she slowly mends. She always knows
where players are, and holds at about twelve blocks: she is a caster.

The damage in the tables is before `damageMultiplier` (1.5 by default) and the bonus of the later phases.

Every attack gives **one to two seconds of warning**. Ground magic is drawn first as a sigil that shows exactly
where it will land and fills until it strikes; thrown magic is slow, or hangs in the air before it flies. She
never repeats any of her last four attacks, so there is no rotation to learn, only tells.

**She does not fight one player at a time.** In phase one every attack is aimed at her target. From phase two
she presses **two players at once**, and in phase three **three**: everything that is aimed (seals, strips,
marks, volleys, eyes, strings, a share of the rain, the lances and the stones of the falling sky) is cast at
each of them, not split between them, and Soul Lances gains three lances for every further player. Beside
her target she picks whoever she has left alone longest, so the places go round. In phase three the target
itself changes with every attack, again to the player she has left alone longest, whoever is nearest or
struck her last. Players in creative or spectator mode are never chosen.

| Attack | Tell | What it does |
| --- | --- | --- |
| Grave Bloom | Seals under and around you (1.4 s) | Pillars erupt from a ring of graves. 10 damage. |
| Severance | A long strip from her to you (1.3 s) | A blade wave tears along it, then a second one, re-aimed. 12 damage. |
| Death Knell | Rings spreading out from her (1.2 s each) | Each toll strikes the next ring outward; step into the one that has just gone off. 10 damage. |
| Black Rain | Many small seals, some leading you (1.2 s) | Death falls from the sky for two seconds. 7 damage. |
| Cross of Oblivion | Two crossing strips through you (1.4 s) | Both erupt along their whole length. 11 damage. |
| Marked for Death | An eye sigil that follows you (2 s) | It tracks for a second, then locks where you stand for the last one. 12 damage. |
| Crescent Volley | Arms sweep wide (1 s) | A fan of crescents skims the ground and cuts through everything. 9 damage. |
| Soul Lances | Lances form above her and turn to aim (1.3 s) | They fly one after another at where you were. Keep moving. 7 damage each. |
| Watching Eyes | Eyes hang in the air (0.7 s) | They home in. 7 damage and Wither II. They can be struck down. |
| Gaze of Oblivion | She rises, arms spread (2 s) | Everyone the halo can see takes 14 damage with Darkness and Slowness. Break line of sight. |
| Puppet Strings | Threads reach for you (1 s) | You are dragged to her feet. |
| Marionette Sweep | She glides in, turning (1 s) | Close range only. Six arms rake a half circle. 11 damage. |
| Veil Step | She thins to a thread | No damage. Her answer to a target that runs or hides: she reappears nine blocks behind you. |

At half health she shrieks, withers everything around her and enters **phase two**: shorter pauses, 20% more
damage, more of everything (fans of five blades, two crosses, eight lances), and three more attacks.

**From here on she no longer stands still to cast.** She glides in a circle around whoever the attack was begun
at, somewhere between eight and thirteen blocks out and a little nearer or farther with each attack, at 3.8 blocks a
second (a little under walking pace), and does not stop for the breath between two attacks. She turns back from
walls, drops and liquids, and sometimes simply changes direction. Only the Sweep, the Veil Step and the two
seconds in which the Gaze builds hold her in place. Magic that is already drawn stays where it was drawn, and the
rings of the Death Knell stay centred on the spot she cast them from. Her attacks themselves are as fast as before.

| Attack | Tell | What it does |
| --- | --- | --- |
| Lattice | Parallel walls with gaps as wide as the walls (1.4 s) | The walls erupt, then the gaps do. Stand in a gap, then step into a spent wall. 10 damage. |
| Danse Macabre | A music box; she begins to turn (1 s) | Two full turns scattering slow spirals of orbs. 6 damage each. |
| Requiem | A seal covering the whole arena, with two pale refuges (2 s) | Everything outside a refuge takes 22 damage. One refuge is always a short run from her target. |

**Feints.** From phase two on she sometimes winds up for one attack and is yanked into another: about one
attack in five in phase two, nearly two in five in phase three. The bait is always a wind-up that cannot hurt
(Gaze of Oblivion, Crescent Volley, Danse Macabre, Puppet Strings or, up close, the Sweep). After 0.7 to 0.9
seconds the threads above her jerk, the sound of the bait is cut off for everyone in earshot, and the real
attack starts from its beginning, with its full warning. A feint never does damage.

Below a quarter of her health the threads go taut and **phase three** begins. She hangs limp while threads come
down for her, is hauled into the air by all six wrists, and from then on whatever holds the threads plays her
itself: the boss bar turns purple, the threads glow red, her skin cracks and bleeds light, a tall crown of
blades, a great ring of blades turning behind the halo, bone wings hung with torn cloth and shoulder blades
grow out of her within a second, she barely pauses between attacks, hits 45% harder than
in phase one (instead of 20%), throws ten lances and five-armed spirals, and gains four more attacks. She is
also harder to kill: **every hit takes 30% less** off her (`finalActResistance`, applied after the damage cap,
so no hit takes more than 15.4).

In phase three **everything she does runs a sixth faster**: her wind-ups, the tells in the tables above (a tell of
1.4 s lasts 1.2 s; none that was a second or longer is cut to under a second), the flight of crescents, orbs and
lances, and the cast sounds, which are played that much faster to stay in step. The times in the table below are
already those of phase three. She keeps moving as in phase two, and also once the cracks have split and while she
hangs in the parted sky.

| Attack | Tell | What it does |
| --- | --- | --- |
| Hoist | A mark under every player, each with a thread coming down onto it (1.1 s) | The mark follows for the first half second, then holds still. Anyone still on it is struck for 8 and jerked into the air, and a second sigil is already opening where they will land (12 damage): steer out of it on the way down. |
| Curtain Call | Eleven strips side by side across the arena (1.1 s, then one every quarter of a second) | The strips fall one after another, like a curtain crossing a stage. It cannot be outrun: step into the strip that has just fallen. 12 damage. |
| Grasp of the Dead | A full-screen warning, then hairline cracks running out from her (1.3 s) | Seven cracks in every direction and one straight at each player she is pressing, each 27 blocks long and wandering as it goes, split open one stretch after another. 12 damage to whoever stands on a stretch as it opens, 4.2 every half second to whoever stays in it for the four seconds it gapes. Hands of the dead come up along every crack and grasp every 0.6 s for three seconds: 5.4 damage, Slowness IV and a pull towards the hand. A hand that is struck sinks back. It is always her first attack of the phase. |
| Falling Sky | A full-screen warning; the sky goes dark and red and parts above her as she rises nine blocks (2.1 s) | For five seconds stones fall through the gap while she glides over the field: two every quarter of a second anywhere within 24 blocks of where she rose, and one every half second at each player she is pressing. Each stone draws the seal it will land on almost a second and a half ahead. 14 damage. Do not stand still, and watch the ground, not the sky. |

The two great attacks announce themselves: the screen floods blood red and a title drips down it (*THE GROUND
OPENS*, *THE SKY FALLS*) for everyone within 72 blocks, with a toll. `warnings.enabled` in
`config/deathgoddess-client.toml` turns the titles off. The parted sky is a shader of the mod's own
(`shaders/core/sky_rift`); it has not been tried with Oculus or Iris shader packs, and if it cannot be loaded
the sky simply does not part: the attack, its seals and its stones are unchanged.

## Her music

Each of the first three phases has its own theme, and the fourth and fifth share one. The first, *Weight of the
Puppet Queen*, fades in when a living Goddess comes within 48 blocks. Each one loops until its phase is over: while
she gathers herself for the next phase the theme drains away, and the next begins at full strength on the burst.
The last begins the moment the veil comes off, plays on through the change to the fifth phase and through the
cinematic of her death, and fades out as she comes apart, or once she is left more than 72 blocks behind.
`client/BossMusic.java` runs it; the tracks are `weight_of_the_puppet_queen.ogg`, `phase_2.ogg`, `phase_3.ogg` and
`phase_4.ogg` in `assets/deathgoddess/sounds/music/`.

**Her theme comes first.** It is part of the fight, not background music: it plays whatever the Music slider
is set to, and only the Master volume and `music.volume` in `config/deathgoddess-client.toml` turn it down
(`music.enabled = false` removes it). While a theme plays, everything else that counts as music is stopped
and kept from starting: the game's own music, music discs, and the music and long ambient tracks of other
mods. Once she is dead or left behind, other music can start again. `music.silenceOtherMusic = false` leaves
other music alone. This reaches whatever is played through Minecraft's sound engine; a mod that plays audio
through an engine of its own, or a player outside the game, cannot be silenced from here.

## The scarlet hour

While a living Goddess is within 64 blocks, the whole picture is painted a little scarlet and dimmed, so that grass,
sky and daylight do not stand out brighter than she is. Every colour is multiplied by a scarlet one, which keeps dark
things dark; the HUD keeps its own colours. It comes on over two seconds and leaves over four once she is dead or left
behind. On her Stage, which is scarlet already, it is a third as strong, and there she raises no fog in her second
phase, so that the world around the field stays in view. `scarlet.enabled` and `scarlet.strength` (0.6 by default) in
`config/deathgoddess-client.toml` turn it off or tune it. It has not been tried with Oculus or Iris shader packs.

## Her Stage

She is fought in a dimension of her own, `deathgoddess:stage`. Her magic is drawn on the ground and has to be read
there; out in the world it ran across hills, trees and water.

**The place.** A round black floor edged in red, in the middle of a dead field that is level to the last block for
sixty blocks in every direction. There is no sun, no moon and no cloud: the sky is one dark scarlet from the ground
up, and red motes drift in it. Round the field stands the world the players came from, at a distance and wrong: a wall
of earth, behind it hills of dark red grass rising like the rows of a theatre, bare trunks on them, and over them land
that hangs upside down in the sky with its trees growing downward. Nothing spawns there, beds and respawn anchors do
not work, no structure of any mod generates, and it is the same in every world.

**The door.** Build an upright frame of bone blocks, shaped like the frame of a Nether portal (the opening at least
2 wide and 3 high), and use an Eye of Ender on it. A veil is drawn across the opening and the eye is used up. Whatever
walks into the veil arrives before the one door that stands on the Stage; that door returns each player to the spot
they came in from, which is remembered through death, and anything else to the world spawn. Break a block of the
frame and the veil falls. The tome *The Bone Door* says all of this in the world.

**The door stays shut while the Ender Dragon lives.** Until the Dragon has been killed in the world, the eye goes dark
in the hand, the frame smokes and nothing opens; the eye is kept. The Dragon counts as killed once its death is in the
ledger of the Lords, or, for worlds where it died before this version, once the End's own record says so.
`stage.doorNeedsDragonKilled = false` in `config/deathgoddess-common.toml` lifts the rule.

**The End stays sealed until six Lords have fallen.** Nobody is taken to the End, by the portal in a stronghold or
by any other road, until six Lords have been killed in the world. It does not matter which: every death counts, the
same Lord killed again included. Each death is announced to everyone with the count, the sixth with the breaking of
the seal, and a traveller the portal refuses is told how many have fallen. `stage.lordsForTheEnd` sets the number;
0 leaves the End open. `/deathgoddess lords` shows both counts.

A Lord is any mob in the entity type tag `deathgoddess:lords`, brought down by players (killed by one, or with one
within 64 blocks). The tag lists the Ender Dragon, the Warden, the Wither and, where the mods are installed, the
bosses of Cataclysm, Bosses of Mass Destruction, Mowzie's Mobs, EEEAB's Mobs, Aquamirae, The Graveyard, Iron's
Spells 'n Spellbooks, Whisperwoods, Varied Adventure, Fungal Frenzy, Iter RPG, Divine Eden, Ancient Kraken, Bosess,
RealmRPG Imps and Demons, Limb Frontier and Unusual End: 43 in all. The frame block and the item that opens it are
tags too: `deathgoddess:veil_frame` (blocks) and `deathgoddess:veil_kindling` (items). Players in creative mode pass
the seal and may open a door at any time.

## Around her

- **The eye.** Once three different Lords (the `deathgoddess:lords` entity type tag: the Ender Dragon, the
  Warden and the bosses of a number of other mods) have been killed in a world, a great eye opens now and
  then above a player who is at peace, watches for a few seconds and closes. It does no harm.
  `/deathgoddess watch [players]` opens one on demand; `/deathgoddess lords` shows the count.
- **Tomes.** Sixteen short books about her turn up in loot chests anywhere in the world, and in her own
  structures. Six are new in 1.5.0 and three of those tell, in the world's own voice, how the door is built,
  why it will not open while the Dragon lives, and what unseals the End.
- **Relics.** Six things of hers left behind in the world, found in loot chests the same way: a severed thread,
  a porcelain shard, a silent bell, a broken music box, a glass eye and a scrap of the veil. Each says one line
  about itself. The bell and the music box can be used, and are heard.
- **Structures.** A burnt church, a ruined statue and an emptied Aztetian village.
- **Config.** `config/deathgoddess-common.toml`: her health, armour, damage multiplier and damage cap, how
  much less damage she takes in phase three, the eye's schedule, the chance of a tome and of a relic in a
  chest, and the rules of her Stage. `config/deathgoddess-client.toml`: her music, the full-screen warnings and
  the scarlet tint. Every option is described in English and Russian.

## Working on her

| What | Where |
| --- | --- |
| The fight: attack choice, damage, timings | `src/main/java/com/dentomas/deathgoddess/entity/GoddessOfDeath.java` |
| The rules of her magic (damage, instant death, withering) | `entity/DeathMagic.java` |
| Ground sigils and thrown magic | `entity/DeathSigil.java`, `entity/DeathBolt.java` |
| Whom she fights, and feints | `choosePrey`, `shiftFocus`, `atEach`, `bait` and `breakOff` in `GoddessOfDeath.java` |
| Cracks, hands and falling stones | `entity/Fissure.java`, `entity/DeadHand.java`, `entity/Meteor.java` and their renderers in `client/render/` |
| The parted sky | `client/SkyRift.java`, `assets/deathgoddess/shaders/core/sky_rift.*` |
| Full-screen warnings | `client/DoomWarning.java`, the `warning.*` keys of the language files |
| Her Stage: the terrain, the sky, the dimension | `world/StageChunkGenerator.java`, `client/StageEffects.java`, `data/deathgoddess/dimension*` and `worldgen/biome` |
| The door of bone and the way back | `world/StageGate.java`, `world/VeilFrame.java`, `block/VeilBlock.java` |
| The seal on the End and the count of Lords | `world/EndSeal.java`, `world/LordLedger.java`, `world/WatchDirector.java` |
| The scarlet tint | `client/ScarletVeil.java` |
| Relics and their textures | `item/RelicItem.java`, `tools/gen_relics.py` |
| Action list and durations | `entity/GoddessAction.java` |
| Keyframe animations | `client/model/GoddessAnimations.java` |
| Procedural motion (eyes, cloth, fingers, hover) | `client/model/GoddessModel.java` |
| Model geometry and all textures | `tools/gen_model.py` |
| Sounds | `SOUNDS.md` says what each one should be; `tools/import_sounds.py` brings recordings in |
| Her music | `client/BossMusic.java` |
| The cinematics and the players in them | `client/Cinematics.java` (the script), `client/PuppetPose.java` (every stance), `client/Puppet.java`, `client/PuppetModel.java`, `client/PuppetRenderer.java` |
| The eye, the Lords, the commands | `world/WatchDirector.java`, `entity/OmenEye.java`, `client/WatchedEffects.java` |
| Tomes | `item/TomeItem.java`, `loot/TomeLootModifier.java`, and the `tome.*` keys of the language files |
| Config | `GoddessConfig.java` |

An action's animation is exactly as long as the action, and `GoddessAnimations` poses arms absolutely (see the
comment at the top of that file), so new choreography is a few lines per attack.

The model is defined once in `tools/gen_model.py`, which writes both `GoddessModelLayer.java` and the texture
atlases so the UVs always match. It is deterministic.

```
pip install numpy pillow
python3 tools/gen_model.py --preview  # also renders build/preview/sheet.png without starting the game
```

To preview a single action in game, stand in creative mode (she then has no target and aims straight ahead)
and run:

```
/data merge entity @e[type=deathgoddess:goddess_of_death,limit=1] {Action:"requiem"}
```

The names are `sweep`, `eyes`, `gaze`, `strings`, `veil_step`, `grave_bloom`, `severance`, `death_knell`,
`black_rain`, `cross`, `mark`, `lattice`, `crescents`, `soul_lances`, `danse_macabre`, `requiem`, `hoist`,
`curtain_call`, `grasp_of_the_dead`, `falling_sky`, `spawn`, `phase` and `final_act`.
`/data get entity ... CurrentAction` shows what she is doing.
To jump straight to a phase, lower her health: `{Health:440f}` for the second, then `{Health:200f}` for the third.

The crown, the ring of blades (`mandorla`), the wings and the shoulder blades of the third phase are parts of
their own in `tools/gen_model.py` (`build_final`), hidden until then; nothing of the first two phases'
geometry or textures depends on them. The wings hang just behind the halo, so that its eyes show over them
from the front.

## Sounds

`SOUNDS.md` is a brief for every sound file: when it plays, how long it has to be, what has to line up with
the animation, and a prompt for ElevenLabs. The sounds in the jar are recordings made from it, except the
seven that came with the great attacks of phase three (`fissure_crack`, `hands_rise`, `hand_grab`, `sky_part`,
`meteor_fall`, `meteor_impact`, `warning`): those are stand-ins cut together from the other recordings by
`tools/gen_placeholder_sounds.sh` until takes are made from their briefs. To replace one, record a new take
and run

```
python3 tools/import_sounds.py path/to/takes     # needs numpy and ffmpeg
```

which finds the sound each file belongs to by its name, mixes it to mono, trims and levels it, and writes
the `.ogg`. Up to 1.2.0 the sounds were synthesised by `tools/gen_sounds.py`; it is kept, but running it
overwrites the recordings, so it asks for `--force`.

## Where this source came from

The source of 1.1.1 was lost; this tree was rebuilt from the 1.0.0 source and the released 1.1.1 jar. The
commit "Reconstruct Goddess of Death 1.1.1 source from the released jar" builds a jar whose 39 classes have
the same bytecode as the released one and whose resources are byte for byte the same (eleven classes differ
in debug line numbers only, and comments in the code that was new in 1.1.1 are rewritten, not recovered).
`tools/gen_sounds.py` is still the 1.0.0 script: it does not know about `watched.ogg`, which was added later.

## Building

```
./gradlew build      # jar in build/libs/
./gradlew runClient
```

## 1.8.0

- **A phase before the last: the sundered sky.** At 27% health in the fourth phase (`sunderedHealth`) everything
  stops for twelve seconds, the sky tears open and an enormous eye looks in through the rift
  (`shaders/core/sky_eye`). It stays there, watching, until she dies. The boss bar now counts six phases; the last
  still begins at 15% (`phase5Health`).
- **Harder to hurt than in any other phase.** In the sundered phase she shrugs off 65% of every hit of every kind
  (`sunderedResistance`, applied after the damage cap, like the resistance of the other phases).
- **A snap of her fingers.** While the sky tears, every Totem of Undying carried by any player (in hand, in the
  inventory or on the cursor) burns away in red particles (`sunderedBurnsTotems`). Then she snaps her fingers, with
  a sound of its own, and every player loses half of their hearts (`sunderedHeartLoss`) until she is dead or far
  away. On each player's screen their heart burns, hardens and turns to grey stone with red veins that go on
  beating (`shaders/core/stone_heart`), and the lost hearts are drawn as stone in the health bar.
- **Strike of Life and Death.** She rises into the air and conducts. Two enormous hands, one pale and one black,
  come down out of the torn sky and strike the ground on the beat of her own hands, fourteen times, anywhere within
  a field 60 blocks across: one hand wherever it falls, the other on a player. Each strike is drawn first as a seal
  10 blocks across, which is exactly what it hits. At the end both come down together.
- **Punishment of the Five.** She comes apart and stands up again behind the field as a giant, a head and many arms,
  whole above the waist and fading into nothing below it (`shaders/core/goddess_fade`). Five of her arms come down
  across the field one after another, each along a strip that is drawn first, then all five at once across the
  gaps. With the sixth she tears a piece out of the sky itself and drops it on the middle of the field: its seal is
  48 blocks across and the shock runs on beyond it. Run for the edge.
- **Gaze of the Beyond.** She goes up to the rift, and the eye looks down. Where it looks there is a column of light
  that follows a player; then there are two columns, then three. Every time the eye blinks, the ground around each
  gaze erupts in a ring. At the end it weeps once, and what it weeps is a stone that lands in the middle of the
  field and sends three rings outward.
- **Her end is longer.** After the last blow she folds over the wound, what was in her spills out, the threads that
  held her snap one by one, the eye in the sky looks at her one last time, and she goes up in light and ash. The
  cinematic is now twenty-eight seconds long.
- **The run to the finishing blow was fixed.** The players' puppets no longer carry over the pose of the frame
  before, lean into their run and bank through its turns, and turn their heads to her.
- **An epilogue.** When the cinematic of her death has played to its end, the last words follow on a dark screen
  with falling ash: what Limbo is now that death, as it was once understood, no longer exists, what waits after a
  last breath, and what that leaves for those who did it. `Esc` leaves at any moment; `beyond.epilogue` in
  `config/deathgoddess-client.toml` turns it off, and `beyond.screenShake` stills the shake of the new attacks.
- **Thirteen new sounds**, the snap of her fingers and the music under the epilogue among them. Like the stand-ins
  before them they are synthesised (`tools/gen_sundered_sounds.py`) and can be replaced through
  `tools/import_sounds.py`.
- **No more kick during the unveiling.** A server throws out, without asking, a player whose client reports a blow
  aimed at the player themselves ("Attempting to attack an invalid entity"), which a client looking through a
  cinematic's camera can find under its crosshair; and a player caught in the air by a cinematic hung there on the
  server until it threw them out for flying. Clicks at oneself or at a cinematic's puppets are no longer sent, the
  server drops such clicks and every click from a held player before it reads them, and a held player's position
  goes on being reported.

## 1.7.0

- **Two more phases.** At 10% health (`phase4Health`) the third phase no longer ends in her death. She tears the veil
  off her face, and the fourth phase begins; at 15% (`phase5Health`) the fifth and last
  begins. Nothing kills her before the fifth: a blow that would have leaves her a breath and the next change of phase.
- **The unveiling** is a cinematic (`client/Cinematics.java`). For twelve seconds everything stops: every spell of
  hers is unmade, mobs are held, and each player's camera leaves them and goes to her face, so nobody can move and the
  server lets nothing hurt them (`entity/StageHold.java`). She takes the veil in two hands, strains, and tears it away;
  under it is a dark full of eyes that open one after another while a line appears a word at a time: *Eternity is on
  the side of death.* While they open she comes back to 40% health (`phase4Restore`). The line is the lang key
  `cinematic.deathgoddess.unveiling`.
- **A model for each new phase.** `client/model/GoddessUnveiledModel` (fourth: no veil, the dark and its ten eyes, the
  rags of the veil at her temples, the dark running down her front) and `GoddessEternalModel` (fifth: no hood either,
  eyes in the sides of her head, one great eye over her heart, a wheel of eight eyes turning round her). Their meshes
  and textures come from `tools/gen_phases.py`, which builds on `tools/gen_model.py`; the renderer swaps models by phase.
- **Three attacks in the fourth phase**, each announced with a full-screen warning and built from sounds she already had:
  *Midnight* (twelve strokes run out from her like the hands of a clock and strike in turn round its face, then the
  clock runs backwards between them, and a last toll falls on everyone who kept their distance), *Unblinking* (an eye
  opens under every player, follows and shuts, five times over, while thrown eyes hunt them, ending in a star of blades
  through each) and *The Last Breath* (everyone is hauled to her feet as the ground there goes; then everywhere else
  goes instead; then only a ring between the two is left).
- **Two ultimate attacks in the fifth**, announced the same way: *Eternity* (she rises and rules the whole stage into
  bars four times, each across the gaps of the last, under falling stones, and ends it with the requiem and its two
  lights) and *A Thousand Deaths* (the orbs of the dance wheeling one way and back, tolls rolling out and in, a volley
  of lances for every player, and the dead under it all). The warnings of these five attacks cannot be turned off.
- **Harder to hurt.** She shrugs off 35% of every hit in the fourth phase and 50% in the fifth (`phase4Resistance`,
  `phase5Resistance`); the third stays at `finalActResistance`.
- **Her own health bar** (`client/GoddessBossBar.java`) in place of the vanilla one: hung on six threads, an eye at
  either end, blood in the first three phases, a dark with eyes opening in it in the fourth, cracked bone in the fifth.
  What a blow takes off lingers a moment before it drains, and five marks under the bar count the phases.
- **Her death in the fifth phase is a cinematic.** For seventeen seconds the players are puppets with their own skins,
  armour and the weapon they were holding: they sprint at her, the one in front steps off the blade she lays down their
  lane, off the grave that opens under him, jumps her crescents and leaps onto her as all six arms sweep, and kills
  her there. On a server with several players they all run; the others are thrown back one by one, and the blow is
  struck by whoever took the most health off her. Her loot is dropped when it ends, to that player's credit.
- **Nobody in it moves like a player.** The puppets have stances of their own (`client/PuppetPose.java`) and a
  renderer that can turn the whole body over (`client/PuppetRenderer.java`). They stand ready with the weapon levelled
  at her; they sprint thrown forward over the leading foot, the weapon trailed low behind and the free arm driving,
  leaving the ground at every stride, banking into each sidestep, with dust and a footfall where each foot comes down;
  the one in front goes over the crescent in a forward somersault, leaps with the weapon over his head in both hands,
  hangs off her by one hand and is swung out when she tries to throw him off, comes off her in a backward somersault
  and lands on one knee. The others are thrown onto their backs, the ones the sweep takes turning right over in the
  air, and get up onto a knee. Armour, held items, capes and elytra follow every pose, and each puppet casts a shadow.
- **A theme for the fourth and fifth phases.** It begins as the veil comes off and plays to her death; see *Her music*.
- **What 1.6.1 changed is here too.** 1.7.0 was first built on 1.6.0 and had lost it: she answers melee blows with the
  shove from the first phase on, and the sweep throws through knockback resistance. See 1.6.1 below.
- Previews: `/data merge entity @e[type=deathgoddess:goddess_of_death,limit=1] {Action:"unveiling"}`, and likewise
  `midnight`, `unblinking`, `last_breath`, `apotheosis`, `eternity`, `thousand_deaths`. The tags `Unveiled` and
  `Eternal` put her in a phase outright.

## 1.6.1

- **She knocks players back in the first phase too.** The shove that answers melee blows (`repel`) was only armed once she
  was enraged, so in phase one nothing reliably threw a player off her. It now works from the start of the fight: every
  fourth or fifth melee hit in phase one, every third or fourth in phase two (the final act is unchanged).
- **The sweep throws for certain.** Its knockback went through vanilla `knockback()`, which armour with knockback
  resistance cancels entirely. The sweep now sets the victim's motion outright, like the shove does.

## 1.6.0

- **The Stage beats.** The colour behind everything in her dimension now pulses black and red in two strokes, like a heart
  (`client/Heartbeat.java`), with a quiet heartbeat sound. The pulse quickens when she is enraged and again in the final act.
  `config/deathgoddess-client.toml`, section `heartbeat`: `enabled` (set to false for a steady colour, also for photosensitive
  players) and `volume`.
- **She answers blows in the second phase.** Every third or fourth melee hit a player lands on her while she is enraged (and
  not yet in the final act) is answered with a shove: all her arms are thrown out and everyone within six blocks is hurled
  away and takes half her melee damage. If she is in the middle of another attack, the shove comes without the gesture.
  New action `repel`.
- **Cold Sweat: the Stage is neutral.** `data/deathgoddess/cold_sweat/world/dimension_temp/stage.json` sets the dimension to
  the middle of the habitable range, and `compat/ColdSweatCompat.java` keeps the body temperature of anyone standing there at
  neutral. Cold Sweat is optional and is reached by reflection only.
