package com.library.model;

public interface Borrowable {
    boolean borrowItem(String borrower);
    void returnItem();
    boolean isBorrowed();
    String getBorrower();
}