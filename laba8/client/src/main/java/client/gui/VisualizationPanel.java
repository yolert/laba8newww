package client.gui;

import common.model.StudyGroup;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
//import java.util.*;
import java.util.*;
import java.util.List;

/**
 * Панель визуализации объектов коллекции.
 * Рисует группы как круги, разным цветом по владельцу.
 * Анимация: fade-in при добавлении.
 * Клик по объекту — показывает информацию.
 */
public class VisualizationPanel extends JPanel {
    private List<StudyGroup> groups = new ArrayList<>();
    private List<String> owners = new ArrayList<>();
    private final Map<String, Color> ownerColors = new HashMap<>();
    private final Map<Long, Float> alphas = new HashMap<>(); // id -> прозрачность 0..1
    private StudyGroup selected = null;
    private MainWindow mainWindow;

    private static final Color[] PALETTE = {
        new Color(52, 152, 219), new Color(231, 76, 60), new Color(46, 204, 113),
        new Color(155, 89, 182), new Color(230, 126, 34), new Color(26, 188, 156)
    };
    private int paletteIdx = 0;
    private final Timer animTimer;

    public VisualizationPanel(MainWindow mw) {
        this.mainWindow = mw;
        setBackground(new Color(30, 30, 40));
        setPreferredSize(new Dimension(600, 400));

        // Анимация fade-in: каждые 30мс увеличиваем альфу новых объектов
        animTimer = new Timer(30, e -> {
            boolean changed = false;
            for (Map.Entry<Long, Float> entry : alphas.entrySet()) {
                if (entry.getValue() < 1f) {
                    alphas.put(entry.getKey(), Math.min(1f, entry.getValue() + 0.05f));
                    changed = true;
                }
            }
            if (changed) repaint();
        });
        animTimer.start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    public void setData(List<StudyGroup> newGroups, List<String> newOwners) {
        // Запускаем fade-in для новых объектов
        Set<Long> existing = new HashSet<>();
        for (StudyGroup sg : groups) existing.add(sg.getId());

        groups = new ArrayList<>(newGroups);
        owners = new ArrayList<>(newOwners);

        for (int i = 0; i < groups.size(); i++) {
            StudyGroup sg = groups.get(i);
            String owner = i < owners.size() ? owners.get(i) : "";
            if (!ownerColors.containsKey(owner)) {
                ownerColors.put(owner, PALETTE[paletteIdx % PALETTE.length]);
                paletteIdx++;
            }
            if (!existing.contains(sg.getId())) {
                alphas.put(sg.getId(), 0f); // новый — начинаем с прозрачного
            } else {
                alphas.putIfAbsent(sg.getId(), 1f);
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Оси
        g2.setColor(new Color(80, 80, 100));
        g2.drawLine(w / 2, 0, w / 2, h);
        g2.drawLine(0, h / 2, w, h / 2);

        for (int i = 0; i < groups.size(); i++) {
            StudyGroup sg = groups.get(i);
            String owner = i < owners.size() ? owners.get(i) : "";
            Color base = ownerColors.getOrDefault(owner, Color.GRAY);
            float alpha = alphas.getOrDefault(sg.getId(), 1f);

            int[] pos = groupToScreen(sg, w, h);
            int radius = computeRadius(sg);

            Color fill = applyAlpha(base, alpha);
            Color border = sg.equals(selected) ? Color.WHITE : applyAlpha(base.darker(), alpha);

            g2.setColor(fill);
            g2.fillOval(pos[0] - radius, pos[1] - radius, radius * 2, radius * 2);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(sg.equals(selected) ? 3 : 1.5f));
            g2.drawOval(pos[0] - radius, pos[1] - radius, radius * 2, radius * 2);

            // Подпись id
            g2.setColor(applyAlpha(Color.WHITE, alpha));
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            String label = String.valueOf(sg.getId());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, pos[0] - fm.stringWidth(label) / 2, pos[1] + fm.getAscent() / 2);
        }

        // Легенда владельцев
        drawLegend(g2);

        g2.dispose();
    }

    private void drawLegend(Graphics2D g2) {
        int x = 10, y = 14;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (Map.Entry<String, Color> e : ownerColors.entrySet()) {
            g2.setColor(e.getValue());
            g2.fillRect(x, y - 10, 12, 12);
            g2.setColor(Color.WHITE);
            g2.drawString(e.getKey(), x + 16, y);
            y += 18;
        }
    }

    private int[] groupToScreen(StudyGroup sg, int w, int h) {
        double scaleX = (w / 2.0) / 500.0;
        double scaleY = (h / 2.0) / 500.0;
        int sx = (int)(w / 2.0 + sg.getCoordinates().getX() * scaleX);
        int sy = (int)(h / 2.0 - sg.getCoordinates().getY() * scaleY);
        sx = Math.max(20, Math.min(w - 20, sx));
        sy = Math.max(20, Math.min(h - 20, sy));
        return new int[]{sx, sy};
    }

    private int computeRadius(StudyGroup sg) {
        return Math.max(12, Math.min(35, 8 + sg.getStudentsCount() / 5));
    }

    private Color applyAlpha(Color c, float alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int)(alpha * 255));
    }

    private void handleClick(int mx, int my) {
        int w = getWidth(), h = getHeight();
        for (StudyGroup sg : groups) {
            int[] pos = groupToScreen(sg, w, h);
            int r = computeRadius(sg);
            int dx = mx - pos[0], dy = my - pos[1];
            if (dx * dx + dy * dy <= r * r) {
                selected = sg;
                repaint();
                showInfo(sg);
                return;
            }
        }
        selected = null;
        repaint();
    }

    private void showInfo(StudyGroup sg) {
        LocaleManager lm = LocaleManager.getInstance();
        String info = lm.get("table.col.id") + ": " + sg.getId() + "\n"
            + lm.get("table.col.name") + ": " + sg.getName() + "\n"
            + lm.get("table.col.coord_x") + ": " + sg.getCoordinates().getX() + "\n"
            + lm.get("table.col.coord_y") + ": " + sg.getCoordinates().getY() + "\n"
            + lm.get("table.col.students") + ": " + sg.getStudentsCount() + "\n"
            + lm.get("table.col.expelled") + ": " + sg.getShouldBeExpelled() + "\n"
            + lm.get("table.col.form") + ": " + sg.getFormOfEducation() + "\n"
            + lm.get("table.col.semester") + ": " + sg.getSemesterEnum() + "\n"
            + lm.get("table.col.admin") + ": " + (sg.getGroupAdmin() != null ? sg.getGroupAdmin().getName() : "—");
        JOptionPane.showMessageDialog(this, info, lm.get("info.title"), JOptionPane.INFORMATION_MESSAGE);
    }

    /** Возвращает выбранную группу (для редактирования из визуализации). */
    public StudyGroup getSelected() { return selected; }
}
