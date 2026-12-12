# DOTC Overhaul — Before/After dan Penjelasan Teknis

![DOTC gameplay before vs after](assets/before-after-gameplay.jpg)

Dokumen ini merangkum apa yang dulu dilakukan codebase lama, apa yang salah, apa yang diperbaiki, dan pola yang sebaiknya dipakai ke depannya.

## Ringkasan hasil

Gameplay tetap sama: hero archer menjaga castle, musuh datang dari kanan dalam empat lane, spell tetap fireball/freeze/arrows, dan survival mode tetap memakai Genetic Algorithm. Perubahan difokuskan pada correctness, resource usage, testability, packaging, dan maintainability.

| Metrik | Before | After | Perubahan |
|---|---:|---:|---:|
| Asset payload | 31,848,489 bytes / 119 files | 5,337,598 bytes / 87 files | **5.97x lebih kecil** |
| Estimasi memory sprite sheet RGBA | 142,483,764 bytes | 54,851,032 bytes | **2.60x lebih kecil** |
| RSS survival mode di VM test | 559,340 KiB | 380,740 KiB | **1.47x lebih kecil** |
| PSS survival mode di VM test | 489,811 KiB | 311,756 KiB | **1.57x lebih kecil** |
| Cross-platform fat jar* | 46,413,579 bytes | 20,419,932 bytes | **2.27x lebih kecil** |
| Linux x64 jar* | 37,397,784 bytes | 11,404,137 bytes | **3.28x lebih kecil** |

\* Baseline `desktop:dist` original sebenarnya rusak karena dependency hardcoded `path/to/lwjgl-openal-3.3.1-natives-linux.jar`. Untuk perbandingan jar yang fair, baseline diukur setelah hanya menghapus baris path lokal yang tidak ada itu; asset dan code baseline tetap original.

Runtime diukur di VM Linux x64 tanpa GPU. Angka memory berguna sebagai perbandingan relatif, tetapi CPU di VM ini tidak representatif karena OpenGL berjalan lewat software rasterizer llvmpipe.

## Kenapa tidak kuklaim “10x lebih ringan”

Asset payload memang hampir 6x lebih kecil dan sprite texture memory 2.6x lebih kecil. Tetapi total program tidak bisa menjadi 10x lebih ringan hanya dengan memperbaiki game code karena ada fixed cost besar:

- JVM itu sendiri
- LWJGL/GLFW/OpenGL/native windowing
- OpenAL/audio backend
- libGDX dan Java class library
- driver/software rendering di VM

Ini contoh nyata **Amdahl's Law**: kalau asset hanya 60–70% total artifact, mengompres asset sampai nol pun tetap tidak membuat total turun 10x. Satu-satunya cara mendekati 10x adalah mengorbankan kualitas atau fitur secara signifikan, misalnya memotong musik menjadi loop pendek, menurunkan resolusi sprite, mengubah audio ke bitrate sangat rendah, atau menghapus cross-platform/native dependency. Itu bertentangan dengan syarat “semua masih tetap bagus dan benar”.

Jadi keputusan yang benar adalah: **optimasi besar tanpa merusak pengalaman**, lalu melaporkan angka yang jujur.

# Bagian yang sebenarnya sudah bagus di codebase lama

Untuk project mahasiswa yang dibuat dari nol, ada beberapa hal yang patut diapresiasi:

1. **Game loop lengkap.** Ada loading, menu, upgrade, stage selection, gameplay, pause, success, failed, dan persistence.
2. **Riset GA benar-benar terintegrasi.** Bukan sekadar demo GA terpisah; enemy generation berikutnya dipengaruhi performa enemy sebelumnya.
3. **Enemy behavior bervariasi.** Orc baseline, Ogre regen, Goblin bonus speed saat HP rendah, serta physical/magical resistance.
4. **Asset animation cukup banyak.** Running/attacking/dying/idling untuk beberapa enemy dan magic variant.
5. **Eksperimen difficulty adaptation menarik.** Fitness berdasarkan jarak maju dan damage ke castle adalah baseline yang masuk akal untuk prototype.

