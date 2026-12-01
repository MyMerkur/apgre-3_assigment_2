package apgr3.task2.view;

import apgr3.task2.model.WireframeSolid;
import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4OrthoRH;
import transforms.Mat4PerspRH;
import transforms.Point3D;
import transforms.Vec3D;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.util.List;

public final class ScenePanel extends JPanel {
    private final List<WireframeSolid> solids;
    private Camera camera;
    private boolean perspective = true;

    public ScenePanel(List<WireframeSolid> solids) {
        this.solids = solids;
        double distance = Math.sqrt(77);
        camera = new Camera(new Vec3D(-6, 4, 5), Math.atan2(-4, 6), Math.asin(-5 / distance), 1, true);
        setBackground(new Color(20, 24, 32));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics g = graphics.create();
        int width = getWidth();
        int height = getHeight();
        Mat4 projection = perspective
                ? new Mat4PerspRH(Math.toRadians(55), (double) height / Math.max(width, 1), 0.1, 100)
                : new Mat4OrthoRH(8.5, 8.5 * height / Math.max(width, 1), 0.1, 100);
        Mat4 view = camera.getViewMatrix();

        drawAxes(g, view, projection, width, height);
        for (WireframeSolid solid : solids) {
            g.setColor(solid.getColor());
            Point3D[] vertices = solid.getVertices();
            for (int[] edge : solid.getEdges()) {
                Point3D first = vertices[edge[0]].mul(solid.getModelMatrix()).mul(view).mul(projection);
                Point3D second = vertices[edge[1]].mul(solid.getModelMatrix()).mul(view).mul(projection);
                drawEdge(g, first, second, width, height);
            }
        }
        g.dispose();
    }

    private void drawAxes(Graphics g, Mat4 view, Mat4 projection, int width, int height) {
        Point3D origin = new Point3D(0, 0, 0).mul(view).mul(projection);
        Point3D[] ends = {
                new Point3D(1.7, 0, 0).mul(view).mul(projection),
                new Point3D(0, 1.7, 0).mul(view).mul(projection),
                new Point3D(0, 0, 1.7).mul(view).mul(projection)
        };
        Color[] colors = {Color.RED, Color.GREEN, Color.BLUE};
        for (int i = 0; i < ends.length; i++) {
            g.setColor(colors[i]);
            drawEdge(g, origin, ends[i], width, height);
        }
    }

    private void drawEdge(Graphics g, Point3D first, Point3D second, int width, int height) {
        if (!insideClipVolume(first) || !insideClipVolume(second)) return;
        int x1 = (int) Math.round((first.getX() / first.getW() + 1) * 0.5 * (width - 1));
        int y1 = (int) Math.round((1 - first.getY() / first.getW()) * 0.5 * (height - 1));
        int x2 = (int) Math.round((second.getX() / second.getW() + 1) * 0.5 * (width - 1));
        int y2 = (int) Math.round((1 - second.getY() / second.getW()) * 0.5 * (height - 1));
        g.drawLine(x1, y1, x2, y2);
    }

    private boolean insideClipVolume(Point3D point) {
        double w = point.getW();
        return w > 0
                && point.getX() >= -w && point.getX() <= w
                && point.getY() >= -w && point.getY() <= w
                && point.getZ() >= 0 && point.getZ() <= w;
    }
}
