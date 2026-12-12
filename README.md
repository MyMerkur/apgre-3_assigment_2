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

## Controls

- `W/S`: move the camera forward/backward
- `A/D`: move the camera left/right
- `Q/E`: rotate the camera
- `Shift/Ctrl`: move the camera up/down
- Mouse drag: look around
- `P`: switch between perspective and orthographic projection
- Click a solid: select it
- Arrow keys, `Z/X`: rotate the selected solid
- `T/G`, `Y/H`, `U/J`: move the selected solid
- `+/-`: scale the selected solid
- `L`: switch between local and global transformations

The selected solid is shown in yellow. The current local or global transformation mode is shown at the top of the scene.
