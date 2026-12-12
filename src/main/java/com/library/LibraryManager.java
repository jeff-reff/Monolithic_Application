package com.library;

import java.util.ArrayList;
import java.util.List;

public class LibraryManager {
    public List<Book> books = new ArrayList<>();
    public List<Member> members = new ArrayList<>();
    public List<StudyRoom> rooms = new ArrayList<>();
    public List<String> notificationLog = new ArrayList<>();

    public void addBook(String isbn, String title, String author, String category) {
        books.add(new Book(isbn, title, author, category));
    }

    public void registerMember(String id, String name, String email, String phone, String memberType, String preferredNotification) {
        members.add(new Member(id, name, email, phone, memberType, preferredNotification));
    }

    public void addStudyRoom(String roomId, String name, int capacity) {
        rooms.add(new StudyRoom(roomId, name, capacity));
    }

    public Book findBook(String isbn) {
        for (Book b : books) {
            if (b.isbn.equals(isbn)) {
                return b;
            }
        }
        return null;
    }

    public Member findMember(String memberId) {
        for (Member m : members) {
            if (m.id.equals(memberId)) {
                return m;
            }
        }
        return null;
    }

    public StudyRoom findRoom(String roomId) {
        for (StudyRoom r : rooms) {
            if (r.roomId.equals(roomId)) {
                return r;
            }
        }
        return null;
    }

    public String borrowBook(String memberId, String isbn) {
        Member member = findMember(memberId);
        Book book = findBook(isbn);

        if (member == null) {
            return "ERROR: Member not found";
        }
        if (book == null) {
            return "ERROR: Book not found";
        }
        if (!"AVAILABLE".equals(book.status)) {
            return "ERROR: Book is not available";
        }
        if ("REFERENCE".equals(book.category)) {
            return "ERROR: Reference books cannot be borrowed";
        }

        // Hardcoded if/else loan limits by member type (no Strategy/Factory)
        int maxLoans;
        if ("STUDENT".equals(member.memberType)) {
            maxLoans = 3;
        } else if ("FACULTY".equals(member.memberType)) {
            maxLoans = 10;
        } else {
            maxLoans = 1; // GUEST
        }

        if (member.activeLoans >= maxLoans) {
            return "ERROR: Loan limit reached for " + member.memberType;
        }

        book.status = "BORROWED";
        book.borrowedByMemberId = member.id;
        book.daysBorrowed = 0;
        member.activeLoans++;

        sendNotification(member, "Borrowed book: " + book.title);
        return "SUCCESS: Borrowed " + book.title;
    }

    public double calculateLateFee(String memberType, String bookCategory, int daysKept) {
        int allowedDays;
        double dailyRate;

        // Hardcoded if/else rules (no Strategy)
        if ("STUDENT".equals(memberType)) {
            allowedDays = 14;
            dailyRate = 0.50;
        } else if ("FACULTY".equals(memberType)) {
            allowedDays = 30;
            dailyRate = 0.25;
        } else {
            allowedDays = 7;
            dailyRate = 1.00;
        }

        if ("RARE".equals(bookCategory)) {
            dailyRate = dailyRate * 2.0;
        }

        int overdueDays = daysKept - allowedDays;
        if (overdueDays <= 0) {
            return 0.0;
        }
        return overdueDays * dailyRate;
    }

    public String returnBook(String isbn, int daysKept) {
        Book book = findBook(isbn);
        if (book == null) {
            return "ERROR: Book not found";
        }
        if (!"BORROWED".equals(book.status)) {
            return "ERROR: Book is not currently borrowed";
        }

        Member member = findMember(book.borrowedByMemberId);
        double fee = 0.0;
        if (member != null) {
            fee = calculateLateFee(member.memberType, book.category, daysKept);
            if (member.activeLoans > 0) {
                member.activeLoans--;
            }
            sendNotification(member, "Returned book: " + book.title + " | Late fee: $" + String.format("%.2f", fee));
        }

        book.status = "AVAILABLE";
        book.borrowedByMemberId = null;
        book.daysBorrowed = 0;

        return "SUCCESS: Returned " + book.title + " (Late fee: $" + String.format("%.2f", fee) + ")";
    }

    public String bookStudyRoom(String memberId, String roomId, String timeSlot) {
        Member member = findMember(memberId);
        StudyRoom room = findRoom(roomId);

        if (member == null) {
            return "ERROR: Member not found";
        }
        if (room == null) {
            return "ERROR: Room not found";
        }
        if ("GUEST".equals(member.memberType)) {
            return "ERROR: Guests cannot book study rooms";
        }
        if (!"AVAILABLE".equals(room.status)) {
            return "ERROR: Room is already booked";
        }

        room.status = "BOOKED";
        room.bookedByMemberId = member.id;
        room.timeSlot = timeSlot;

        sendNotification(member, "Booked room " + room.name + " for " + timeSlot);
        return "SUCCESS: Room " + room.name + " booked for " + timeSlot;
    }

    public String cancelRoomBooking(String roomId) {
        StudyRoom room = findRoom(roomId);
        if (room == null) {
            return "ERROR: Room not found";
        }
        if (!"BOOKED".equals(room.status)) {
            return "ERROR: Room is not currently booked";
        }

        Member member = findMember(room.bookedByMemberId);
        if (member != null) {
            sendNotification(member, "Cancelled room booking: " + room.name);
        }

        room.status = "AVAILABLE";
        room.bookedByMemberId = null;
        room.timeSlot = null;
        return "SUCCESS: Room booking cancelled";
    }

    // Hardcoded notification dispatch (no Observer)
    public void sendNotification(Member member, String message) {
        String entry;
        if ("EMAIL".equals(member.preferredNotification)) {
            entry = "[EMAIL to " + member.email + "] " + message;
        } else if ("SMS".equals(member.preferredNotification)) {
            entry = "[SMS to " + member.phone + "] " + message;
        } else {
            entry = "[CONSOLE for " + member.name + "] " + message;
        }
        notificationLog.add(entry);
        System.out.println(entry);
    }

    // Hardcoded report generation (no Builder/Template Method)
    public String generateReport(String format) {
        StringBuilder sb = new StringBuilder();
        if ("CSV".equalsIgnoreCase(format)) {
            sb.append("ISBN,Title,Category,Status\n");
            for (Book b : books) {
                sb.append(b.isbn).append(",")
                        .append(b.title).append(",")
                        .append(b.category).append(",")
                        .append(b.status).append("\n");
            }
        } else {
            sb.append("=== LIBRARY INVENTORY REPORT ===\n");
            for (Book b : books) {
                sb.append("- ").append(b.title)
                        .append(" [").append(b.category).append("] -> ")
                        .append(b.status).append("\n");
            }
            sb.append("Total Books: ").append(books.size()).append("\n");
        }
        return sb.toString();
    }
}
