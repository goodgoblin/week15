package planner.ui;

import planner.core.state.GoalManager;
import planner.domain.DependentOnEvent;
import planner.domain.Goal;
import planner.domain.Recurrence;
import planner.domain.TimesPerDay;
import planner.domain.TimesPerWeek;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public final class GoalsPanel extends JPanel {

    private final GoalManager goals;
    private final GoalsTableModel model;
    private final JTable table;

    public GoalsPanel(GoalManager goals) {
        super(new BorderLayout());
        this.goals = goals;
        this.model = new GoalsTableModel(goals.all());
        this.table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);
        goals.addListener(() -> SwingUtilities.invokeLater(() -> model.refresh(goals.all())));
    }

    private JPanel buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("Add Goal\u2026");
        JButton edit = new JButton("Edit\u2026");
        JButton remove = new JButton("Delete");
        add.addActionListener(e -> onAdd());
        edit.addActionListener(e -> onEdit());
        remove.addActionListener(e -> onRemove());
        p.add(add); p.add(edit); p.add(remove);
        return p;
    }

    private void onAdd() {
        GoalEditorDialog d = new GoalEditorDialog(SwingUtilities.getWindowAncestor(this), null);
        d.setVisible(true);
        d.result().ifPresent(goals::add);
    }

    private void onEdit() {
        Goal sel = selected();
        if (sel == null) return;
        GoalEditorDialog d = new GoalEditorDialog(SwingUtilities.getWindowAncestor(this), sel);
        d.setVisible(true);
        d.result().ifPresent(goals::update);
    }

    private void onRemove() {
        Goal sel = selected();
        if (sel == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete \"" + sel.name() + "\"?", "Confirm",
                JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) goals.remove(sel.id());
    }

    private Goal selected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return model.goals.get(table.convertRowIndexToModel(row));
    }

    private static final class GoalsTableModel extends AbstractTableModel {
        private static final String[] COLS = { "Name", "Priority", "Duration (min)", "Recurrence" };
        private List<Goal> goals;

        GoalsTableModel(List<Goal> goals) { this.goals = goals; }

        void refresh(List<Goal> next) { this.goals = next; fireTableDataChanged(); }

        @Override public int getRowCount() { return goals.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int c) { return COLS[c]; }

        @Override public Object getValueAt(int row, int col) {
            Goal g = goals.get(row);
            return switch (col) {
                case 0 -> g.name();
                case 1 -> g.priority().name();
                case 2 -> g.estimatedDuration().toMinutes();
                case 3 -> describe(g.recurrence());
                default -> "";
            };
        }

        private static String describe(Recurrence r) {
            if (r instanceof TimesPerDay tpd)
                return tpd.times() + "x/day";
            if (r instanceof TimesPerWeek tpw)
                return tpw.min() == tpw.max()
                        ? tpw.min() + "x/week"
                        : tpw.min() + "\u2013" + tpw.max() + "x/week";
            if (r instanceof DependentOnEvent dep)
                return "after " + dep.matcher();
            return r.toString();
        }
    }
}

