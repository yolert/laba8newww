package client.gui;

import common.commands.CommandResponse;
import common.model.*;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.ExecutionException;

public class CommandDialog extends JDialog {
    private final LocaleManager lm = LocaleManager.getInstance();
    private JTextField cmdField;
    private JTextArea resultArea;

    private static final Set<String> PAYLOAD_CMDS = Set.of(
            "replace_if_greater", "replace_if_lower", "remove_greater"
    );

    public CommandDialog(Frame parent) {
        super(parent, false);
        buildUI();
        lm.addListener(this::updateTexts);
        updateTexts();
        pack();
        setMinimumSize(new Dimension(480, 300));
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        setLayout(new BorderLayout(8, 8));

        JPanel inputPanel = new JPanel(new BorderLayout(6, 0));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        JLabel lbl = new JLabel(lm.get("cmd.label") + ": ");
        cmdField = new JTextField();
        JButton run = new JButton(lm.get("cmd.btn.run"));
        inputPanel.add(lbl, BorderLayout.WEST);
        inputPanel.add(cmdField, BorderLayout.CENTER);
        inputPanel.add(run, BorderLayout.EAST);
        add(inputPanel, BorderLayout.NORTH);

        resultArea = new JTextArea(10, 42);
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        run.addActionListener(e -> runCommand());
        cmdField.addActionListener(e -> runCommand());
    }

    private void runCommand() {
        String input = cmdField.getText().trim();
        if (input.isEmpty()) return;
        String[] tokens = input.split("\\s+");
        String cmd = tokens[0].toLowerCase();

        if ("execute_script".equals(cmd)) {
            String filename = tokens.length > 1 ? tokens[1] : null;
            if (filename == null) {
                JFileChooser fc = new JFileChooser();
                fc.setFileFilter(new FileNameExtensionFilter("Text files", "txt"));
                if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
                filename = fc.getSelectedFile().getAbsolutePath();
            }
            final String f = filename;
            resultArea.setText("");
            new Thread(() -> {
                StringBuilder sb = new StringBuilder();
                runScript(f, sb, new LinkedHashSet<>());
                update(sb);
            }).start();
            return;
        }

        if ("exit".equals(cmd)) {
            resultArea.setText("Используйте кнопку закрытия окна для выхода.");
            return;
        }

        boolean needsPayload = PAYLOAD_CMDS.contains(cmd) ||
                (cmd.equals("update") && tokens.length >= 3);

        StudyGroup payload = null;
        if (needsPayload) {
            GroupDialog gd = new GroupDialog((Frame) getOwner(), null);
            gd.setTitle("Данные для: " + cmd);
            gd.setVisible(true);
            if (!gd.isConfirmed()) return;
            payload = gd.getResult();
        }

        final StudyGroup finalPayload = payload;
        resultArea.setText("Выполняется...");

        SwingWorker<CommandResponse, Void> w = new SwingWorker<>() {
            protected CommandResponse doInBackground() {
                if (finalPayload != null)
                    return ServerService.executeWithPayload(cmd, tokens, finalPayload);
                return ServerService.execute(cmd, tokens);
            }
            protected void done() {
                try {
                    CommandResponse r = get();
                    resultArea.setText(formatResponse(r));
                } catch (InterruptedException | ExecutionException ex) {
                    resultArea.setText("Ошибка: " + ex.getMessage());
                }
            }
        };
        w.execute();
    }

