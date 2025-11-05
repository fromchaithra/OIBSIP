
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * OASIS INFOBYTE – Java Development Internship
 * Task 3: ATM Interface (Swing GUI)
 *
 * Features:
 * - Login using Account Number + PIN
 * - Deposit, Withdraw, Transfer between users
 * - Transaction History
 * - Balance persistence using local CSV files under ./data/
 *
 * Default Accounts (auto-created on first run):
 * 1001, PIN 1234, ₹5000
 * 1002, PIN 2222, ₹3000
 * 1003, PIN 3333, ₹7000
 */
public class Task3_ATMInterface {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ATMLoginFrame().setVisible(true));
    }
}

/* ============================================================
 * Data Store
 * ============================================================ */
class ATMDataStore {
    static final File DATA_DIR = new File("data");
    static final File ACCOUNTS = new File(DATA_DIR, "atm_accounts.csv");
    static final File HISTORY  = new File(DATA_DIR, "atm_history.csv");

    /** Ensure data directory & seed files exist */
    static void ensureData() {
        if (!DATA_DIR.exists()) DATA_DIR.mkdirs();
        try {
            if (!ACCOUNTS.exists()) {
                Files.write(ACCOUNTS.toPath(), Arrays.asList(
                        "1001,1234,5000",
                        "1002,2222,3000",
                        "1003,3333,7000"
                ));
            }
            if (!HISTORY.exists()) Files.createFile(HISTORY.toPath());
        } catch (IOException ignored) {}
    }

    /** Load accounts as Map<id, [pin,balance]> */
    static Map<String, String[]> loadAccounts() {
        ensureData();
        Map<String, String[]> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ACCOUNTS))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length >= 3) {
                    map.put(p[0].trim(), new String[]{p[1].trim(), p[2].trim()});
                }
            }
        } catch (IOException ignored) {}
        return map;
    }

    /** Persist accounts to file */
    static void saveAccounts(Map<String, String[]> map) {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, String[]> e : map.entrySet()) {
            String id = e.getKey();
            String[] v = e.getValue(); // [pin, balance]
            out.add(id + "," + v[0] + "," + v[1]);
        }
        try {
            Files.write(ACCOUNTS.toPath(), out);
        } catch (IOException ignored) {}
    }

    /** Append a line to transaction history */
    static void addHistory(String message) {
        try (FileWriter fw = new FileWriter(HISTORY, true)) {
            fw.write(new Date() + " → " + message + System.lineSeparator());
        } catch (IOException ignored) {}
    }

    /** Read full history */
    static List<String> getHistory() {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(HISTORY))) {
            String s;
            while ((s = br.readLine()) != null) lines.add(s);
        } catch (IOException ignored) {}
        return lines;
    }
}

/* ============================================================
 * Login Window
 * ============================================================ */
class ATMLoginFrame extends JFrame {
    private final JTextField idField  = new JTextField(10);
    private final JPasswordField pinField = new JPasswordField(10);

    ATMLoginFrame() {
        super("🏧 ATM Interface – Login");
        ATMDataStore.ensureData();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(340, 200);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("Account No:"), c);
        c.gridx = 1; panel.add(idField, c);

        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("PIN:"), c);
        c.gridx = 1; panel.add(pinField, c);

        JButton loginButton = new JButton("Login");
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        panel.add(loginButton, c);

        loginButton.addActionListener(e -> doLogin());
        add(panel);
    }

    private void doLogin() {
        String id = idField.getText().trim();
        String pin = new String(pinField.getPassword());
        Map<String, String[]> db = ATMDataStore.loadAccounts();

        if (db.containsKey(id) && db.get(id)[0].equals(pin)) {
            JOptionPane.showMessageDialog(this, "✅ Login Successful!");
            dispose();
            new ATMMainFrame(id).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "❌ Invalid Account or PIN", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}

/* ============================================================
 * Main ATM Window
 * ============================================================ */
class ATMMainFrame extends JFrame {
    private final String userId;
    private final Map<String, String[]> db = ATMDataStore.loadAccounts();
    private final JLabel balanceLabel = new JLabel();

    ATMMainFrame(String userId) {
        super("💳 ATM – User " + userId);
        this.userId = userId;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 320);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(createButton("Transaction History", e -> showHistory()));
        add(createButton("Withdraw", e -> withdraw()));
        add(createButton("Deposit", e -> deposit()));
        add(createButton("Transfer", e -> transfer()));
        add(createButton("Quit", e -> dispose()));

        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(balanceLabel);

        refreshBalance();
    }

    /** Small helper to build buttons with listeners */
    private JButton createButton(String text, ActionListener listener) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.addActionListener(listener);
        return b;
    }

    private int getBalance() {
        return Integer.parseInt(db.get(userId)[1]);
    }

    private void setBalance(int newBalance) {
        db.get(userId)[1] = String.valueOf(newBalance);
        ATMDataStore.saveAccounts(db);
        refreshBalance();
    }

    private void refreshBalance() {
        balanceLabel.setText("Current Balance: ₹" + getBalance());
    }

    private void showHistory() {
        List<String> history = ATMDataStore.getHistory();
        JTextArea area = new JTextArea(15, 45);
        for (String s : history) area.append(s + System.lineSeparator());
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Transaction History", JOptionPane.INFORMATION_MESSAGE);
    }

    private void withdraw() {
        String input = JOptionPane.showInputDialog(this, "Enter amount to withdraw:");
        if (input == null) return;
        try {
            int amount = Integer.parseInt(input.trim());
            if (amount <= 0 || amount > getBalance()) {
                JOptionPane.showMessageDialog(this, "❌ Invalid amount or insufficient balance");
                return;
            }
            setBalance(getBalance() - amount);
            ATMDataStore.addHistory(userId + " withdrew ₹" + amount);
            JOptionPane.showMessageDialog(this, "✅ ₹" + amount + " withdrawn successfully!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "⚠️ Enter a valid number");
        }
    }

    private void deposit() {
        String input = JOptionPane.showInputDialog(this, "Enter amount to deposit:");
        if (input == null) return;
        try {
            int amount = Integer.parseInt(input.trim());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "❌ Invalid amount");
                return;
            }
            setBalance(getBalance() + amount);
            ATMDataStore.addHistory(userId + " deposited ₹" + amount);
            JOptionPane.showMessageDialog(this, "✅ ₹" + amount + " deposited successfully!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "⚠️ Enter a valid number");
        }
    }

    private void transfer() {
        String toId = JOptionPane.showInputDialog(this, "Enter recipient Account No:");
        if (toId == null) return;
        if (!db.containsKey(toId.trim())) {
            JOptionPane.showMessageDialog(this, "❌ Account not found");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Enter transfer amount:");
        if (input == null) return;
        try {
            int amount = Integer.parseInt(input.trim());
            if (amount <= 0 || amount > getBalance()) {
                JOptionPane.showMessageDialog(this, "❌ Invalid or insufficient funds");
                return;
            }
            // debit
            setBalance(getBalance() - amount);
            // credit
            int recipientBalance = Integer.parseInt(db.get(toId)[1]);
            db.get(toId)[1] = String.valueOf(recipientBalance + amount);
            ATMDataStore.saveAccounts(db);

            ATMDataStore.addHistory(userId + " transferred ₹" + amount + " to " + toId);
            JOptionPane.showMessageDialog(this, "✅ ₹" + amount + " transferred successfully!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "⚠️ Enter a valid number");
        }
    }
}
