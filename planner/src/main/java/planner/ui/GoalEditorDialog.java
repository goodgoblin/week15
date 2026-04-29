package planner.ui;

import planner.domain.AnchorPolicy;
import planner.domain.DependentOnEvent;
import planner.domain.Goal;
import planner.domain.Priority;
import planner.domain.Recurrence;
import planner.domain.SpacingHint;
import planner.domain.TimesPerDay;
import planner.domain.TimesPerWeek;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class GoalEditorDialog extends JDialog {

    private enum RecKind { TIMES_PER_DAY, TIMES_PER_WEEK, DEPENDENT }

    private final UUID editingId;
    private Goal result;

    private final JTextField nameField = new JTextField(20);
    private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
    private final JSpinner durationMinutes = new JSpinner(new SpinnerNumberModel(30, 5, 24 * 60, 5));
    private final JComboBox<RecKind> recKindBox = new JComboBox<>(RecKind.values());
    private final CardLayout recCards = new CardLayout();
    private final JPanel recCardPanel = new JPanel(recCards);

    private final JSpinner tpdTimes = new JSpinner(new SpinnerNumberModel(3, 1, 24, 1));
    private final JSpinner tpdMinGap = new JSpinner(new SpinnerNumberModel(60, 0, 24 * 60, 15));

    private final JSpinner tpwMin = new JSpinner(new SpinnerNumberModel(2, 0, 50, 1));
    private final JSpinner tpwMax = new JSpinner(new SpinnerNumberModel(3, 0, 50, 1));

    private final JTextField depMatcher = new JTextField("calendar:Classes", 18);
    private final JComboBox<AnchorPolicy> depAnchor = new JComboBox<>(AnchorPolicy.values());
    private final JSpinner depWindow = new JSpinner(new SpinnerNumberModel(180, 15, 24 * 60, 15));
    private final JSpinner depMaxPer = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));

    public GoalEditorDialog(Window owner, Goal editing) {
        super(owner, editing == null ? "Add Goal" : "Edit Goal", Dialog.ModalityType.APPLICATION_MODAL);
        this.editingId = editing == null ? UUID.randomUUID() : editing.id();
        setLayout(new BorderLayout());
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        recKindBox.addActionListener(e -> showCard((RecKind) recKindBox.getSelectedItem()));
        if (editing != null) prefill(editing);
        else showCard(RecKind.TIMES_PER_DAY);
        pack();
        setLocationRelativeTo(owner);
    }

    public Optional<Goal> result() { return Optional.ofNullable(result); }

    private JPanel buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(row("Name:", nameField));
        form.add(row("Priority:", priorityBox));
        form.add(row("Duration (min):", durationMinutes));
        form.add(row("Recurrence:", recKindBox));
        recCardPanel.add(buildTpdCard(), RecKind.TIMES_PER_DAY.name());
        recCardPanel.add(buildTpwCard(), RecKind.TIMES_PER_WEEK.name());
        recCardPanel.add(buildDepCard(), RecKind.DEPENDENT.name());
        form.add(recCardPanel);
        return form;
    }

    private JPanel buildTpdCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(row("Times per day:", tpdTimes));
        p.add(row("Min gap (min):", tpdMinGap));
        return p;
    }

    private JPanel buildTpwCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(row("Min per week:", tpwMin));
        p.add(row("Max per week:", tpwMax));
        return p;
    }

    private JPanel buildDepCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(row("Trigger matcher:", depMatcher));
        p.add(row("Anchor:", depAnchor));
        p.add(row("Window (min):", depWindow));
        p.add(row("Max per trigger:", depMaxPer));
        return p;
    }

    private JPanel row(String label, Component field) {
        JPanel r = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(120, l.getPreferredSize().height));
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

    private void showCard(RecKind kind) { recCards.show(recCardPanel, kind.name()); }

    private void prefill(Goal g) {
        nameField.setText(g.name());
        priorityBox.setSelectedItem(g.priority());
        durationMinutes.setValue((int) g.estimatedDuration().toMinutes());
        Recurrence r = g.recurrence();
        if (r instanceof TimesPerDay tpd) {
            recKindBox.setSelectedItem(RecKind.TIMES_PER_DAY);
            tpdTimes.setValue(tpd.times());
            tpdMinGap.setValue((int) tpd.spacing().minGap().toMinutes());
        } else if (r instanceof TimesPerWeek tpw) {
            recKindBox.setSelectedItem(RecKind.TIMES_PER_WEEK);
            tpwMin.setValue(tpw.min());
            tpwMax.setValue(tpw.max());
        } else if (r instanceof DependentOnEvent dep) {
            recKindBox.setSelectedItem(RecKind.DEPENDENT);
            depMatcher.setText(dep.matcher());
            depAnchor.setSelectedItem(dep.anchor());
            depWindow.setValue((int) dep.window().toMinutes());
            depMaxPer.setValue(dep.maxPerTrigger());
        }
        showCard((RecKind) recKindBox.getSelectedItem());
    }

    private void onOk() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { error("Name is required."); return; }
        Duration dur = Duration.ofMinutes((int) durationMinutes.getValue());
        Recurrence rec;
        try { rec = buildRecurrence(); }
        catch (RuntimeException ex) { error(ex.getMessage()); return; }
        result = new Goal(editingId, name, (Priority) priorityBox.getSelectedItem(),
                dur, rec, List.of());
        dispose();
    }

    private Recurrence buildRecurrence() {
        RecKind k = (RecKind) recKindBox.getSelectedItem();
        return switch (k) {
            case TIMES_PER_DAY -> new TimesPerDay((int) tpdTimes.getValue(),
                    SpacingHint.atLeast(Duration.ofMinutes((int) tpdMinGap.getValue())));
            case TIMES_PER_WEEK -> new TimesPerWeek((int) tpwMin.getValue(),
                    (int) tpwMax.getValue(), SpacingHint.none());
            case DEPENDENT -> new DependentOnEvent(depMatcher.getText().trim(),
                    (AnchorPolicy) depAnchor.getSelectedItem(),
                    Duration.ofMinutes((int) depWindow.getValue()),
                    (int) depMaxPer.getValue(), SpacingHint.none());
        };
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }
}

