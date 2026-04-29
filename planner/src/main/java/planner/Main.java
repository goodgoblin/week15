package planner;

import planner.core.state.GoalManager;
import planner.core.state.ScheduleManager;
import planner.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {

    private Main() {}

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to default L&F
        }
        GoalManager goals = new GoalManager();
        ScheduleManager schedule = new ScheduleManager();
        SwingUtilities.invokeLater(() -> new MainFrame(goals, schedule).setVisible(true));
    }
}

