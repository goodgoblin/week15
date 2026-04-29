package planner.ui;

import planner.core.state.GoalManager;
import planner.core.state.ScheduleManager;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

public final class MainFrame extends JFrame {

    public MainFrame(GoalManager goals, ScheduleManager schedule) {
        super("Planner");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Schedule", new SchedulePanel(schedule));
        tabs.addTab("Goals", new GoalsPanel(goals));
        tabs.addTab("Plan", new PlanPanel(goals, schedule));
        setContentPane(tabs);
    }
}

