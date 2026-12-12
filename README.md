# APGR Task 2

A simple 3D wireframe scene made with Java Swing.

The scene contains three solids:

- Pyramid
- Cylinder
- Sphere

Ferguson, Bézier and Coons curves are also displayed.

## Folder structure

```text
src/main/java/apgr3/task2/   Application code
src/main/java/transforms/     Course transformation library
doc/                          Assignment document
pom.xml                       Maven settings
```

## Running the project

Java 17 is required. If Maven is installed:

```sh
mvn compile
mvn exec:java
```

If Maven is not installed:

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

The selected solid is shown in yellow. The current local or global transformation mode is shown at the top of the scene.
