package utils;

import controller.LibraryManager;
import model.Book;
import model.Journal;
import model.LibraryItem;
import model.Magazine;
import model.UserAccount;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// This class saves and loads the library data.
// I used a plain text file instead of binary so you can actually open it and read it.
// Each line is one item or one user, and the values are separated by | signs.
// The file has an [ITEMS] section and a [USERS] section.
public class FileHandler {
    private static final String FILE_NAME = "library_data.txt";
    private static final String DELIM = "\\|";

    public static void saveState(LibraryManager manager) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            pw.println("# SLCAS Library Data File (plain-text format)");
            pw.println("# Fields: type|id|title|author|year|available|accessCount|borrowCount|dueMillis|extra");
            pw.println("[ITEMS]");
            for (LibraryItem item : manager.getInventory()) {
                pw.println(serializeItem(item));
            }
            pw.println("[USERS]");
            for (UserAccount user : manager.getUsers()) {
                pw.println(serializeUser(user));
            }
            System.out.println("Data saved successfully to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public static LibraryManager loadState() {
        File file = new File(FILE_NAME);
        LibraryManager manager = new LibraryManager();
        if (!file.exists()) {
            return manager; // no file yet, so just give back a new empty one
        }

        // empty the default stuff first so we can load everything from the file
        manager.getInventory().clear();
        manager.getUsers().clear();

        Map<String, LibraryItem> itemMap = new HashMap<>();
        List<String[]> userLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            String section = "";
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (line.equals("[ITEMS]")) { section = "ITEMS"; continue; }
                if (line.equals("[USERS]")) { section = "USERS"; continue; }

                if (section.equals("ITEMS")) {
                    LibraryItem item = parseItem(line);
                    if (item != null) {
                        manager.getInventory().add(item);
                        itemMap.put(item.getId(), item);
                    }
                } else if (section.equals("USERS")) {
                    userLines.add(line.split(DELIM, -1));
                }
            }

            // add the users now. I do this after the items so I can connect each
            // user back to the items they borrowed (by matching the id)
            for (String[] parts : userLines) {
                if (parts.length < 2) continue;
                UserAccount user = new UserAccount(parts[0], parts[1]);
                if (parts.length >= 3 && !parts[2].isEmpty()) {
                    for (String id : parts[2].split(",")) {
                        LibraryItem item = itemMap.get(id.trim());
                        if (item != null) user.borrow(item);
                    }
                }
                manager.getUsers().add(user);
            }
            System.out.println("Data loaded successfully from " + FILE_NAME);
        } catch (Exception e) {
            System.out.println("Error loading data, starting fresh: " + e.getMessage());
            return new LibraryManager();
        }

        // make sure there is always at least one user so the dropdowns aren't empty
        if (manager.getUsers().isEmpty()) {
            manager.addUser(new UserAccount("U001", "Admin User"));
        }
        return manager;
    }

    // helper methods below to turn objects into a line of text and back again

    private static String serializeItem(LibraryItem item) {
        String extra = "";
        if (item instanceof Book) {
            extra = ((Book) item).getIsbn();
        } else if (item instanceof Magazine) {
            extra = String.valueOf(((Magazine) item).getIssueNumber());
        } else if (item instanceof Journal) {
            extra = String.valueOf(((Journal) item).getVolume());
        }
        long due = item.getDueDate() != null ? item.getDueDate().getTime() : -1L;
        return String.join("|",
                item.getType(),
                clean(item.getId()),
                clean(item.getTitle()),
                clean(item.getAuthor()),
                String.valueOf(item.getYear()),
                String.valueOf(item.isAvailable()),
                String.valueOf(item.getAccessCount()),
                String.valueOf(item.getBorrowCount()),
                String.valueOf(due),
                clean(extra));
    }

    private static String serializeUser(UserAccount user) {
        StringBuilder ids = new StringBuilder();
        List<LibraryItem> borrowed = user.getBorrowedItems();
        for (int i = 0; i < borrowed.size(); i++) {
            if (i > 0) ids.append(",");
            ids.append(borrowed.get(i).getId());
        }
        return String.join("|", clean(user.getUserId()), clean(user.getName()), ids.toString());
    }

    private static LibraryItem parseItem(String line) {
        try {
            String[] p = line.split(DELIM, -1);
            if (p.length < 10) return null;

            String type = p[0];
            String id = p[1];
            String title = p[2];
            String author = p[3];
            int year = Integer.parseInt(p[4].trim());
            boolean available = Boolean.parseBoolean(p[5].trim());
            int accessCount = Integer.parseInt(p[6].trim());
            int borrowCount = Integer.parseInt(p[7].trim());
            long dueMillis = Long.parseLong(p[8].trim());
            String extra = p[9];

            LibraryItem item;
            switch (type) {
                case "Book":
                    item = new Book(id, title, author, year, extra);
                    break;
                case "Magazine":
                    item = new Magazine(id, title, author, year, parseIntSafe(extra));
                    break;
                case "Journal":
                    item = new Journal(id, title, author, year, parseIntSafe(extra));
                    break;
                default:
                    return null;
            }
            item.setAvailable(available);
            item.setAccessCount(accessCount);
            item.setBorrowCount(borrowCount);
            if (dueMillis >= 0) item.setDueDate(new Date(dueMillis));
            return item;
        } catch (Exception e) {
            return null; // if a line is broken just skip it instead of crashing
        }
    }

    // take out any | or new lines from the text so they don't break the format
    private static String clean(String s) {
        if (s == null) return "";
        return s.replace("|", " ").replace("\n", " ").replace("\r", " ").trim();
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
