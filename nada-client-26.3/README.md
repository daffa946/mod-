# Nada Client (Fabric 26.3)

Belum pernah di-compile. Build pertama mungkin error; kirim log-nya.

## Build lewat GitHub
1. Buat repo baru, upload semua isi folder ini.
2. Pastikan file `.github/workflows/build.yml` ikut (kalau tidak: Add file > Create new file, ketik path itu, paste isinya).
3. Tab Actions > build > Run workflow. Download artifact `nada-client`, unzip.

## Build di PC
Pasang JDK 25 dan Gradle 9.7.1, lalu `gradle build`. Hasil di `build/libs/`.

## Pakai
- Masukkan jar + Fabric API ke folder `mods`.
- Lagu: taruh `.mp3` di `config/nada/music/`.
- Link MP3 langsung / radio: `config/nada/music/links.txt`, format `Judul | https://...`
  (bukan link YouTube/Spotify).
- Right Shift: menu. K: play/pause. N: next.
