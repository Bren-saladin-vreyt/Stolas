# Stolas

Photo mode buat Minecraft (Fabric 1.21.11, client-side). Dibikin enak dipake di HP (Zalith + MobileGlues), dan cocok dipasangin sama SvregSky Shader.

Namanya dari Stolas, pangeran berwujud burung hantu di Ars Goetia, ahli astronomi dan bintang-bintang.

## Cara pakai

Buka **panel foto**: tombol **K** (tambahin tombol "K" di layout kontrol Zalith), **Esc → Stolas** (pojok kiri atas), atau `/stolas`.
Panelnya nempel di bawah layar, dunia tetap kelihatan.

- **FOV**: zoom in (angka kecil) / lebar (angka besar). Tangan pemain nggak ikut berubah.
- **Kemiringan**: miringin kamera buat angle sinematik.
- **Jarak / Putar / Tinggi**: kamera orang ketiga bebas, ngorbit di sekitar karakter kamu (otomatis pindah ke orang ketiga). Tombol **Kamera** buat ganti 1 / belakang / depan.
- **Jam**: ganti waktu cuma di layar kamu (pagi, golden hour, malam). Server, mob, dan tanaman tetap pakai jam asli. Shaderpack ikut.
- Halaman **Waktu** (tombol di atas panel): slider jam yang lebih lebar, plus pilihan **Senja** dan **Malam** harian dari shader **Tasogare**. Pilih Senja langsung loncat ke jam senja, pilih Malam langsung ke tengah malam, dan dua-duanya bisa digabung bebas. Di shader lain yang berubah cuma jam dan bentuk bulannya.
- **Suara lubang hitam**: pakai shader **Tasogare**, di malam **Hening** kedengeran raungan jauh yang samar dari arah lubang hitamnya. Arahin crosshair ke sana dan raungannya menguat, buang muka mereda pelan. Volumenya ikut slider suara Ambient/Environment, matiin lewat `/stolas suara`. Suaranya dibuat sendiri (`alat/suara_lubang_hitam.py`).
- **Grid**: garis 3x3 buat komposisi (ikut kefoto, matiin sebelum jepret).
- **Bar**: bar hitam sinematik atas-bawah.
- **HUD**: sembunyiin hotbar dll (kayak F1) tapi bar sinematik tetap ada.

Efek tetap jalan pas panel ditutup: atur → **Tutup** → foto pakai **F2**. Balikin normal: **Reset** atau `/stolas reset` (otomatis juga tiap masuk dunia).

Download: tab **Releases → latest**. Butuh Fabric API.
