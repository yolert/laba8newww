package client.gui;

import common.commands.CommandResponse;
import common.model.StudyGroup;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Главное окно приложения.
 * Содержит таблицу, визуализацию, панель управления.
 * Polling каждые 5 секунд для обновления данных у всех клиентов.
 */
public class MainWindow extends JFrame {
    private final LocaleManager lm = LocaleManager.getInstance();

    private JLabel userLabel;
    private JComboBox<String> langCombo;
    private JButton addBtn, editBtn, deleteBtn, refreshBtn, filterBtn, clearFilterBtn, cmdBtn;
    private JTabbedPane tabs;
    private JTable table;
    private GroupTableModel tableModel;
    private TableRowSorter<GroupTableModel> sorter;
    private VisualizationPanel vizPanel;

    // Данные
    private List<StudyGroup> currentGroups = new ArrayList<>();
    private List<String> currentOwners = new ArrayList<>();

    // Polling
    private Timer pollTimer;

    public MainWindow() {
        buildUI();
        lm.addListener(this::updateTexts);
        updateTexts();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Первичная загрузка
        refresh();

        // Polling каждые 5 секунд
        pollTimer = new Timer(5000, e -> refresh());
        pollTimer.start();
    }

    private void buildUI() {
        setLayout(new BorderLayout(6, 6));

        // ── Верхняя панель ──────────────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBorder(BorderFactory.createEmptyBorder(6, 10, 4, 10));

        userLabel = new JLabel();
        top.add(userLabel, BorderLayout.WEST);

        JPanel langPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JLabel langLbl = new JLabel();
        langLbl.putClientProperty("i18nKey", "main.lang");
        langCombo = new JComboBox<>(LocaleManager.LANG_NAMES);
        langPanel.add(langLbl);
        langPanel.add(langCombo);
        top.add(langPanel, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        langCombo.addActionListener(e ->
                lm.setLocale(LocaleManager.SUPPORTED[langCombo.getSelectedIndex()]));

        // ── Кнопки действий ─────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        addBtn        = new JButton();
        editBtn       = new JButton();
        deleteBtn     = new JButton();
        refreshBtn    = new JButton();
        filterBtn     = new JButton();
        clearFilterBtn= new JButton();
        cmdBtn        = new JButton();

        for (JButton b : new JButton[]{addBtn, editBtn, deleteBtn, refreshBtn, filterBtn, clearFilterBtn, cmdBtn})
            btnPanel.add(b);

        add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> doAdd());
        editBtn.addActionListener(e -> doEdit());
        deleteBtn.addActionListener(e -> doDelete());
        refreshBtn.addActionListener(e -> refresh());
        filterBtn.addActionListener(e -> doFilter());
        clearFilterBtn.addActionListener(e -> { tableModel.clearFilter(); });
        cmdBtn.addActionListener(e -> new CommandDialog(this).setVisible(true));

        // ── Вкладки ─────────────────────────────────────────────────────────
        tabs = new JTabbedPane();

        // Таблица
        tableModel = new GroupTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getTableHeader().setReorderingAllowed(false);

        // Сортировка по клику на заголовок
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int col = table.columnAtPoint(e.getPoint());
                if (col >= 0) {
                    tableModel.setSort(col, true);
                }
            }
        });

        // Двойной клик — редактировать
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) doEdit();
            }
        });

        tabs.addTab("", new JScrollPane(table));

        // Визуализация
        vizPanel = new VisualizationPanel(this);
        JPanel vizWrapper = new JPanel(new BorderLayout());
        vizWrapper.add(vizPanel, BorderLayout.CENTER);

        JPanel vizBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton editFromViz = new JButton(lm.get("main.btn.edit"));
        editFromViz.putClientProperty("i18nKey", "main.btn.edit");
        vizBtns.add(editFromViz);
        vizWrapper.add(vizBtns, BorderLayout.SOUTH);
        editFromViz.addActionListener(e -> {
            StudyGroup sg = vizPanel.getSelected();
            if (sg == null) { showError(lm.get("error.select")); return; }
            doEditGroup(sg);
        });

        tabs.addTab("", vizWrapper);
        add(tabs, BorderLayout.CENTER);
    }

    // ── CRUD операции ────────────────────────────────────────────────────────

    private void doAdd() {
        GroupDialog dlg = new GroupDialog(this, null);
        dlg.setTitle(lm.get("dialog.add.title"));
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;

        StudyGroup sg = dlg.getResult();
        SwingWorker<CommandResponse, Void> w = new SwingWorker<>() {
            protected CommandResponse doInBackground() { return ServerService.insert(sg); }
            protected void done() {
                try {
                    CommandResponse r = get();
                    handleResponse(r);
                    if (r != null && r.isSuccess()) refresh();
                } catch (Exception ex) { showError(ex.getMessage()); }
            }
        };
        w.execute();
    }

    private void doEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { showError(lm.get("error.select")); return; }
        int modelRow = table.convertRowIndexToModel(row);
        StudyGroup sg = tableModel.getGroupAt(modelRow);
        doEditGroup(sg);
    }

    public void doEditGroup(StudyGroup sg) {
        if (sg == null) return;
        String owner = getOwnerOf(sg);
        if (!AppContext.getLogin().equals(owner)) {
            showError(lm.get("error.not_owner"));
            return;
        }
        GroupDialog dlg = new GroupDialog(this, sg);
        dlg.setTitle(lm.get("dialog.edit.title"));
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;

        StudyGroup updated = dlg.getResult();
        long id = sg.getId();
        SwingWorker<CommandResponse, Void> w = new SwingWorker<>() {
            protected CommandResponse doInBackground() { return ServerService.update(id, updated); }
            protected void done() {
                try {
                    CommandResponse r = get();
                    handleResponse(r);
                    if (r != null && r.isSuccess()) refresh();
                } catch (Exception ex) { showError(ex.getMessage()); }
            }
        };
        w.execute();
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { showError(lm.get("error.select")); return; }
        int modelRow = table.convertRowIndexToModel(row);
        StudyGroup sg = tableModel.getGroupAt(modelRow);
        if (sg == null) return;

        String owner = getOwnerOf(sg);
        if (!AppContext.getLogin().equals(owner)) {
            showError(lm.get("error.not_owner"));
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                lm.get("dialog.delete.confirm"), lm.get("dialog.delete.title"), JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        long id = sg.getId();
        SwingWorker<CommandResponse, Void> w = new SwingWorker<>() {
            protected CommandResponse doInBackground() { return ServerService.removeKey(id); }
            protected void done() {
                try {
                    CommandResponse r = get();
                    handleResponse(r);
                    if (r != null && r.isSuccess()) refresh();
                } catch (Exception ex) { showError(ex.getMessage()); }
            }
        };
        w.execute();
    }

    private void doFilter() {
        String[] colNames = new String[tableModel.getColumnCount()];
        for (int i = 0; i < colNames.length; i++) colNames[i] = tableModel.getColumnName(i);

        JComboBox<String> colCombo = new JComboBox<>(colNames);
        JTextField valField = new JTextField(16);
        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 4));
        panel.add(new JLabel(lm.get("filter.col")));
        panel.add(colCombo);
        panel.add(new JLabel(lm.get("filter.value")));
        panel.add(valField);

        int res = JOptionPane.showConfirmDialog(this, panel, lm.get("filter.title"), JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            tableModel.setFilter(colCombo.getSelectedIndex(), valField.getText());
        }
    }

    // ── Обновление данных ────────────────────────────────────────────────────

    public void refresh() {
        SwingWorker<List<StudyGroup>, Void> w = new SwingWorker<>() {
            protected List<StudyGroup> doInBackground() {
                return ServerService.fetchAll();
            }
            protected void done() {
                try {
                    List<StudyGroup> groups = get();
                    List<String> owners = ServerService.fetchOwners();
                    currentGroups = groups;
                    currentOwners = owners;
                    tableModel.setData(groups, owners);
                    vizPanel.setData(groups, owners);
                    autoResizeColumns();
                } catch (Exception ex) {
                    // тихо — polling
                }
            }
        };
        w.execute();
    }



    private String getOwnerOf(StudyGroup sg) {
        int idx = currentGroups.indexOf(sg);
        if (idx >= 0 && idx < currentOwners.size()) return currentOwners.get(idx);
        return "";
    }

    private void autoResizeColumns() {
        for (int col = 0; col < table.getColumnCount(); col++) {
            int width = 60;
            for (int row = 0; row < table.getRowCount(); row++) {
                Object val = table.getValueAt(row, col);
                if (val != null) {
                    int w = table.getFontMetrics(table.getFont())
                            .stringWidth(val.toString()) + 20;
                    width = Math.max(width, w);
                }
            }
            table.getColumnModel().getColumn(col).setPreferredWidth(width);
        }
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private void handleResponse(CommandResponse r) {
        if (r == null) { showError(lm.get("error.connection")); return; }
        if (!r.isSuccess()) showError(r.getMessage());
        else JOptionPane.showMessageDialog(this, r.getMessage(), "OK", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, lm.get("error.title"), JOptionPane.ERROR_MESSAGE);
    }

    private void updateTexts() {
        setTitle(lm.get("app.title"));
        userLabel.setText(lm.get("main.user") + ": " + AppContext.getLogin());
        addBtn.setText(lm.get("main.btn.add"));
        editBtn.setText(lm.get("main.btn.edit"));
        deleteBtn.setText(lm.get("main.btn.delete"));
        refreshBtn.setText(lm.get("main.btn.refresh"));
        filterBtn.setText(lm.get("main.btn.filter"));
        clearFilterBtn.setText(lm.get("main.btn.clear_filter"));
        cmdBtn.setText(lm.get("main.btn.commands"));
        if (tabs != null && tabs.getTabCount() >= 2) {
            tabs.setTitleAt(0, lm.get("main.tab.table"));
            tabs.setTitleAt(1, lm.get("main.tab.visual"));
        }
        // Обновить кнопки по ключу i18n
        refreshButtonsByKey(getContentPane());
        // Обновить заголовки и данные таблицы (дата перерисуется по новой локали)
        if (tableModel != null) {
            tableModel.fireTableStructureChanged();
            tableModel.fireTableDataChanged();
        }
    }

    private void refreshButtonsByKey(java.awt.Container c) {
        for (java.awt.Component comp : c.getComponents()) {
            if (comp instanceof JButton btn && btn.getClientProperty("i18nKey") != null)
                btn.setText(lm.get((String) btn.getClientProperty("i18nKey")));
            if (comp instanceof java.awt.Container sub) refreshButtonsByKey(sub);
        }
    }
}