Masalahnya bukan idenya. Masalahnya adalah implementasi cepat yang belum dipagari correctness, ownership resource, dan arsitektur.

# Bug correctness penting yang diperbaiki

## 1. Inheritance enemy salah secara konsep

Dulu:

```java
class Enemy extends Hero
class Ogre extends Orc
class Goblin extends Orc
```

Ini reuse-by-inheritance yang salah. Enemy bukan Hero. Ogre dan Goblin juga bukan Orc; mereka hanya kebetulan punya struktur animasi mirip.

Akibatnya:

- `Enemy` mewarisi field/method hero yang tidak relevan
- constructor `Enemy` memanggil logic hero
- `Ogre`/`Goblin` mewarisi animasi Orc dan sempat salah assign `orcIdlingAnimation`
- perubahan di Orc bisa merusak enemy lain

Sekarang:

```java
abstract class Enemy
class Orc extends Enemy
class Ogre extends Enemy
class Goblin extends Enemy
```

Pelajaran: gunakan inheritance untuk hubungan **is-a** yang benar. Kalau hanya ingin reuse rendering, taruh logic shared di helper/composition seperti `SpriteAnimation`.

## 2. Constructor memanggil method virtual

Dulu constructor parent memanggil `InitializeAnimation()` yang dioverride subclass. Saat constructor parent berjalan, field subclass belum siap. Ini anti-pattern Java yang berbahaya karena override dapat membaca state setengah terinisialisasi.

Sekarang constructor subclass memanggil initialization setelah `super(...)` selesai.

Pelajaran: jangan memanggil method overridable dari constructor.

## 3. DNA static shared antar enemy

Dulu `Stages` memakai DNA static mutable. Enemy dapat saling berbagi list reference. Mutation/perubahan satu enemy berisiko memengaruhi enemy lain.

Sekarang DNA dimodelkan sebagai `EnemyGenome` immutable dan defensive-copied. Genetic Algorithm membuat genome baru per child.

Pelajaran: data yang menentukan identitas object tidak boleh shared mutable kecuali memang disengaja dan didokumentasikan.

## 4. Mutation lama merusak makna gen

DNA adalah positional numeric array:

```text
[maxHP, speed, damage, physicalResistance, magicalResistance]
```

Mutation lama kadang swap/shuffle/inversion. Itu berarti HP bisa pindah ke slot speed, resistance bisa menjadi damage, dan seterusnya. Secara GA itu bukan mutation kecil; itu merusak semantic encoding.

Sekarang mutation positional:

- pilih 1–2 index gen
- kalikan factor acak 0.8–1.2
- clamp ke range valid

Pelajaran: operator GA harus cocok dengan encoding. Untuk vector numeric positional, mutation numeric per gen lebih benar daripada permutation operator.

## 5. Inversion mutation lama no-op

Loop inversion memakai batas `(randomIndex1-randomIndex2)/2` padahal index sudah diurutkan. Karena nilai itu nol/negatif, inversion praktis tidak terjadi.

Operator ini sekarang dihapus karena memang tidak cocok untuk encoding positional.

## 6. Random di-seed ulang per child

Dulu `random.setSeed(System.currentTimeMillis())` dipanggil saat spawn child. Jika beberapa child dibuat dalam millisecond yang sama, random sequence bisa menjadi sama. Ini mengurangi diversity GA.

Sekarang satu instance `Random` dipakai oleh `GeneticAlgorithm`, tidak di-seed ulang per child.

Pelajaran: seeding biasanya dilakukan sekali saat construct engine/simulation, bukan di inner loop.

## 7. Parent1 dan parent2 bisa object sama

Roulette selection lama bisa memilih parent yang sama persis. Crossover kemudian tidak menghasilkan recombination nyata.

Sekarang parent kedua dipilih ulang bila index-nya sama.

## 8. Roulette selection tidak aman saat fitness nol

Jika semua enemy mati di posisi awal tanpa damage, total fitness bisa nol. Probability selection lama dapat menghasilkan parent null/invalid.

