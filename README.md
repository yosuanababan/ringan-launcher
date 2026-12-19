# Ringan Launcher

Launcher Android minimalis ala Niagara Launcher — dibangun sendiri, ringan, tanpa iklan, tanpa izin.

## Fitur (v1.0)

- Daftar aplikasi vertikal alfabetis dengan header huruf.
- Indeks A-Z di tepi kanan: tap atau geser untuk lompat ke huruf.
- Kolom favorit di sisi kanan (maksimal 6): tap untuk buka, tahan lama untuk menu.
- Tahan lama aplikasi: Buka, Info aplikasi, Tambah/Hapus favorit.
- Tanpa izin (tidak ada `INTERNET`, tidak ada akses lokasi/kontak), tanpa iklan, tanpa tracker.
- Mode tema gelap transparan di atas wallpaper.

## Build

Butuh JDK 17, Android SDK platform 35, Build-Tools 35.0.0, Gradle 8.9+.

```sh
gradle assembleDebug
# hasil: app/build/outputs/apk/debug/app-debug.apk
```

Build release (ditandatangani debug key, untuk pemakaian pribadi):

```sh
gradle assembleRelease
# hasil: app/build/outputs/apk/release/app-release.apk
```

## Pasang

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Jadikan launcher default: tekan tombol **Home** → pilih **Ringan Launcher** → **Always**.
Atau: Setelan → Aplikasi → Aplikasi default → Aplikasi Beranda → Ringan Launcher.

## Roadmap

- Pencarian aplikasi dengan mengetik.
- Popup widget (widget muncul di daftar seperti Niagara).
- Sembunyikan aplikasi.
- Dukung remote/TV (D-pad).

## Lisensi

MIT
