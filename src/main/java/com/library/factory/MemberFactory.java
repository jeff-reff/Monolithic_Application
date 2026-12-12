package com.library.factory;

public class MemberFactory {
    public static Member createMember(String type, String id, String name, String contact, String channel) {
        return switch (type.toUpperCase()) {
            case "STUDENT" -> new Member.StudentMember(id, name, contact, channel);
            case "FACULTY" -> new Member.FacultyMember(id, name, contact, channel);
            case "GUEST" -> new Member.GuestMember(id, name, contact, channel);
            default -> throw new IllegalArgumentException("Unknown member type: " + type);
        };
    }
}