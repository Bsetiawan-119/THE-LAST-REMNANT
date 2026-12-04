# THE LAST REMNANT

> *Sebelum semuanya terlupakan.*

Game naratif-puzzle 2D pixel art berbasis **Java 17+ / LibGDX 1.13.1**.  
Final Project Pemrograman Berorientasi Objek, **Kelompok 7**.

Zentra, kurir di Depok Selatan, mengantar paket tanpa pengirim bertuliskan "Untuk yang masih ingat." Isinya **The Remnant**, perangkat yang bisa membaca memori dari benda-benda. Dari situ Zentra sadar bahwa sistem bernama **Brown Teddy** memang menghapus kenangan yang menyakitkan, tetapi ikut menghapus bagian penting dari identitas manusia.

![Area uji W2](docs/preview_test_area.png)

---

## Status: Prototype W2 (milestone 17 November)

| Minggu | Target Gantt | Status |
|---|---|---|
| W1 · 4–10 Nov | Setup repo, interface, naskah, player & collision | ✅ |
| **W2 · 11–17 Nov** | **Sistem dialog, MemoryDevice + jurnal, MainMenu + GameScreen, integrasi + unit test** | ✅ **prototype playable** |
| W3 · 18–24 Nov | World/peta kota, Puzzle + QuestManager, konten NPC, DialogueUI/JournalUI final | Iwan, Insan🔄 Weapon + Inventory, peta Kota Kepompong + ruang rahasia ✅ Carlos (Naskah + dialog Stage 1, adegan BANGUN, sprite/portrait Zentra, Boneka & Kruk) ✅ |
| W4 · 25 Nov–1 Des | 3 fragmen memori, 2 ending, Pause & Ending screen | 🔄 **Stage 2 Perpustakaan Arsip** + **Stage 3 & 3 Ending** + **Cutscene Kota/Perpustakaan & Potret 32×32** ✅ · pause & audio ⏳ |
| W5 · 2–8 Des | Regression test, debugging, final release | ⏳ |

**Isi prototype W2:** menu utama → intro → jalan-jalan dengan collision → bicara dengan Bu Sari (dialog bercabang) → antar paket ke Pak Darto → **The Remnant** aktif → pindai 3 benda (radio, foto, layangan) → kilas balik + entri jurnal → percakapan penutup dengan Bu Sari (akhir W2).

---

## Menjalankan

Butuh **JDK 17 atau lebih baru** (tim memakai OpenJDK 21). Gradle tidak perlu di-install karena wrapper sudah disertakan.

```bash
# Windows
gradlew.bat lwjgl3:run

# macOS / Linux
./gradlew lwjgl3:run

# buka langsung peta Stage 1 (Kota Kepompong) untuk uji senjata & peta
./gradlew lwjgl3:run "-Pmap=maps/kota_kepompong.tmx"   # Windows: .\gradlew.bat lwjgl3:run "-Pmap=maps/kota_kepompong.tmx"

# buka langsung Stage 2 (Perpustakaan Arsip)
./gradlew lwjgl3:run "-Pmap=maps/perpustakaan_arsip.tmx"

# unit test semua modul
./gradlew core:test

# buat .jar yang bisa dijalankan langsung
./gradlew lwjgl3:jar          # -> lwjgl3/build/libs/TheLastRemnant-0.2.0.jar
```

### Akun, Profil & Kostum

- **Pojok kanan atas menu awal** (hanya di menu, hilang saat sudah main):
  - belum masuk → tombol **MASUK** + foto profil abu-abu
  - sudah masuk → **username** + foto profil kostum + titik hijau (klik = buka Profil)
- **MASUK / DAFTAR**: daftar pakai username + email + kata sandi; masuk pakai email + kata sandi.
  Username disimpan di `user_metadata` Supabase (tidak perlu tabel baru).
- **Profil** (menu PROFIL atau klik pojok kanan atas): info akun, **KELUAR AKUN** (ada tanya "yakin?" dulu),
  dan lemari **Kostum Zentra**: kiri daftar kostum berbentuk foto profil, kanan pratinjau Zentra berjalan & berputar.
  3 kostum: *Kurir Kota*, *Hoodie Malam*, *Jubah Kalpataru*. Kostum yang dipakai ikut berganti di dalam game & potret dialog.
- Semua kode ganti baju ditandai komentar `// iwan: [COSTUM]` (cari saja tulisan itu).
- Aset kostum dibuat ulang dengan `python3 tools/generate_costume_assets.py` (pratinjau: `docs/preview_kostum.png`).
- Aset senjata/perlengkapan W5 (linggis, kapak, senapan, rompi, P3K, peluru + suaranya) dari `python3 tools/generate_w5_assets.py`.

### Versi Web (main di browser) & deploy ke Vercel

