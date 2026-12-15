package com.library.model;

public class Magazine extends LibraryItem implements Borrowable {
    private int issueNumber;

    public Magazine(String title, int issueNumber, int year) {
        super(title, year);
        setIssueNumber(issueNumber);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be positive.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getType() {
        return "Magazine";
    }

    @Override
    public String getCreator() {
        return "Issue " + issueNumber;
    }

    @Override
    public String toString() {
        return super.toString() + " (Issue " + issueNumber + ")";
    }
}