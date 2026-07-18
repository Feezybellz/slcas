package model;

import java.util.Calendar;
import java.util.Date;

public class Book extends LibraryItem {
    private static final long serialVersionUID = 1L;
    private String isbn;

    public Book(String id, String title, String author, int year, String isbn) {
        super(id, title, author, year);
        this.isbn = isbn;
    }

    @Override
    public void borrowItem(UserAccount user) {
        if (isAvailable()) {
            this.available = false;
            incrementAccess();
            incrementBorrow();
            // Books are due in 14 days
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, 14);
            setDueDate(cal.getTime());
            
            if(user != null) {
                user.borrow(this);
            }
        }
    }

    @Override
    public String getType() { return "Book"; }
    
    @Override
    public String getExtraInfo() { return "ISBN: " + isbn; }
    
    public String getIsbn() { return isbn; }
}
