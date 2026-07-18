package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String userId;
    private String name;
    private List<LibraryItem> borrowedItems;

    public UserAccount(String userId, String name) {
        this.userId = userId;
        this.name = name;
        this.borrowedItems = new ArrayList<>();
    }

    public void borrow(LibraryItem item) { 
        if(!borrowedItems.contains(item)) {
            borrowedItems.add(item); 
        }
    }
    
    public void returnItem(LibraryItem item) { 
        borrowedItems.remove(item); 
    }
    
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public List<LibraryItem> getBorrowedItems() { return borrowedItems; }
    
    @Override
    public String toString() {
        return name + " (" + userId + ")";
    }
}
