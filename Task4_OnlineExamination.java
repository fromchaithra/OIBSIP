import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;      
import java.util.Map;


public class Task4_OnlineExamination {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExamLoginFrame().setVisible(true));
    }
}

/* ============================================================
 * Data Handling
 * ============================================================ */
class ExamDataStore {
    static final File DIR = new File("data");
    static final File USERS = new File(DIR, "exam_users.csv");

    static void ensure() {
        if (!DIR.exists()) DIR.mkdirs();
        try {
            if (!USERS.exists()) {
                Files.write(USERS.toPath(), Arrays.asList(
                        "stud1,pass,Student One",
                        "stud2,pass,Student Two"
                ));
            }
        } catch (IOException ignored) {}
    }

    static Map<String, String[]> loadUsers() {
        ensure();
        Map<String, String[]> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(USERS))) {
            String s;
            while ((s = br.readLine()) != null) {
                String[] p = s.split(",");
                if (p.length >= 3) map.put(p[0], new String[]{p[1], p[2]});
            }
        } catch (IOException ignored) {}
        return map;
    }

    static void saveUsers(Map<String, String[]> map) {
        List<String> lines = new ArrayList<>();
        for (String k : map.keySet()) {
            String[] v = map.get(k);
            lines.add(k + "," + v[0] + "," + v[1]);
        }
        try {
            Files.write(USERS.toPath(), lines);
        } catch (IOException ignored) {}
    }
}

/* ============================================================
 * Login Window
 * ============================================================ */
class ExamLoginFrame extends JFrame {
    private final JTextField userField = new JTextField(12);
    private final JPasswordField passField = new JPasswordField(12);

    ExamLoginFrame() {
        super("🧠 Online Examination – Login");
        ExamDataStore.ensure();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(340, 180);
        setLocationRelativeTo(null);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Username:"), c);
        c.gridx = 1; p.add(userField, c);
        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(passField, c);

        JButton loginBtn = new JButton("Login");
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        p.add(loginBtn, c);
        add(p);

        loginBtn.addActionListener(e -> doLogin());
    }

