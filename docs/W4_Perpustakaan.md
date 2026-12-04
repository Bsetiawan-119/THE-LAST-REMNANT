# W4 · Stage 2: Perpustakaan Arsip

Status: siap review · Cek dulu: `./gradlew core:test` · Coba langsung: `./gradlew lwjgl3:run "-Pmap=maps/perpustakaan_arsip.tmx"`

## Alur
1. Stage 1: Zentra menonton rekaman TV di ruang rahasia. Setelah dialog TV selesai, game **langsung pindah ke perpustakaan**
   (aksi dialog baru `stage:maps/perpustakaan_arsip.tmx` di node terakhir `s1_tv_rekaman`).
2. Banner "STAGE 2 · Perpustakaan Arsip Kota" muncul, lalu dialog `s2_masuk`. Zentra memastikan: *"Ini... perpustakaan?"*
3. Aula (hub) punya 6 pintu bernomor. Tekan **E** di depan pintu untuk masuk. Pintu II–VI terkunci sampai kuncinya didapat.
4. Tiga Penghapus berpatroli setelah intro. Setiap kali Zentra **keluar dari ruangan**, hingga tujuh Penghapus menggantikan gelombang sebelumnya di aula.
5. Setiap kunci menyimpan checkpoint. Kalau Zentra tumbang, ia kembali ke titik itu, bukan ke awal stage.

| Pintu | Ruangan | Teka-teki | Petunjuk | Hadiah |
|---|---|---|---|---|
| I | Lobi & Katalog | urutkan 4 laci | catatan pustakawan di meja | Kunci Perunggu |
| II | Ruang Koran | susun 4 koran | tanggal di 4 koran di meja | Kunci Perak |
| III | Ruang Rekaman | putar 5 kaset Kruk | label kaset di rak | Kunci Kuningan |
| IV | Arsip Bawah | pasang 3 sekring | coretan dinding: "darah, api lilin, langit malam" | Kunci Besi + map Protokol Darurat |
| V | Ruang Kerja Dr. Zentra Arsana | **kotak berlambang panah** | catatan riset di **pojok kiri bawah** | Amulet Sesal + kartu akses Lift Akar + kilas balik (twist 2 & 3) |
| VI | Lift Akar | panel lift | – | flag `stage2_done`, tujuan: Stage 3 |

### Kotak berlambang (Ruang Kerja)
- Tiga lubang di tutup kotak sudah terisi **medali bergambar**: daun (Kenang), akar (Sesal), bunga (Rindu).
  Tanda panah merah di tepi medali menunjukkan arahnya; semuanya mulai di **atas**.
- Setiap klik / E memutar medali 90° **searah jarum jam** dengan animasi (`Actions.rotateTo`).
- Jawaban: **kiri 1×, tengah 3×, kanan 3×**, jadi posisi akhirnya → ← ←. Ditulis di Tiled sebagai `answer=1,3,3`.
- Kontrol: **A/D** pilih lambang, **E** putar, **1–3** putar langsung, klik mouse juga bisa, **R** atau tombol **ULANG** = semua lambang kembali ke atas, **Esc** tutup.
- Setiap kali kotak dibuka lagi, panah kembali ke atas. Status terbuka disimpan sebagai flag `kotak_r5_terbuka`.

## File baru
| Folder | File | Isi |
|---|---|---|
| `tools/` | `generate_stage2_assets.py` | generator semua aset & peta Stage 2 (Python 3 + Pillow) |
| `assets/maps/` | `perpustakaan_arsip.tmx`, `perpus_tiles.png` | peta 136×34 tile + tileset horor 131 tile |
| `assets/sprites/` | `penghapus.png` | musuh kertas tanpa wajah, 16×24, 4 arah × 4 frame |
| `assets/sprites/` | `puzzle_box.png`, `puzzle_box_open.png` | kotak di meja (tertutup/terbuka) |
| `assets/ui/` | `puzzle_panel.png`, `puzzle_emblem_kenang.png`, `puzzle_emblem_sesal.png`, `puzzle_emblem_rindu.png`, `puzzle_dial_sel.png` | layar teka-teki: tutup kotak, 3 medali yang berputar, cincin sorot |
| `assets/sfx/` | `dial.wav`, `unlock.wav`, `rustle.wav` | putar lambang, kotak terbuka, Penghapus muncul |
| `core/.../puzzle/` | `DialLock.java`, `PuzzleBox.java` | logika kunci panah + objek kotak di dunia |
| `core/.../state/` | `PuzzleState.java` | state overlay teka-teki (pola STATE) |
| `core/.../ui/` | `PuzzleUI.java` | tampilan kotak (Scene2D) |
| `core/src/test/.../puzzle/` | `DialLockTest.java` | test logika kotak |
| `core/src/test/.../world/` | `LibraryObjectsTest.java`, `Stage2MapIntegrityTest.java` | test pintu terkunci, kotak, dan alur 6 ruangan |
| `docs/` | `preview_perpustakaan_arsip.png`, `perpustakaan/*.png`, `W4_Perpustakaan.md` | pratinjau & catatan ini |

## File yang diubah
| File | Perubahan |
|---|---|
| `screens/GameScreen.java` | objek `puzzle` & `spawn`, gelombang musuh saat intro selesai dan saat keluar ruangan, aksi `stage` & `checkpoint`, intro stage dari properti peta, kamera dikunci ke ruangan, perbaikan HUD tujuan setelah respawn |
| `world/Warp.java` | `requiresFlag`, `lockedText`, `lockedLabel`, `trigger` (konstruktor lama tetap ada) |
| `world/InspectPoint.java` | `doneFlag`, `doneText` (teka-teki yang sudah selesai tidak diulang) |
| `world/World.java` | `getProperty()` untuk properti peta |
| `entity/InteractionContext.java` | default `openPuzzle()`, `onWarpTrigger()` |
| `save/CheckpointFacade.java` | `saveCheckpoint()` |
| `state/DialogueState.java` | tombol 5 untuk pilihan ke-5 (kaset) |
| `assets/GameAssets.java` | daftar sprite/UI/SFX baru (dan duplikat `"zentra"` dihapus) |
| `util/Constants.java` | `STAGE2_MAP`, `WAVE_SIZE`, `WAVE_MIN_DISTANCE` |
| `assets/data/dialogues.json` | 25 dialog `s2_*`, node akhir TV diganti |
| `assets/data/memories.json` | 7 catatan jurnal baru |
| `assets/data/characters.json` | pembicara `exitium` (Sang Exitium) |
| `data/StoryDataIntegrityTest.java` | aksi `stage` & `checkpoint` dikenali |

## Belum (sengaja dipangkas, sesuai "versi minimum")
- Senter yang membekukan Penghapus, Kutu Arsip, mini-boss Penjaga Arsip, gelombang di dalam lift.
  Untuk sekarang Penghapus memakai AI `Enemy` yang sama dengan Boneka.
- Peta Stage 3 (`Jantung Kalpataru`). Untuk menyambungkannya, tambahkan aksi `stage:maps/jantung_kalpataru.tmx` di node terakhir `s2_r6_lift`.
- Tanggal, tahun, dan warna di teka-teki I–IV adalah isian sementara yang konsisten dengan naskah. Carlos boleh mengganti di JSON.
