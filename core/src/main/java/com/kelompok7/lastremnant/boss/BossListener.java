package com.kelompok7.lastremnant.boss;

public interface BossListener {

    void onBossPhaseChanged(SangExitium boss, SangExitium.Phase phase);

    void onBossMaskBroken(SangExitium boss);

    void onBossDefeated(SangExitium boss);

    void spawnRootSpike(float x, float y);

    void spawnMinions(int count);

    void setBossSinging(boolean singing);

    void onBossHint(String text);
}
