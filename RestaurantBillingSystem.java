import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class RestaurantBillingSystem extends JFrame implements ActionListener {
    JCheckBox[] boxes;
    JLabel[] labels;
    JTextField[] qtyFields;
    JButton calc, clear;
    String[] items = {"Pizza", "Burger", "Tea", "Coffee", "Dosa", "Sandwich", "Juice", "Ice Cream", "Fried Rice", "Noodles"};
    int[] prices = {150, 80, 20, 50, 100, 90, 60, 70, 120, 110};
    Color bgColor = new Color(240, 248, 255);

    public RestaurantBillingSystem() {
        setTitle("🍴 Restaurant Billing System 🍴");
        setSize(620, 700);
        setLayout(null);
        getContentPane().setBackground(bgColor);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("🍴 Restaurant Billing System 🍴", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBounds(80, 20, 450, 30);
        add(title);

        JLabel menu = new JLabel("Select Items:");
        menu.setFont(new Font("Segoe UI", Font.BOLD, 16));
        menu.setBounds(60, 70, 200, 30);
        add(menu);

        boxes = new JCheckBox[items.length];
        labels = new JLabel[items.length];
        qtyFields = new JTextField[items.length];
        int y = 110;

        for (int i = 0; i < items.length; i++) {
            // Checkbox
            boxes[i] = new JCheckBox();
            boxes[i].setBackground(bgColor);
            boxes[i].setBounds(40, y, 25, 25);
            add(boxes[i]);

            // Label
            labels[i] = new JLabel(items[i] + " - ₹" + prices[i]);
            labels[i].setFont(new Font("Segoe UI", Font.PLAIN, 15));
            labels[i].setBounds(70, y, 200, 30);
            add(labels[i]);

            // Quantity field
            qtyFields[i] = new JTextField();
            qtyFields[i].setBounds(350, y, 100, 30);
            qtyFields[i].setHorizontalAlignment(JTextField.CENTER);
            qtyFields[i].setFont(new Font("Segoe UI", Font.BOLD, 15));
            add(qtyFields[i]);

            final int index = i;

            // Clicking label selects checkbox and opens dialog
            labels[i].addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    boxes[index].setSelected(true);
                    openQuantityDialog(boxes[index], qtyFields[index], items[index]);
                }
            });

            // Checkbox click opens dialog
            boxes[i].addActionListener(e -> openQuantityDialog(boxes[index], qtyFields[index], items[index]));

            // Tab navigation (move focus manually)
            boxes[i].setFocusable(true);
            boxes[i].addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_TAB) {
                        e.consume();
                        moveFocusToNext(index);
                    }
                }
            });

            // Label key press handling (Enter or Tab)
            labels[i].setFocusable(true);
            labels[i].addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        boxes[index].setSelected(true);
                        openQuantityDialog(boxes[index], qtyFields[index], items[index]);
                    } else if (e.getKeyCode() == KeyEvent.VK_TAB) {
                        e.consume();
                        moveFocusToNext(index);
                    }
                }
            });

            y += 40;
        }

        // Buttons
        calc = new JButton("Calculate Bill");
        clear = new JButton("Clear");

        calc.setBounds(140, 550, 160, 40);
        clear.setBounds(340, 550, 100, 40);

        calc.setBackground(new Color(50, 205, 50));
        calc.setForeground(Color.WHITE);
        clear.setBackground(new Color(255, 69, 0));
        clear.setForeground(Color.WHITE);

        add(calc);
        add(clear);

        calc.addActionListener(this);
        clear.addActionListener(this);

        // Press Enter on Calculate = Generate Bill
        calc.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    calc.doClick();
                }
            }
        });

        setVisible(true);
    }

    /** Handles Tab traversal logic **/
    private void moveFocusToNext(int currentIndex) {
        if (currentIndex == boxes.length - 1) {
            calc.requestFocus(); // after last item → Calculate button
        } else {
            boxes[currentIndex + 1].requestFocus(); // next checkbox
        }
    }

    /** Quantity popup dialog **/
    private void openQuantityDialog(JCheckBox box, JTextField field, String itemName) {
        if (box.isSelected()) {
            JDialog dialog = new JDialog(this, "Enter Quantity - " + itemName, true);
            dialog.setSize(300, 150);
            dialog.setLayout(new FlowLayout());
            dialog.setLocationRelativeTo(this);

            JLabel lbl = new JLabel("Enter quantity for " + itemName + ": ");
            JTextField qtyInput = new JTextField(10);
            JButton ok = new JButton("OK");
            JButton cancel = new JButton("Cancel");

            dialog.add(lbl);
            dialog.add(qtyInput);
            dialog.add(ok);
            dialog.add(cancel);

            // Enter key = OK
            qtyInput.addActionListener(e -> ok.doClick());

            ok.addActionListener(e -> {
                String qty = qtyInput.getText().trim();
                if (!qty.isEmpty()) {
                    try {
                        int val = Integer.parseInt(qty);
                        if (val > 0) {
                            field.setText(String.valueOf(val));
                            dialog.dispose();
                            transferFocus(); // move to next checkbox
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Enter a positive number!");
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialog, "Enter a valid number!");
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, "Quantity cannot be empty!");
                }
            });

            cancel.addActionListener(e -> {
                box.setSelected(false);
                field.setText("");
                dialog.dispose();
            });

            dialog.setVisible(true);
        } else {
            field.setText("");
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == calc) {
            StringBuilder bill = new StringBuilder();
            int total = 0;

            bill.append("          🍽️ RESTAURANT BILL 🍽️\n");
            bill.append("=========================================\n");
            bill.append(String.format("%-15s %-10s %-10s\n", "Item", "Qty", "Price"));
            bill.append("=========================================\n");

            for (int i = 0; i < items.length; i++) {
                if (boxes[i].isSelected() && !qtyFields[i].getText().isEmpty()) {
                    int qty = Integer.parseInt(qtyFields[i].getText());
                    int price = qty * prices[i];
                    bill.append(String.format("%-15s %-10d ₹%-10d\n", items[i], qty, price));
                    total += price;
                }
            }

            bill.append("=========================================\n");
            bill.append(String.format("%-15s %-10s ₹%-10d\n", "TOTAL", "", total));
            bill.append("=========================================\n");
            bill.append("Thank You! Visit Again 😊");

            showBillPopup(bill.toString());
        }

        if (e.getSource() == clear) {
            for (int i = 0; i < boxes.length; i++) {
                boxes[i].setSelected(false);
                qtyFields[i].setText("");
            }
        }
    }

    private void showBillPopup(String billText) {
        JFrame billFrame = new JFrame("Your Bill");
        billFrame.setSize(420, 450);
        billFrame.setLayout(new BorderLayout());
        billFrame.getContentPane().setBackground(new Color(255, 250, 240));

        JTextArea billArea = new JTextArea();
        billArea.setText(billText);
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JScrollPane scroll = new JScrollPane(billArea);
        billFrame.add(scroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(255, 250, 240));

        JButton printBtn = new JButton("Print");
        JButton closeBtn = new JButton("Close");

        printBtn.setBackground(new Color(65, 105, 225));
        printBtn.setForeground(Color.WHITE);
        closeBtn.setBackground(new Color(220, 20, 60));
        closeBtn.setForeground(Color.WHITE);

        buttonPanel.add(printBtn);
        buttonPanel.add(closeBtn);

        billFrame.add(buttonPanel, BorderLayout.SOUTH);

        printBtn.addActionListener(ev -> {
            try {
                billArea.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(billFrame, "Printing Error: " + ex.getMessage());
            }
        });

        closeBtn.addActionListener(ev -> billFrame.dispose());

        billFrame.setVisible(true);
    }

    public static void main(String[] args) {
        new RestaurantBillingSystem();
    }
}
