package gamebox.core;

import java.awt.CardLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class ScreenManager {
    private final JFrame frame;
    private final JPanel root;
    private final CardLayout layout = new CardLayout();
    private final Map<String, JPanel> screens = new HashMap<>();
    private String current;

    public ScreenManager(String title, int width, int height) {
        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        root = new JPanel(layout);
        frame.setContentPane(root);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
    }

    public void register(String name, JPanel panel) {
        if (screens.containsKey(name)) throw new IllegalArgumentException("screen already registered: " + name);
        screens.put(name, panel);
        root.add(panel, name);
    }

    public void show(String name) {
        if (!screens.containsKey(name)) throw new IllegalArgumentException("no screen: " + name);
        SwingUtilities.invokeLater(() -> {
            layout.show(root, name);
            current = name;
        });
    }

    public String current() {
        return current;
    }

    public void open() {
        frame.setVisible(true);
    }

    public JFrame frame() {
        return frame;
    }
}

