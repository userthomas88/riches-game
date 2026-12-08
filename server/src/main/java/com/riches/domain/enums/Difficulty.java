package com.riches.domain.enums;

/** AI income modifier. HARD also biases the AI toward element counters. */
public enum Difficulty {
    NORMAL(1.10),
    HARD(1.25);

    private final double aiIncomeMultiplier;

    Difficulty(double aiIncomeMultiplier) {
        this.aiIncomeMultiplier = aiIncomeMultiplier;
    }

    public double getAiIncomeMultiplier() {
        return aiIncomeMultiplier;
    }
}
