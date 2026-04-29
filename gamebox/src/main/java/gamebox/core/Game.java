package gamebox.core;

import javax.swing.JPanel;

public interface Game {
    String getId();
    String getTitle();
    JPanel getView();
    void start();
    void stop();
}

