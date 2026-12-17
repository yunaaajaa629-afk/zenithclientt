# Zenith Client (Fabric, Minecraft 26.1.2)

ClickGUI client sederhana: kategori, kartu modul, search, keybind per modul,
setting (switch / slider / mode), tema warna, dan config JSON (`config/zenith.json`).

## Build
Butuh **JDK 25** dan internet (untuk unduh Gradle, Loom, Minecraft).

Cara paling aman untuk mendapat Gradle wrapper:
1. `git clone -b 26.1.2 https://github.com/FabricMC/fabric-example-mod.git tmp`
2. Salin `gradlew`, `gradlew.bat`, dan `gradle/wrapper/gradle-wrapper.jar` dari `tmp/` ke folder ini.
3. `./gradlew build`  (Windows: `gradlew.bat build`)

Jar ada di `build/libs/zenith-client-1.0.0.jar` (bukan yang `-sources`).
Taruh di `.minecraft/mods/` bersama **Fabric API**. Uji dulu di dev: `./gradlew runClient`.

## Pakai
- **Right Shift**: buka GUI (bisa diganti di Options > Controls > Zenith Client)
- Klik kiri kartu: nyalakan/matikan modul. Klik kanan: buka setting modul.
- Di panel setting: klik "Keybind" lalu tekan tombol. DEL/Backspace menghapus bind.

## Tambah modul
Buat kelas baru di `dev/zenith/module/modules/`, extends `Module`, lalu daftarkan
di `ModuleManager.init()`. Setting: `add(new BoolSetting(...))`, `NumberSetting`, `ModeSetting`.
