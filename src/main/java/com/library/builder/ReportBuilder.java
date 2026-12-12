package com.library.builder;

import com.library.state.BookContext;
import java.util.ArrayList;
import java.util.List;

public class ReportBuilder {
    private String title = "LIBRARY INVENTORY REPORT";
    private String format = "TEXT";
    private final List<BookContext> books = new ArrayList<>();

    public ReportBuilder withTitle(String title) {
        this.title = title;
        return this;
    }

    public ReportBuilder withFormat(String format) {
        this.format = format;
        return this;
    }

    public ReportBuilder addBooks(List<BookContext> bookList) {
        this.books.addAll(bookList);
        return this;
    }

    public String build() {
        StringBuilder sb = new StringBuilder();
        if ("CSV".equalsIgnoreCase(format)) {
            sb.append("ISBN,Title,Category,Status\n");
            for (BookContext b : books) {
                sb.append(b.getIsbn()).append(",")
                        .append(b.getTitle()).append(",")
                        .append(b.getCategory()).append(",")
                        .append(b.getStatus()).append("\n");
            }
        } else {
            sb.append("=== ").append(title).append(" ===\n");
            for (BookContext b : books) {
                sb.append("- ").append(b.getTitle())
                        .append(" [").append(b.getCategory()).append("] -> ")
                        .append(b.getStatus()).append("\n");
            }
            sb.append("Total Books: ").append(books.size()).append("\n");
        }
        return sb.toString();
    }
}

