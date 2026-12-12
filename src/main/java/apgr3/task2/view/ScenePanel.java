package apgr3.task2.view;

import apgr3.task2.model.WireframeSolid;
import apgr3.task2.model.CubicCurve;
import transforms.Camera;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Mat4OrthoRH;
import transforms.Mat4PerspRH;
import transforms.Mat4RotX;
import transforms.Mat4RotY;
import transforms.Mat4RotZ;
import transforms.Mat4Scale;
import transforms.Mat4Transl;
import transforms.Point3D;
import transforms.Vec3D;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;

public final class ScenePanel extends JPanel {
    private final List<WireframeSolid> solids;
    private final List<CubicCurve> curves;
    private Camera camera;
    private boolean perspective = true;
    private boolean localTransform = true;
    private int activeSolid = -1;
    private int lastMouseX;
    private int lastMouseY;

    public ScenePanel(List<WireframeSolid> solids) {
        this.solids = solids;
        curves = createCurves();
        double distance = Math.sqrt(77);
        camera = new Camera(new Vec3D(-6, 4, 5), Math.atan2(-4, 6), Math.asin(-5 / distance), 1, true);
        setBackground(new Color(20, 24, 32));
        setFocusable(true);
        installInputHandlers();
    }

    private void installInputHandlers() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                final double movement = 0.25;
                final double turn = Math.toRadians(4);
                switch (event.getKeyCode()) {
                    case KeyEvent.VK_W -> camera = camera.forward(movement);
                    case KeyEvent.VK_S -> camera = camera.backward(movement);
                    case KeyEvent.VK_A -> camera = camera.left(movement);
                    case KeyEvent.VK_D -> camera = camera.right(movement);
                    case KeyEvent.VK_Q -> camera = camera.addAzimuth(turn);
                    case KeyEvent.VK_E -> camera = camera.addAzimuth(-turn);
                    case KeyEvent.VK_SHIFT -> camera = camera.up(movement);
                    case KeyEvent.VK_CONTROL -> camera = camera.down(movement);
                    case KeyEvent.VK_P -> perspective = !perspective;
                    case KeyEvent.VK_L -> localTransform = !localTransform;
                    case KeyEvent.VK_LEFT -> rotateSelected(new Mat4RotY(turn));
                    case KeyEvent.VK_RIGHT -> rotateSelected(new Mat4RotY(-turn));
                    case KeyEvent.VK_UP -> rotateSelected(new Mat4RotX(turn));
                    case KeyEvent.VK_DOWN -> rotateSelected(new Mat4RotX(-turn));
                    case KeyEvent.VK_Z -> rotateSelected(new Mat4RotZ(turn));
                    case KeyEvent.VK_X -> rotateSelected(new Mat4RotZ(-turn));
                    case KeyEvent.VK_T -> translateSelected(new Mat4Transl(0.2, 0, 0));
                    case KeyEvent.VK_G -> translateSelected(new Mat4Transl(-0.2, 0, 0));
                    case KeyEvent.VK_Y -> translateSelected(new Mat4Transl(0, 0.2, 0));
                    case KeyEvent.VK_H -> translateSelected(new Mat4Transl(0, -0.2, 0));
                    case KeyEvent.VK_U -> translateSelected(new Mat4Transl(0, 0, 0.2));
                    case KeyEvent.VK_J -> translateSelected(new Mat4Transl(0, 0, -0.2));
                    case KeyEvent.VK_EQUALS -> scaleSelected(1.1);
                    case KeyEvent.VK_MINUS -> scaleSelected(0.9);
                    default -> { return; }
                }
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
                lastMouseX = event.getX();
                lastMouseY = event.getY();
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                activeSolid = findSolidAt(event.getX(), event.getY());
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent event) {
                int deltaX = event.getX() - lastMouseX;
                int deltaY = event.getY() - lastMouseY;
                camera = camera.addAzimuth(-deltaX * 0.01)
                        .addZenith(-deltaY * 0.01);
                lastMouseX = event.getX();
                lastMouseY = event.getY();
                repaint();
            }
        });
    }

    private void translateSelected(Mat4 translation) {
        applyTransform(translation);
    }

    private void applyTransform(Mat4 transform) {
        if (activeSolid >= 0) {
            WireframeSolid solid = solids.get(activeSolid);
            Mat4 model = solid.getModelMatrix();
            solid.setModelMatrix(localTransform
                    ? transform.mul(model)
                    : model.mul(transform));
        }
    }

    private void rotateSelected(Mat4 rotation) {
        applyTransform(rotation);
    }

    private void scaleSelected(double scale) {
        applyTransform(new Mat4Scale(scale));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        int width = getWidth();
        int height = getHeight();
        Mat4 projection = projectionMatrix();
        Mat4 view = camera.getViewMatrix();

        drawAxes(g, view, projection, width, height);
        for (int solidIndex = 0; solidIndex < solids.size(); solidIndex++) {
            WireframeSolid solid = solids.get(solidIndex);
            boolean selected = solidIndex == activeSolid;
            g.setColor(selected ? Color.YELLOW : solid.getColor());
            g.setStroke(selected ? new BasicStroke(2.5f) : new BasicStroke(1.0f));
            Point3D[] vertices = solid.getVertices();
            for (int[] edge : solid.getEdges()) {
                Point3D first = vertices[edge[0]].mul(solid.getModelMatrix()).mul(view).mul(projection);
                Point3D second = vertices[edge[1]].mul(solid.getModelMatrix()).mul(view).mul(projection);
                drawEdge(g, first, second, width, height);
            }
        }
        drawCurves(g, view, projection, width, height);
        g.setColor(Color.WHITE);
        g.drawString("Transform: " + (localTransform ? "Local" : "Global"), 12, 20);
        g.dispose();
    }

    private List<CubicCurve> createCurves() {
        List<CubicCurve> result = new ArrayList<>();
        result.add(new CubicCurve("Ferguson", Cubic.FERGUSON, new Point3D[]{
                new Point3D(-2.2, 0.9, 0), new Point3D(0, 0.85, 0),
                new Point3D(1.0, 0, 0), new Point3D(1.0, 0.5, 0)
        }, Color.WHITE));
        result.add(new CubicCurve("Bezier", Cubic.BEZIER, new Point3D[]{
                new Point3D(0, 0.85, 0), new Point3D(0.7, 1.7, 0.4),
                new Point3D(1.5, -1.0, -0.4), new Point3D(2.2, 1.0, 0)
        }, Color.MAGENTA));
        result.add(new CubicCurve("Coons", Cubic.COONS, new Point3D[]{
                new Point3D(-2.2, -0.7, 0), new Point3D(0, -0.85, 0),
                new Point3D(2.2, -0.7, 0), new Point3D(1.0, 0.4, 0)
        }, Color.ORANGE));
        return result;
    }

    private void drawCurves(Graphics2D g, Mat4 view, Mat4 projection, int width, int height) {
        for (CubicCurve curve : curves) {
            g.setColor(curve.getColor());
            Point3D previous = curve.pointAt(0).mul(view).mul(projection);
            for (int i = 1; i <= 40; i++) {
                double parameter = i / 40.0;
                Point3D current = curve.pointAt(parameter).mul(view).mul(projection);
                drawEdge(g, previous, current, width, height);
                previous = current;
            }
        }
    }

    private int findSolidAt(int screenX, int screenY) {
        int selected = -1;
        double closestDistance = Double.POSITIVE_INFINITY;
        Mat4 projection = projectionMatrix();
        Mat4 view = camera.getViewMatrix();

        for (int solidIndex = 0; solidIndex < solids.size(); solidIndex++) {
            WireframeSolid solid = solids.get(solidIndex);
            double minX = Double.POSITIVE_INFINITY;
            double minY = Double.POSITIVE_INFINITY;
            double maxX = Double.NEGATIVE_INFINITY;
            double maxY = Double.NEGATIVE_INFINITY;

            for (Point3D vertex : solid.getVertices()) {
                Point3D clip = vertex.mul(solid.getModelMatrix()).mul(view).mul(projection);
                if (!insideClipVolume(clip)) continue;
                double x = toScreenX(clip, getWidth());
                double y = toScreenY(clip, getHeight());
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
            }

            if (!Double.isFinite(minX) || screenX < minX - 12 || screenX > maxX + 12
                    || screenY < minY - 12 || screenY > maxY + 12) continue;

            double centerX = (minX + maxX) * 0.5;
            double centerY = (minY + maxY) * 0.5;
            double distance = Math.hypot(screenX - centerX, screenY - centerY);
            if (distance < closestDistance) {
                closestDistance = distance;
                selected = solidIndex;
            }
        }
        return selected;
    }

    private Mat4 projectionMatrix() {
        double width = Math.max(getWidth(), 1);
        double height = Math.max(getHeight(), 1);
        return perspective
                ? new Mat4PerspRH(Math.toRadians(55), height / width, 0.1, 100)
                : new Mat4OrthoRH(8.5, 8.5 * height / width, 0.1, 100);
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
        // The assignment permits strict clipping: an edge is drawn only when
        // both endpoints are inside the homogeneous clip volume.  Keep this
        // test before the perspective divide so w <= 0 can never reach the
        // screen-coordinate conversion.
        if (!insideClipVolume(first) || !insideClipVolume(second)
                || width <= 0 || height <= 0) return;

        int x1 = toScreenX(first, width);
        int y1 = toScreenY(first, height);
        int x2 = toScreenX(second, width);
        int y2 = toScreenY(second, height);
        g.drawLine(x1, y1, x2, y2);
    }

    private int toScreenX(Point3D point, int width) {
        return (int) Math.round((point.getX() / point.getW() + 1) * 0.5 * (width - 1));
    }

    private int toScreenY(Point3D point, int height) {
        return (int) Math.round((1 - point.getY() / point.getW()) * 0.5 * (height - 1));
    }

    private boolean insideClipVolume(Point3D point) {
        double w = point.getW();
        return Double.isFinite(point.getX()) && Double.isFinite(point.getY())
                && Double.isFinite(point.getZ()) && Double.isFinite(w)
                && w > 0
                && point.getX() >= -w && point.getX() <= w
                && point.getY() >= -w && point.getY() <= w
                && point.getZ() >= 0 && point.getZ() <= w;
    }
}
