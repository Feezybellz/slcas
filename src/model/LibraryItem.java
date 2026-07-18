package model;

import java.io.Serializable;
import java.util.Date;

public abstract class LibraryItem implements Borrowable, Serializable {
    private static final long serialVersionUID = 1L;

    protected String id;
    protected String title;
    protected String author;
    protected int year;
    protected boolean available;
    protected int accessCount; // how many times it's been looked at (for the cache)
    protected int borrowCount; // how many times it's been borrowed (for the report)
    protected Date dueDate;    // when it needs to be returned, used to check overdue

    public LibraryItem(String id, String title, String author, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.available = true;
        this.accessCount = 0;
        this.borrowCount = 0;
        this.dueDate = null;
    }

    public void incrementAccess() { this.accessCount++; }
    public void incrementBorrow() { this.borrowCount++; }

    // setters so I can put these values back when loading from the file
    public void setAvailable(boolean available) { this.available = available; }
    public void setAccessCount(int accessCount) { this.accessCount = accessCount; }
    public void setBorrowCount(int borrowCount) { this.borrowCount = borrowCount; }
    
    // Getters and Setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }
    public int getAccessCount() { return accessCount; }
    public int getBorrowCount() { return borrowCount; }
    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    @Override
    public boolean isAvailable() { return available; }
    
    @Override
    public void returnItem(UserAccount user) { 
        this.available = true; 
        this.dueDate = null;
        if(user != null) {
            user.returnItem(this);
        }
    }

    public abstract String getType();
    public abstract String getExtraInfo();
}
