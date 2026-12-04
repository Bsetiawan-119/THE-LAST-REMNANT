package com.kelompok7.lastremnant.combat;

import com.badlogic.gdx.utils.Array;

public final class Health {
    public interface Listener {
        void onHealthChanged(Health health);
    }

    private final Array<Listener> listeners = new Array<>();
    private final int maximum;
    private int current;
    // [W5 Iqbal] rompi pelindung: tiap poin menahan satu poin damage sebelum darah berkurang
    private final int maxArmor;
    private int armor;
    private int lastAbsorbed;

    public Health(int maximum) {
        this(maximum, 0);
    }

    public Health(int maximum, int maxArmor) {
        if (maximum <= 0) throw new IllegalArgumentException("HP maksimum harus positif");
        if (maxArmor < 0) throw new IllegalArgumentException("rompi maksimum tidak boleh negatif");
        this.maximum = maximum;
        this.current = maximum;
        this.maxArmor = maxArmor;
    }

    public boolean damage(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Damage tidak boleh negatif");
        if (amount == 0 || current == 0) return false;
        lastAbsorbed = Math.min(armor, amount);
        armor -= lastAbsorbed;
        current = Math.max(0, current - (amount - lastAbsorbed));
        notifyChanged();
        return true;
    }

    // [W5 Iqbal] kotak P3K; mengembalikan jumlah darah yang benar-benar pulih
    public int heal(int amount) {
        if (amount < 0) throw new IllegalArgumentException("jumlah pulih tidak boleh negatif");
        if (current == 0) return 0;
        int healed = Math.min(amount, maximum - current);
        if (healed == 0) return 0;
        lastAbsorbed = 0;
        current += healed;
        notifyChanged();
        return healed;
    }

    // [W5 Iqbal] rompi; mengembalikan jumlah poin rompi yang benar-benar terpasang
    public int addArmor(int amount) {
        if (amount < 0) throw new IllegalArgumentException("jumlah rompi tidak boleh negatif");
        int added = Math.min(amount, maxArmor - armor);
        if (added <= 0) return 0;
        lastAbsorbed = 0;
        armor += added;
        notifyChanged();
        return added;
    }

    // dipakai checkpoint untuk memulihkan rompi tanpa memicu toast
    public void restoreArmor(int value) {
        armor = Math.max(0, Math.min(maxArmor, value));
    }

    private void notifyChanged() {
        for (int i = 0; i < listeners.size; i++) listeners.get(i).onHealthChanged(this);
    }

    public void addListener(Listener listener) {
        if (!listeners.contains(listener, true)) listeners.add(listener);
    }

    public void removeListener(Listener listener) {
        listeners.removeValue(listener, true);
    }

    public int getCurrent() { return current; }
    public int getMaximum() { return maximum; }
    public boolean isAlive() { return current > 0; }
    public boolean isFull() { return current >= maximum; }
    public int getArmor() { return armor; }
    public int getMaxArmor() { return maxArmor; }
    public boolean isArmorFull() { return armor >= maxArmor; }
    // berapa damage terakhir yang ditahan rompi (untuk toast / suara)
    public int getLastAbsorbed() { return lastAbsorbed; }
}
