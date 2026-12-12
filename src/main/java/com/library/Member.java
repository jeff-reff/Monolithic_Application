package com.library;

public class Member {
    public String id;
    public String name;
    public String email;
    public String phone;
    public String memberType; // "STUDENT", "FACULTY", "GUEST"
    public String preferredNotification; // "EMAIL", "SMS"
    public int activeLoans;

    public Member(String id, String name, String email, String phone, String memberType, String preferredNotification) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.memberType = memberType;
        this.preferredNotification = preferredNotification;
        this.activeLoans = 0;
    }
}
