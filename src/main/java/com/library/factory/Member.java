package com.library.factory;

import com.library.strategy.*;

public abstract class Member {
    private final String id;
    private final String name;
    private final String contact;
    private final String preferredChannel;
    private int activeLoans = 0;

    protected Member(String id, String name, String contact, String preferredChannel) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.preferredChannel = preferredChannel;
    }

    public abstract int getMaxLoans();
    public abstract boolean canBookStudyRoom();
    public abstract FeeCalculationStrategy getFeeStrategy();

    public String getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getPreferredChannel() { return preferredChannel; }
    public int getActiveLoans() { return activeLoans; }
    public void incrementLoans() { activeLoans++; }
    public void decrementLoans() { if (activeLoans > 0) activeLoans--; }

    public static class StudentMember extends Member {
        public StudentMember(String id, String name, String contact, String channel) { super(id, name, contact, channel); }
        @Override public int getMaxLoans() { return 3; }
        @Override public boolean canBookStudyRoom() { return true; }
        @Override public FeeCalculationStrategy getFeeStrategy() { return new MemberFeeStrategies.StudentFeeStrategy(); }
    }

    public static class FacultyMember extends Member {
        public FacultyMember(String id, String name, String contact, String channel) { super(id, name, contact, channel); }
        @Override public int getMaxLoans() { return 10; }
        @Override public boolean canBookStudyRoom() { return true; }
        @Override public FeeCalculationStrategy getFeeStrategy() { return new MemberFeeStrategies.FacultyFeeStrategy(); }
    }

    public static class GuestMember extends Member {
        public GuestMember(String id, String name, String contact, String channel) { super(id, name, contact, channel); }
        @Override public int getMaxLoans() { return 1; }
        @Override public boolean canBookStudyRoom() { return false; }
        @Override public FeeCalculationStrategy getFeeStrategy() { return new MemberFeeStrategies.GuestFeeStrategy(); }
    }
}

