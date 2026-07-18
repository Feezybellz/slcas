package model;

import java.util.Calendar;

public class Journal extends LibraryItem {
    private static final long serialVersionUID = 1L;
    private int volume;

    public Journal(String id, String title, String author, int year, int volume) {
        super(id, title, author, year);
        this.volume = volume;
    }

    @Override
    public void borrowItem(UserAccount user) {
        if (isAvailable()) {
            this.available = false;
            incrementAccess();
            incrementBorrow();
            // Journals due in 3 days
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, 3);
            setDueDate(cal.getTime());
            
            if(user != null) {
                user.borrow(this);
            }
        }
    }

    @Override
    public String getType() { return "Journal"; }
    
    @Override
    public String getExtraInfo() { return "Volume: " + volume; }
    
    public int getVolume() { return volume; }
}