    private void doLogin() {
        String id = userField.getText().trim();
        String pw = new String(passField.getPassword());
        Map<String, String[]> db = ExamDataStore.loadUsers();

        if (db.containsKey(id) && db.get(id)[0].equals(pw)) {
            JOptionPane.showMessageDialog(this, "✅ Login successful!");
            dispose();
            new ExamMainFrame(id).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "❌ Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

/* ============================================================
 * Main Exam Window
 * ============================================================ */
class ExamMainFrame extends JFrame {
    private final String userId;
    private final Map<String, String[]> db = ExamDataStore.loadUsers();
    private final JLabel welcomeLabel = new JLabel();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    ExamMainFrame(String userId) {
        super("🧠 Online Examination");
        this.userId = userId;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 560);
        setLocationRelativeTo(null);

        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setText("Welcome, " + db.get(userId)[1] + " (" + userId + ")");
        add(welcomeLabel, BorderLayout.NORTH);

        // Tabs
        cards.add(profilePanel(), "profile");
        cards.add(examPanel(), "exam");
        add(cards);

        // Bottom Buttons
        JPanel bottom = new JPanel();
        JButton profBtn = new JButton("Profile");
        JButton examBtn = new JButton("Take Exam");
        JButton logoutBtn = new JButton("Logout");

        profBtn.addActionListener(e -> cardLayout.show(cards, "profile"));
        examBtn.addActionListener(e -> cardLayout.show(cards, "exam"));
        logoutBtn.addActionListener(e -> {
            dispose();
            new ExamLoginFrame().setVisible(true);
        });

        bottom.add(profBtn);
        bottom.add(examBtn);
        bottom.add(logoutBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    /* -----------------------------------------------
     * Profile Panel
     * ----------------------------------------------- */
    private JPanel profilePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);

        JTextField nameField = new JTextField(db.get(userId)[1], 20);
        JPasswordField oldPass = new JPasswordField(12);
        JPasswordField newPass = new JPasswordField(12);

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Full Name:"), c);
        c.gridx = 1; p.add(nameField, c);
        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Old Password:"), c);
        c.gridx = 1; p.add(oldPass, c);
        c.gridx = 0; c.gridy = 2; p.add(new JLabel("New Password:"), c);
        c.gridx = 1; p.add(newPass, c);

        JButton updateBtn = new JButton("Update");
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        p.add(updateBtn, c);

        updateBtn.addActionListener(e -> {
            String oldPw = new String(oldPass.getPassword());
            if (!db.get(userId)[0].equals(oldPw)) {
                JOptionPane.showMessageDialog(p, "❌ Incorrect old password");
                return;
            }
            db.get(userId)[0] = new String(newPass.getPassword());
            db.get(userId)[1] = nameField.getText().trim();
            ExamDataStore.saveUsers(db);
            welcomeLabel.setText("Welcome, " + db.get(userId)[1] + " (" + userId + ")");
            JOptionPane.showMessageDialog(p, "✅ Profile updated!");
        });

        return p;
    }

    /* -----------------------------------------------
     * Exam Panel
     * ----------------------------------------------- */
    private JPanel examPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        java.util.List<Question> questions = Question.sampleQuestions();
        JPanel qPanel = new JPanel(new GridLayout(questions.size(), 1, 5, 5));

        ButtonGroup[] groups = new ButtonGroup[questions.size()];

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            JPanel qp = new JPanel(new GridLayout(0, 1));
            qp.setBorder(BorderFactory.createTitledBorder((i + 1) + ". " + q.text));
            ButtonGroup g = new ButtonGroup();
            groups[i] = g;
            for (int j = 0; j < q.options.length; j++) {
                JRadioButton rb = new JRadioButton(q.options[j]);
                rb.setActionCommand(String.valueOf(j));
                g.add(rb);
                qp.add(rb);
            }
            qPanel.add(qp);
        }

        panel.add(new JScrollPane(qPanel), BorderLayout.CENTER);

        JLabel timerLabel = new JLabel("Time Left: 120s");
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(timerLabel, BorderLayout.NORTH);

        JButton submitBtn = new JButton("Submit");
        panel.add(submitBtn, BorderLayout.SOUTH);

        final int[] timeLeft = {120};
        Timer timer = new Timer(1000, e -> {
            timeLeft[0]--;
            timerLabel.setText("Time Left: " + timeLeft[0] + "s");
            if (timeLeft[0] <= 0) {
                ((Timer) e.getSource()).stop();
                submitBtn.doClick();
            }
        });
        timer.start();

        submitBtn.addActionListener(e -> {
            timer.stop();
            int score = 0;
            for (int i = 0; i < questions.size(); i++) {
                ButtonModel sel = groups[i].getSelection();
                int ans = sel == null ? -1 : Integer.parseInt(sel.getActionCommand());
                if (ans == questions.get(i).answer) score++;
            }
            JOptionPane.showMessageDialog(panel,
                    "✅ Exam Submitted!\\nScore: " + score + "/" + questions.size(),
                    "Result", JOptionPane.INFORMATION_MESSAGE);
        });

        return panel;
    }
}

/* ============================================================
 * Question Model
 * ============================================================ */
class Question {
    String text;
    String[] options;
    int answer;

    Question(String text, String[] options, int answer) {
        this.text = text;
        this.options = options;
        this.answer = answer;
    }

    static java.util.List<Question> sampleQuestions() {
        java.util.List<Question> q = new ArrayList<>();
        q.add(new Question("Which keyword creates a subclass in Java?",
                new String[]{"this", "super", "extends", "implements"}, 2));
        q.add(new Question("Which collection allows duplicates and is ordered?",
                new String[]{"Set", "Map", "List", "Queue"}, 2));
        q.add(new Question("JVM stands for?",
                new String[]{"Java Visual Machine", "Java Virtual Machine", "Just Virtual Machine", "None"}, 1));
        q.add(new Question("Which is NOT an OOP pillar?",
                new String[]{"Encapsulation", "Abstraction", "Recursion", "Polymorphism"}, 2));
        q.add(new Question("Default value of int variable in Java?",
                new String[]{"0", "null", "1", "undefined"}, 0));
        return q;
    }
}
