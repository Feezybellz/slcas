/*
 * Author: Afeez Bello
 * Matric: 2023/C/CYB/0339
 * Student ID: 30009460
 */
package gui;

import controller.LibraryManager;
import utils.FileHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Date;

public class MainWindow extends JFrame {
    private LibraryManager manager;
    private JTabbedPane tabbedPane;
    private JLabel statusBar;
    private ViewItemsPanel viewItemsPanel;
    private BorrowPanel borrowPanel;
    private AdminPanel adminPanel;
    private SearchSortPanel searchSortPanel;

    public MainWindow() {
        manager = FileHandler.loadState();
        
        setTitle("MIVA Smart Library System - Afeez Bello (2023/C/CYB/0339)");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();
        
        viewItemsPanel = new ViewItemsPanel(manager);
        borrowPanel = new BorrowPanel(manager, this);
        adminPanel = new AdminPanel(manager, this);
        searchSortPanel = new SearchSortPanel(manager);
        
        tabbedPane.addTab("View Items", viewItemsPanel);
        tabbedPane.addTab("Borrow/Return", borrowPanel);
        tabbedPane.addTab("Admin Dashboard", adminPanel);
        tabbedPane.addTab("Search & Sort", searchSortPanel);
        
        // Listener to refresh panels when switching tabs
        tabbedPane.addChangeListener(e -> refreshAllPanels());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Status Bar
        statusBar = new JLabel(" System Ready | Total Items: " + manager.getInventory().size());
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        add(statusBar, BorderLayout.SOUTH);
        
        // Advanced GUI: Timer for Overdue Notifications
        Timer timer = new Timer(60000, e -> checkOverdueItems());
        timer.start();
        
        // Save state on close
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                FileHandler.saveState(manager);
            }
        });
    }
    
    public void refreshAllPanels() {
        viewItemsPanel.refreshTable();
        borrowPanel.refresh();
        adminPanel.refresh();
        searchSortPanel.refreshTable();
        updateStatusBar("Panels refreshed. Total items: " + manager.getInventory().size());
    }
    
    public void updateStatusBar(String message) {
        statusBar.setText(" " + message);
    }

    private void checkOverdueItems() {
        Date now = new Date();
        int overdueCount = 0;
        for (model.LibraryItem item : manager.getInventory()) {
            if (!item.isAvailable() && item.getDueDate() != null && item.getDueDate().before(now)) {
                overdueCount++;
            }
        }
        if (overdueCount > 0) {
            JOptionPane.showMessageDialog(this, 
                "Alert: There are " + overdueCount + " overdue items!", 
                "Overdue Reminder", 
                JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        
        SwingUtilities.invokeLater(() -> {
            new MainWindow().setVisible(true);
        });
    }
}
