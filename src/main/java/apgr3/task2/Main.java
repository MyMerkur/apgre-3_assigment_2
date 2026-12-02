package apgr3.task2;

import apgr3.task2.model.WireframeSolid;
import apgr3.task2.view.ScenePanel;

import javax.swing.SwingUtilities;
import javax.swing.JFrame;
import javax.swing.WindowConstants;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("APGR Task 2");
            window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            ScenePanel scenePanel = new ScenePanel(List.of(
                    WireframeSolid.pyramid(),
                    WireframeSolid.cylinder(12),
                    WireframeSolid.sphere(16, 10)
            ));
            window.setContentPane(scenePanel);
            window.setSize(1000, 720);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            scenePanel.requestFocusInWindow();
        });
    }
}
