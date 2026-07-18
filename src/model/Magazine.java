package model;

import java.util.Calendar;

public class Magazine extends LibraryItem {
    private static final long serialVersionUID = 1L;
    private int issueNumber;

    public Magazine(String id, String title, String author, int year, int issueNumber) {
        super(id, title, author, year);
        this.issueNumber = issueNumber;
    }

    @Override
    public void borrowItem(UserAccount user) {
        if (isAvailable()) {
            this.available = false;
            incrementAccess();
            incrementBorrow();
            // Magazines due in 7 days
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, 7);
            setDueDate(cal.getTime());
            
            if(user != null) {
                user.borrow(this);
            }
        }
    }

    @Override
    public String getType() { return "Magazine"; }
    
    @Override
    public String getExtraInfo() { return "Issue: " + issueNumber; }
    
    public int getIssueNumber() { return issueNumber; }
}
