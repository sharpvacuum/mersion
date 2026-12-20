#!/bin/sh
# Stand-ins for the sounds of the two great attacks of the third phase and of the full-screen warning,
# cut together from recordings that are already in the mod. They only exist so that those attacks are
# not silent; replace each with a real take described in SOUNDS.md (tools/import_sounds.py does that).
#
#     ./tools/gen_placeholder_sounds.sh
#
# Requires ffmpeg with libvorbis.
set -e
cd "$(dirname "$0")/../src/main/resources/assets/deathgoddess/sounds/goddess"
enc="-map_metadata -1 -c:a libvorbis -q:a 4 -ar 44100 -ac 1 -y -v error"
slow() { echo "asetrate=44100*$1,aresample=44100"; }

# fissure_crack: an eruption dropped low, with porcelain cracking over it.
ffmpeg -i sigil_erupt1.ogg -i hurt1.ogg -filter_complex \
  "[0]$(slow 0.7)[a];[1]$(slow 0.6)[b];[a][b]amix=inputs=2:duration=longest:normalize=0,atrim=0:2.6,afade=t=out:st=2.0:d=0.6,alimiter=limit=0.9" \
  $enc fissure_crack.ogg

# hands_rise: cloth dragging and breath, slowed until it scrapes.
ffmpeg -i glide.ogg -i reap.ogg -filter_complex \
  "[0]$(slow 0.6),volume=1.5[a];[1]$(slow 0.7)[b];[a][b]amix=inputs=2:duration=longest:normalize=0,atrim=0:3.0,afade=t=out:st=2.4:d=0.6,alimiter=limit=0.9" \
  $enc hands_rise.ogg

# hand_grab: the breath being taken, fast.
ffmpeg -i reap.ogg -af "$(slow 1.7),atrim=0:0.6,afade=t=out:st=0.4:d=0.2" $enc hand_grab.ogg

# sky_part: the requiem's swell at less than half speed, with cloth drawn away under it.
ffmpeg -i requiem_charge.ogg -i veil_step.ogg -filter_complex \
  "[0]$(slow 0.42)[a];[1]$(slow 0.5),adelay=1200[b];[a][b]amix=inputs=2:duration=first:normalize=0,afade=t=in:d=0.4,afade=t=out:st=5.0:d=0.8,alimiter=limit=0.9" \
  $enc sky_part.ogg

# meteor_fall: a lance's whistle, slowed into a long descent.
ffmpeg -i lance_fire.ogg -af "$(slow 0.55),atrim=0:1.7,afade=t=in:d=0.15,afade=t=out:st=1.4:d=0.3" $enc meteor_fall.ogg

# meteor_impact: an eruption and a bell stroke, both an octave down.
ffmpeg -i sigil_erupt1.ogg -i knell.ogg -filter_complex \
  "[0]$(slow 0.55)[a];[1]$(slow 0.5),volume=0.7[b];[a][b]amix=inputs=2:duration=longest:normalize=0,atrim=0:2.5,afade=t=out:st=1.8:d=0.7,alimiter=limit=0.9" \
  $enc meteor_impact.ogg

# warning: one slow stroke of the knell.
ffmpeg -i knell.ogg -af "$(slow 0.7),atrim=0:3.0,afade=t=out:st=2.2:d=0.8" $enc warning.ogg
