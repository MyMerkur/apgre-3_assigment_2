package apgr3.task2.model;

import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point3D;

import java.awt.Color;

public final class WireframeSolid {
    private final String name;
    private final Point3D[] vertices;
    private final int[][] edges;
    private final Color color;
    private Mat4 modelMatrix;

    public WireframeSolid(String name, Point3D[] vertices, int[][] edges, Color color, Mat4 modelMatrix) {
        this.name = name;
        this.vertices = vertices.clone();
        this.edges = edges.clone();
        this.color = color;
        this.modelMatrix = modelMatrix;
    }

    public String getName() { return name; }
    public Point3D[] getVertices() { return vertices.clone(); }
    public int[][] getEdges() { return edges.clone(); }
    public Color getColor() { return color; }
    public Mat4 getModelMatrix() { return new Mat4(modelMatrix); }
    public void setModelMatrix(Mat4 modelMatrix) { this.modelMatrix = modelMatrix; }

    public static WireframeSolid pyramid() {
        Point3D[] vertices = {
                new Point3D(-0.8, -0.7, -0.8), new Point3D(0.8, -0.7, -0.8),
                new Point3D(0.8, -0.7, 0.8), new Point3D(-0.8, -0.7, 0.8),
                new Point3D(0.0, 0.9, 0.0)
        };
        int[][] edges = {
                {0, 1}, {1, 2}, {2, 3}, {3, 0},
                {0, 4}, {1, 4}, {2, 4}, {3, 4}
        };
        return new WireframeSolid("Pyramid", vertices, edges, new Color(90, 190, 255),
                new Mat4Identity().mul(new transforms.Mat4Transl(-2.2, 0, 0)));
    }

    public static WireframeSolid cylinder(int sides) {
        Point3D[] vertices = new Point3D[sides * 2];
        int[][] edges = new int[sides * 3][2];
        for (int i = 0; i < sides; i++) {
            double angle = 2 * Math.PI * i / sides;
            double x = 0.72 * Math.cos(angle);
            double y = 0.72 * Math.sin(angle);
            vertices[i] = new Point3D(x, -0.85, y);
            vertices[i + sides] = new Point3D(x, 0.85, y);
            edges[i] = new int[]{i, (i + 1) % sides};
            edges[i + sides] = new int[]{i + sides, (i + 1) % sides + sides};
            edges[i + sides * 2] = new int[]{i, i + sides};
        }
        return new WireframeSolid("Cylinder", vertices, edges, new Color(255, 180, 90),
                new Mat4Identity());
    }

    public static WireframeSolid sphere(int longitudeSegments, int latitudeSegments) {
        Point3D[] vertices = new Point3D[(latitudeSegments + 1) * longitudeSegments];
        int[][] edges = new int[longitudeSegments * (latitudeSegments + 1) + latitudeSegments * longitudeSegments][2];
        int edgeIndex = 0;
        for (int latitude = 0; latitude <= latitudeSegments; latitude++) {
            double phi = -Math.PI / 2 + Math.PI * latitude / latitudeSegments;
            for (int longitude = 0; longitude < longitudeSegments; longitude++) {
                double theta = 2 * Math.PI * longitude / longitudeSegments;
                int index = latitude * longitudeSegments + longitude;
                vertices[index] = new Point3D(Math.cos(phi) * Math.cos(theta), Math.sin(phi),
                        Math.cos(phi) * Math.sin(theta));
                edges[edgeIndex++] = new int[]{index, latitude * longitudeSegments + (longitude + 1) % longitudeSegments};
                if (latitude < latitudeSegments) {
                    edges[edgeIndex++] = new int[]{index, index + longitudeSegments};
                }
            }
        }
        int[][] compactEdges = new int[edgeIndex][2];
        System.arraycopy(edges, 0, compactEdges, 0, edgeIndex);
        return new WireframeSolid("Sphere", vertices, compactEdges, new Color(130, 235, 160),
                new transforms.Mat4Transl(2.2, 0, 0));
    }
}