    /**
     * Выполняет скрипт из файла.
     * Возвращает false если обнаружена рекурсия (прерывает родителя тоже).
     */
    private boolean runScript(String filename, StringBuilder sb, Set<String> running) {
        // Рекурсия — прерываем немедленно
        if (running.contains(filename)) {
            sb.append("Обнаружена рекурсия: скрипт '").append(filename)
                    .append("' уже выполняется. Выполнение прервано.\n");
            update(sb);
            return false; // сигнал родителю тоже остановиться
        }

        running.add(filename);
        sb.append("--- Выполнение скрипта: ").append(filename).append(" ---\n");
        update(sb);

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = readMeaningfulLine(br)) != null) {
                String[] tokens = line.split("\\s+");
                String cmd = tokens[0].toLowerCase();

                if ("exit".equals(cmd)) break;

                if ("execute_script".equals(cmd)) {
                    String nested = tokens.length > 1 ? tokens[1] : null;
                    if (nested != null) {
                        File f = new File(nested);
                        if (!f.isAbsolute()) {
                            File parent = new File(filename).getParentFile();
                            if (parent != null) f = new File(parent, nested);
                        }
                        // Если вложенный скрипт обнаружил рекурсию — останавливаемся
                        boolean ok = runScript(f.getAbsolutePath(), sb, running);
                        if (!ok) return false;
                    }
                    continue;
                }

                CommandResponse r;
                if ("insert".equals(cmd)) {
                    StudyGroup sg = readGroupFromScript(br);
                    if (sg == null) {
                        sb.append("> insert\n[Ошибка] Не удалось прочитать данные группы\n");
                        update(sb);
                        continue;
                    }
                    r = ServerService.insert(sg);
                } else if ("update".equals(cmd) && tokens.length >= 3) {
                    StudyGroup sg = readGroupFromScript(br);
                    if (sg == null) {
                        sb.append("> ").append(line).append("\n[Ошибка] Не удалось прочитать данные\n");
                        update(sb);
                        continue;
                    }
                    try {
                        long id = Long.parseLong(tokens[2]);
                        r = ServerService.update(id, sg);
                    } catch (NumberFormatException e) {
                        r = CommandResponse.error("Неверный ID");
                    }
                } else if (PAYLOAD_CMDS.contains(cmd)) {
                    StudyGroup sg = readGroupFromScript(br);
                    r = sg != null
                            ? ServerService.executeWithPayload(cmd, tokens, sg)
                            : CommandResponse.error("Не удалось прочитать данные");
                } else {
                    r = ServerService.execute(cmd, tokens);
                }

                sb.append("> ").append(line).append("\n")
                        .append(formatResponse(r)).append("\n");
                update(sb);
            }
            sb.append("--- Скрипт завершён: ").append(filename).append(" ---\n");
        } catch (Exception e) {
            sb.append("[Ошибка чтения файла] ").append(e.getMessage()).append("\n");
        } finally {
            running.remove(filename);
        }
        update(sb);
        return true;
    }

    /** Читает следующую непустую строку, пропуская комментарии. */
    private String readMeaningfulLine(BufferedReader br) throws Exception {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty() && !line.startsWith("#")) return line;
        }
        return null;
    }

    /** Читает поля StudyGroup построчно из скрипта. */
    private StudyGroup readGroupFromScript(BufferedReader br) {
        try {
            String name     = readMeaningfulLine(br);
            String cxStr    = readMeaningfulLine(br);
            String cyStr    = readMeaningfulLine(br);
            String stStr    = readMeaningfulLine(br);
            String exStr    = readMeaningfulLine(br);
            String foeStr   = readMeaningfulLine(br);
            String semStr   = readMeaningfulLine(br);
            String adminStr = readMeaningfulLine(br);

            if (name == null || cxStr == null || cyStr == null ||
                    stStr == null || exStr == null || semStr == null) return null;

            long cx       = Long.parseLong(cxStr);
            double cy     = Double.parseDouble(cyStr);
            int students  = Integer.parseInt(stStr);
            long expelled = Long.parseLong(exStr);

            FormOfEducation foe = (foeStr == null || foeStr.isEmpty()) ? null
                    : FormOfEducation.valueOf(foeStr.toUpperCase());
            Semester sem = Semester.valueOf(semStr.toUpperCase());

            Person admin = null;
            if (adminStr != null &&
                    (adminStr.toLowerCase().startsWith("д") || adminStr.equalsIgnoreCase("yes"))) {
                String aName  = readMeaningfulLine(br);
                String awStr  = readMeaningfulLine(br);
                String natStr = readMeaningfulLine(br);
                if (aName == null || awStr == null) return null;
                long aWeight = Long.parseLong(awStr);
                Country nat = (natStr == null || natStr.isEmpty()) ? null
                        : Country.valueOf(natStr.toUpperCase());
                admin = new Person(aName, aWeight, nat);
            }

            return new StudyGroup(-1L, name, new Coordinates(cx, cy),
                    null, students, expelled, foe, sem, admin);
        } catch (Exception e) {
            return null;
        }
    }

    /** Форматирует ответ сервера для вывода. */
    private String formatResponse(CommandResponse r) {
        if (r == null) return lm.get("error.connection");
        StringBuilder sb = new StringBuilder();
        if (!r.isSuccess()) sb.append("[Ошибка] ");
        if (r.getMessage() != null && !r.getMessage().isEmpty()) sb.append(r.getMessage());
        if (r.getData() != null) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(r.getData());
        }
        return sb.toString();
    }

    private void update(StringBuilder sb) {
        final String text = sb.toString();
        SwingUtilities.invokeLater(() -> resultArea.setText(text));
    }

    private void updateTexts() {
        setTitle(lm.get("cmd.title"));
    }
}
