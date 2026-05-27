package client.gui;

import common.commands.CommandResponse;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Диалог авторизации/регистрации.
 * Открывается при старте приложения.
 * Не закрывается пока не будет выполнен успешный вход.
 */
public class LoginDialog extends JDialog {
    private final LocaleManager lm = LocaleManager.getInstance();
    private JTextField loginField;
    private JPasswordField passwordField;
    private JButton loginBtn, registerBtn;
    private JLabel titleLabel, loginLabel, passwordLabel, statusLabel;
    private JComboBox<String> langCombo;
    private boolean authenticated = false;

    public LoginDialog(Frame parent) {
        super(parent, true);
        buildUI();
        lm.addListener(this::updateTexts);
        updateTexts();
        pack();
        setMinimumSize(new Dimension(380, 280));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { System.exit(0); }
        });
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));

        // Язык сверху справа
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        langCombo = new JComboBox<>(LocaleManager.LANG_NAMES);
        topPanel.add(langCombo);
        add(topPanel, BorderLayout.NORTH);

        langCombo.addActionListener(e ->
            lm.setLocale(LocaleManager.SUPPORTED[langCombo.getSelectedIndex()]));

        // Центр — форма
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        titleLabel = new JLabel("", SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        form.add(titleLabel, c);

        loginLabel = new JLabel();
        c.gridx = 0; c.gridy = 1; c.gridwidth = 1; c.weightx = 0;
        form.add(loginLabel, c);

        loginField = new JTextField(18);
        c.gridx = 1; c.weightx = 1;
        form.add(loginField, c);

        passwordLabel = new JLabel();
        c.gridx = 0; c.gridy = 2; c.weightx = 0;
        form.add(passwordLabel, c);

        passwordField = new JPasswordField(18);
        c.gridx = 1; c.weightx = 1;
        form.add(passwordField, c);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        form.add(statusLabel, c);

        add(form, BorderLayout.CENTER);

        // Кнопки снизу
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        loginBtn = new JButton();
        registerBtn = new JButton();
        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);
        add(btnPanel, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> doAuth("login"));
        registerBtn.addActionListener(e -> doAuth("register"));

        // Enter в поле пароля — логин
        passwordField.addActionListener(e -> doAuth("login"));
        loginField.addActionListener(e -> passwordField.requestFocus());
    }

    private void doAuth(String cmd) {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (login.isEmpty() || password.isEmpty()) {
            statusLabel.setText(lm.get("auth.error.empty"));
            return;
        }

        loginBtn.setEnabled(false);
        registerBtn.setEnabled(false);
        statusLabel.setText("...");

        SwingWorker<CommandResponse, Void> worker = new SwingWorker<>() {
            protected CommandResponse doInBackground() {
                return ServerService.auth(cmd, login, password);
            }
            protected void done() {
                try {
                    CommandResponse resp = get();
                    if (resp != null && resp.isSuccess()) {
                        AppContext.setCredentials(login, password);
                        authenticated = true;
                        dispose();
                    } else {
                        String msg = resp != null ? resp.getMessage() : lm.get("error.connection");
                        statusLabel.setText(msg);
                        loginBtn.setEnabled(true);
                        registerBtn.setEnabled(true);
                    }
                } catch (Exception ex) {
                    statusLabel.setText(lm.get("error.connection"));
                    loginBtn.setEnabled(true);
                    registerBtn.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void updateTexts() {
        setTitle(lm.get("auth.title"));
        titleLabel.setText(lm.get("auth.title"));
        loginLabel.setText(lm.get("auth.login"));
        passwordLabel.setText(lm.get("auth.password"));
        loginBtn.setText(lm.get("auth.btn.login"));
        registerBtn.setText(lm.get("auth.btn.register"));
    }

    public boolean isAuthenticated() { return authenticated; }
}
