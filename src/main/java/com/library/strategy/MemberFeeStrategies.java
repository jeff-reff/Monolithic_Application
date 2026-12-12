package com.library.strategy;

public class MemberFeeStrategies {
    public static class StudentFeeStrategy implements FeeCalculationStrategy {
        @Override
        public double calculateFee(int daysKept) {
            int overdue = daysKept - 14;
            return overdue > 0 ? overdue * 0.50 : 0.0;
        }
    }

    public static class FacultyFeeStrategy implements FeeCalculationStrategy {
        @Override
        public double calculateFee(int daysKept) {
            int overdue = daysKept - 30;
            return overdue > 0 ? overdue * 0.25 : 0.0;
        }
    }

    public static class GuestFeeStrategy implements FeeCalculationStrategy {
        @Override
        public double calculateFee(int daysKept) {
            int overdue = daysKept - 7;
            return overdue > 0 ? overdue * 1.00 : 0.0;
        }
    }
}
