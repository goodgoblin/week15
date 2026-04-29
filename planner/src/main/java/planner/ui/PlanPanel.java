package planner.ui;

import planner.core.plan.GreedyGamePlanner;
import planner.core.plan.PlanningInputs;
import planner.core.state.GoalManager;
import planner.core.state.ScheduleExpansion;
import planner.core.state.ScheduleManager;
import planner.domain.GamePlan;
import planner.domain.Task;
import planner.domain.TimeBlock;
import planner.domain.WeekRange;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class PlanPanel extends JPanel {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("EEEE, MMM d");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final GoalManager goals;
    private final ScheduleManager schedule;
    private final JTextArea output = new JTextArea();

    public PlanPanel(GoalManager goals, ScheduleManager schedule) {
        super(new BorderLayout());
        this.goals = goals;
        this.schedule = schedule;
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(output), BorderLayout.CENTER);
        add(buildToolbar(), BorderLayout.NORTH);
    }

    private JPanel buildToolbar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton run = new JButton("Generate plan for this week");
        run.addActionListener(e -> regenerate());
        p.add(run);
        return p;
    }

    private void regenerate() {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate monday = LocalDate.now(zone).with(java.time.DayOfWeek.MONDAY);
        WeekRange week = new WeekRange(monday, zone);

        ScheduleExpansion.Expanded ex = ScheduleExpansion.expand(schedule.all(), week);
        List<TimeBlock> blocks = new ArrayList<>(ex.blocks());
        blocks.addAll(ScheduleExpansion.sleepBlocks(week));

        PlanningInputs inputs = new PlanningInputs(week, goals.all(), blocks, ex.events(), List.of());
        GamePlan plan = new GreedyGamePlanner().plan(inputs);

        SwingUtilities.invokeLater(() -> output.setText(format(plan, zone)));
    }

    private String format(GamePlan plan, ZoneId zone) {
        StringBuilder sb = new StringBuilder();
        sb.append("Week of ").append(plan.week().startDate()).append('\n');
        sb.append(plan.tasks().size()).append(" task(s) scheduled.\n\n");
        LocalDate currentDay = null;
        for (Task t : plan.tasks()) {
            LocalDateTime ldt = LocalDateTime.ofInstant(t.scheduledStart(), zone);
            LocalDate day = ldt.toLocalDate();
            if (!day.equals(currentDay)) {
                sb.append('\n').append(DAY_FMT.format(day)).append('\n');
                currentDay = day;
            }
            String name = goals.all().stream()
                    .filter(g -> g.id().equals(t.goalId()))
                    .map(planner.domain.Goal::name)
                    .findFirst().orElse("(unknown)");
            sb.append("  ")
              .append(TIME_FMT.format(ldt))
              .append(" \u2013 ")
              .append(TIME_FMT.format(LocalDateTime.ofInstant(t.scheduledEnd(), zone)))
              .append("  ")
              .append(name)
              .append('\n');
        }
        return sb.toString();
    }
}

