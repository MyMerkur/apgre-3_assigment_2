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
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;

public final class ScenePanel extends JPanel {
    private final List<WireframeSolid> solids;
    private Camera camera;
    private boolean perspective = true;
    private int lastMouseX;
    private int lastMouseY;

    public ScenePanel(List<WireframeSolid> solids) {
        this.solids = solids;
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