Sekarang ada fallback uniform random saat total fitness <= epsilon.

## 9. Freeze permanen/tidak konsisten

Dulu `applyFreeze()` mengubah state menjadi `FROZEN`, tetapi tidak ada duration yang benar; musuh bisa tetap frozen terlalu lama/permanen. Saat overhaul pertama, freeze juga sempat di-refresh setiap frame selama spell aktif sehingga durasi efektif hampir dua kali duration spell.

Sekarang:

- `applyFreeze(duration)` memakai waktu explicit
- freeze diterapkan sekali per enemy per activation
- enemy frozen di depan castle tidak langsung berubah ke attack
- sesudah freeze habis state kembali run/attack secara natural

## 10. Death animation tidak pernah benar-benar dipakai

State `DYING` ada, tetapi HP <= 0 langsung mengubah state menjadi `DEATH`, sehingga branch dying praktis tidak terpakai dan enemy hilang instan.

Sekarang enemy masuk `DYING`, memainkan death animation sekitar satu detik, lalu menjadi `DEATH`. Collision/damage juga tidak lagi memukul enemy yang sudah dying.

Ini menjawab kenapa animasi kematian yang sudah dibuat dulu tidak terlihat maksimal.

## 11. Fireball/freeze damage frame-rate dependent

Dulu spell area dapat mengurangi HP setiap frame selama duration. Artinya damage bergantung FPS: 144 FPS memberi damage jauh lebih banyak daripada 30 FPS.

Sekarang setiap spell activation menyimpan `hitEnemies`; satu enemy hanya menerima hit sekali per activation.

Pelajaran: gameplay effect harus berbasis event/time explicit, bukan jumlah frame.

## 12. Collision memakai sqrt tidak perlu

Collision circle dulu menghitung `Math.sqrt(dx*dx + dy*dy)` lalu dibandingkan radius. Square root mahal dan tidak perlu.

Sekarang memakai squared distance:

```java
dx * dx + dy * dy <= radius * radius
```

Ini mathematically equivalent dan lebih ringan.

## 13. Arrow inactive tidak dibersihkan

Arrow lama hanya diberi state inactive tetapi tetap berada di list. Semakin lama bermain, list semakin besar.

Sekarang arrow inactive dibuang dari collection.

## 14. Timer salah saat menit berganti

Dulu saat second >= 60, second di-reset ke 0. Jika delta tidak pas 1 detik, sisa waktu hilang.

Sekarang memakai `second -= 60`, jadi overflow waktu tetap dipertahankan.

## 15. Highscore tidak dibandingkan dengan benar

Highscore stage sempat dibaca dengan index keliru dan perbandingan score tidak konsisten. Sekarang score akhir dibandingkan dengan highscore stage yang benar sebelum ditulis.

## 16. Save file fragile

Dulu save file:

- disimpan di folder assets/package
- diparse berdasarkan line index mentah
- IO error memanggil `System.exit(0)`
- write langsung ke file final sehingga crash dapat menyisakan file corrupt
- data upgrade bisa terduplikasi

Sekarang save berada di:

```text
~/.dotc/
```

Default disediakan bila file belum ada/rusak, legacy save dimigrasikan, dan write dilakukan ke temporary file lalu atomic move.

Pelajaran: data user bukan asset game. Jangan campurkan writable save data dengan read-only distribution assets.

## 17. Resource leak SpriteBatch/font/stage

`WaveEnemy` dulu membuat `new SpriteBatch()` per wave padahal tidak dipakai. SpriteBatch memiliki native/GPU resource. Beberapa screen juga tidak dispose batch/stage atau membuat font baru tanpa ownership jelas.

Sekarang:

- SpriteBatch wave yang tidak dipakai dihapus
- screen dispose batch/stage
- font utama dishare dari `MyGdxGame`
- texture umum di `GameScreen` di-cache di field

## 18. Magic sprite sheet bisa menghasilkan frame null/rusak

