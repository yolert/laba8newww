package client.gui;

import common.model.*;

import javax.swing.*;
import java.awt.*;

/**
 * Диалог добавления/редактирования учебной группы.
 * Содержит полную валидацию всех полей.
 */
public class GroupDialog extends JDialog {
    private final LocaleManager lm = LocaleManager.getInstance();
    private boolean confirmed = false;

    private JTextField nameField, coordXField, coordYField, studentsField, expelledField;
    private JTextField adminNameField, adminWeightField;
    private JComboBox<String> foeCombo, semesterCombo, nationalityCombo;
    private JCheckBox hasAdminCheck;
    private JPanel adminPanel;

    public GroupDialog(Frame parent, StudyGroup existing) {
        super(parent, true);
        buildUI(existing);
        lm.addListener(this::updateTexts);
        updateTexts();
        pack();
        setMinimumSize(new Dimension(420, 550));
        setLocationRelativeTo(parent);
    }

    private void buildUI(StudyGroup sg) {
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        int row = 0;

        // name
        row = addRow(form, c, row, "dialog.field.name", nameField = new JTextField(20));

        // coord X
        row = addRow(form, c, row, "dialog.field.coord_x", coordXField = new JTextField(20));

        // coord Y
        row = addRow(form, c, row, "dialog.field.coord_y", coordYField = new JTextField(20));

        // students
        row = addRow(form, c, row, "dialog.field.students", studentsField = new JTextField(20));

        // expelled
        row = addRow(form, c, row, "dialog.field.expelled", expelledField = new JTextField(20));

        // form of education
        String[] foeOpts = {"", "DISTANCE_EDUCATION", "FULL_TIME_EDUCATION", "EVENING_CLASSES"};
        foeCombo = new JComboBox<>(foeOpts);
        row = addRow(form, c, row, "dialog.field.form", foeCombo);

        // semester
        String[] semOpts = {"FIRST", "SECOND", "THIRD", "FIFTH", "SIXTH", "SEVENTH", "EIGHTH"};
        semesterCombo = new JComboBox<>(semOpts);
        row = addRow(form, c, row, "dialog.field.semester", semesterCombo);

        // admin checkbox
        hasAdminCheck = new JCheckBox();
        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        form.add(hasAdminCheck, c);
        row++;

        // admin sub-panel
        adminPanel = new JPanel(new GridBagLayout());
        adminPanel.setBorder(BorderFactory.createEtchedBorder());
        GridBagConstraints ac = new GridBagConstraints();
        ac.insets = new Insets(3, 4, 3, 4);
        ac.fill = GridBagConstraints.HORIZONTAL;
        ac.weightx = 1;
        int ar = 0;
        ar = addRow(adminPanel, ac, ar, "dialog.field.admin_name", adminNameField = new JTextField(16));
        ar = addRow(adminPanel, ac, ar, "dialog.field.admin_weight", adminWeightField = new JTextField(16));
        String[] natOpts = {"", "RUSSIA", "FRANCE", "CHINA", "INDIA", "THAILAND"};
        nationalityCombo = new JComboBox<>(natOpts);
        addRow(adminPanel, ac, ar, "dialog.field.admin_nationality", nationalityCombo);

        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        form.add(adminPanel, c);
        row++;

        hasAdminCheck.addActionListener(e -> adminPanel.setVisible(hasAdminCheck.isSelected()));

        JScrollPane scroll = new JScrollPane(form);
        add(scroll, BorderLayout.CENTER);

        // buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton ok = new JButton(lm.get("dialog.btn.ok"));
        JButton cancel = new JButton(lm.get("dialog.btn.cancel"));
        btns.add(ok);
        btns.add(cancel);
        add(btns, BorderLayout.SOUTH);

        ok.addActionListener(e -> {
            if (validateAndSave()) { confirmed = true; dispose(); }
        });
        cancel.addActionListener(e -> dispose());

        // prefill if editing
        if (sg != null) prefill(sg);
        adminPanel.setVisible(hasAdminCheck.isSelected());
    }

