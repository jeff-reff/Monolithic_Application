package com.library.state;

import com.library.factory.Member;

public interface BookState {
    String getStatusName();
    void borrow(BookContext book, Member member);
    void returnBook(BookContext book);
}
