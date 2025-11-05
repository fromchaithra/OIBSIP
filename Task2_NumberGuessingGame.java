
import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Task2_NumberGuessingGame extends JFrame {

    private int target;           // Random target number
    private int attempts;         // Number of tries used
    private final int maxAttempts = 7;
    private int round = 1;
    private int score = 0;

    private final Random random = new Random();

    private final JLabel infoLabel = new JLabel();
    private final JTextField guessField = new JTextField(10);
    private final JTextArea logArea = new JTextArea(10, 35);
    private final JButton guessButton = new JButton("Guess");
    private final JButton nextRoundButton = new JButton("Next Round");

    public Task2_NumberGuessingGame() {
        super("🎯 Number Guessing Game – Oasis Infobyte");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 380);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ======== TOP INFO LABEL ========
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        add(infoLabel, BorderLayout.NORTH);

        // ======== MIDDLE PANEL (Input + Buttons) ========
        JPanel middlePanel = new JPanel();
        middlePanel.add(new JLabel("Enter your guess (1–100):"));
        middlePanel.add(guessField);
        middlePanel.add(guessButton);
        middlePanel.add(nextRoundButton);
        add(middlePanel, BorderLayout.CENTER);

        // ======== LOG AREA (Result History) ========
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        add(new JScrollPane(logArea), BorderLayout.SOUTH);

        // Button state
        nextRoundButton.setEnabled(false);

        // Button actions
        guessButton.addActionListener(e -> handleGuess());
        nextRoundButton.addActionListener(e -> startNewRound());

        // Start the first round
        startNewRound();
    }

    /** Starts or resets a new round */
    private void startNewRound() {
        target = random.nextInt(100) + 1;
        attempts = 0;
        infoLabel.setText("Round " + round + ": Guess a number (1–100) | Attempts left: " + maxAttempts);
        logArea.append("\\n🎮 --- Starting Round " + round + " ---\\n");
        guessField.setText("");
        guessField.requestFocus();
        guessButton.setEnabled(true);
        nextRoundButton.setEnabled(false);
    }

    /** Handles guess button click */
    private void handleGuess() {
        String text = guessField.getText().trim();
        int guess;

        try {
            guess = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter a valid number between 1–100.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (guess < 1 || guess > 100) {
            JOptionPane.showMessageDialog(this, "⚠️ Number must be between 1 and 100.", "Out of Range", JOptionPane.WARNING_MESSAGE);
            return;
        }

        attempts++;

        if (guess == target) {
            int points = (maxAttempts - attempts + 1) * 10;
            score += points;
            logArea.append("✅ Correct! Number was " + target + ". You scored +" + points + " points.\\n");
            guessButton.setEnabled(false);
            nextRoundButton.setEnabled(true);
            round++;
        } else if (guess < target) {
            logArea.append("🔼 Try a higher number. (" + attempts + "/" + maxAttempts + " attempts used)\\n");
        } else {
            logArea.append("🔽 Try a lower number. (" + attempts + "/" + maxAttempts + " attempts used)\\n");
        }

        if (attempts >= maxAttempts && guess != target) {
            logArea.append("❌ Out of attempts! The number was " + target + ".\\n");
            guessButton.setEnabled(false);
            nextRoundButton.setEnabled(true);
            round++;
        }

        infoLabel.setText("Round " + (round - 1) + " | Score: " + score + " | Attempts: " + attempts + "/" + maxAttempts);
        guessField.setText("");
        guessField.requestFocus();
    }

    /** Main method */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Task2_NumberGuessingGame().setVisible(true));
    }
}
