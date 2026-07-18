package model;

public interface Borrowable {
    void borrowItem(UserAccount user);
    void returnItem(UserAccount user);
    boolean isAvailable();
}
