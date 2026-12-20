# Sound specification

**English** · [Русский](SOUNDS.ru.md)

A brief for every sound file in the mod, written to be pasted into **ElevenLabs → Sound Effects**.
Since 1.3.0 the sounds in the mod are recordings made from it (the seven added in 1.4.0 are stand-ins
until they are recorded); the [last section](#what-is-in-the-mod-now)
says how each take compares with its entry. Replacing a sound never needs a code change: record a new
take and run `tools/import_sounds.py` over it, or drop a finished `.ogg` over the old one.

- [How to use this document](#how-to-use-this-document)
- [The sound of her](#the-sound-of-her)
- [Attack sounds](#attack-sounds)
- [Third phase](#third-phase)
- [Phase changes, presence and world](#phase-changes-presence-and-world)
- [Music](#music)
- [What is in the mod now](#what-is-in-the-mod-now)

## How to use this document

Each entry gives:

| Field | Meaning |
| --- | --- |
| **File** | Path under `src/main/resources/assets/deathgoddess/sounds/`. Keep the name. |
| **Length** | What to ask ElevenLabs for (its *Duration* setting). Where a sound is tied to an animation the length matters and is marked **exact**; otherwise ±0.3 s is fine. |
| **Plays** | When the game triggers it, and at what volume and pitch. |
| **Sync** | A moment inside the file that has to line up with something on screen, measured from the start of the file. |
| **Prompt** | The text for ElevenLabs. |
| **Avoid** | What to regenerate over if it shows up. |

Settings that apply to every prompt unless the entry says otherwise:

- **Duration**: set it by hand to the stated length; do not leave it on automatic.
- **Prompt influence**: around 0.5. Raise it to 0.7 if the result drifts into music or speech.
- Generate three or four takes and keep the driest, clearest one. Where a sound has numbered variants
  (`ambient1..3`, `hurt1..2`, `sigil_erupt1..2`) use different takes of the same prompt.

What the game needs from each file:

- **Ogg Vorbis, mono, 44.1 kHz.** Mono is required, not a preference: Minecraft only places mono sounds
  in the world, and a stereo file plays at full volume in both ears from any distance.
- **No silence at the start.** The attack has to begin within about 20 ms, because the sounds are timed
  against animation ticks. Trim the head, then put a 5 ms fade in and a short fade out on it.
- **Peak around −1 dBFS**, no clipping. Loudness in the game is set in code, so do not try to make the
  quiet ones quiet in the file.
- Keep the tails short on anything that repeats quickly (eyes, lances, rain, strips). A two-second
  reverb tail stacked eight times turns into mud.

`tools/import_sounds.py` does all of that to a folder of downloads:

```
python3 tools/import_sounds.py ~/Downloads/takes
```

It works out which sound a take is from its file name. ElevenLabs names a download after the start of
the prompt, so begin the prompt with the entry's heading (`### `goddess/sweep.ogg``) and the name comes
out right; or just call the file `sweep.wav`. It mixes to mono, trims the silence, cuts the sounds that
repeat quickly down to their length, levels them and writes the `.ogg`. To add a second take as a
variant (`ambient2`, `ambient3`, `hurt2`, `sigil_erupt2`), import it and list the file in
`assets/deathgoddess/sounds.json` in place of the pitched copy of the first.

## The sound of her

She is a porcelain marionette almost four blocks tall, veiled, six-armed, hung from black threads that
rise out of sight, with a halo of living eyes behind her head. Her magic is death in the plainest
sense: things do not burn or explode, they stop. The whole set should sound like one instrument:

- **Materials**: dry porcelain and bone, old cloth dragging, thin wire or gut strings under tension,
  cold iron bells, a worn music box, a woman's breath and whisper. Wet only where an eye is involved.
- **Space**: a large, dead, stone room. Short dark reverb. Never a cathedral wash.
- **Pitch**: low and mid. Brightness is reserved for the strings, the blades and the eyes.
- **Never**: fire, electricity, lasers, synth zaps, monster roars, male voices, speech with words,
  cartoon whooshes, heroic or orchestral music. The only melody anywhere is the music box in `danse`.

## Attack sounds

### `goddess/sweep.ogg`: Marionette Sweep

- **Length**: 1.4 s
- **Plays**: 0.1 s before each rake of her arms (once, or twice in the later phases). Volume 1.4, pitch 0.9–1.1.
- **Sync**: the loudest point within the first **0.1 s**; that is when the arms connect.
- **Prompt**: `Six long thin bone arms slashing through the air in one heavy sweep, a fast airy whoosh of
  dry bone and tattered cloth, wooden puppet joints clacking at the peak, then a short rattle settling.
  Dark, dry, close.`
- **Avoid**: sword metal, a ringing tail.

### `goddess/eye_cast.ogg`: Watching Eyes (launch)

- **Length**: 1.3 s
- **Plays**: each time an eye pulls free of the halo, one every 0.2 s for up to 1.4 s. Volume 1.2, pitch 0.85–1.15.
- **Sync**: the tear in the first 0.15 s.
- **Prompt**: `A wet eyeball tearing loose with a small fleshy pop, then a soft low hum as it floats
  forward, faint whispering breath underneath. Short, wet, unsettling, no reverb.`
- **Avoid**: gore splatter, anything long: up to seven overlap.

### `goddess/eye_hit.ogg`: Watching Eyes (burst)

- **Length**: 0.5 s
- **Plays**: when an eye strikes something (volume 0.9, pitch 0.85–1.15) and, lower (pitch 0.6–0.9,
  volume 0.7), when one is struck down or fades.
- **Prompt**: `A small wet eyeball bursting, a quick soft squelch and a tiny glassy crack, very short,
  dry, close.`
- **Avoid**: any tail at all.

### `goddess/gaze_charge.ogg`: Gaze of Oblivion (charge)

- **Length**: **2.0 s exact**
- **Plays**: as she rises with every arm spread. Volume 3.0.
- **Sync**: it has to build without a break and be at its peak, unresolved, at **2.0 s**: the release
  sound starts on that tick.
- **Prompt**: `A rising eerie drone, dozens of eyelids opening one after another with soft wet clicks,
  a breathy female choir inhaling and swelling in pitch and loudness to an unresolved peak, cut off
  abruptly at the end. Dark, building dread.`
- **Avoid**: a climax or impact inside the file; fading out at the end.

### `goddess/gaze_release.ogg`: Gaze of Oblivion (release)

- **Length**: 3.6 s
- **Plays**: at the instant everyone in sight of the halo is struck blind and slowed. Volume 3.0.
- **Sync**: the hit at **0.0 s**.
- **Prompt**: `A sudden deep sub bass pulse like a huge eye snapping open, a sharp airless gasp, then a
  dull pressure ringing in the ears fading into muffled darkness. Heavy, suffocating, no explosion.`
- **Avoid**: thunder, fire.

### `goddess/strings.ogg`: Puppet Strings

- **Length**: 2.2 s
- **Plays**: as the threads reach for the target. Volume 1.6.
- **Sync**: threads creeping out from 0.0 s; they snap tight and drag the player at **0.8 s**.
- **Prompt**: `Thin wire strings creeping outward with a high dry creak, then at once snapping taut with
  a sharp twang and a hard wooden jerk, followed by strained creaking under tension. Marionette strings,
  close and dry.`
- **Avoid**: a guitar or harp note that reads as music.

### `goddess/veil_step.ogg`: Veil Step

- **Length**: 1.8 s
- **Plays**: twice per step: as she thins away (pitch 1.0) and 0.7 s later where she reappears
  (pitch 1.25). Volume 1.5.
- **Prompt**: `Heavy cloth being drawn away in one long pull, a breath sucked inward, a soft hollow
  thump of air collapsing into an empty space, then silence. Ghostly, dry.`
- **Avoid**: a sci-fi teleport, sparkles.

### `goddess/cast_sigil.ogg`: ground magic (cast)

- **Length**: 3.1 s
- **Plays**: at the start of Grave Bloom, Cross of Oblivion, Marked for Death, Lattice and Black Rain
  (volume 2.5), and a quarter lower in pitch for Death Knell.
- **Sync**: the sigils appear within the first 0.4 s and strike about 1.3 s after that.
- **Prompt**: `A woman's low voice intoning a wordless chant in a dead language, breathy and layered, as
  chalk scrapes a circle on stone and the ground begins to hum. Ritual, cold, no melody.`
- **Avoid**: recognisable words; singing.

### `goddess/cast_blade.ogg`: blade magic (cast)

- **Length**: 2.2 s
- **Plays**: at the start of Severance and Crescent Volley. Volume 2.5.
- **Prompt**: `A long thin blade drawn slowly from a sheath of bone, a high cold metallic scrape rising in
  pitch, ending in a faint shivering ring. Sinister, dry, close.`
- **Avoid**: a heroic sword "shing".

### `goddess/sigil_erupt1.ogg`: a sigil strikes

- **Length**: 2.4 s
- **Plays**: when a pillar sigil goes off: Grave Bloom, Cross of Oblivion, Marked for Death, Lattice and
  the sigil under a hoisted player. Volume 2.5, pitch 0.9–1.1.
- **Sync**: the hit at **0.0 s**.
- **Prompt**: `A pillar of dark force bursting up out of the earth, a deep stone crack and a low heavy
  thud, then a rush of cold air and grit falling back to the ground. Dull, final, no fire.`
- **Avoid**: explosions, flame crackle.

### `goddess/blade_wave.ogg`: a blade strikes

- **Length**: 1.5 s
- **Plays**: when a Severance strip goes off, when a fan of crescents is thrown (pitch 1.1), and for
  every third strip of Curtain Call. Volume 2.0–2.5.
- **Sync**: the cut at **0.0 s**.
- **Prompt**: `A huge blade of wind slicing along the ground, a fast sharp tearing whoosh that passes left
  to right, with a thin metallic edge and a short hiss behind it. Clean, cold, fast.`
- **Avoid**: a long tail: Curtain Call plays it four times in three seconds.

### `goddess/knell.ogg`: Death Knell

- **Length**: 4.6 s
- **Plays**: each time a ring of the knell strikes, every 0.4 s, four or five times, overlapping. Also
  the ring that follows the third-phase burst. Volume 2.5, pitch 0.9–1.1.
- **Sync**: the bell stroke at **0.0 s**.
- **Prompt**: `One stroke of an enormous cracked iron funeral bell, a deep dull toll with a heavy low
  hum that decays slowly, slightly out of tune. A single hit, dark and cold.`
- **Avoid**: several strokes in one file; a bright church bell.

### `goddess/rain_fall.ogg`: Black Rain

- **Length**: 1.2 s
- **Plays**: for every second drop that lands, roughly five a second for two seconds. Volume 1.2.
- **Prompt**: `A single heavy drop of thick black liquid striking stone, a dull wet smack with a short
  sizzle as it eats into the ground. Short and dry.`
- **Avoid**: ordinary rain ambience; a tail.

### `goddess/lance_form.ogg`: Soul Lances (forming)

- **Length**: 1.5 s
- **Plays**: for each lance as it takes shape above her, one every 0.2 s, five to ten in a row. The game
  raises the pitch with each one (0.8 up to 1.34), so they climb like a scale. Volume 1.2.
- **Prompt**: `A thin shard of ice or glass growing quickly out of nothing, a short rising crystalline
  whine ending in a faint ping as it locks into shape. Clean, cold, single note.`
- **Avoid**: a chord; a long ring: ten of them stack.

### `goddess/lance_fire.ogg`: Soul Lances (flight)

- **Length**: 1.1 s
- **Plays**: as each lance is loosed. Volume 1.4, pitch 0.9–1.15.
- **Prompt**: `A sharp spear of glass shot forward at great speed, a tight piercing whistle that whips
  past and is gone. Very fast, thin, no impact.`
- **Avoid**: a gunshot, an arrow "thwip" with a bow creak.

### `goddess/danse.ogg`: Danse Macabre

- **Length**: 6.2 s
- **Plays**: at the start of the dance; she begins turning at 1.0 s and scatters orbs until 3.5 s. Volume 3.0.
- **Prompt**: `An old broken music box playing a slow sad waltz, slightly out of tune and slowing down as
  the spring runs out, with a faint ratchet clicking and a woman humming very quietly along. Fragile,
  eerie, lonely.`
- **Avoid**: a full orchestra; a cheerful tune. This is the one place a melody belongs.

### `goddess/requiem_charge.ogg`: Requiem (charge)

- **Length**: **2.5 s exact**
- **Plays**: at the start of Requiem, the loudest attack she has. Volume 5.0.
- **Sync**: the arena-wide seal appears at 0.5 s; it strikes at **2.5 s**, on the last sample.
- **Prompt**: `A choir of women holding one low mournful note that swells steadily louder and higher, a deep
  organ pedal rising underneath, tension building to the edge of breaking, cut off abruptly at the peak.
  Solemn, enormous, dreadful.`
- **Avoid**: resolving or fading before the end.

### `goddess/requiem_release.ogg`: Requiem (release)

- **Length**: 5.2 s
- **Plays**: when the seal goes off. Volume 5.0.
- **Sync**: the hit at **0.0 s**.
- **Prompt**: `A colossal dull impact like a great stone door slamming shut on the whole world, followed by
  the last chord of a funeral choir dying away into complete silence. Final, heavy, sorrowful.`
- **Avoid**: an explosion with debris; a triumphant chord.

## Third phase

Below a quarter of her health the threads pull taut and whatever holds them plays her directly.

From then on her actions run a sixth faster, and the sound that opens each action is played at pitch 1.17, so
that it runs a sixth faster too. The **Sync** times below are positions in the file and still hold; in game each
is reached a seventh sooner. The same goes for the sounds of the earlier attacks when she uses them in this
phase. The change of phase itself (`final_act`) is played as it is.

### `goddess/final_act.ogg`: the third phase begins

- **Length**: 4.6 s
- **Plays**: at the start of the change. Volume 5.0.
- **Sync**: 0.0–2.0 s she hangs limp while threads come down for her; at **2.0 s** she is hauled into
  the air by all six wrists and the burst goes out; held until 3.6 s.
- **Prompt**: `A puppet going slack with a hollow wooden clatter, dozens of thin wire strings descending and
  creaking as they tighten, then all snapping taut at once with a violent crack and a woman's choked
  scream cut short, followed by a low strained hum of strings under enormous tension. Horrifying,
  theatrical.`
- **Avoid**: a monster roar; the crack landing early or late: it has to sit at 2.0 s (trim or pad the
  head to move it).

### `goddess/threads_descend.ogg`: Hoist (threads come down)

- **Length**: 1.5 s
- **Plays**: at the start of Hoist. Volume 3.0.
- **Sync**: a mark appears under every player at 0.3 s; the threads land at 1.6 s, just after the file ends.
- **Prompt**: `Many thin threads unspooling and dropping from high above, a fast soft descending whisper of
  silk and wire with tiny spool clicks, getting closer and louder. Light, quick, threatening.`
- **Avoid**: an impact at the end: that is the next sound.

### `goddess/thread_yank.ogg`: Hoist (caught), and a feint

- **Length**: 0.9 s
- **Plays**: only if somebody was still standing on their mark, at the moment they are jerked into the
  air. Volume 2.5, pitch 0.9–1.1. Also, from the second phase on, each time she is yanked out of one
  attack into another (a feint): volume 1.5, pitch 1.3, right after the sound of the attack she was
  winding up for (`gaze_charge`, `cast_blade`, `danse` or `strings`) is cut off.
- **Sync**: the jerk at **0.0 s**.
- **Prompt**: `A single wire string yanked violently upward, a hard sharp twang and a whip crack, with a
  short wooden jolt. Very short, dry, brutal.`
- **Avoid**: a musical pluck; a tail.

### `goddess/curtain_call.ogg`: Curtain Call

- **Length**: 5.0 s
- **Plays**: at the start of Curtain Call. Volume 5.0. The strips themselves use `blade_wave`.
- **Sync**: arms flung wide at 0.5 s; the first strip falls at 1.8 s and the last at 4.8 s; she bows at **5.0 s**.
- **Prompt**: `A heavy velvet theatre curtain being hauled across a huge empty stage, thick rope creaking
  through old wooden pulleys, the fabric dragging and rushing, slowing to a final soft thud as it closes.
  Dark, grand, dusty.`
- **Avoid**: applause, an audience, music.

### `goddess/fissure_crack.ogg`: Grasp of the Dead (the ground splits)

- **Length**: 2.6 s
- **Plays**: once for each Grasp of the Dead, 1.8 s into it, as the first stretch of the cracks splits open.
  Volume 3.0, pitch 0.9–1.1. The cast itself uses `cast_sigil`, pitched down.
- **Sync**: the split at **0.0 s**. Every crack is three stretches long and the next two open at 0.2 s and
  0.4 s, so the cracking may run on for half a second before it settles.
- **Prompt**: `A stone floor splitting open in one violent dry crack, like a huge slab of porcelain breaking,
  the fracture running away fast across the room in two more sharp snaps, then grit and small stones
  trickling down into a deep hollow space. Dry, heavy, cold. No rumble before the crack.`
- **Avoid**: an explosion, an earthquake rumble, lava or fire; a build-up before the crack.

### `goddess/hands_rise.ogg`: Grasp of the Dead (the hands come up)

- **Length**: 3.5 s
- **Plays**: with `fissure_crack`, at the same moment and place. Volume 2.5, pitch 0.9–1.1.
- **Sync**: the first hands break the surface at 0.0 s and the last 1.8 s later; each takes 0.4 s to come
  up, and they are still reaching when the file ends.
- **Prompt**: `Many dry dead hands clawing up out of loose earth and broken stone, finger bones scraping and
  clicking, dirt falling away, with a faint chorus of airless breathless whispers underneath, no words.
  Crowded, dry, patient, getting busier over the first two seconds.`
- **Avoid**: zombie groans or growls, wet flesh, words, a single loud hit.

### `goddess/hand_grab.ogg`: Grasp of the Dead (a hand closes)

- **Length**: 0.6 s
- **Plays**: each time a hand closes on somebody, at the hand. Volume 1.2, pitch 0.85–1.15. One hand can
  grasp every 0.6 s and several can have hold of players at once, so it is cut at 0.6 s.
- **Sync**: the fingers shut at **0.0 s**.
- **Prompt**: `A bony hand snapping shut on cloth, a fast dry clack of finger bones and a short hard tug of
  fabric. Very short, dry, close.`
- **Avoid**: a crunch of breaking bone, a voice, any tail.

### `goddess/sky_part.ogg`: Falling Sky (the sky parts)

- **Length**: 6.0 s
- **Plays**: at the start of Falling Sky. Volume 6.0.
- **Sync**: she starts to rise at 0.0 s and the sky darkens over the first second; the gap has to be fully
  open by **2.5 s**, when the first stones leave it. They land from 4.2 s on, each with its own two
  sounds, so the second half of the file only has to hold the open sky.
- **Prompt**: `An enormous sheet of heavy cloth being torn slowly from one end to the other, very far
  overhead, low and vast, the tear widening for two and a half seconds, then a deep hollow cold wind
  pouring down through the opening and a single very low iron bell far away. Immense, slow, dreadful.`
- **Avoid**: thunder, lightning, fire, a choir, music; anything that sounds like an impact.

### `goddess/meteor_fall.ogg`: Falling Sky (a stone on its way down)

- **Length**: 1.7 s **exact**
- **Plays**: as each stone leaves the gap, at the place where it will land. Volume 2.0, pitch 1.0–1.35:
  the stone is in the air for 1.45 s, and the file is played faster by as much, to end on the impact.
  Up to five start within 0.6 s and each lasts until its stone lands, so around ten overlap.
- **Sync**: the stone lands at **1.7 s**, on the last instant of the file; `meteor_impact` starts there.
- **Prompt**: `A huge block of stone falling through cold air from very high up, a low hollow rushing drone
  that rises steadily in pitch and loudness for a second and a half and is cut off dead at its loudest.
  No impact.`
- **Avoid**: an impact at the end, a jet or rocket roar, crackling fire, a cartoon whistle.

### `goddess/meteor_impact.ogg`: Falling Sky (a stone lands)

- **Length**: 2.0 s
- **Plays**: where each stone lands, with the seal under it going off. Volume 4.0, pitch 0.85–1.15. Up to
  five land within 0.6 s, so the tail is cut at 2.0 s.
- **Sync**: the impact at **0.0 s**.
- **Prompt**: `A massive block of stone slamming into a stone floor and shattering, one deep dry thud with a
  sharp crack on top of it, then broken pieces scattering and skittering away. Heavy, dry, short tail.`
- **Avoid**: an explosion, fire, a metallic clang, a long boom or reverb tail.

### `goddess/warning.ogg`: the full-screen warning

- **Length**: 3.0 s
- **Plays**: on the client of everyone within 72 blocks, as *THE GROUND OPENS* or *THE SKY FALLS* comes up
  on the screen, at the start of Grasp of the Dead and of Falling Sky. Not placed in the world: it sounds
  the same wherever she is. Volume 1.0. The title stays up for 3.8 s.
- **Sync**: the toll at **0.0 s**. It is heard on top of the cast (`cast_sigil` or `sky_part`), so it has
  to be sparse: one stroke and its decay.
- **Prompt**: `A single stroke on a huge cracked iron bell, very low and dissonant, struck hard, with a slow
  wavering decay and a quiet rising hiss of breath under it. One stroke only. Ominous, final.`
- **Avoid**: a second stroke, an alarm or siren, a bright church bell, a voice.

## Phase changes, presence and world

### `goddess/spawn.ogg`: she arrives

- **Length**: 5.9 s
- **Plays**: when she is summoned. Volume 3.0.
- **Sync**: she rises out of the ground over 2.2 s; everything around her withers at **2.2 s**; her arms
  finish unfolding at 3.5 s.
- **Prompt**: `A single deep funeral bell toll in a silent room, then earth and stone slowly splitting as
  something tall rises, dragging cloth and creaking wooden joints, ending with a long cold exhale of a
  woman's breath. Slow, ominous.`

### `goddess/phase.ogg`: the second phase begins

- **Length**: 5.9 s
- **Plays**: at half health. Volume 4.0.
- **Sync**: she hunches and shudders from 0.0 s and snaps open at **1.5 s**.
- **Prompt**: `Porcelain cracking in fast sharp ticks while a woman's breath shudders, then a piercing
  inhuman female shriek bursting out, layered and doubled, trailing off into ragged whispering. Violent,
  anguished.`
- **Avoid**: a beast's roar; a deep male growl.

### `goddess/death.ogg`: she comes apart

- **Length**: 7.6 s
- **Plays**: when she dies. Her threads are cut one at a time over the first 2.1 s and she is gone at 5.0 s.
- **Prompt**: `Six thin strings snapping one after another with sharp pings, a wooden and porcelain body
  collapsing piece by piece onto stone, a woman's long last sigh, and finally one distant bell toll
  fading into silence. Sad, final.`

### `goddess/hurt1.ogg`: struck

- **Length**: 1.5 s
- **Plays**: whenever she takes damage, so very often. Keep them unobtrusive.
- **Prompt**: `A porcelain doll struck hard, a sharp ceramic crack with small chips falling, and a short
  stifled female gasp. Brief, dry.`

### `goddess/ambient1.ogg`: idle

- **Length**: 6.7 s
- **Plays**: at random while she is alive, about every seven seconds.
- **Prompt**: `A woman whispering wordlessly behind a veil, very quiet and close, with slow breathing and
  the faint creak of puppet strings swaying. Intimate, cold, unintelligible.`
- **Avoid**: real words; anything loud.

### `goddess/glide.ogg`: moving

- **Length**: 1.2 s
- **Plays**: every 1.7 s while she drifts. Volume 0.5. She hovers; there are no footsteps.
- **Prompt**: `Heavy torn fabric dragging slowly across a stone floor, a soft dry rustle with one faint
  chain link clinking. Quiet, slow.`

### `goddess/reap.ogg`: a life is taken

- **Length**: 1.8 s
- **Plays**: whenever her magic kills an animal, villager or monster outright. Volume 0.7. In a village
  it can fire many times a second.
- **Prompt**: `A last breath pulled out of a body, a short soft exhale reversing into a faint cold
  whisper, and a small hollow thud. Quiet, quick, chilling.`
- **Avoid**: a scream; a tail.

### `goddess/wither.ogg`: plants die

- **Length**: 1.0 s
- **Plays**: when enough grass and leaves wither at once. Volume 1.0–1.5.
- **Prompt**: `Dry leaves and grass crumbling to dust all at once, a quick brittle crackle and a soft
  papery sigh. Short, dry.`

### `goddess/watched.ogg`: the eye opens above a player

- **Length**: 10.1 s
- **Plays**: privately to one player, far from any fight, when a great eye opens over them. It watches
  for about eight seconds.
- **Sync**: the eye opens over the first 0.7 s; the screen closes in and trembles until 7.5 s; gone by 8.3 s.
- **Prompt**: `Sudden unnatural silence, then a very low sub bass drone slowly swelling, a slow heartbeat,
  faint high ringing in the ears and the sense of something vast breathing just out of sight, fading
  away to nothing. Paranoid, oppressive, minimal.`
- **Avoid**: a jump scare; anything that sounds like an attack.

## Music

Not an ElevenLabs job: these are the four tracks you supplied, one for each of the first three phases
and one for the last two together, as stereo Ogg Vorbis with the silence at the end taken off.

| Phase | File | Length | Sound event |
| --- | --- | --- | --- |
| 1 | `music/weight_of_the_puppet_queen.ogg` | 2:58 | `deathgoddess:music.goddess_of_death` |
| 2, from half health | `music/phase_2.ogg` | 2:58 | `deathgoddess:music.goddess_of_death.phase_2` |
| 3, from a quarter | `music/phase_3.ogg` | 3:00 | `deathgoddess:music.goddess_of_death.phase_3` |
| 4 and 5, from the unveiling | `music/phase_4.ogg` | 2:59 | `deathgoddess:music.goddess_of_death.phase_4` |

The first fades in when a living Goddess comes within 48 blocks. Each one loops until the phase
changes: while she gathers herself for the next phase the theme drains away to nothing, and the next
begins at full strength on the burst. The last begins as the veil comes off, plays on through the change
to the fifth phase and the cinematic of her death, and fades out over the five seconds in which she comes
apart, or once she is more than 72 blocks away. They are part of the fight and not background music: they play whatever
the **Music** slider is set to (only the Master volume and `music.volume` in
`config/deathgoddess-client.toml` turn them down), and while one plays the game's own music, music discs
and other mods' music and long ambient tracks are stopped and held back.

To swap in another track, keep the file name, keep it **stereo**, and make sure it loops cleanly: the
end runs straight back into the start. `/playsound deathgoddess:music.goddess_of_death.phase_2 music @s`
plays one on its own.

## What is in the mod now

Every sound is a recording made from this brief (1.3.0), brought in by `tools/import_sounds.py`, except
the seven added in 1.4.0 for the great attacks of the third phase and the warning: those are stand-ins cut
together from the other recordings by `tools/gen_placeholder_sounds.sh`, and each still needs a take. The
notes are measurements of the takes, not opinions of how they sound: where a take is loudest, and
what the import had to cut.

| File | Brief | In the mod | Notes |
| --- | --- | --- | --- |
| `goddess/sweep.ogg` | 1.4 s | 0.4 s | Loudest at the very start, so it is now triggered 0.1 s before the arms connect instead of 0.3 s. |
| `goddess/eye_cast.ogg` | 1.3 s | 1.3 s | Cut from 2.0 s. |
| `goddess/eye_hit.ogg` | 0.5 s | 0.4 s |  |
| `goddess/gaze_charge.ogg` | 2.0 s exact | 2.0 s | Loudest at 0.2 s and fading from there. The brief asks for a build that peaks on the last instant; worth another take. |
| `goddess/gaze_release.ogg` | 3.6 s | 3.5 s |  |
| `goddess/strings.ogg` | 2.2 s | 2.1 s | Loudest at 0.1 s; the pull lands at 0.8 s. |
| `goddess/veil_step.ogg` | 1.8 s | 1.8 s | Cut from 3.0 s. |
| `goddess/cast_sigil.ogg` | 3.1 s | 2.9 s |  |
| `goddess/cast_blade.ogg` | 2.2 s | 0.9 s | The take is silent after the first second. |
| `goddess/sigil_erupt1.ogg` | 2.4 s | 2.1 s | One take; the second variant is the same file a little lower. |
| `goddess/blade_wave.ogg` | 1.5 s | 1.5 s | Cut from 2.0 s. |
| `goddess/knell.ogg` | 4.6 s | 3.8 s |  |
| `goddess/rain_fall.ogg` | 1.2 s | 1.2 s | A steady hiss rather than a single drop. Cut from 2.0 s; worth another take. |
| `goddess/lance_form.ogg` | 1.5 s | 1.5 s | Cut from 5.0 s; everything after the first second was a faint tail. |
| `goddess/lance_fire.ogg` | 1.1 s | 1.1 s | The take had a 0.6 s quiet run-up, which is cut off so the whistle starts with the lance. |
| `goddess/danse.ogg` | 6.2 s | 6.0 s |  |
| `goddess/requiem_charge.ogg` | 2.5 s exact | 2.4 s |  |
| `goddess/requiem_release.ogg` | 5.2 s | 4.8 s |  |
| `goddess/final_act.ogg` | 4.6 s | 4.2 s | Loudest at 0.35 s; she is hauled up at 2.0 s. |
| `goddess/threads_descend.ogg` | 1.5 s | 1.3 s |  |
| `goddess/thread_yank.ogg` | 0.9 s | 0.6 s |  |
| `goddess/curtain_call.ogg` | 5.0 s | 4.9 s |  |
| `goddess/fissure_crack.ogg` | 2.6 s | 2.6 s | Stand-in: `sigil_erupt1` and `hurt1` slowed and mixed. Needs a take. |
| `goddess/hands_rise.ogg` | 3.5 s | 3.0 s | Stand-in: `glide` and `reap` slowed and mixed. Needs a take. |
| `goddess/hand_grab.ogg` | 0.6 s | 0.6 s | Stand-in: `reap` sped up. Needs a take. |
| `goddess/sky_part.ogg` | 6.0 s | 5.8 s | Stand-in: `requiem_charge` at less than half speed over `veil_step`. Needs a take. |
| `goddess/meteor_fall.ogg` | 1.7 s exact | 1.7 s | Stand-in: `lance_fire` slowed into a long descent. Needs a take. |
| `goddess/meteor_impact.ogg` | 2.0 s | 2.5 s | Stand-in: `sigil_erupt1` and a stroke of `knell`, both an octave down. Needs a take. |
| `goddess/warning.ogg` | 3.0 s | 3.0 s | Stand-in: one slowed stroke of `knell`. Needs a take. |
| `goddess/spawn.ogg` | 5.9 s | 5.7 s |  |
| `goddess/phase.ogg` | 5.9 s | 3.5 s | Loudest at 0.4 s; she snaps open at 1.5 s. Silent after 3.5 s. |
| `goddess/death.ogg` | 7.6 s | 7.1 s |  |
| `goddess/hurt1.ogg` | 1.5 s | 1.3 s | One take; the second variant is the same file a little lower. |
| `goddess/ambient1.ogg` | 6.7 s | 6.4 s | One take; the other two variants are the same file at a different pitch. |
| `goddess/glide.ogg` | 1.2 s | 2.0 s | A continuous drag, cut from 3.0 s to 2.0 s with long fades so that repeats overlap. |
| `goddess/reap.ogg` | 1.8 s | 1.9 s |  |
| `goddess/wither.ogg` | 1.0 s | 1.0 s |  |
| `goddess/watched.ogg` | 10.1 s | 10.0 s |  |
