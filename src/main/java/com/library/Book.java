package com.library;

public class Book {
    public String isbn;
    public String title;
    public String author;
    public String category; // "STANDARD", "REFERENCE", "RARE"
    public String status;   // "AVAILABLE", "BORROWED", "RESERVED"
    public String borrowedByMemberId;
    public int daysBorrowed;

    public Book(String isbn, String title, String author, String category) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.status = "AVAILABLE";
        this.borrowedByMemberId = null;
        this.daysBorrowed = 0;
    }
}
