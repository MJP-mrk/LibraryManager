package com.library.model;

public abstract class LibraryItem {
    private static int nextId = 1;

    private final int id;
    private String title;
    private int year;
    private boolean borrowed;
    private String borrower;

    protected LibraryItem(String title, int year) {
        this.id = nextId++;
        setTitle(title);
        setYear(year);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        if (year < 1000 || year > 2100) {
            throw new IllegalArgumentException("Year must be between 1000 and 2100.");
        }
        this.year = year;
    }

    public boolean isBorrowed() {
        return borrowed;
    }

    public String getBorrower() {
        return borrower;
    }

    public boolean borrowItem(String borrower) {
        if (borrowed) {
            return false;
        }
        if (borrower == null || borrower.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        this.borrowed = true;
        this.borrower = borrower.trim();
        return true;
    }

    public void returnItem() {
        if (!borrowed) {
            throw new IllegalStateException("Item is not borrowed.");
        }
        borrowed = false;
        borrower = null;
    }

    public abstract String getType();

    public abstract String getCreator();

    @Override
    public String toString() {
        return String.format("%s [%d] %s (%d)%s",
                getType(), id, title, year,
                borrowed ? " - borrowed by " + borrower : "");
    }
}