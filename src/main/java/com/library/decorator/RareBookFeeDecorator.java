package com.library.decorator;

import com.library.strategy.FeeCalculationStrategy;

public class RareBookFeeDecorator implements FeeCalculationStrategy {
    private final FeeCalculationStrategy wrapped;

    public RareBookFeeDecorator(FeeCalculationStrategy wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public double calculateFee(int daysKept) {
        return wrapped.calculateFee(daysKept) * 2.0;
    }
}
