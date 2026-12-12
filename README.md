# DOTC — Defense of the Castle

DOTC adalah game tower-defense/survival desktop berbasis Java, libGDX, dan LWJGL3. Project ini awalnya dibuat sebagai riset mahasiswa untuk mengeksplorasi **Genetic Algorithm (GA)** sebagai mekanisme adaptive difficulty: musuh di survival mode berevolusi berdasarkan performa musuh generasi sebelumnya.

## Menjalankan game

Syarat: JDK 8+; JDK 17 juga berhasil dipakai untuk build dan run.

```bash
./gradlew desktop:run
```

Di Linux/macOS, jika wrapper belum executable:

```bash
chmod +x gradlew
./gradlew desktop:run
```

## Build dan test

```bash
./gradlew build
```

Perintah itu menjalankan compile dan unit test. Test utama mencakup:

- validasi range dan immutable state `EnemyGenome`
- seleksi GA saat total fitness nol
- crossover positional
- mutation dalam batas gen
- validasi metadata sprite hasil cropping terhadap dimensi file PNG aktual

## Membuat distribusi

Distribusi umum/cross-platform:

```bash
./gradlew desktop:dist
```

Distribusi ringan per platform:

```bash
./gradlew desktop:distLinuxX64
./gradlew desktop:distWindowsX64
```

Output ada di `desktop/build/libs/`.

Distribusi cross-platform lebih besar karena membawa native library Windows, Linux, dan macOS sekaligus. Untuk release nyata, pakai artifact per platform; jangan memaksakan satu fat jar untuk semua OS.

## Struktur penting

```text
core/src/main/java/com/mygdx/game/
├── MyGdxGame.java          # root game, shared resources, sprite metadata
├── StageCatalog.java       # definisi stage/wave yang sebelumnya memenuhi GameScreen
├── Stages.java             # aggregate wave dan helper DNA awal
├── WaveEnemy.java          # spawn scheduling satu wave
├── ga/
│   ├── EnemyGenome.java    # genome immutable dan tervalidasi
│   ├── EnemyKind.java      # Orc/Ogre/Goblin
│   └── GeneticAlgorithm.java
├── screen/GameScreen.java  # gameplay loop, input, collision, spell, survival round
├── sprites/                # Hero, Enemy, Orc, Ogre, Goblin, SpriteAnimation
├── spell/                  # Fireball, Freeze, Arrows
└── util/DataHandling.java  # save file robust di ~/.dotc
```

## Cara kerja GA survival mode

Genome musuh berisi lima gen positional:

```text
[maxHP, speed, damage, physicalResistance, magicalResistance]
```

Setiap enemy menghitung fitness saat mati:

```text
fitness = (2150 - posisiX) / 2 + 10 * damageKeCastle
```

Artinya musuh yang berhasil maju jauh dan/atau menyerang castle mendapat fitness lebih tinggi. Pada round survival berikutnya:

1. genome enemy round sebelumnya dikumpulkan
2. dua parent dipilih dengan roulette-wheel selection
3. parent dipilih ulang bila sama
4. child dibuat dengan uniform crossover per posisi gen
5. mutation mengalikan 1–2 gen dengan faktor acak sekitar 0.8–1.2
6. semua gen di-clamp ke batas minimum/maksimum
7. tipe enemy diwarisi atau 5% diganti acak

Implementasi GA sekarang murni/testable di `ga/GeneticAlgorithm.java`, bukan tersebar di `GameScreen`.

## Save data

Save data tidak lagi ditulis ke folder asset/package. Lokasi runtime sekarang:

```text
~/.dotc/dataHighscore.txt
~/.dotc/dataUpgrade.txt
```

Jika ada save legacy di `assets/data_save/`, file itu dimigrasikan sekali ke `~/.dotc`. Penulisan save dilakukan melalui file temporary lalu atomic move agar tidak mudah corrupt.

## Dokumentasi overhaul

Penjelasan lengkap before/after, bug yang diperbaiki, pola lama vs pola yang benar, dan batas optimasi ada di:

```text
docs/OVERHAUL.md
```

Versi PDF final yang lebih visual untuk dibagikan ada di:

```text
docs/DOTC-Overhaul-Final-Report.pdf
```
