package com.library;

public class StudyRoom {
    public String roomId;
    public String name;
    public int capacity;
    public String status; // "AVAILABLE", "BOOKED"
    public String bookedByMemberId;
    public String timeSlot;

    public StudyRoom(String roomId, String name, int capacity) {
        this.roomId = roomId;
        this.name = name;
        this.capacity = capacity;
        this.status = "AVAILABLE";
        this.bookedByMemberId = null;
        this.timeSlot = null;
    }
}