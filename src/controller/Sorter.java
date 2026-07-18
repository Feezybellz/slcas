package controller;

import model.LibraryItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Sorter {

    // Merge sort - splits the list in half, sorts each half, then merges them back.
    // I picked this one because it's fast even when there are lots of items.
    public static void mergeSort(List<LibraryItem> list, Comparator<LibraryItem> comparator) {
        if (list.size() < 2) return;

        int mid = list.size() / 2;
        List<LibraryItem> left = new ArrayList<>(list.subList(0, mid));
        List<LibraryItem> right = new ArrayList<>(list.subList(mid, list.size()));

        mergeSort(left, comparator);
        mergeSort(right, comparator);
        merge(list, left, right, comparator);
    }

    private static void merge(List<LibraryItem> result, List<LibraryItem> left, List<LibraryItem> right, Comparator<LibraryItem> comp) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (comp.compare(left.get(i), right.get(j)) <= 0) {
                result.set(k++, left.get(i++));
            } else {
                result.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) result.set(k++, left.get(i++));
        while (j < right.size()) result.set(k++, right.get(j++));
    }
    
    // Selection sort - finds the smallest each time and swaps it to the front.
    // Slower than merge sort but easier to understand.
    public static void selectionSort(List<LibraryItem> list, Comparator<LibraryItem> comparator) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (comparator.compare(list.get(j), list.get(minIdx)) < 0) {
                    minIdx = j;
                }
            }
            // swap the two items
            LibraryItem temp = list.get(minIdx);
            list.set(minIdx, list.get(i));
            list.set(i, temp);
        }
    }
    
    // these decide what to sort by (title, author or year)
    public static Comparator<LibraryItem> byTitle() {
        return (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle());
    }
    
    public static Comparator<LibraryItem> byAuthor() {
        return (a, b) -> a.getAuthor().compareToIgnoreCase(b.getAuthor());
    }
    
    public static Comparator<LibraryItem> byYear() {
        return (a, b) -> Integer.compare(a.getYear(), b.getYear());
    }
}
