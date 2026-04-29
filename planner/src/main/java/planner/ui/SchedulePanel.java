package planner.ui;

import planner.core.state.ClassEntry;
import planner.core.state.ScheduleManager;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class SchedulePanel extends JPanel {

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    private final ScheduleManager schedule;
    private final ClassesTableModel model;
    private final JTable table;

    public SchedulePanel(ScheduleManager schedule) {
        super(new BorderLayout());
        this.schedule = schedule;
        this.model = new ClassesTableModel(schedule.all());
        this.table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);
        schedule.addListener(() -> SwingUtilities.invokeLater(() -> model.refresh(schedule.all())));
    }

    private JPanel buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("Add Class\u2026");
        JButton edit = new JButton("Edit\u2026");
        JButton remove = new JButton("Delete");
        add.addActionListener(e -> onAdd());
        edit.addActionListener(e -> onEdit());
        remove.addActionListener(e -> onRemove());
        p.add(add); p.add(edit); p.add(remove);
        return p;
    }

    private void onAdd() {
        ClassEditorDialog d = new ClassEditorDialog(SwingUtilities.getWindowAncestor(this), null);
        d.setVisible(true);
        d.result().ifPresent(schedule::add);
    }

    private void onEdit() {
        ClassEntry sel = selected();
        if (sel == null) return;
        ClassEditorDialog d = new ClassEditorDialog(SwingUtilities.getWindowAncestor(this), sel);
        d.setVisible(true);
        d.result().ifPresent(schedule::update);
    }

    private void onRemove() {
        ClassEntry sel = selected();
        if (sel == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete \"" + sel.title() + "\"?", "Confirm",
                JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) schedule.remove(sel.id());
    }

    private ClassEntry selected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return model.entries.get(table.convertRowIndexToModel(row));
    }

    private static final class ClassesTableModel extends AbstractTableModel {
        private static final String[] COLS = { "Title", "Days", "Start", "End" };
        private List<ClassEntry> entries;

        ClassesTableModel(List<ClassEntry> entries) { this.entries = entries; }

        void refresh(List<ClassEntry> next) { this.entries = next; fireTableDataChanged(); }

        @Override public int getRowCount() { return entries.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int c) { return COLS[c]; }

        @Override public Object getValueAt(int row, int col) {
            ClassEntry e = entries.get(row);
            return switch (col) {
                case 0 -> e.title();
                case 1 -> formatDays(e.days());
                case 2 -> HHMM.format(e.startTime());
                case 3 -> HHMM.format(e.endTime());
                default -> "";
            };
        }

        private static String formatDays(java.util.Set<DayOfWeek> days) {
            StringBuilder sb = new StringBuilder();
            for (DayOfWeek d : DayOfWeek.values()) {
                if (days.contains(d)) {
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(switch (d) {
                        case MONDAY -> "Mon";   case TUESDAY -> "Tue"; case WEDNESDAY -> "Wed";
                        case THURSDAY -> "Thu"; case FRIDAY -> "Fri";  case SATURDAY -> "Sat";
                        case SUNDAY -> "Sun";
                    });
                }
            }
            return sb.toString();
        }
    }
}

