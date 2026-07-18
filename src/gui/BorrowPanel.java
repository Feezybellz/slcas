package gui;

import controller.LibraryManager;
import model.LibraryItem;
import model.UserAccount;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BorrowPanel extends JPanel {
    private LibraryManager manager;
    private MainWindow parent;
    
    private JComboBox<UserAccount> userCombo;
    private JComboBox<String> itemCombo; // holds IDs or titles
    
    public BorrowPanel(LibraryManager manager, MainWindow parent) {
        this.manager = manager;
        this.parent = parent;
        setLayout(new BorderLayout());
        
        JPanel topPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        userCombo = new JComboBox<>();
        itemCombo = new JComboBox<>();
        
        topPanel.add(new JLabel("Select User:"));
        topPanel.add(userCombo);
        topPanel.add(new JLabel("Select Item:"));
        topPanel.add(itemCombo);
        
        JButton borrowBtn = new JButton("Borrow");
        JButton returnBtn = new JButton("Return");
        JButton reserveBtn = new JButton("Reserve");
        
        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.add(borrowBtn);
        btnPanel.add(returnBtn);
        btnPanel.add(reserveBtn);
        
        add(topPanel, BorderLayout.NORTH);
        add(btnPanel, BorderLayout.CENTER);
        
        borrowBtn.addActionListener(e -> borrowAction());
        returnBtn.addActionListener(e -> returnAction());
        reserveBtn.addActionListener(e -> reserveAction());
        
        refresh();
    }
    
    private void borrowAction() {
        UserAccount user = (UserAccount) userCombo.getSelectedItem();
        String itemStr = (String) itemCombo.getSelectedItem();
        if(user == null || itemStr == null) return;
        
        String itemId = itemStr.split(" - ")[0];
        LibraryItem item = findItemById(itemId);
        
        if (item != null) {
            if (item.isAvailable()) {
                manager.borrowItem(item, user);
                JOptionPane.showMessageDialog(this, "Successfully borrowed: " + item.getTitle());
                parent.refreshAllPanels();
            } else {
                JOptionPane.showMessageDialog(this, "Item is currently not available. You can reserve it.", "Not Available", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
    
    private void returnAction() {
        UserAccount user = (UserAccount) userCombo.getSelectedItem();
        String itemStr = (String) itemCombo.getSelectedItem();
        if(user == null || itemStr == null) return;
        
        String itemId = itemStr.split(" - ")[0];
        LibraryItem item = findItemById(itemId);
        
        if (item != null && !item.isAvailable()) {
            manager.returnItem(item, user);
            JOptionPane.showMessageDialog(this, "Successfully returned: " + item.getTitle());
            
            // Check waitlist
            UserAccount nextUser = manager.getNextFromWaitlist();
            if(nextUser != null) {
                JOptionPane.showMessageDialog(this, "Notice: Item is reserved for " + nextUser.getName() + " from the waitlist.");
                manager.borrowItem(item, nextUser);
            }
            parent.refreshAllPanels();
        } else {
            JOptionPane.showMessageDialog(this, "Item is already available.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void reserveAction() {
        UserAccount user = (UserAccount) userCombo.getSelectedItem();
        if(user != null) {
            manager.reserveItem(user);
            JOptionPane.showMessageDialog(this, "User added to waitlist!");
        }
    }
    
    private LibraryItem findItemById(String id) {
        for(LibraryItem item : manager.getInventory()) {
            if(item.getId().equals(id)) return item;
        }
        return null;
    }
    
    public void refresh() {
        userCombo.removeAllItems();
        for(UserAccount u : manager.getUsers()) {
            userCombo.addItem(u);
        }
        
        itemCombo.removeAllItems();
        for(LibraryItem item : manager.getInventory()) {
            itemCombo.addItem(item.getId() + " - " + item.getTitle() + " (" + (item.isAvailable() ? "Avail" : "Borrowed") + ")");
        }
    }
}
