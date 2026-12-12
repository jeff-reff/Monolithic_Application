package com.library.state;

import com.library.factory.Member;

public class BookContext {
    private final String isbn;
    private final String title;
    private final String author;
    private final String category; // "STANDARD", "REFERENCE", "RARE"
    private BookState state = new AvailableState();
    private Member borrower;

    public BookContext(String isbn, String title, String author, String category) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
    }

    public void borrow(Member member) { state.borrow(this, member); }
    public void returnBook() { state.returnBook(this); }

    public void setState(BookState state) { this.state = state; }
    public String getStatus() { return state.getStatusName(); }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public Member getBorrower() { return borrower; }
    public void setBorrower(Member borrower) { this.borrower = borrower; }

    public static class AvailableState implements BookState {
        @Override public String getStatusName() { return "AVAILABLE"; }
        @Override public void borrow(BookContext book, Member member) {
            if ("REFERENCE".equalsIgnoreCase(book.getCategory())) {
                throw new IllegalStateException("Reference books cannot be borrowed");
            }
            if (member.getActiveLoans() >= member.getMaxLoans()) {
                throw new IllegalStateException("Loan limit reached for " + member.getName());
            }
            book.setBorrower(member);
            member.incrementLoans();
            book.setState(new BorrowedState());
        }
        @Override public void returnBook(BookContext book) {
            throw new IllegalStateException("Book is already available");
        }
    }

    public static class BorrowedState implements BookState {
        @Override public String getStatusName() { return "BORROWED"; }
        @Override public void borrow(BookContext book, Member member) {
            throw new IllegalStateException("Book is already borrowed");
        }
        @Override public void returnBook(BookContext book) {
            if (book.getBorrower() != null) {
                book.getBorrower().decrementLoans();
            }
            book.setBorrower(null);
            book.setState(new AvailableState());
        }
    }
}
