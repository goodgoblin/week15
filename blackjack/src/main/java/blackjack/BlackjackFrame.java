package blackjack;

import javax.swing.JFrame;

public class BlackjackFrame extends JFrame {

    public static final int WIDTH = 1024;
    public static final int HEIGHT = 720;

    public BlackjackFrame() {
        super("BLACKJACK ARCADE");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel panel = new GamePanel(WIDTH, HEIGHT);
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        panel.requestFocusInWindow();
    }
}