Modul `teavm` mengubah game jadi JavaScript memakai [gdx-teavm](https://github.com/xpenatan/gdx-teavm).

```bash
# 1. Tes di laptop -> buka http://localhost:8080 di browser
./gradlew teavm:gdx_teavm_web_js_run

# 2. Build versi web untuk di-upload
./gradlew teavm:gdx_teavm_web_js_release_build
#    hasil: teavm/build/dist/js/release   (berisi index.html + file JS + assets)

# 3. Upload ke Vercel (sekali saja: npm i -g vercel  lalu  vercel login)
vercel deploy teavm/build/dist/js/release --prod
```

Catatan web:
- Save game & sesi login disimpan di storage browser (hilang kalau data situs di browser dihapus).
- Isi `assets/data/supabase.json` terlihat publik di web; pakai **anon key saja** dan pastikan Row Level Security tabel `saves` aktif.
- Tiap ada perubahan kode, ulangi langkah 2 dan 3.

Di IntelliJ IDEA: **File → Open →** pilih folder proyek ini (Gradle akan ter-import otomatis).  
Menjalankan dari IDE: panel Gradle → `lwjgl3 → Tasks → application → run`.

### Kontrol

| Tombol | Aksi |
|---|---|
| W A S D / Panah | Berjalan |
| E / Spasi / Enter | Bicara, periksa, lanjut dialog |
| W/S lalu E, atau 1–4, atau klik | Pilih jawaban dialog |
| J / Tab | Buka/tutup jurnal |
| K | Serang (pisau/linggis/kapak = sabet, pistol/senapan = tembak) |
| R | Isi ulang pistol / senapan |
| Q atau X / Z / roda mouse / 1–3 | Senjata berikutnya / sebelumnya / pilih slot (1 = pisau) |
| E atau F | Ambil senjata, rompi, P3K, atau kotak peluru di lantai (slot penuh = senjata ditukar) |
| G | Buang senjata di tangan (pisau tidak bisa) |
| F5 | Simpan manual |
| Kotak berlambang: A/D, E/klik, 1–3, R, Esc | Pilih lambang, putar, putar langsung, **ulang (semua ke atas)**, tutup |
| Esc | Kembali ke menu *(diganti Pause Menu di W4)* |
| F11 | Layar penuh |

---

## Pembagian Tim & Lokasi Kode

Setiap file Java punya komentar header berisi **bagian**, **penanggung jawab (PJ)**, dan **minggu** pengerjaannya.

| Anggota | Tanggung jawab | File utama (core/src/main/java/com/kelompok7/lastremnant/) |
|---|---|---|
| **Iqbal** | Core gameplay & world, senjata | `entity/Entity`, `entity/Player`, `entity/Direction`, `entity/CharacterSprites`, `world/*` (World, CollisionSystem, Warp, Barrier, InspectPoint), `input/*`, `combat/*`, `maps/kota_kepompong.tmx`, `tools/generate_stage1_assets.py` |
| **Carlos** | Dialogue & story, aset | `dialogue/*`, `story/*`, `entity/NPC`, `assets/GameAssets`, `assets/data/dialogues.json`, `characters.json`, `tools/generate_placeholder_assets.py` |
| **Insan** | Puzzle, memory, quest | `memory/*`, `entity/MemoryObject`, `assets/data/memories.json` |
| **Setiawan** | UI & game flow | `LastRemnantGame`, `screens/MainMenu`, `screens/GameScreen`, `state/*`, `ui/*` |
| Tim | Integrasi & setup | `util/Constants`, `entity/Interactable`, `entity/InteractionContext`, `lwjgl3/*`, file Gradle, `data/StoryDataIntegrityTest` |

---

## Desain OOP (sesuai proposal)

| Konsep | Di mana | Penjelasan singkat |
|---|---|---|
| **Abstraction** | `Entity` (abstract), `GameState`, `Interactable`, `Command` | Kontrak tanpa detail implementasi |
| **Inheritance** | `Player`, `NPC`, `MemoryObject`, `Projectile`, `WeaponPickup`, `Barrier`, `Warp` → `Entity`; `Weapon` → `MeleeWeapon`/`RangedWeapon` → `Knife`/`Pistol` | Mewarisi posisi, hitbox, dan urutan gambar; alur serangan sama (Template Method) |
| **Encapsulation** | `StoryManager`, `Journal`, `MemoryDevice`, `Inventory`, `RangedWeapon` | Status hanya berubah lewat method publik (slot & peluru tervalidasi) |
| **Polymorphism** | `GameScreen.updateWorld()` / `render()` memanggil semua `Entity`; `ExplorationState` memanggil `Interactable.interact()` | Tanpa cek tipe atau `instanceof` |

### Design Patterns

| Pattern | Kelas | Alur |
|---|---|---|
| **Command** | `InputHandler`, `Command`, `MoveCommand`, `InteractCommand`, `AttackCommand`, `ReloadCommand`, `SwitchWeaponCommand`, `PickupCommand`, `DropCommand` | Tombol → Command → Player (kontrol bisa di-rebind) |
| **State** | `GameStateManager`, `ExplorationState`, `DialogueState`, `JournalState` | Tumpukan state, tanpa rantai if-else di GameScreen |
| **Observer** | `StoryManager` → `Hud`; `Journal` → `Hud`; `Inventory` → `InventoryListener`; `WeaponSystem` → `WeaponSystemListener` | Tujuan/jurnal berubah → HUD memperbarui dirinya *(W3: QuestManager → JournalUI, StoryManager)* |

```
LastRemnantGame (Game)
 ├─ MainMenu (Screen)
 └─ GameScreen (Screen, InteractionContext, DialogueActionHandler)
     ├─ GameStateManager ── Exploration | Dialogue | Journal   (W3: Puzzle, W4: Pause, Ending)
     ├─ World ── CollisionSystem
     ├─ Entity[] ── Player | NPC | MemoryObject
     ├─ InputHandler ── Command
     ├─ StoryManager ──(observer)──► Hud
     ├─ MemoryDevice ── Journal ──(observer)──► Hud
     └─ UI: Hud, DialogueUI, JournalUI  (Scene2D)
```

---

## Struktur Folder

```
assets/
  data/        dialogues.json, characters.json, memories.json   ← naskah & data (edit tanpa coding)
  maps/        test_area.tmx + town_tiles.png                    ← buka dengan Tiled
  sprites/ ui/ fonts/ sfx/                                       ← aset SEMENTARA (lihat di bawah)
core/          semua logika game + unit test
lwjgl3/        launcher desktop
tools/         generate_placeholder_assets.py
docs/          panduan W2, laporan mingguan, preview peta
```

### Aset sementara
Semua pixel art, font, dan SFX saat ini dibuat oleh `tools/generate_placeholder_assets.py`, sesuai mitigasi risiko di proposal: *"gunakan aset sementara sampai aset final siap"*.  
Untuk mengganti aset, **timpa file dengan nama dan ukuran grid yang sama** (karakter: 16×24 px, 4 kolom × 4 baris; tile: 16×16). Kode Java tidak perlu diubah.

### Stage 3: Jantung Kalpataru & 3 ending
`assets/maps/jantung_kalpataru.tmx` memakai tileset `heart_tiles.png` dari paket aset (arena 30×20). Masuk otomatis dari panel Lift Akar.
Gambar boss: `sprites/exitium.png` (8 frame 96×96), `exitium_kecil(_hit)`, `obj_cocoon`, `fx_root`, `fx_warning`, `fx_note`, `fx_cotton`, `fx_light_cone`. Latar ending di `assets/backgrounds/`.

| Fase | Sang Exitium | Cara menang |
|---|---|---|
| 1 Kenang | Dua akar muncul beruntun dengan peringatan posisi | Hancurkan 4 kepompong daya |
| 2 Sesal | Bernyanyi: layar gelap, Zentra melambat, Boneka datang | Serang inti saat bernyanyi. Inti 12 HP dan menutup setelah 6 damage per nyanyian. |
| 3 Rindu | Wujud kecil mengejar dan memanggil akar saat tidak dibekukan | Tahan **L** untuk menyorot senter Kruk sampai Exitium membeku, lalu tusuk dengan pisau (peluru tidak mempan). Jika baterai habis, lepas L dahulu dan tunggu baterai terisi. |

Pilihan sebelum bertarung memberi flag `teguh` / `ragu` / `maaf`. Setelah menang: twist Z-01, lalu permintaan ke Kalpataru:
**A Bangun**, **B Yang Terlupakan**, **C Mimpi Abadi** (hanya muncul bila `ragu`). Ending A punya adegan tambahan bila `maaf`.
Setelah Ending C menu memakai logo dan langit THE LAST DREAM. Mati di fase 3 → mimpi 16.40 → kembali ke checkpoint.

### Akun & simpanan online (Supabase)
Menu **AKUN** untuk daftar/masuk dengan email. Checkpoint & F5 ikut tersimpan ke akun, jadi bisa **LANJUTKAN** di laptop lain.
Panduan langkah demi langkah: `docs/SUPABASE_SETUP.md`. Tanpa pengaturan, game tetap jalan offline.

### Peta Stage 2: Perpustakaan Arsip (W4)
`assets/maps/perpustakaan_arsip.tmx` (136×34 tile) dibuat oleh `tools/generate_stage2_assets.py` dan boleh diedit di Tiled.
Pratinjau: `docs/preview_perpustakaan_arsip.png` dan `docs/perpustakaan/*.png` (aula + tiap ruangan).
Masuk otomatis setelah rekaman TV Stage 1 selesai (aksi dialog `stage:maps/perpustakaan_arsip.tmx`).

| Pintu | Ruangan | Teka-teki | Hadiah |
|---|---|---|---|
| I | Lobi & Katalog | urutkan 4 laci sesuai tahun (catatan pustakawan) | `key_perunggu` |
| II | Ruang Koran | susun 4 koran sesuai tanggal | `key_perak` |
| III | Ruang Rekaman | putar 5 kaset Kruk sesuai tanggal label | `key_kuningan` |
| IV | Arsip Bawah | pasang 3 sekring sesuai coretan di dinding | `key_besi` + map Protokol Darurat |
| V | Ruang Kerja Dr. Zentra Arsana | **kotak berlambang** (medali daun/akar/bunga berputar searah jarum jam): kiri 1×, tengah 3×, kanan 3× (petunjuk: catatan riset di pojok kiri bawah) | Amulet Sesal + `key_akar` + kilas balik |
| VI | Lift Akar | panel lift | `stage2_done` → menuju Stage 3 |

Tiga Penghapus berpatroli setelah intro selesai. Setiap kali Zentra **keluar dari ruangan**, hingga tujuh Penghapus menggantikan gelombang sebelumnya di aula.
Jumlah & jenis: properti peta `initialWaveSize`, `waveSize`, `waveEnemy`. Setiap kunci menyimpan checkpoint (aksi `checkpoint`).
`Stage2MapIntegrityTest` memastikan urutan kunci tidak bisa dilompati dan tiap ruangan bisa ditinggalkan.

### Peta Stage 1: Kota Kepompong (W3)
`assets/maps/kota_kepompong.tmx` (80×44 tile) dibuat oleh `tools/generate_stage1_assets.py` dan boleh diedit di Tiled.
Pratinjau: `docs/preview_kota_kepompong.png`. Alur: kepompong Z-02 → pistol di pos ronda → rumah No. 17 →
pindai radio (flag `scanned_radio`) → rak bergeser → ruang rahasia (TV, catatan) → flag `tv_watched` → puing di ujung gang terbuka.
`Stage1MapIntegrityTest` memastikan alur ini tidak buntu.

Jenis objek baru di layer `entities` (properti `kind`):

| kind | Properti | Dipakai oleh |
|---|---|---|
| `weapon` | `weaponId` (pistol), `ammo`, `reserve` | WeaponSystem |
| `dummy` | `hp` | Boneka latihan sementara |
| `warp` | `target` (nama objek tujuan), `label`, `facing` | Pintu luar ↔ dalam |
| `marker` | `facing` | Tujuan warp |
| `barrier` | `openFlag`, `sprite`, `openSprite` | Rak rahasia, puing gang |
| `inspect` | `dialogueId`, `label`, `setFlag`, `requiresFlag` | TV, catatan, foto (isi dialog: Carlos) |
| `enemy` | `enemyId` | **Penanda** untuk Enemy (Insan) |
| `hiding` | – | **Penanda** untuk HidingSpot |
| `checkpoint` | `id` | **Penanda** untuk checkpoint (Setiawan) |
| `exit` | `nextMap`, `label` | **Penanda** pindah ke Stage 2 (Setiawan, W4) |
| `warp` (W4) | + `requiresFlag`, `lockedText`, `lockedLabel`, `trigger` | Pintu terkunci & `trigger=wave` (gelombang musuh) |
| `inspect` (W4) | + `doneFlag`, `doneText` | Teka-teki yang sudah selesai tidak diulang |
| `puzzle` | `answer`, `solvedFlag`, `dialogueId`, `title`, `sprite`, `openSprite`, `doneText` | Kotak berlambang panah (PuzzleBox) |
| `spawn` | – | Titik muncul gelombang musuh |

### Menambah konten tanpa menyentuh Java
- **Dialog baru**: tambahkan di `assets/data/dialogues.json`.
- **NPC baru**: tambahkan ke `characters.json` + objek `kind=npc` di layer `entities` di Tiled.
- **Benda memori baru**: tambahkan ke `memories.json` + objek `kind=memory` di Tiled.
- Jalankan `./gradlew core:test`. `StoryDataIntegrityTest` akan menangkap salah ketik pada id, nama pembicara, dan aksi.

---

## Alur Git

```
main               ← selalu bisa dijalankan; hanya lewat Pull Request
 ├─ feat/iqbal-world
 ├─ feat/carlos-dialogue
 ├─ feat/insan-memory
 └─ feat/setiawan-ui
```
1. `git pull origin main` sebelum mulai kerja.
2. Kerjakan di branch masing-masing, commit kecil-kecil: `feat(ui): tambah JournalUI`, `fix(collision): ...`.
3. Jalankan `./gradlew core:test` sebelum push.
4. Buka Pull Request ke `main`, minimal satu anggota lain me-review.
