# APGR Task 2

Java Swing ile hazırlanmış basit bir 3D wireframe sahnesi.

Sahnede üç şekil vardır:

- Piramit
- Silindir
- Küre

Ayrıca Ferguson, Bézier ve Coons eğrileri gösterilir.

## Klasör yapısı

```text
src/main/java/apgr3/task2/   Uygulama kodları
src/main/java/transforms/     Ders dönüşüm kütüphanesi
doc/                          Ödev belgesi
pom.xml                       Maven ayarları
```

## Çalıştırma

Java 17 gerekir. Maven kuruluysa:

```sh
mvn compile
mvn exec:java
```

Maven yoksa:

```sh
mkdir -p target/classes
javac --release 17 -d target/classes $(find src/main/java -name '*.java')
java -cp target/classes apgr3.task2.Main
```

## Tuşlar

- `W/S`: kamera ileri/geri
- `A/D`: kamera sol/sağ
- `Q/E`: kamera döndürme
- `Shift/Ctrl`: kamera yukarı/aşağı
- Fare sürükleme: kameraya bakış
- `P`: perspektif/ortografik görünüm
- Solid üzerine tıklama: solid seçme
- Ok tuşları, `Z/X`: solid döndürme
- `T/G`, `Y/H`, `U/J`: solid taşıma
- `+/-`: solid büyütme/küçültme
- `L`: local/global dönüşüm

Seçilen solid sarı renkte görünür. Ekranın üst kısmında local veya global dönüşüm modu gösterilir.
