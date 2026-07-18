package gui;

import controller.LibraryManager;
import controller.SearchEngine;
import controller.Sorter;
import model.LibraryItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchSortPanel extends JPanel {
    private LibraryManager manager;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<LibraryItem> currentDisplayList;

    public SearchSortPanel(LibraryManager manager) {
        this.manager = manager;
        this.currentDisplayList = new ArrayList<>(manager.getInventory());
        setLayout(new BorderLayout());
        
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        
        // Search Section
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search"));
        
        JTextField searchField = new JTextField(15);
        JComboBox<String> searchByCombo = new JComboBox<>(new String[]{"Title", "Author", "Type"});
        JComboBox<String> searchAlgoCombo = new JComboBox<>(new String[]{"Linear Search", "Binary Search", "Recursive Search"});
        JButton searchBtn = new JButton("Search");
        JButton resetBtn = new JButton("Reset");
        
        searchPanel.add(new JLabel("Keyword:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("By:"));
        searchPanel.add(searchByCombo);
        searchPanel.add(new JLabel("Algorithm:"));
        searchPanel.add(searchAlgoCombo);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);
        
        // Sort Section
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortPanel.setBorder(BorderFactory.createTitledBorder("Sort"));
        
        JComboBox<String> sortByCombo = new JComboBox<>(new String[]{"Title", "Author", "Year"});
        JComboBox<String> sortAlgoCombo = new JComboBox<>(new String[]{"Merge Sort", "Selection Sort"});
        JButton sortBtn = new JButton("Sort");
        
        sortPanel.add(new JLabel("Sort By:"));
        sortPanel.add(sortByCombo);
        sortPanel.add(new JLabel("Algorithm:"));
        sortPanel.add(sortAlgoCombo);
        sortPanel.add(sortBtn);
        
        topPanel.add(searchPanel);
        topPanel.add(sortPanel);
        add(topPanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Type", "Title", "Author", "Year"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Actions
        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            if(query.isEmpty()) return;
            String by = (String) searchByCombo.getSelectedItem();
            String algo = (String) searchAlgoCombo.getSelectedItem();
            
            List<LibraryItem> inv = manager.getInventory();
            List<LibraryItem> results = new ArrayList<>();
            
            if ("Linear Search".equals(algo)) {
                if ("Title".equals(by)) results = SearchEngine.linearSearchByTitle(inv, query);
                else if ("Author".equals(by)) results = SearchEngine.linearSearchByAuthor(inv, query);
                else results = SearchEngine.linearSearchByType(inv, query);
            } else if ("Binary Search".equals(algo)) {
                // binary search needs the list sorted by title, so it only works for title
                if ("Title".equals(by)) {
                    Sorter.mergeSort(inv, Sorter.byTitle());
                    LibraryItem res = SearchEngine.recursiveBinarySearch(inv, query, 0, inv.size() - 1);
                    if (res != null) results.add(res);
                } else {
                    // if they picked author or type, just use the recursive search instead
                    SearchEngine.recursiveSearch(inv, query, by, 0, results);
                }
            } else if ("Recursive Search".equals(algo)) {
                SearchEngine.recursiveSearch(inv, query, by, 0, results);
            }
            
            currentDisplayList = results;
            updateTable();
        });
        
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            currentDisplayList = new ArrayList<>(manager.getInventory());
            updateTable();
        });
        
        sortBtn.addActionListener(e -> {
            String by = (String) sortByCombo.getSelectedItem();
            String algo = (String) sortAlgoCombo.getSelectedItem();
            
            Comparator<LibraryItem> comp = Sorter.byTitle();
            if("Author".equals(by)) comp = Sorter.byAuthor();
            else if("Year".equals(by)) comp = Sorter.byYear();
            
            if ("Merge Sort".equals(algo)) {
                Sorter.mergeSort(currentDisplayList, comp);
            } else {
                Sorter.selectionSort(currentDisplayList, comp);
            }
            updateTable();
        });
        
        refreshTable();
    }
    
    private void updateTable() {
        tableModel.setRowCount(0);
        for(LibraryItem item : currentDisplayList) {
            tableModel.addRow(new Object[]{item.getId(), item.getType(), item.getTitle(), item.getAuthor(), item.getYear()});
        }
    }
    
    public void refreshTable() {
        currentDisplayList = new ArrayList<>(manager.getInventory());
        updateTable();
    }
}
