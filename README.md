# THE LAST REMNANT
 
> *Sebelum semuanya terlupakan.*
 
**The Last Remnant** adalah game 2D pixel art bergenre **naratif, puzzle, dan aksi top-down**, dibuat dengan **Java 17+ dan LibGDX 1.14.2**. Game ini bisa dimainkan di desktop maupun di browser.
Final Project mata kuliah **Pemrograman Berorientasi Objek**, oleh **Kelompok 7**.
 
---
 
## Daftar Isi
1. [Inti Game](#1-inti-game)
2. [Cerita & Alur Game](#2-cerita--alur-game)
3. [Fitur](#3-fitur)
4. [Design Pattern](#4-design-pattern)
5. [Konsep OOP](#5-konsep-oop)
6. [Cara Menjalankan](#6-cara-menjalankan)
7. [Kontrol](#7-kontrol)
8. [Struktur Proyek & Tim](#8-struktur-proyek--tim)
 
---
 
## 1. Inti Game
 
Pemain memerankan **Zentra**, kurir di Depok Selatan, yang memegang **The Remnant**, alat yang bisa **membaca jejak memori dari benda**.
Sebuah aplikasi bernama **Brown Teddy** menjanjikan *"Lupakan yang menyakitkan"*. Ternyata yang ikut terhapus bukan cuma rasa sakit, tapi juga orang-orang yang dicintai.
 
Pertanyaan utama game ini:
 
> **Apakah hidup tanpa rasa sakit masih layak disebut hidup, kalau yang hilang adalah bagian dari diri kita sendiri?**
 
Gameplay-nya menggabungkan tiga hal:
- **Eksplorasi & cerita**: bicara dengan warga, memindai benda untuk membuka kilas balik, lalu mengumpulkan catatan di jurnal.
- **Puzzle**: memecahkan teka-teki dari petunjuk tulisan tangan untuk membuka ruangan dan mendapatkan amulet.
- **Aksi**: bertahan dari musuh dengan pisau, linggis, kapak, pistol, dan senapan, lalu melawan boss tiga fase.
 
Pilihan pemain dalam dialog mengubah akhir cerita. Ada **3 ending**.
 
---
 
## 2. Cerita & Alur Game
 
> ⚠️ **Spoiler.** Bagian ini menceritakan alur lengkap sampai ending.
 
### Prolog: Depok Selatan, pukul 16.40
Zentra mendapat paket terakhir tanpa nama pengirim, bertuliskan *"Untuk yang masih ingat."* Alamatnya Gg. Kenanga No. 17, yang tidak ada di peta.
Ia bertanya ke **Bu Sari** di warung, lalu mengantar paket ke **Pak Darto**. Isinya ternyata **The Remnant**.
Zentra memindai tiga benda: **radio tua**, **foto lama**, dan **layangan putus**. Semuanya punya kode berawalan **BT** (Brown Teddy). Dari situ ia tahu Bu Sari pernah menghapus ingatannya tentang suaminya, **Mas Hadi**.
 
Saat Bu Sari melihat fotonya, waktu membeku dan langit retak. Semua warga bicara serempak: *"Kembali tidur, Zentra."* Hanya Bu Sari yang menolak dan berteriak: **"BANGUN."**
Ternyata dunia yang cerah itu hanya mimpi.
 
### Stage 1: Kota Kepompong
Zentra terbangun dari **kepompong Z-02** di kota yang sudah hancur dan dililit akar hitam. Warga lain masih tertidur di dalam kepompong.
Ia mengambil pistol di pos ronda, menghadapi **Boneka**, lalu menemukan ruang rahasia di rumah No. 17.
Di sana ada rekaman TV dari **Pria Bertopeng**. Ia menjelaskan bahwa di bawah kota ada mesin berumur seratus abad bernama **Kalpataru**, yang bisa mengabulkan **satu permintaan**. Sang Exitium ingin memakainya untuk membuat semua orang tidur selamanya, dan kuncinya adalah **tiga amulet**.
Di akhir rekaman, Pria Bertopeng berpesan: *"Kalau kamu bertemu Kruk... bilang aku minta maaf."*
**Amulet 1: Kenang** ditemukan di dalam radio.
 
### Stage 2: Perpustakaan Arsip
Perpustakaan dengan enam pintu bernomor. Tempat ini aman dari Exitium karena Exitium **tidak bisa membaca tulisan tangan**. Di aula, makhluk **Penghapus** berpatroli dan datang bergelombang setiap kali Zentra keluar dari ruangan.
 
| Pintu | Ruangan | Teka-teki | Hadiah |
|---|---|---|---|
| I | Lobi & Katalog | Buka 4 laci katalog sesuai urutan tahun | Kunci perunggu |
| II | Ruang Koran | Susun 4 koran sesuai tanggal | Kunci perak |
| III | Ruang Rekaman | Putar 5 kaset Kruk sesuai tanggal label | Kunci kuningan |
| IV | Arsip Bawah | Pasang 3 sekring sesuai coretan di dinding | Kunci besi + Protokol Darurat |
| V | Ruang Kerja Dr. Zentra Arsana | Kotak berlambang daun, akar, bunga (putar searah jarum jam) | **Amulet 2: Sesal** + kilas balik |
| VI | Lift Akar | Panel lift | Turun ke Stage 3 |
 
Petunjuk di perpustakaan sedikit demi sedikit membuka rahasia: **Proyek EXIT**, yang dipimpin *Dr. Z. Arsana & K.*, ternyata adalah Zentra sendiri dan sahabatnya, **Kruk**. Mereka berdua yang menciptakan Sang Exitium.
 
### Stage 3: Jantung Kalpataru
Di bawah kota, Zentra berhadapan dengan **Sang Exitium**, makhluk dari akar, kabel, dan kapas dengan topeng beruang yang retak. Exitium merasa dirinya *menyembuhkan* kota.
Sebelum bertarung, pemain memilih jawaban yang akan menentukan ending:
 
| Jawaban | Flag |
|---|---|
| "Rasa sakit mereka adalah milik mereka. Bukan milikmu untuk diambil." | `teguh` |
| "...Bisakah mimpimu mengembalikan Kruk?" | `ragu` |
| "Ini salahku, bukan salahmu. Aku yang membuatmu begini." | `maaf` |
 
**Pertarungan boss (3 fase):**
 
| Fase | Perilaku Sang Exitium | Cara menang |
|---|---|---|
| 1. Kenang | Kebal, akar muncul di bawah Zentra | Hancurkan 4 kepompong daya |
| 2. Sesal | Bernyanyi: layar menggelap, Zentra melambat, Boneka berdatangan | Tembak inti yang terbuka saat ia bernyanyi |
| 3. Rindu | Wujud kecil yang mengejar dan memanggil akar | Sorot dengan senter Kruk sampai membeku, lalu tusuk dengan pisau |
 
Saat topeng pecah, wajah **Kruk** terlihat menyatu dengan inti Exitium. Kalau Zentra mati di fase 3, ia kembali ke mimpi pukul 16.40, dan Kruk membangunkannya lagi.
 
**Twist:** Kepompong **Z-01** di sebelah Zentra adalah Zentra yang asli. Tubuhnya sudah menyerah setahun lalu. Zentra yang dimainkan pemain adalah sosok yang Kruk bangun dari sisa ingatannya, tubuhnya dibuat dari daya Kalpataru.
Kruk menyerahkan **Amulet 3: Rindu**. Ketiga amulet menyatu, dan Kalpataru meminta satu permintaan.
 
### Ending
 
| Ending | Permintaan | Pesan |
|---|---|---|
| **A: Bangun** | Bangunkan semua orang dan kembalikan semua ingatan, termasuk yang menyakitkan | *Amor fati*: hidup yang nyata, lengkap dengan rasa sakitnya. Ada adegan tambahan kalau memilih `maaf`. |
| **B: Yang Terlupakan** | Bangunkan semua orang, lalu hapus Zentra dan Kruk dari ingatan dunia | Ingatan bisa dihapus, tapi kebiasaan yang ditinggalkan cinta tetap tersisa. |
| **C: Mimpi Abadi** | Kembali ke hari pertama, selamanya (*hanya muncul kalau memilih `ragu`*) | Kebahagiaan yang sempurna terasa seperti kemenangan, padahal itu kekalahan yang paling sunyi. Setelahnya menu utama berubah menjadi **THE LAST DREAM**. |
 
### Ringkasan Alur
 
```
Menu Utama
  └─ Prolog (mimpi Depok 16.40) ── pindai 3 benda ── "BANGUN"
       └─ Stage 1: Kota Kepompong ── pistol, Boneka, ruang rahasia ── Amulet Kenang
            └─ Stage 2: Perpustakaan Arsip ── 6 pintu, puzzle, gelombang Penghapus ── Amulet Sesal
                 └─ Stage 3: Jantung Kalpataru ── pilihan (teguh/ragu/maaf) ── Boss 3 fase
                      └─ Twist Z-01 ── Amulet Rindu ── Permintaan ke Kalpataru
                           ├─ Ending A: Bangun
                           ├─ Ending B: Yang Terlupakan
                           └─ Ending C: Mimpi Abadi (butuh flag ragu)
```
 
---
 
## 3. Fitur
 
### Cerita & Dialog
- **Dialog bercabang** dari `dialogues.json` (50 dialog), dengan pilihan yang bisa diberi syarat flag (`"if": "ragu"`, `"!flag"`).
- **Efek mengetik** per huruf, jeda di tanda baca, suara "blip" dengan nada berbeda untuk tiap karakter, dan **potret karakter**.
- **Aksi dari dialog**: `flag`, `objective`, `note`, `amulet`, `sfx`, `scene`, `stage`, `checkpoint`, `ending`, dan lain-lain. Cerita bisa diatur lewat data tanpa mengubah kode Java.
- **Objektif** di HUD yang selalu menunjukkan tujuan pemain saat ini.
- **3 ending** dengan layar ending, gambar latar, adegan tambahan bersyarat, dan menu khusus setelah Ending C.
 
### Memori & Jurnal
- **The Remnant**: memindai benda untuk memunculkan **gema memori** (kilas balik suara masa lalu).
- **Jurnal** (J/Tab) berisi gema memori dan catatan, ditandai belum/sudah dibaca, dengan notifikasi di HUD.
- **Amulet**: Kenang, Sesal, Rindu, yang menjadi kunci Kalpataru.
 
### Eksplorasi & Dunia
- **3 peta Tiled (.tmx)**: Kota Kepompong (80×44 tile), Perpustakaan Arsip (136×34), Jantung Kalpataru (30×20), ditambah area prolog.
- **Collision** berbasis tile dan hitbox.
- **Warp/pintu** antar ruangan, termasuk pintu terkunci yang butuh flag atau kunci.
- **Barrier** yang terbuka sesuai cerita (rak rahasia, puing gang), **inspect point** (TV, catatan, foto), dan dekorasi.
- Seluruh isi peta diatur dari properti objek Tiled (`kind=npc/memory/enemy/warp/puzzle/...`).
 
### Puzzle
- **Puzzle urutan** lewat pilihan dialog: laci katalog, koran, kaset, sekring.
- **Kotak berlambang** (`PuzzleBox` + `DialLock`): medali yang diputar searah jarum jam, dimainkan lewat UI khusus.
- Puzzle yang sudah selesai tidak diulang.
 
### Pertarungan
- **5 senjata**: Pisau (selalu ada), Linggis, Kapak, Pistol, Senapan (tembakan menyebar).
- **Inventory**: slot pisau ditambah 2 slot senjata. Senjata bisa diambil, ditukar, dan dibuang. Ada amunisi dan reload.
- **Perlengkapan** di lantai: Rompi (armor), Kotak P3K, peluru pistol, peluru senapan.
- **Darah + armor** dengan tampilan di HUD.
- **Musuh**: Boneka dan Penghapus, dengan perilaku patroli, mengejar, dan menyerang. Penghapus datang **bergelombang**.
- **Boss Sang Exitium** dengan 3 fase, bar HP, akar, kepompong daya, nyanyian yang menggelapkan layar, dan **senter dengan baterai**.
 
### Simpan, Akun & Profil
- **Checkpoint otomatis**: saat stage dimulai, keluar/masuk ruangan, dapat kunci, dan ganti fase boss. Ada juga **simpan manual** (F5).
- **Hidup lagi** dari checkpoint terakhir setelah mati.
- Menu **LANJUTKAN** memakai simpanan paling baru.
- **Akun online (Supabase)**: daftar/masuk, simpanan dikirim ke akun supaya bisa dilanjutkan di perangkat lain. Kalau tidak ada koneksi, game tetap jalan offline.
- **Profil & 3 kostum** (Kurir Kota, Hoodie Malam, Jubah Kalpataru). Kostum ikut berubah di dalam game dan di potret dialog.
 
### Teknis
- **Versi desktop** (LWJGL3) dan **versi web** (TeaVM, bisa di-deploy ke Vercel).
- **Layar penuh** (F11), UI yang menyesuaikan ukuran layar.
- **Unit test** JUnit untuk dialog, cerita, senjata, inventory, musuh, boss, puzzle, jurnal, simpanan, input, dan integritas peta/data.
 
---
 
## 4. Design Pattern
 
Lokasi kode: `core/src/main/java/com/kelompok7/lastremnant/`
 
| # | Pattern | Diterapkan di | Fungsinya |
|---|---|---|---|
| 1 | **State** | `state/GameStateManager`, `GameState`, `ExplorationState`, `DialogueState`, `JournalState`, `PuzzleState` | Mengatur mode permainan dengan tumpukan state |
| 2 | **State (enum)** | `boss/SangExitium.Phase`, `combat/Enemy.Behavior` | Perilaku boss dan musuh berubah sesuai fase atau kondisi |
| 3 | **Command** | `input/InputHandler`, `Command`, `MoveCommand`, `InteractCommand`, `AttackCommand`, `ReloadCommand`, `SwitchWeaponCommand`, `PickupCommand`, `DropCommand` | Tombol diubah menjadi objek perintah |
| 4 | **Observer** | `story/StoryManager` → `StoryListener`; `memory/Journal` → `JournalListener`; `Inventory` → `InventoryListener`; `WeaponSystem` → `WeaponSystemListener`; `Health.Listener`; `boss/BossListener` | Objek lain diberi tahu otomatis saat data berubah |
| 5 | **Template Method** | `combat/Weapon.tryAttack()` → `MeleeWeapon`, `RangedWeapon` → `Knife`, `Crowbar`, `FireAxe`, `Pistol`, `Shotgun` | Alur serangan sama, detailnya berbeda per senjata |
| 6 | **Factory** | `combat/WeaponFactory.create()`, `combat/Attack.melee()/projectile()/spread()`, `dialogue/DialogueAction.parse()` | Membuat objek dari id atau teks |
| 7 | **Facade** | `save/CheckpointFacade` | Satu pintu untuk simpan dan muat game |
| 8 | **Strategy** | `save/SaveStore` → `LocalSaveStore`, `cloud/CloudSaveStore` | Cara menyimpan bisa diganti tanpa mengubah pemanggilnya |
| 9 | **Repository (data-driven)** | `dialogue/DialogueRepository`, `memory/MemoryDatabase`, `story/CharacterDatabase` | Memuat data cerita dari JSON |
| 10 | **Mediator (lewat interface)** | `entity/InteractionContext`, `dialogue/DialogueActionHandler` (diimplementasikan `GameScreen`) | Entity berkomunikasi dengan game tanpa mengenal `GameScreen` secara langsung |
 
### 1. State: `GameStateManager`
**Di mana:** `GameScreen` punya satu `GameStateManager` yang menyimpan **tumpukan** (`push`, `pop`, `set`) berisi `ExplorationState`, `DialogueState`, `JournalState`, dan `PuzzleState`.
**Fungsinya:** Input dan update hanya diteruskan ke state paling atas. Contohnya, saat jurnal dibuka, `JournalState` di-*push* sehingga pemain tidak bisa berjalan. Saat jurnal ditutup, state di-*pop* dan `ExplorationState` lanjut lewat `resume()`. Dengan cara ini `GameScreen` tidak perlu rantai `if (dialogOpen) ... else if (journalOpen) ...`.
 
### 2. State (enum): Boss & Musuh
**Di mana:**
- `SangExitium.Phase`: `DORMANT → KENANG → SESAL → RINDU → DEFEATED`. Tiap konstanta enum punya `enter()`, `update()`, dan `hit()` sendiri.
- `Enemy.Behavior`: `PATROL`, `CHASE`, `ATTACK`. Tiap konstanta punya `act()` sendiri. Perpindahannya ditentukan oleh jarak ke pemain (`detectRadius` dan `loseRadius` dari `Enemy.Profile`).
 
**Fungsinya:** Perilaku tiap fase terpisah rapi. Contohnya, di fase KENANG boss kebal dan memunculkan akar, sedangkan di fase SESAL inti hanya bisa ditembak saat boss bernyanyi. Menambah fase baru cukup dengan menambah satu konstanta enum.
 
### 3. Command: Input
**Di mana:** `InputHandler` memetakan tombol ke objek `Command` (`bindHeld` untuk tombol yang ditahan, `bindPress` untuk tombol yang ditekan sekali). Setiap `Command` punya satu method, `execute(Player)`. Command yang tidak punya data memakai satu instance bersama (`InteractCommand.INSTANCE`, `MoveCommand.UP`, `SwitchWeaponCommand.toSlot(i)`).
**Fungsinya:** Tombol keyboard terpisah dari aksi Player. Kontrol bisa di-*rebind* tanpa mengubah `Player`, satu aksi bisa punya beberapa tombol (W/↑, E/Spasi/Enter), dan input bisa dimatikan sekaligus saat dialog berjalan (`setEnabled(false)`).
 
### 4. Observer: Listener
**Di mana:**
| Subject | Listener | Yang terjadi |
|---|---|---|
| `StoryManager` (flag, objektif) | `Hud` (lewat `StoryListener`) | Teks objektif di HUD langsung berubah |
| `Journal` (entri baru) | `Hud` (lewat `JournalListener`) | Notifikasi dan jumlah entri belum dibaca muncul |
| `Inventory` | `GameScreen` (lewat `InventoryListener`) | Tampilan slot senjata diperbarui |
| `WeaponSystem` | `GameScreen` (lewat `WeaponSystemListener`) | Efek tembakan, suara, dan toast |
| `Health` | `GameScreen` (lewat `Health.Listener`) | Efek terkena serangan, lalu respawn kalau mati |
| `SangExitium` | `GameScreen` (lewat `BossListener`) | Pergantian fase, memunculkan akar dan minion, layar gelap saat bernyanyi, petunjuk |
 
**Fungsinya:** Logika game tidak perlu tahu soal UI. `StoryManager` cukup memanggil `setObjective()`, dan siapa pun yang mendengarkan akan memperbarui dirinya sendiri. Kelas logika juga jadi bisa diuji dengan unit test tanpa layar.
 
### 5. Template Method: Senjata
**Di mana:** `Weapon.tryAttack()` bersifat `final` dan selalu menjalankan urutan yang sama:
`cek isReady()` → `consumeForAttack()` → `set cooldown` → `createAttack()`.
Langkah-langkah yang bisa diubah (*hook*) diisi oleh subclass:
- `MeleeWeapon` mengisi `createAttack()` dengan area sabetan di depan pemain. Turunannya: `Knife`, `Crowbar`, `FireAxe`.
- `RangedWeapon` mengisi `canFire()` dan `consumeForAttack()` dengan pengecekan peluru dan reload. Turunannya: `Pistol`, `Shotgun` (tembakan menyebar).
 
**Fungsinya:** Aturan cooldown dan urutan serangan hanya ditulis sekali. Senjata baru cukup mengisi bagian yang berbeda.
 
### 6. Factory
**Di mana:**
- `WeaponFactory.create(weaponId, ammo, reserve)` membuat senjata dari id di peta Tiled (`weaponId=pistol`) dan dari data simpanan.
- `Attack.melee()`, `Attack.projectile()`, `Attack.spread()` membuat objek serangan sesuai jenisnya.
- `DialogueAction.parse("objective:...")` mengubah teks dari JSON menjadi objek aksi.
 
**Fungsinya:** Pemanggil cukup memberikan id. Detail konstruktor dan validasi amunisi terkumpul di satu tempat.
 
### 7. Facade: Checkpoint
**Di mana:** `CheckpointFacade` menyembunyikan banyak sistem (`SaveStore`, `StoryManager`, `MemoryDevice`, `Journal`, `Player`, `WeaponSystem`) di balik method sederhana: `autoSaveStageStart()`, `saveForNextStage()`, `manualSave()`, `saveCheckpoint()`, `loadRespawnPoint()`.
**Fungsinya:** `GameScreen` tidak perlu tahu cara mengumpulkan flag, jurnal, posisi, darah, dan senjata ke dalam `SaveData`. Cukup memanggil `checkpoint.saveCheckpoint(map)`.
 
### 8. Strategy: Tempat Simpan
**Di mana:** Interface `SaveStore` punya dua implementasi:
- `LocalSaveStore`: file JSON di folder `saves/` (di browser memakai storage browser).
- `CloudSaveStore`: membungkus `LocalSaveStore`, lalu mengirim salinannya ke akun Supabase.
 
**Fungsinya:** `CheckpointFacade` tidak peduli simpanan masuk ke laptop atau ke akun online. Saat pemain login, tempat simpannya tinggal diganti. Kalau upload gagal, simpanan lokal tetap aman.
 
### 9. Repository (data-driven)
**Di mana:** `DialogueRepository.fromJson()`, `MemoryDatabase`, dan `CharacterDatabase` memuat `dialogues.json`, `memories.json`, dan `characters.json`. Ending dimuat dari `endings.json`.
**Fungsinya:** Penulis naskah bisa menambah dialog, NPC, atau benda memori **tanpa menyentuh Java**. Kesalahan id ditangkap oleh `StoryDataIntegrityTest`.
 
### 10. Mediator (lewat interface)
**Di mana:** `GameScreen` mengimplementasikan `InteractionContext` dan `DialogueActionHandler`. Entity seperti `NPC`, `MemoryObject`, `Warp`, `PuzzleBox`, dan `InspectPoint` hanya memanggil `ctx.startDialogue()`, `ctx.teleportPlayer()`, atau `ctx.openPuzzle()`.
**Fungsinya:** Entity tidak bergantung langsung pada `GameScreen`, sehingga mudah diuji dan dipakai ulang. Semua koordinasi antar sistem (dialog, perpindahan stage, ending) berpusat di satu tempat.
 
---
 
## 5. Konsep OOP
 
| Konsep | Contoh | Penjelasan |
|---|---|---|
| **Abstraction** | `Entity` (abstract), `Weapon` (abstract), `GameState`, `Interactable`, `Damageable`, `Command`, `SaveStore` | Kontrak tanpa detail implementasi |
| **Inheritance** | `Player`, `NPC`, `Enemy`, `SangExitium`, `MemoryObject`, `Projectile`, `Warp`, `Barrier`, `PuzzleBox` → `Entity`; `Weapon` → `MeleeWeapon`/`RangedWeapon` → senjata konkret | Mewarisi posisi, hitbox, update, dan render |
| **Encapsulation** | `StoryManager`, `Journal`, `MemoryDevice`, `Inventory`, `Health`, `RangedWeapon` | Data hanya berubah lewat method publik yang memvalidasi input |
| **Polymorphism** | `GameScreen` memanggil `update()`/`render()` untuk semua `Entity`; serangan mengenai semua `Damageable`; interaksi lewat `Interactable.interact()` | Satu panggilan, perilaku berbeda tanpa `instanceof` |
 
```
LastRemnantGame (Game)
 ├─ MainMenu / AccountScreen / ProfileScreen / EndingScreen
 └─ GameScreen (InteractionContext, DialogueActionHandler, *Listener)
     ├─ GameStateManager ── Exploration | Dialogue | Journal | Puzzle
     ├─ World (peta Tiled) ── CollisionSystem
     ├─ Entity[] ── Player | NPC | Enemy | SangExitium | MemoryObject | Warp | ...
     ├─ InputHandler ── Command
     ├─ WeaponSystem ── Inventory ── Weapon (WeaponFactory)
     ├─ StoryManager ──(observer)──► Hud
     ├─ MemoryDevice ── Journal ──(observer)──► Hud
     ├─ CheckpointFacade ── SaveStore (Local | Cloud)
     └─ UI: Hud, DialogueUI, JournalUI, PuzzleUI, WeaponHud, BossBar
```
 
---
 
## 6. Cara Menjalankan
 
Butuh **JDK 17 atau lebih baru**. Gradle tidak perlu di-install karena wrapper sudah disertakan.
 
```bash
# Windows
gradlew.bat lwjgl3:run
 
# macOS / Linux
./gradlew lwjgl3:run
 
# langsung ke stage tertentu
./gradlew lwjgl3:run "-Pmap=maps/kota_kepompong.tmx"
./gradlew lwjgl3:run "-Pmap=maps/perpustakaan_arsip.tmx"
 
# unit test
./gradlew core:test
 
# buat file .jar
./gradlew lwjgl3:jar      # -> lwjgl3/build/libs/
```
 
**Versi web:**
```bash
./gradlew teavm:gdx_teavm_web_js_run              # tes di http://localhost:8080
./gradlew teavm:gdx_teavm_web_js_release_build    # hasil: teavm/build/dist/js/release
vercel deploy teavm/build/dist/js/release --prod
```
 
Akun online bersifat opsional. Panduannya ada di [`docs/SUPABASE_SETUP.md`](docs/SUPABASE_SETUP.md).
 
---
 
## 7. Kontrol
 
| Tombol | Aksi |
|---|---|
| W A S D / Panah | Berjalan |
| E / Spasi / Enter | Bicara, periksa, lanjut dialog |
| W/S lalu E, 1–4, atau klik | Pilih jawaban dialog |
| J / Tab | Buka/tutup jurnal |
| K | Serang |
| R | Isi ulang peluru |
| Q / X / Z / roda mouse / 1–3 | Ganti senjata |
| E / F | Ambil senjata atau perlengkapan |
| G | Buang senjata (pisau tidak bisa dibuang) |
| L (tahan) | Senter Kruk (fase 3 boss) |
| F5 | Simpan manual |
| Esc | Kembali ke menu / tutup panel |
| F11 | Layar penuh |
 
---
 
## 8. Struktur Proyek & Tim
 
```
assets/
  data/         dialogues.json, characters.json, memories.json, endings.json
  maps/         peta Tiled (.tmx) dan tileset
  sprites/ portraits/ backgrounds/ ui/ fonts/ sfx/
core/           logika game + unit test
lwjgl3/         launcher desktop
teavm/          launcher web
tools/          skrip Python pembuat aset
docs/           panduan & pratinjau peta
```
 
| Anggota | Tanggung jawab |
|---|---|
| **Iqbal** | Core gameplay, world, collision, input, senjata |
| **Carlos** | Dialog, cerita, NPC, aset & naskah |
| **Insan** | Puzzle, memori, jurnal, quest, musuh |
| **Setiawan** | UI, alur layar, state, save/checkpoint |
 
---
 
<p align="center"><i>"Sakit. Tapi punya saya."</i></p>
 
