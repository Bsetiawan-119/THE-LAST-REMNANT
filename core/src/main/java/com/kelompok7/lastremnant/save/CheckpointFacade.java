package com.kelompok7.lastremnant.save;

import com.badlogic.gdx.utils.Array;
import com.kelompok7.lastremnant.combat.Inventory;
import com.kelompok7.lastremnant.combat.RangedWeapon;
import com.kelompok7.lastremnant.combat.Weapon;
import com.kelompok7.lastremnant.combat.WeaponFactory;
import com.kelompok7.lastremnant.combat.WeaponPickup;
import com.kelompok7.lastremnant.combat.WeaponSystem;
import com.kelompok7.lastremnant.entity.Direction;
import com.kelompok7.lastremnant.entity.Player;
import com.kelompok7.lastremnant.memory.Amulet;
import com.kelompok7.lastremnant.memory.Journal;
import com.kelompok7.lastremnant.memory.JournalEntry;
import com.kelompok7.lastremnant.memory.MemoryDevice;
import com.kelompok7.lastremnant.story.StoryManager;

// iwan: [CHECKPOINT] satu pintu untuk simpan & muat checkpoint (pola Facade)
public class CheckpointFacade {
    private final SaveStore store;
    private final StoryManager story;
    private final MemoryDevice device;
    private final Journal journal;
    private final Player player;
    private final WeaponSystem weapons;

    public CheckpointFacade(SaveStore store, StoryManager story, MemoryDevice device, Journal journal,
                            Player player, WeaponSystem weapons) {
        if (store == null || story == null || device == null || journal == null || player == null) {
            throw new IllegalArgumentException("store, story, device, journal, player wajib ada");
        }
        this.store = store;
        this.story = story;
        this.device = device;
        this.journal = journal;
        this.player = player;
        this.weapons = weapons;
    }

    // iwan: [CHECKPOINT] simpan otomatis saat stage baru dimulai
    public SaveData autoSaveStageStart(String mapPath) {
        SaveData data = capture(mapPath, true);
        write(SaveSlot.AUTO, data);
        return data;
    }

    // iwan: [CHECKPOINT] simpan sebelum pindah stage, supaya mati di stage baru tidak balik ke stage lama
    public SaveData saveForNextStage(String nextMapPath) {
        SaveData data = capture(nextMapPath, true);
        data.objective = "";
        write(SaveSlot.AUTO, data);
        return data;
    }

    // iwan: [CHECKPOINT] simpan manual saat F5 ditekan
    public boolean manualSave(String mapPath) {
        return write(SaveSlot.MANUAL, capture(mapPath, false));
    }

    // iwan: [CHECKPOINT] simpan checkpoint di posisi MC sekarang (masuk/keluar ruangan, dapat kunci, ganti fase boss)
    public boolean saveCheckpoint(String mapPath) {
        return write(SaveSlot.AUTO, capture(mapPath, false));
    }

    // iwan: [CHECKPOINT] ambil checkpoint terakhir untuk hidup lagi setelah mati
    public SaveData loadRespawnPoint() {
        return store.load(SaveSlot.AUTO);
    }

    // iwan: [CHECKPOINT] kembalikan flag, tujuan, jurnal, amulet, senjata, dan posisi MC dari simpanan
    public void restore(SaveData data) {
        if (data == null) return;

        for (String flag : data.flags) story.setFlag(flag);
        story.setObjective(data.objective);

        for (SaveData.JournalSave j : data.journal) {
            journal.addEntry(new JournalEntry(j.id, parseCategory(j.category), j.title, j.body));
        }
        journal.markAllRead();

        if (data.deviceActive) device.activate();
        for (String echoId : data.scannedEchoes) device.restoreScanned(echoId);
        for (String amuletId : data.amulets) device.collectAmulet(Amulet.fromId(amuletId));

        restoreWeapons(data);
        player.getHealth().restoreArmor(data.armor);

        if (!data.stageStart) {
            player.setPosition(data.x, data.y);
            player.setFacing(Direction.parse(data.facing, player.getFacing()));
        }
    }

    // iwan: [CHECKPOINT] potret kondisi game sekarang menjadi SaveData
    SaveData capture(String mapPath, boolean stageStart) {
        if (mapPath == null || mapPath.isEmpty()) throw new IllegalArgumentException("mapPath wajib ada");
        SaveData data = new SaveData();
        data.savedAt = System.currentTimeMillis();
        data.mapPath = mapPath;
        data.stageStart = stageStart;
        data.x = player.getX();
        data.y = player.getY();
        data.facing = player.getFacing().name();

        for (String flag : story.getFlags()) data.flags.add(flag);
        data.objective = story.getObjective();

        data.deviceActive = device.isActive();
        for (String echoId : device.getScannedIds()) data.scannedEchoes.add(echoId);
        for (Amulet amulet : Amulet.values()) {
            if (device.hasAmulet(amulet)) data.amulets.add(amulet.fragment().getId());
        }
        for (JournalEntry e : journal.getEntries()) {
            SaveData.JournalSave j = new SaveData.JournalSave();
            j.id = e.getId();
            j.category = e.getCategory().name();
            j.title = e.getTitle();
            j.body = e.getBody();
            data.journal.add(j);
        }

        Inventory inv = player.getInventory();
        for (int i = Inventory.KNIFE_SLOT + 1; i < inv.getSlotCount(); i++) {
            Weapon w = inv.getSlot(i);
            if (w == null) continue;
            SaveData.WeaponSave ws = new SaveData.WeaponSave();
            ws.id = w.getId();
            if (w instanceof RangedWeapon) {
                ws.loaded = ((RangedWeapon) w).getLoaded();
                ws.reserve = ((RangedWeapon) w).getReserve();
            }
            data.weapons.add(ws);
        }
        data.activeWeaponId = inv.getActive().getId();
        data.armor = player.getHealth().getArmor();
        return data;
    }

    private boolean write(SaveSlot slot, SaveData data) {
        try {
            store.save(slot, data);
            return true;
        } catch (RuntimeException e) {
            System.err.println("[CheckpointFacade] gagal menyimpan " + slot + ": " + e.getMessage());
            return false;
        }
    }

    private void restoreWeapons(SaveData data) {
        Inventory inv = player.getInventory();
        for (SaveData.WeaponSave ws : data.weapons) {
            if (!WeaponFactory.isKnown(ws.id)) continue;
            inv.pickup(WeaponFactory.create(ws.id, ws.loaded, ws.reserve));
            removeFromFloor(ws.id);
        }
        for (int i = 0; i < inv.getSlotCount(); i++) {
            Weapon w = inv.getSlot(i);
            if (w != null && w.getId().equals(data.activeWeaponId)) {
                inv.select(i);
                break;
            }
        }
    }

    private void removeFromFloor(String weaponId) {
        if (weapons == null) return;
        Array<WeaponPickup> floor = weapons.getFloorItems();
        for (int i = floor.size - 1; i >= 0; i--) {
            if (floor.get(i).getWeapon().getId().equals(weaponId)) {
                floor.removeIndex(i);
                return;
            }
        }
    }

    private static JournalEntry.Category parseCategory(String name) {
        try {
            return JournalEntry.Category.valueOf(name);
        } catch (IllegalArgumentException | NullPointerException e) {
            return JournalEntry.Category.NOTE;
        }
    }
}
