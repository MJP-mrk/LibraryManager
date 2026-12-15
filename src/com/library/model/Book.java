package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;

    public Book(String title, String author, int year) {
        super(title, year);
        setAuthor(author);
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    @Override
    public String getType() {
        return "Book";
    }

    @Override
    public String getCreator() {
        return author;
    }

    @Override
    public String toString() {
        return super.toString() + " by " + author;
    }
}