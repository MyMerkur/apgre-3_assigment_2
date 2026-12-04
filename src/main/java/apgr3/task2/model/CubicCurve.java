package apgr3.task2.model;

import transforms.Cubic;
import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point3D;

import java.awt.Color;

public final class CubicCurve {
    private final String name;
    private final Cubic curve;
    private final Mat4 modelMatrix;
    private final Color color;

    public CubicCurve(String name, Mat4 baseMatrix, Point3D[] points, Color color) {
        this.name = name;
        this.curve = new Cubic(baseMatrix, points);
        this.modelMatrix = new Mat4Identity();
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }

    public Point3D pointAt(double parameter) {
        return curve.compute(parameter).mul(modelMatrix);
    }
}
