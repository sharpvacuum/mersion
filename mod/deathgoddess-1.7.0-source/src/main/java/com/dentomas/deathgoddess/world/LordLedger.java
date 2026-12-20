package com.dentomas.deathgoddess.world;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * World-wide record of the Lords that have been slain, kept with the overworld's saved data: which kinds
 * (the eye counts those) and how many deaths in all (the seal on the End counts those).
 */
public class LordLedger extends SavedData {
    private static final String NAME = "deathgoddess_lords";

    private final Set<String> slain = new LinkedHashSet<>();
    private int kills;

    public static LordLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(LordLedger::load, LordLedger::new, NAME);
    }

    private static LordLedger load(CompoundTag tag) {
        LordLedger ledger = new LordLedger();
        ListTag list = tag.getList("Slain", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ledger.slain.add(list.getString(i));
        }
        // Worlds from before the deaths were counted: every kind on record died at least once.
        ledger.kills = tag.contains("Kills") ? tag.getInt("Kills") : ledger.slain.size();
        return ledger;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String id : this.slain) {
            list.add(StringTag.valueOf(id));
        }
        tag.put("Slain", list);
        tag.putInt("Kills", this.kills);
        return tag;
    }

    /** @return true if this kind of Lord had not fallen before */
    public boolean record(String id) {
        this.kills++;
        this.setDirty();
        return this.slain.add(id);
    }

    public void clear() {
        this.slain.clear();
        this.kills = 0;
        this.setDirty();
    }

    public int count() {
        return this.slain.size();
    }

    /** Every death of a Lord, the same Lord risen and slain again included. */
    public int kills() {
        return this.kills;
    }

    public boolean hasFallen(String id) {
        return this.slain.contains(id);
    }

    public Set<String> slain() {
        return this.slain;
    }
}
