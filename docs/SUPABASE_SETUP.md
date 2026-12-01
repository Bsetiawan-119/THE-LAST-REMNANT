# Simpan progres ke akun (Supabase) — langkah demi langkah

Tujuan: main di laptop A sampai checkpoint, tutup game, lalu buka di laptop B, **masuk dengan email yang sama**, pilih **LANJUTKAN**.

Tanpa langkah ini game tetap jalan normal (mode offline, simpanan hanya di laptop itu).

---

## 1. Buat akun & proyek Supabase (gratis)

1. Buka **https://supabase.com** → klik **Start your project** → daftar (bisa pakai akun GitHub atau email).
2. Klik **New project**.
   - **Name**: `the-last-remnant`
   - **Database Password**: buat kata sandi apa saja, simpan (tidak dipakai di game).
   - **Region**: pilih **Southeast Asia (Singapore)** supaya cepat dari Indonesia.
   - Klik **Create new project**, tunggu ±2 menit sampai selesai.

## 2. Buat tabel penyimpanan

1. Di menu kiri pilih **SQL Editor** → **New query**.
2. Tempel SQL di bawah ini persis, lalu klik **Run** (atau Ctrl+Enter). Harus muncul *Success. No rows returned*.

```sql
create table if not exists public.saves (
  user_id   uuid   not null default auth.uid() references auth.users (id) on delete cascade,
  slot      text   not null,
  data      text   not null,
  saved_at  bigint not null,
  updated_at timestamptz not null default now(),
  primary key (user_id, slot)
);

alter table public.saves enable row level security;

create policy "baca simpanan sendiri"  on public.saves for select using (auth.uid() = user_id);
create policy "tambah simpanan sendiri" on public.saves for insert with check (auth.uid() = user_id);
create policy "ubah simpanan sendiri"  on public.saves for update using (auth.uid() = user_id) with check (auth.uid() = user_id);
create policy "hapus simpanan sendiri" on public.saves for delete using (auth.uid() = user_id);
```

> *Row Level Security* (RLS) memastikan setiap akun hanya bisa membaca & menulis simpanannya sendiri.

3. Cek: menu kiri **Table Editor** → harus ada tabel **saves** (masih kosong).

## 3. Atur login email

1. Menu kiri **Authentication** → **Sign In / Providers** (di versi lama: **Providers**) → pastikan **Email** aktif (**Enabled**).
2. Supaya tidak perlu klik link konfirmasi di email saat daftar (lebih mudah untuk demo/tugas):
   matikan **Confirm email** lalu **Save**.
   - Kalau dibiarkan aktif: setelah tekan **DAFTAR** di game, buka email, klik link konfirmasi, lalu tekan **MASUK**.

## 4. Ambil URL & kunci proyek

1. Menu kiri **Project Settings** (ikon gerigi) → **Data API** / **API**.
2. Salin dua nilai:
   - **Project URL** → contoh `https://abcdxyzabcdxyz.supabase.co`
   - **anon public** key (di bagian *Project API keys*, kadang disebut **Publishable key** / `anon`) → teks panjang diawali `eyJ...` atau `sb_publishable_...`
   - **Jangan** pakai kunci `service_role` / *secret*.

## 5. Tempel ke game

Buka `assets/data/supabase.json` lalu ganti isinya:

```json
{
  "url": "https://abcdxyzabcdxyz.supabase.co",
  "anonKey": "eyJhbGciOi....(kunci anon public kamu)"
}
```

Simpan, lalu jalankan game lagi.

> Kunci *anon public* memang boleh ada di dalam game (aman karena RLS di langkah 2).
> Yang **tidak boleh** dibagikan hanya kunci `service_role`.

## 6. Coba

1. Jalankan game → menu utama → **AKUN**.
2. Isi email & kata sandi (min. 6 karakter) → **DAFTAR** (pertama kali) atau **MASUK**.
3. Kembali ke menu, main sampai muncul toast **Checkpoint tersimpan** / tekan **F5**.
   Di pojok kiri bawah menu tertulis status, mis. `Akun: kamu@email.com | Tersimpan ke akun ...`.
4. Cek di Supabase: **Table Editor → saves** → ada baris `AUTO` (dan `MANUAL` kalau pernah F5).
5. Di laptop lain: salin folder game yang **sama** (termasuk `assets/data/supabase.json`), jalankan,
   **AKUN → MASUK** dengan email yang sama → kembali ke menu → **LANJUTKAN**.

## Cara kerja singkat

| Kejadian | Yang terjadi |
|---|---|
| Checkpoint / F5 | Simpan ke laptop (`saves/<id-akun>/`) lalu dikirim ke tabel `saves` |
| Masuk akun / buka menu | Simpanan dari akun diunduh; yang **lebih baru** dipakai |
| Pertama kali masuk & laptop sudah punya progres offline | Progres offline dipindahkan ke akun |
| Internet mati | Tetap tersimpan di laptop; menu menampilkan "Tersimpan di laptop saja" |
| MULAI BARU (konfirmasi 2x) | Simpanan di laptop & di akun dihapus |
| Login berikutnya | Otomatis (sesi tersimpan di `saves/session.json`, folder ini di-*ignore* Git) |

## Masalah umum

| Pesan di game | Solusi |
|---|---|
| *Mode offline (Supabase belum diatur)* | `supabase.json` masih berisi `ISI_...` atau URL tidak diawali `https://` |
| *Tabel 'saves' belum dibuat di Supabase* | Ulangi langkah 2 |
| *Email belum dikonfirmasi* | Klik link di email, atau matikan **Confirm email** (langkah 3) |
| *Email atau kata sandi salah* | Cek ketikan; atau **DAFTAR** dulu kalau belum punya akun |
| *Tidak bisa terhubung ke server* | Cek internet / proyek Supabase sedang *paused* (proyek gratis di-*pause* setelah 1 minggu tidak dipakai → buka dashboard, klik **Restore**) |