Beberapa magic sheet original memiliki width yang tidak habis dibagi frameCount. `TextureRegion.split` lama memakai `texture.getWidth()/10` secara hardcoded; sheet dengan frame count berbeda bisa salah atau null.

Sekarang frame count explicit per asset dan metadata sprite divalidasi oleh unit test.

## 19. HP decimal di UI

HP enemy tampil seperti `100.6653`. Ini noise visual. Sekarang HP tampil sebagai integer ceiling, sehingga gameplay readability lebih baik.

## 20. Exit memakai `System.exit(1)`

Exit status 1 berarti error. Sekarang memakai `Gdx.app.exit()` agar lifecycle libGDX dapat cleanup dengan benar.

## 21. Spell targeting memakai pixel layar mentah

Fireball/freeze dulu menghitung target dengan `Gdx.input.getX()/getY()` dan hardcode seperti `928 - y`. Ini hanya kebetulan mendekati benar pada resolusi tertentu dan meleset saat viewport punya letterboxing atau aspect ratio berbeda.

Sekarang koordinat pointer selalu dipetakan dengan:

```java
viewport.unproject(new Vector2(screenX, screenY))
```

`circleX/circleY` juga distandardkan sebagai world-space center. AOE digambar dan collision dihitung dari center/radius yang sama, bukan campuran bottom-left texture coordinate dan center coordinate.

Pelajaran: input pixel layar, UI coordinate, dan world coordinate adalah tiga ruang koordinat berbeda. Selalu konversi explicitly melalui viewport/camera.

# Optimasi asset yang dilakukan

## Menghapus asset yang tidak dipakai

Asset diaudit berdasarkan string reference runtime. File yang tidak dipakai dihapus, termasuk music lama yang tidak direference.

## PNG transparent padding cropping

Banyak sprite sheet punya padding transparent besar. Padding itu tetap memakan:

- disk
- memory RGBA setelah decode
- texture upload GPU

Sheet sekarang di-crop lossless ke bounding box opaque/visible per frame. Karena cropping mengubah koordinat visual, metadata offset disimpan di:

```text
assets/sprite_offsets.properties
```

`SpriteAnimation` memakai crop offset untuk menggambar sprite pada posisi visual yang sama seperti sebelumnya. Jadi ini bukan sekadar crop gambar; rendering disesuaikan agar tidak bergeser.

Hasil: estimasi memory sprite sheet turun dari 142.5MB menjadi 54.9MB RGBA decoded.

## Format background JPEG

Background opaque tidak membutuhkan alpha. PNG untuk foto/background besar sangat boros. Background utama sekarang JPEG berkualitas tinggi.

Contoh terbesar:

```text
upgrade_background.png: 7,590,436 bytes
upgrade_background.jpg:   257,901 bytes
```

Ini satu file saja hampir 29x lebih kecil karena memang tidak butuh alpha.

## Audio MP3 menjadi Ogg Vorbis mono

Music mono cukup untuk game ini dan jauh lebih ringan. `MainMenuMusic` dan `InGameMusic` dikonversi ke Ogg Vorbis q1 mono. SFX pendek juga dikonversi.

Musik tidak dipotong pendek karena itu akan mengorbankan isi/kualitas pengalaman.

## PNG quantization + zopfli

PNG yang masih butuh alpha dikuantisasi dan/atau dikompres ulang. Ini lossy visual kecil pada sebagian sprite, tetapi hasil akhir tetap terlihat sama dalam gameplay normal.

## Lazy asset loading

Dulu semua texture/sound/music cenderung dimasukkan ke AssetManager sejak awal. Sekarang `LazyAssetManager` memuat asset saat pertama diminta.

Ini membuat startup lebih cepat dan memory awal lebih rendah. Tradeoff: asset bisa dimuat saat pertama masuk screen, tetapi ukuran game ini kecil sehingga tidak terasa.

# Optimasi packaging

## Dependency hardcoded dihapus

Dulu ada:

```gradle
implementation files("path/to/lwjgl-openal-3.3.1-natives-linux.jar")
```

