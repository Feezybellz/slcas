package controller;

import model.LibraryItem;
import java.util.List;
import java.util.ArrayList;

public class SearchEngine {

    // Linear search - just goes through every item one by one and checks it.
    // Works even if the list isn't sorted.
    public static List<LibraryItem> linearSearchByTitle(List<LibraryItem> inventory, String title) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : inventory) {
            item.incrementAccess();
            if (item.getTitle().toLowerCase().contains(title.toLowerCase())) {
                results.add(item);
            }
        }
        return results;
    }
    
    public static List<LibraryItem> linearSearchByAuthor(List<LibraryItem> inventory, String author) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : inventory) {
            item.incrementAccess();
            if (item.getAuthor().toLowerCase().contains(author.toLowerCase())) {
                results.add(item);
            }
        }
        return results;
    }

    public static List<LibraryItem> linearSearchByType(List<LibraryItem> inventory, String type) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : inventory) {
            item.incrementAccess();
            if (item.getType().toLowerCase().contains(type.toLowerCase())) {
                results.add(item);
            }
        }
        return results;
    }

    // Binary search, done with recursion. This one is faster but the list HAS to be
    // sorted by title first or it won't work. It keeps cutting the list in half.
    public static LibraryItem recursiveBinarySearch(List<LibraryItem> sortedList, String targetTitle, int low, int high) {
        if (low > high) return null; // base case - we didn't find it

        int mid = low + (high - low) / 2;
        LibraryItem midItem = sortedList.get(mid);
        int comparison = midItem.getTitle().compareToIgnoreCase(targetTitle);

        if (comparison == 0) {
            midItem.incrementAccess();
            return midItem;
        }
        if (comparison > 0) {
            return recursiveBinarySearch(sortedList, targetTitle, low, mid - 1);
        }
        return recursiveBinarySearch(sortedList, targetTitle, mid + 1, high);
    }
    
    // Another recursive search, but this one just calls itself and moves the index
    // up by 1 each time instead of cutting in half. Can search by title, author or type.
    public static void recursiveSearch(List<LibraryItem> list, String query, String searchBy, int index, List<LibraryItem> results) {
        if (index >= list.size()) {
            return; // base case - reached the end of the list, so stop
        }
        
        LibraryItem item = list.get(index);
        item.incrementAccess();
        
        boolean match = false;
        if (searchBy.equalsIgnoreCase("title") && item.getTitle().toLowerCase().contains(query.toLowerCase())) {
            match = true;
        } else if (searchBy.equalsIgnoreCase("author") && item.getAuthor().toLowerCase().contains(query.toLowerCase())) {
            match = true;
        } else if (searchBy.equalsIgnoreCase("type") && item.getType().toLowerCase().contains(query.toLowerCase())) {
            match = true;
        }
        
        if (match) {
            results.add(item);
        }
        
        recursiveSearch(list, query, searchBy, index + 1, results);
    }
}
