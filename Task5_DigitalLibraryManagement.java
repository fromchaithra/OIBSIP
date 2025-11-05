
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.io.*;
import java.nio.file.Files;
import java.util.*;

/**
 * OASIS INFOBYTE – Java Development Internship
 * Task 5: Digital Library Management System (Swing GUI)
 *
 * Features:
 * - Add new books (Title, Author, ID)
 * - Issue and return books
 * - View all books with status
 * - Data stored locally in CSV file (data/library_books.csv)
 */

public class Task5_DigitalLibraryManagement {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryMainFrame().setVisible(true));
    }
}

/* ============================================================
 * Data Store
 * ============================================================ */
class LibraryDataStore {
    static final File DATA_DIR = new File("data");
    static final File BOOKS = new File(DATA_DIR, "library_books.csv");

    static void ensure() {
        if (!DATA_DIR.exists()) DATA_DIR.mkdirs();
        try {
            if (!BOOKS.exists()) {
                Files.write(BOOKS.toPath(), Arrays.asList(
                        "101,The Alchemist,Paulo Coelho,Available",
                        "102,Atomic Habits,James Clear,Available",
                        "103,Rich Dad Poor Dad,Robert Kiyosaki,Available"
                ));
            }
        } catch (IOException ignored) {}
    }

    static List<String[]> loadBooks() {
        ensure();
        List<String[]> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(BOOKS))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length >= 4) list.add(p);
            }
        } catch (IOException ignored) {}
        return list;
    }

    static void saveBooks(List<String[]> list) {
        try (FileWriter fw = new FileWriter(BOOKS)) {
            for (String[] s : list) {
                fw.write(String.join(",", s) + "\n");
            }
        } catch (IOException ignored) {}
    }
}

/* ============================================================
 * Main GUI Frame
 * ============================================================ */
class LibraryMainFrame extends JFrame {
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Book ID", "Title", "Author", "Status"}, 0);
    private final JTable table = new JTable(model);

    LibraryMainFrame() {
        super("📚 Digital Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("📖 Digital Library Management System", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(heading, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton addBookBtn = new JButton("Add Book");
        JButton issueBookBtn = new JButton("Issue Book");
        JButton returnBookBtn = new JButton("Return Book");
        JButton refreshBtn = new JButton("Refresh");

        bottomPanel.add(addBookBtn);
        bottomPanel.add(issueBookBtn);
        bottomPanel.add(returnBookBtn);
        bottomPanel.add(refreshBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        addBookBtn.addActionListener(this::addBook);
        issueBookBtn.addActionListener(this::issueBook);
        returnBookBtn.addActionListener(this::returnBook);
        refreshBtn.addActionListener(e -> loadBooks());

        loadBooks();
    }

    /* -----------------------------------------------
     * Load Books
     * ----------------------------------------------- */
    private void loadBooks() {
        model.setRowCount(0);
        for (String[] s : LibraryDataStore.loadBooks()) {
            model.addRow(s);
        }
    }

    /* -----------------------------------------------
     * Add New Book
     * ----------------------------------------------- */
    private void addBook(ActionEvent e) {
        JTextField idField = new JTextField(8);
        JTextField titleField = new JTextField(20);
        JTextField authorField = new JTextField(20);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("Book ID:"), c);
        c.gridx = 1; panel.add(idField, c);
        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("Title:"), c);
        c.gridx = 1; panel.add(titleField, c);
        c.gridx = 0; c.gridy = 2; panel.add(new JLabel("Author:"), c);
        c.gridx = 1; panel.add(authorField, c);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Book", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();

            if (id.isEmpty() || title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ All fields are required.");
                return;
            }

            List<String[]> list = LibraryDataStore.loadBooks();
            for (String[] s : list) {
                if (s[0].equals(id)) {
                    JOptionPane.showMessageDialog(this, "❌ Book ID already exists!");
                    return;
                }
            }

            list.add(new String[]{id, title, author, "Available"});
            LibraryDataStore.saveBooks(list);
            loadBooks();
            JOptionPane.showMessageDialog(this, "✅ Book added successfully!");
        }
    }

    /* -----------------------------------------------
     * Issue Book
     * ----------------------------------------------- */
    private void issueBook(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Select a book to issue.");
            return;
        }
        String status = (String) model.getValueAt(row, 3);
        if (status.equalsIgnoreCase("Issued")) {
            JOptionPane.showMessageDialog(this, "❌ This book is already issued.");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter Student Name to issue:");
        if (name == null || name.trim().isEmpty()) return;

        model.setValueAt("Issued to: " + name.trim(), row, 3);
        saveTable();
        JOptionPane.showMessageDialog(this, "✅ Book issued to " + name + ".");
    }

    /* -----------------------------------------------
     * Return Book
     * ----------------------------------------------- */
    private void returnBook(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Select a book to return.");
            return;
        }
        String status = (String) model.getValueAt(row, 3);
        if (status.startsWith("Issued")) {
            model.setValueAt("Available", row, 3);
            saveTable();
            JOptionPane.showMessageDialog(this, "✅ Book returned successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "❌ This book is not issued.");
        }
    }

    /* -----------------------------------------------
     * Save Table back to CSV
     * ----------------------------------------------- */
    private void saveTable() {
        List<String[]> list = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            String[] s = new String[4];
            for (int j = 0; j < 4; j++) {
                s[j] = (String) model.getValueAt(i, j);
            }
            list.add(s);
        }
        LibraryDataStore.saveBooks(list);
    }
}
