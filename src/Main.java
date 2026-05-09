import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import java.time.LocalDate;

public class Main {

    static final Color BG = new Color(245, 247, 250);
    static final Color SIDEBAR_BG = new Color(255, 255, 255);
    static final Color ACCENT = new Color(99, 102, 241);
    static final Color ACCENT_DARK = new Color(79, 70, 229);
    static final Color DANGER = new Color(239, 68, 68);
    static final Color SUCCESS = new Color(34, 197, 94);
    static final Color TEXT_MAIN = new Color(30, 30, 50);
    static final Color TEXT_MUTED = new Color(100, 110, 130);
    static final Color BORDER_CLR = new Color(220, 224, 232);

    static final String SAVE_FILE = "habits.dat";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> buildUI());
    }

    static void buildUI() {
        JFrame frame = new JFrame("Habit Tracker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // handle close manually
        frame.setSize(820, 560);
        frame.setMinimumSize(new Dimension(1920, 1080));
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout());

        User user = User.loadFromFile(SAVE_FILE, "Omar");
        DefaultListModel<String> listModel = new DefaultListModel<>();
        // populate sidebar list from loaded habits
        for (Habit h : user.getHabits())
            listModel.addElement(h.getHabitName());

        // ── LEFT SIDEBAR ──────────────────────────────────────────────────────
        JPanel sidebar = new JPanel(new BorderLayout(0, 10));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 0, 1, BORDER_CLR),
                new EmptyBorder(16, 14, 16, 14)));

        JLabel title = new JLabel("My Habits");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_MAIN);
        sidebar.add(title, BorderLayout.NORTH);

        JList<String> habitList = new JList<>(listModel);
        habitList.setFont(new Font("SansSerif", Font.PLAIN, 14));
        habitList.setBackground(SIDEBAR_BG);
        habitList.setForeground(TEXT_MAIN);
        habitList.setSelectionBackground(new Color(238, 240, 255));
        habitList.setSelectionForeground(ACCENT_DARK);
        habitList.setFixedCellHeight(32);
        habitList.setBorder(new EmptyBorder(4, 6, 4, 6));
        JScrollPane listScroll = new JScrollPane(habitList);
        listScroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        listScroll.getViewport().setBackground(SIDEBAR_BG);
        sidebar.add(listScroll, BorderLayout.CENTER);

        JPanel addPanel = new JPanel(new BorderLayout(6, 0));
        addPanel.setBackground(SIDEBAR_BG);
        JTextField nameField = new JTextField();
        styleTextField(nameField);
        nameField.setToolTipText("Type a habit name…");
        JButton addBtn = smallButton("Add", ACCENT);
        addPanel.add(nameField, BorderLayout.CENTER);
        addPanel.add(addBtn, BorderLayout.EAST);
        sidebar.add(addPanel, BorderLayout.SOUTH);

        // ── RIGHT PANEL ───────────────────────────────────────────────────────
        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setBackground(BG);
        rightPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        JButton doneBtn = actionButton("✔  Mark Done", SUCCESS);
        JButton deleteBtn = actionButton("✖  Delete", DANGER);
        JButton remindBtn = actionButton("🔔  Reminders", new Color(251, 146, 60));
        JButton statsBtn = actionButton("📊  Stats", ACCENT);
        JButton historyBtn = actionButton("📜  History", new Color(139, 92, 246));
        toolbar.add(doneBtn);
        toolbar.add(deleteBtn);
        toolbar.add(remindBtn);
        toolbar.add(statsBtn);
        toolbar.add(historyBtn);

        rightPanel.add(toolbar, BorderLayout.NORTH);

        JTextArea outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setBackground(SIDEBAR_BG);
        outputArea.setForeground(TEXT_MAIN);
        outputArea.setBorder(new EmptyBorder(12, 14, 12, 14));
        outputArea.setText("Select or add a habit, then use the buttons above.");
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        outputScroll.getViewport().setBackground(SIDEBAR_BG);
        rightPanel.add(outputScroll, BorderLayout.CENTER);

        JLabel statusBar = new JLabel(" Ready");
        statusBar.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusBar.setForeground(TEXT_MUTED);
        statusBar.setBorder(new EmptyBorder(4, 0, 0, 0));
        rightPanel.add(statusBar, BorderLayout.SOUTH);

        frame.add(sidebar, BorderLayout.WEST);
        frame.add(rightPanel, BorderLayout.CENTER);

        // ── LISTENERS ─────────────────────────────────────────────────────────
        ActionListener addAction = e -> {
            String name = nameField.getText().trim();
            if (!name.isEmpty()) {
                user.addHabit(new Habit(name, LocalDate.now()));
                listModel.addElement(name);
                nameField.setText("");
                statusBar.setText(" Habit added: " + name);
                outputArea.setText("Habit \"" + name + "\" added.\nSelect it and click Mark Done to track it.");
            } else {
                JOptionPane.showMessageDialog(frame, "Please enter a habit name.", "Empty Name",
                        JOptionPane.WARNING_MESSAGE);
            }
        };
        addBtn.addActionListener(addAction);
        nameField.addActionListener(addAction);

        doneBtn.addActionListener(e -> {
            String sel = habitList.getSelectedValue();
            if (sel == null) {
                warn(frame);
                return;
            }
            Habit h = user.findHabitByName(sel);
            if (h != null) {
                outputArea.setText(h.markAsDone());
                statusBar.setText(" Marked: " + sel);
            }
        });

        deleteBtn.addActionListener(e -> {
            int idx = habitList.getSelectedIndex();
            if (idx == -1) {
                warn(frame);
                return;
            }
            String name = listModel.get(idx);
            if (JOptionPane.showConfirmDialog(frame, "Delete \"" + name + "\"?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                listModel.remove(idx);
                user.removeHabitByName(name);
                outputArea.setText("Habit \"" + name + "\" deleted.");
                statusBar.setText(" Deleted: " + name);
            }
        });

        historyBtn.addActionListener(e -> {
            outputArea.setText(user.getHabitsHistoryReport());
            statusBar.setText(" History loaded.");
        });
        remindBtn.addActionListener(e -> {
            outputArea.setText(user.getReminders());
            statusBar.setText(" Reminders shown.");
        });
        statsBtn.addActionListener(e -> {
            outputArea.setText(user.getStatsReport());
            statusBar.setText(" Stats loaded.");
        });

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                user.saveToFile(SAVE_FILE);
                System.exit(0);
            }
        });

        frame.setVisible(true);
    }

    static void warn(JFrame f) {
        JOptionPane.showMessageDialog(f, "Please select a habit first.", "No Selection",
                JOptionPane.INFORMATION_MESSAGE);
    }

    static void styleTextField(JTextField f) {
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR), new EmptyBorder(4, 8, 4, 8)));
    }

    static JButton smallButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(56, 28));
        return b;
    }

    static JButton actionButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(130, 32));
        return b;
    }
}