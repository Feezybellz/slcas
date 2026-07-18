package gui;

import controller.LibraryManager;
import model.*;
import utils.IDGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.List;
import java.util.Map;

public class AdminPanel extends JPanel {
    private LibraryManager manager;
    private MainWindow parent;
    
    private JComboBox<String> typeCombo;
    private JPanel dynamicFieldsPanel;
    private JTextField titleField;
    private JTextField authorField;
    private JTextField yearField;
    private JTextField extraField; // For ISBN, Issue No, or Volume
    private JLabel extraLabel;

    public AdminPanel(LibraryManager manager, MainWindow parent) {
        this.manager = manager;
        this.parent = parent;
        setLayout(new BorderLayout());
        
        // Left side: Add Item Form
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Library Item"));
        
        typeCombo = new JComboBox<>(new String[]{"Book", "Magazine", "Journal"});
        typeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        titleField = new JTextField();
        authorField = new JTextField();
        yearField = new JTextField();
        extraField = new JTextField();
        extraLabel = new JLabel("ISBN:");
        
        typeCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String type = (String) e.getItem();
                if ("Book".equals(type)) extraLabel.setText("ISBN:");
                else if ("Magazine".equals(type)) extraLabel.setText("Issue Number:");
                else if ("Journal".equals(type)) extraLabel.setText("Volume:");
            }
        });
        
        formPanel.add(new JLabel("Item Type:"));
        formPanel.add(typeCombo);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(extraLabel);
        formPanel.add(extraField);
        formPanel.add(Box.createVerticalStrut(20));
        
        JButton addButton = new JButton("Add Item");
        addButton.addActionListener(e -> addItem());
        formPanel.add(addButton);
        
        // Right side: Actions & Reports
        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new GridLayout(4, 1, 10, 10));
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Admin Actions & Reports"));
        
        JButton undoButton = new JButton("Undo Last Delete");
        undoButton.addActionListener(e -> {
            LibraryItem restored = manager.undoLastDelete();
            if(restored != null) {
                JOptionPane.showMessageDialog(this, "Restored: " + restored.getTitle());
                parent.refreshAllPanels();
            } else {
                JOptionPane.showMessageDialog(this, "No item to restore.");
            }
        });
        
        JButton reportCatBtn = new JButton("Category Distribution Report");
        reportCatBtn.addActionListener(e -> generateCategoryReport());

        JButton reportBorrowBtn = new JButton("Most Borrowed Items Report");
        reportBorrowBtn.addActionListener(e -> generateMostBorrowedReport());

        JButton reportOverdueBtn = new JButton("Users with Overdue Items Report");
        reportOverdueBtn.addActionListener(e -> generateOverdueReport());

        actionsPanel.add(undoButton);
        actionsPanel.add(reportCatBtn);
        actionsPanel.add(reportBorrowBtn);
        actionsPanel.add(reportOverdueBtn);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, actionsPanel);
        splitPane.setDividerLocation(400);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private void addItem() {
        try {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());
            String extra = extraField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            
            if (title.isEmpty() || author.isEmpty() || extra.isEmpty()) {
                throw new IllegalArgumentException("Fields cannot be empty");
            }
            
            LibraryItem item = null;
            String id = IDGenerator.generateID();
            
            if ("Book".equals(type)) {
                item = new Book(id, title, author, year, extra);
            } else if ("Magazine".equals(type)) {
                item = new Magazine(id, title, author, year, Integer.parseInt(extra));
            } else if ("Journal".equals(type)) {
                item = new Journal(id, title, author, year, Integer.parseInt(extra));
            }
            
            manager.addItem(item);
            JOptionPane.showMessageDialog(this, "Item added successfully!");
            titleField.setText(""); authorField.setText(""); yearField.setText(""); extraField.setText("");
            parent.refreshAllPanels();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format for year or extra field.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generateCategoryReport() {
        int books = manager.countItemsByTypeRecursive(manager.getInventory(), "Book", 0);
        int mags = manager.countItemsByTypeRecursive(manager.getInventory(), "Magazine", 0);
        int journals = manager.countItemsByTypeRecursive(manager.getInventory(), "Journal", 0);
        
        String report = String.format("Category Distribution:\nBooks: %d\nMagazines: %d\nJournals: %d", books, mags, journals);
        JOptionPane.showMessageDialog(this, report, "Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void generateMostBorrowedReport() {
        List<LibraryItem> items = manager.getMostBorrowedItems();
        StringBuilder sb = new StringBuilder("Most Borrowed Items:\n\n");
        int shown = 0;
        for (LibraryItem item : items) {
            if (item.getBorrowCount() == 0) continue;
            sb.append(String.format("%d. %s (%s) - borrowed %d time(s)%n",
                    ++shown, item.getTitle(), item.getType(), item.getBorrowCount()));
            if (shown >= 10) break;
        }
        if (shown == 0) {
            sb.append("No items have been borrowed yet.");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Report: Most Borrowed Items", JOptionPane.INFORMATION_MESSAGE);
    }

    private void generateOverdueReport() {
        Map<UserAccount, List<LibraryItem>> overdue = manager.getUsersWithOverdueItems();
        if (overdue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No users currently have overdue items.",
                    "Report: Users with Overdue Items", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Users with Overdue Items:\n\n");
        for (Map.Entry<UserAccount, List<LibraryItem>> entry : overdue.entrySet()) {
            sb.append(entry.getKey().getName()).append(":\n");
            for (LibraryItem item : entry.getValue()) {
                sb.append("   - ").append(item.getTitle())
                  .append(" (due ").append(item.getDueDate()).append(")\n");
            }
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Report: Users with Overdue Items", JOptionPane.WARNING_MESSAGE);
    }
    
    public void refresh() {
        // Nothing to refresh currently
    }
}