    private int addRow(JPanel panel, GridBagConstraints c, int row, String labelKey, JComponent field) {
        JLabel lbl = new JLabel(lm.get(labelKey));
        // store label for later refresh — tag it with key
        lbl.putClientProperty("i18nKey", labelKey);
        c.gridx = 0; c.gridy = row; c.gridwidth = 1; c.weightx = 0;
        panel.add(lbl, c);
        c.gridx = 1; c.weightx = 1;
        panel.add(field, c);
        return row + 1;
    }

    private void prefill(StudyGroup sg) {
        nameField.setText(sg.getName());
        coordXField.setText(String.valueOf(sg.getCoordinates().getX()));
        coordYField.setText(String.valueOf(sg.getCoordinates().getY()));
        studentsField.setText(String.valueOf(sg.getStudentsCount()));
        expelledField.setText(String.valueOf(sg.getShouldBeExpelled()));
        if (sg.getFormOfEducation() != null) foeCombo.setSelectedItem(sg.getFormOfEducation().name());
        semesterCombo.setSelectedItem(sg.getSemesterEnum().name());
        if (sg.getGroupAdmin() != null) {
            hasAdminCheck.setSelected(true);
            adminNameField.setText(sg.getGroupAdmin().getName());
            adminWeightField.setText(String.valueOf(sg.getGroupAdmin().getWeight()));
            if (sg.getGroupAdmin().getNationality() != null)
                nationalityCombo.setSelectedItem(sg.getGroupAdmin().getNationality().name());
        }
    }

    private boolean validateAndSave() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) { error("dialog.field.name"); return false; }

            long cx = Long.parseLong(coordXField.getText().trim());
            double cy = Double.parseDouble(coordYField.getText().trim());
            if (cy > 860) { showError("Y ≤ 860"); return false; }

            int students = Integer.parseInt(studentsField.getText().trim());
            if (students <= 0) { showError("students > 0"); return false; }

            long expelled = Long.parseLong(expelledField.getText().trim());
            if (expelled <= 0) { showError("expelled > 0"); return false; }

            if (hasAdminCheck.isSelected()) {
                if (adminNameField.getText().trim().isEmpty()) { error("dialog.field.admin_name"); return false; }
                long w = Long.parseLong(adminWeightField.getText().trim());
                if (w <= 0) { showError("weight > 0"); return false; }
            }
            return true;
        } catch (NumberFormatException e) {
            showError("Некорректное числовое значение");
            return false;
        }
    }

    private void error(String key) { showError(lm.get(key) + " — обязательное поле"); }
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, lm.get("error.title"), JOptionPane.ERROR_MESSAGE);
    }

    /** Возвращает StudyGroup из введённых данных. Вызывать только если isConfirmed(). */
    public StudyGroup getResult() {
        String name = nameField.getText().trim();
        long cx = Long.parseLong(coordXField.getText().trim());
        double cy = Double.parseDouble(coordYField.getText().trim());
        int students = Integer.parseInt(studentsField.getText().trim());
        long expelled = Long.parseLong(expelledField.getText().trim());

        String foeStr = (String) foeCombo.getSelectedItem();
        FormOfEducation foe = (foeStr == null || foeStr.isEmpty()) ? null : FormOfEducation.valueOf(foeStr);
        Semester sem = Semester.valueOf((String) semesterCombo.getSelectedItem());

        Person admin = null;
        if (hasAdminCheck.isSelected()) {
            String aName = adminNameField.getText().trim();
            long aWeight = Long.parseLong(adminWeightField.getText().trim());
            String natStr = (String) nationalityCombo.getSelectedItem();
            Country nat = (natStr == null || natStr.isEmpty()) ? null : Country.valueOf(natStr);
            admin = new Person(aName, aWeight, nat);
        }

        return new StudyGroup(-1L, name, new Coordinates(cx, cy), null, students, expelled, foe, sem, admin);
    }

    public boolean isConfirmed() { return confirmed; }

    private void updateTexts() {
        setTitle(lm.get("dialog.add.title"));
    }
}