Ini path lokal placeholder yang tidak ada dan membuat distribusi tidak reproducible. Sekarang dependency hanya memakai Maven coordinates.

## Repository Maven lebih reliable

Google Maven mirror ditambahkan sebelum repository lain untuk mengurangi kegagalan/rate-limit Maven Central.

## Task dist dibuat reproducible

Investigasi terakhir menemukan masalah build yang lebih halus: fat jar bisa berubah ukuran secara nondeterministic karena task `dist` tidak secara explicit menunggu `jar` desktop dan `:core:jar`. Pada clean build tertentu jar dapat terbentuk tanpa dependency lengkap.

Sekarang semua dist task explicitly depends on:

```text
configurations.runtimeClasspath, jar, :core:jar
```

Ini contoh bug build engineering yang tidak terlihat saat development biasa karena artifact kebetulan sudah ada dari build sebelumnya. Pelajaran penting: validasi packaging harus dilakukan dari `clean`, bukan hanya dari incremental build.

## Dist per platform

`desktop:dist` tetap tersedia untuk fat jar umum, tetapi sekarang ada:

```bash
./gradlew desktop:distLinuxX64
./gradlew desktop:distWindowsX64
```

Artifact per platform tidak membawa native library OS lain. Ini adalah cara packaging desktop native yang benar.

Perbandingan Linux x64:

```text
baseline: 37.40MB
current : 11.40MB
```

# Refactor arsitektur

## GeneticAlgorithm dipisah dari GameScreen

Dulu selection/crossover/mutation/spawn logic berada di `GameScreen`, bercampur dengan rendering, input, collision, UI, persistence, dan audio.

Sekarang logic murni ada di:

```text
ga/GeneticAlgorithm.java
ga/EnemyGenome.java
ga/EnemyKind.java
```

Keuntungan:

- bisa di-unit-test tanpa OpenGL/window
- probability bug lebih mudah diverifikasi
- balancing lebih mudah diubah
- `GameScreen` tidak perlu tahu detail operator GA

## StageCatalog dipisah

Definisi stage/wave yang sangat panjang dipindahkan dari `GameScreen` ke `StageCatalog`. `GameScreen` masih besar, tetapi sekarang lebih fokus pada runtime loop.

## SpriteAnimation menangani cropped sprites

`SpriteAnimation` menyimpan:

- animation frames
- crop offset
- original frame size
- target draw size

Dengan begitu enemy/hero tidak perlu tahu detail cropping asset.

## DataHandling menjadi utility nyata

Dulu class game/screen sering `extends DataHandling` hanya untuk memakai read/write. Itu misuse inheritance. Sekarang method dipakai secara static/utility dan tidak ada hubungan is-a palsu.

# Pelajaran pola coding dari codebase ini

## 1. Inheritance bukan copy-paste reuse

Salah:

```java
class Goblin extends Orc
```

Benar:

```java
class Goblin extends Enemy
```

Jika dua class hanya mirip cara draw, buat helper/composition. Inheritance harus menyatakan identity, bukan menghemat beberapa baris.

## 2. Jangan buat god class

`GameScreen` dulu 1500+ lines dan memegang semua tanggung jawab. Tanda god class:

- sulit menemukan bug karena semuanya saling menyentuh
- test tidak bisa ditulis tanpa menjalankan game
- perubahan kecil berisiko regression besar

Setelah refactor, GA dan stage definition sudah terpisah. Langkah berikutnya adalah memisahkan input controller, combat system, spell system, dan HUD renderer.

## 3. Static mutable state berbahaya

`static DNA`, static upgrade data, dan static reference lain membuat state sulit dilacak. Static boleh untuk constant atau stateless utility, bukan untuk mutable gameplay identity.

## 4. Encode domain dengan tipe yang tepat

Enemy type sebaiknya enum, bukan string class name atau boolean magic. Lane juga idealnya enum end-to-end, bukan integer yang kemudian diterjemahkan.

## 5. Resource ownership harus jelas

Setiap object yang membuat resource disposable harus tahu siapa yang dispose. Jangan membuat SpriteBatch/font baru di object temporary.

