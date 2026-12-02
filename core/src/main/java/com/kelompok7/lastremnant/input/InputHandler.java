package com.kelompok7.lastremnant.input;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.IntSet;
import com.kelompok7.lastremnant.entity.Player;

public class InputHandler extends InputAdapter {
    private final IntMap<Command> heldBindings = new IntMap<>();
    private final IntMap<Command> pressBindings = new IntMap<>();
    private final IntSet heldKeys = new IntSet();
    private final Array<Command> pressedQueue = new Array<>();
    private boolean enabled = true;

    public static InputHandler withDefaultBindings() {
        InputHandler h = new InputHandler();
        // iwan: [GERAK] tombol W/A/S/D dan panah dipasangkan ke perintah jalan atas/bawah/kiri/kanan
        h.bindHeld(Keys.W, MoveCommand.UP);
        h.bindHeld(Keys.UP, MoveCommand.UP);
        h.bindHeld(Keys.S, MoveCommand.DOWN);
        h.bindHeld(Keys.DOWN, MoveCommand.DOWN);
        h.bindHeld(Keys.A, MoveCommand.LEFT);
        h.bindHeld(Keys.LEFT, MoveCommand.LEFT);
        h.bindHeld(Keys.D, MoveCommand.RIGHT);
        h.bindHeld(Keys.RIGHT, MoveCommand.RIGHT);
        // iwan: [INTERAKSI] tombol E/Spasi/Enter dipasangkan ke perintah interaksi
        h.bindPress(Keys.E, InteractCommand.INSTANCE);
        h.bindPress(Keys.SPACE, InteractCommand.INSTANCE);
        h.bindPress(Keys.ENTER, InteractCommand.INSTANCE);

        h.bindPress(Keys.K, AttackCommand.INSTANCE);
        h.bindPress(Keys.R, ReloadCommand.INSTANCE);
        h.bindPress(Keys.Q, SwitchWeaponCommand.NEXT_WEAPON);
        h.bindPress(Keys.NUM_1, SwitchWeaponCommand.toSlot(0));
        h.bindPress(Keys.NUM_2, SwitchWeaponCommand.toSlot(1));
        h.bindPress(Keys.NUM_3, SwitchWeaponCommand.toSlot(2));
        h.bindPress(Keys.F, PickupCommand.INSTANCE);
        h.bindPress(Keys.G, DropCommand.INSTANCE);
        // [W5 Iqbal] alternatif: J sudah dipakai jurnal, jadi pakai Z/X untuk senjata sebelumnya/berikutnya
        h.bindPress(Keys.Z, SwitchWeaponCommand.PREVIOUS_WEAPON);
        h.bindPress(Keys.X, SwitchWeaponCommand.NEXT_WEAPON);
        return h;
    }

    public void bindHeld(int keycode, Command command) {
        pressBindings.remove(keycode);
        heldBindings.put(keycode, command);
    }

    public void bindPress(int keycode, Command command) {
        heldBindings.remove(keycode);
        pressBindings.put(keycode, command);
    }

    public void unbind(int keycode) {
        heldBindings.remove(keycode);
        pressBindings.remove(keycode);
    }

    public Command getBinding(int keycode) {
        Command c = heldBindings.get(keycode);
        return c != null ? c : pressBindings.get(keycode);
    }

    @Override
    // iwan: [GERAK] saat tombol ditekan, simpan tombolnya dan antrekan perintah sekali-tekan
    public boolean keyDown(int keycode) {
        boolean bound = heldBindings.containsKey(keycode) || pressBindings.containsKey(keycode);
        if (!bound) return false;
        heldKeys.add(keycode);
        Command press = pressBindings.get(keycode);
        if (press != null && enabled) {
            pressedQueue.add(press);
        }
        return true;
    }

    @Override
    // iwan: [GERAK] saat tombol dilepas, berhenti menjalankan perintah tahan (jalan berhenti)
    public boolean keyUp(int keycode) {
        return heldKeys.remove(keycode);
    }

    // iwan: [GERAK] dipanggil tiap frame: jalankan semua perintah dari tombol yang sedang ditahan/ditekan
    public void handleInput(Player player) {
        if (!enabled) {
            pressedQueue.clear();
            return;
        }
        IntSet.IntSetIterator it = heldKeys.iterator();
        while (it.hasNext) {
            Command c = heldBindings.get(it.next());
            if (c != null) c.execute(player);
        }
        for (Command c : pressedQueue) {
            c.execute(player);
        }
        pressedQueue.clear();
    }

    // [W5 Iqbal] roda mouse: bawah = senjata berikutnya, atas = sebelumnya
    @Override
    public boolean scrolled(float amountX, float amountY) {
        if (!enabled || amountY == 0f) return false;
        pressedQueue.add(amountY > 0 ? SwitchWeaponCommand.NEXT_WEAPON : SwitchWeaponCommand.PREVIOUS_WEAPON);
        return true;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) pressedQueue.clear();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void reset() {
        heldKeys.clear();
        pressedQueue.clear();
    }

    public boolean isHeld(int keycode) {
        return heldKeys.contains(keycode);
    }
}
