/*
 * Author: Afeez Bello
 * Matric: 2023/C/CYB/0339
 * Student ID: 30009460
 */
package controller;

import model.LibraryItem;
import model.UserAccount;
import java.io.Serializable;
import java.util.*;

public class LibraryManager implements Serializable {
    private static final long serialVersionUID = 1L;

    // the data structures the assignment asked us to use
    private List<LibraryItem> inventory;   // main list that holds all the items
    private Queue<UserAccount> waitlist;   // queue for the reservation waitlist
    private Deque<LibraryItem> undoStack;  // used like a stack so we can undo a delete
    private LibraryItem[] hotCache;        // fixed array for the most used items
    private List<UserAccount> users;       // all the users
    
    public LibraryManager() {
        inventory = new ArrayList<>();
        waitlist = new LinkedList<>();
        undoStack = new ArrayDeque<>();
        hotCache = new LibraryItem[5]; // Fixed size of 5
        users = new ArrayList<>();
        
        // start with one user so the app isn't empty when it opens
        users.add(new UserAccount("U001", "Admin User"));
    }

    public void addItem(LibraryItem item) {
        inventory.add(item);
    }

    public void deleteItem(LibraryItem item) {
        if (inventory.remove(item)) {
            undoStack.push(item); // keep it on the stack in case we want to undo
        }
    }

    public LibraryItem undoLastDelete() {
        if (!undoStack.isEmpty()) {
            LibraryItem restored = undoStack.pop();
            inventory.add(restored);
            return restored;
        }
        return null;
    }

    public void reserveItem(UserAccount user) {
        if(!waitlist.contains(user)) {
            waitlist.offer(user); // add them to the back of the queue
        }
    }
    
    public UserAccount getNextFromWaitlist() {
        return waitlist.poll();
    }

    public List<LibraryItem> getInventory() {
        return inventory;
    }
    
    public List<UserAccount> getUsers() {
        return users;
    }
    
    public void addUser(UserAccount user) {
        users.add(user);
    }
    
    public void borrowItem(LibraryItem item, UserAccount user) {
        if (item.isAvailable()) {
            item.borrowItem(user);
            updateHotCache(item);
        }
    }
    
    public void returnItem(LibraryItem item, UserAccount user) {
        if (!item.isAvailable()) {
            item.returnItem(user);
        }
    }
    
    private void updateHotCache(LibraryItem item) {
        // if the item is already in the cache do nothing, otherwise put it in an empty
        // slot, and if the cache is full swap out the one that's been used the least
        boolean found = false;
        for (int i = 0; i < hotCache.length; i++) {
            if (hotCache[i] == item) {
                found = true;
                break;
            }
        }
        if (!found) {
            for (int i = 0; i < hotCache.length; i++) {
                if (hotCache[i] == null) {
                    hotCache[i] = item;
                    return;
                }
            }
            // find the least used item in the cache
            int minIdx = 0;
            for (int i = 1; i < hotCache.length; i++) {
                if (hotCache[i].getAccessCount() < hotCache[minIdx].getAccessCount()) {
                    minIdx = i;
                }
            }
            if (item.getAccessCount() > hotCache[minIdx].getAccessCount()) {
                hotCache[minIdx] = item;
            }
        }
    }

    public LibraryItem[] getHotCache() {
        return hotCache;
    }

    // report - gives back the items sorted so the most borrowed ones are first
    public List<LibraryItem> getMostBorrowedItems() {
        List<LibraryItem> sorted = new ArrayList<>(inventory);
        sorted.sort((a, b) -> Integer.compare(b.getBorrowCount(), a.getBorrowCount()));
        return sorted;
    }

    // report - finds users who have items that are past their due date
    public Map<UserAccount, List<LibraryItem>> getUsersWithOverdueItems() {
        Map<UserAccount, List<LibraryItem>> result = new LinkedHashMap<>();
        Date now = new Date();
        for (UserAccount user : users) {
            List<LibraryItem> overdue = new ArrayList<>();
            for (LibraryItem item : user.getBorrowedItems()) {
                if (item.getDueDate() != null && item.getDueDate().before(now)) {
                    overdue.add(item);
                }
            }
            if (!overdue.isEmpty()) {
                result.put(user, overdue);
            }
        }
        return result;
    }

    // recursive method that counts how many items of a certain type are in the list.
    // it checks one item then calls itself for the next one.
    public int countItemsByTypeRecursive(List<LibraryItem> list, String type, int index) {
        if (index >= list.size()) return 0; // base case - end of the list
        
        int count = list.get(index).getType().equalsIgnoreCase(type) ? 1 : 0;
        return count + countItemsByTypeRecursive(list, type, index + 1);
    }
    
    // another recursive one - adds up the overdue fines.
    // I assumed $1 for each day an item is late.
    public double computeTotalOverdueChargesRecursive(int[] daysOverdue, int index) {
        if(index >= daysOverdue.length) return 0.0;
        double charge = daysOverdue[index] > 0 ? daysOverdue[index] * 1.0 : 0.0;
        return charge + computeTotalOverdueChargesRecursive(daysOverdue, index + 1);
    }
}
