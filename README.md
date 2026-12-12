# APGR Task 2

A Java application for transforming and rendering a wireframe 3D scene. The project is being built against the Task 2 requirements, with the supplied `transforms` classes included under `src/main/java/transforms`.

## Build and run

Requires Java 17. Maven is optional.

```sh
mvn compile
mvn exec:java
```

If Maven is not installed, compile the project directly with Java 17:

```sh
javac --release 17 -d /tmp/apgr3-task2-classes $(find src/main/java -name '*.java')
java -cp /tmp/apgr3-task2-classes apgr3.task2.Main
```

The `transforms` source package comes from the course-provided `graphics_uhk/transforms` project. See `TRANSFORMS-README.md` for its usage notes.

## Current controls

- `W` / `S`: move the camera forward / backward
- `A` / `D`: move left / right
- `Q` / `E`: rotate the camera left / right
- `Shift` / `Ctrl`: move the camera up / down
- Drag with the mouse: look around
- `P`: switch between perspective and orthographic projection
- `L`: switch between local and global solid transformations
- Select a solid by clicking it
- Arrow keys: rotate the selected solid around X/Y
- `Z` / `X`: rotate around Z
- `T` / `G`, `Y` / `H`, `U` / `J`: move along X, Y, Z
- `+` / `-`: scale the selected solid

The scene also contains Ferguson, Bézier and Coons cubic curves. Each curve is
defined by four fixed control points and is rendered through the same model,
view, projection and clipping pipeline as the solids.

The supplied assignment document is included in `doc/APGR_Task2_2026.docx`.
