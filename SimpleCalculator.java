import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class SimpleCalculator extends JFrame implements ActionListener {
    private final JTextField display;
    private double currentResult = 0;
    private String currentOperator = "";
    private boolean startNewNumber = true; // whether next digit starts a new number
    private final DecimalFormat fmt = new DecimalFormat("0.##########");

    public SimpleCalculator() {
        super("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(320, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5,5));

        display = new JTextField("0");
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setFont(new Font("SansSerif", Font.BOLD, 28));
        display.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        add(display, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 4, 6, 6));
        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", "C", "=", "+"
        };

        for (String text : buttons) {
            JButton b = new JButton(text);
            b.setFont(new Font("SansSerif", Font.PLAIN, 22));
            b.addActionListener(this);
            buttonPanel.add(b);
        }

        // Add some padding around the grid
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        center.add(buttonPanel, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (isDigit(cmd)) {
            processDigit(cmd);
        } else if (isOperator(cmd)) {
            processOperator(cmd);
        } else if ("=".equals(cmd)) {
            processEquals();
        } else if ("C".equals(cmd)) {
            clearAll();
        }
    }

    private boolean isDigit(String s) {
        return s.length() == 1 && Character.isDigit(s.charAt(0));
    }

    private boolean isOperator(String s) {
        return "/".equals(s) || "*".equals(s) || "-".equals(s) || "+".equals(s);
    }

    private void processDigit(String digit) {
        if (startNewNumber) {
            // start new number
            display.setText(digit);
            startNewNumber = false;
        } else {
            // append digit (avoid leading zeros)
            String cur = display.getText();
            if ("0".equals(cur)) {
                display.setText(digit);
            } else {
                display.setText(cur + digit);
            }
        }
    }

    private void processOperator(String op) {
        double displayed = parseDisplay();
        if (currentOperator.isEmpty()) {
            // first operator pressed: store displayed value
            currentResult = displayed;
        } else {
            // compute pending operation with displayed number and update result immediately
            currentResult = compute(currentResult, displayed, currentOperator);
            display.setText(fmt.format(currentResult));
        }
        // set new operator and prepare for next number
        currentOperator = op;
        startNewNumber = true;
    }

    private void processEquals() {
        if (currentOperator.isEmpty()) {
            // nothing to compute; keep display
            return;
        }
        double displayed = parseDisplay();
        try {
            currentResult = compute(currentResult, displayed, currentOperator);
            display.setText(fmt.format(currentResult));
        } catch (ArithmeticException ex) {
            display.setText("Error");
        }
        // clear operator so next digit starts new computation (but allow chaining by setting startNewNumber true)
        currentOperator = "";
        startNewNumber = true;
    }

    private void clearAll() {
        currentResult = 0;
        currentOperator = "";
        startNewNumber = true;
        display.setText("0");
    }

    private double parseDisplay() {
        try {
            return Double.parseDouble(display.getText());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private double compute(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) throw new ArithmeticException("Divide by zero");
                return a / b;
            default: return b;
        }
    }

    public static void main(String[] args) {
        // Ensure UI updates run on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            SimpleCalculator calc = new SimpleCalculator();
            calc.setVisible(true);
        });
    }
}