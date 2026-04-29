package planner.ui;

import planner.core.state.ClassEntry;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

public final class ClassEditorDialog extends JDialog {

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    private final JTextField titleField = new JTextField(20);
    private final JTextField startField = new JTextField(5);
    private final JTextField endField = new JTextField(5);
    private final JCheckBox[] dayBoxes = new JCheckBox[7];
    private final UUID editingId;
    private ClassEntry result;

    public ClassEditorDialog(Window owner, ClassEntry editing) {
        super(owner, editing == null ? "Add Class" : "Edit Class", Dialog.ModalityType.APPLICATION_MODAL);
        this.editingId = editing == null ? UUID.randomUUID() : editing.id();
        setLayout(new BorderLayout());
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        if (editing != null) prefill(editing);
        pack();
        setLocationRelativeTo(owner);
    }

    public Optional<ClassEntry> result() { return Optional.ofNullable(result); }

    private JPanel buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        form.add(row("Title:", titleField));

        JPanel days = new JPanel(new GridLayout(1, 7, 4, 0));
        DayOfWeek[] order = { DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY };
        String[] labels = { "M", "T", "W", "Th", "F", "Sa", "Su" };
        for (int i = 0; i < 7; i++) {
            dayBoxes[i] = new JCheckBox(labels[i]);
            dayBoxes[i].putClientProperty("dow", order[i]);
            days.add(dayBoxes[i]);
        }
        form.add(row("Days:", days));

        JPanel times = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        times.add(new JLabel("Start"));
        times.add(startField);
        times.add(Box.createHorizontalStrut(8));
        times.add(new JLabel("End"));
        times.add(endField);
        times.add(new JLabel(" (HH:mm)"));
        form.add(row("Times:", times));

        return form;
    }

    private JPanel row(String label, java.awt.Component field) {
        JPanel r = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JLabel l = new JLabel(label);
        l.setPreferredSize(new java.awt.Dimension(70, l.getPreferredSize().height));
        r.add(l);
        r.add(field);
        return r;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> onOk());
        cancel.addActionListener(e -> dispose());
        p.add(ok); p.add(cancel);
        getRootPane().setDefaultButton(ok);
        return p;
    }

    private void prefill(ClassEntry e) {
        titleField.setText(e.title());
        for (JCheckBox b : dayBoxes) {
            DayOfWeek d = (DayOfWeek) b.getClientProperty("dow");
            b.setSelected(e.days().contains(d));
        }
        startField.setText(HHMM.format(e.startTime()));
        endField.setText(HHMM.format(e.endTime()));
    }

    private void onOk() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) { error("Title is required."); return; }
        EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        for (JCheckBox b : dayBoxes)
            if (b.isSelected()) days.add((DayOfWeek) b.getClientProperty("dow"));
        if (days.isEmpty()) { error("Select at least one day."); return; }
        LocalTime start, end;
        try { start = LocalTime.parse(startField.getText().trim(), HHMM); }
        catch (DateTimeParseException ex) { error("Start time must be HH:mm."); return; }
        try { end = LocalTime.parse(endField.getText().trim(), HHMM); }
        catch (DateTimeParseException ex) { error("End time must be HH:mm."); return; }
        if (!start.isBefore(end)) { error("Start must be before end."); return; }
        result = new ClassEntry(editingId, title, days, start, end, "Classes");
        dispose();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }
}