## 6. Gameplay logic jangan bergantung pada frame count

Frame rate tidak stabil. Damage-over-time, cooldown, duration, movement harus memakai delta time/event explicit.

## 7. Boundary data harus divalidasi

Genome punya min/max dan exact gene count. Metadata sprite punya exact field count dan divalidasi terhadap dimensi file aktual. Data yang masuk dari file/asset tidak boleh diasumsikan benar.

## 8. Test logic murni, bukan UI

GA sekarang bisa ditest karena tidak butuh GL context. Ini alasan penting memisahkan business/game rules dari rendering.

## 9. Optimasi harus diukur, bukan ditebak

Sebelum/sesudah asset, memory, dan jar diukur. Beberapa optimasi intuitif ternyata kecil; misalnya quantization PNG tambahan hanya menghemat puluhan KB setelah cropping. Tanpa measurement, mudah over-engineer.

## 10. Distribution size ≠ runtime memory ≠ asset size

Tiga hal berbeda:

- asset payload di repo
- memory setelah decode RGBA
- jar distribution dengan native dependencies

Karena itu klaim “ringan” harus selalu menyebut metrik mana.

# Yang masih bisa ditingkatkan di masa depan

Ini bukan berarti overhaul belum selesai; game sudah build, run, dan lebih benar. Tetapi kalau project mau dilanjutkan serius, prioritas berikutnya:

1. **Pisahkan `GameScreen` lebih jauh** menjadi `CombatSystem`, `SpellSystem`, `HudRenderer`, dan `SurvivalRoundController`.
2. **Normalisasi API lane** agar constructor enemy memakai `Enemy.Lane` langsung, bukan integer ordinal.
3. **Balance/budget GA.** Saat ini stat scaling tetap cenderung naik. Model yang lebih benar adalah enemy punya budget cost: menaikkan HP harus mengurangi budget untuk speed/damage/resistance.
4. **Fitness lebih kaya.** Tambahkan survival time, damage taken, apakah enemy memaksa spell tertentu, dan penalty jika enemy terlalu mahal/terlalu lambat.
5. **Bitmap font pre-generated.** Runtime FreeType generation bisa diganti bitmap font asset untuk mengurangi dependency freetype/native.
6. **Scene2D layout.** Koordinat UI masih banyak hardcoded. Layout harus responsive atau setidaknya terpusat.
7. **Asset atlas.** Sprite sheet individual bisa digabung ke texture atlas untuk mengurangi texture binding dan file overhead.
8. **Observability tuning.** Tambah timer startup dan memory instrumentation optional agar optimization berikutnya berbasis profil nyata.
9. **Package installer per OS.** Jar per platform adalah langkah awal; release matang bisa memakai jpackage/native installer.

# Verifikasi akhir

Yang sudah diverifikasi lokal:

```bash
./gradlew build
./gradlew desktop:run
./gradlew desktop:dist
./gradlew desktop:distLinuxX64
./gradlew desktop:distWindowsX64
```

Gameplay survival berhasil dijalankan setelah refactor final. Screenshot before/after menunjukkan visual utama tetap sama; perbedaan yang terlihat justru perbaikan UI seperti HP integer dan rendering magic/enemy yang benar.

## Evidence runtime

| Survival + integer HP | Pause dialog |
|---|---|
| ![Survival validation](assets/validation-survival.jpg) | ![Pause validation](assets/validation-pause.jpg) |

| Fireball AOE centered | Explosion aligned |
|---|---|
| ![Fireball AOE validation](assets/validation-fireball-aoe.jpg) | ![Fireball explosion validation](assets/validation-fireball-explosion.jpg) |

Validasi end-to-end terakhir mencakup launch, navigasi menu, survival gameplay, integer enemy HP, arrows spell, fireball targeting/damage, pause/resume, defeat screen, dan scan log tanpa Java exception. Satu coverage yang masih belum sempurna adalah isolasi frame-by-frame death animation karena VM test tidak punya GPU dan software rendering sangat lambat.
