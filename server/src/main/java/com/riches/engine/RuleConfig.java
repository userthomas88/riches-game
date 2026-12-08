package com.riches.engine;

/** Single source of truth for tunable game numbers. */
public final class RuleConfig {

    private RuleConfig() {
    }

    public static final int START_GOLD = 120;
    public static final int AP_PER_TURN = 3;
    public static final int AP_MAX = 6;

    public static final int UPGRADE_COST_BASE = 60;
    public static final int MAX_LEVEL = 5;
    public static final int UPGRADE_RESISTANCE = 8;

    public static final int FORTIFY_COST = 40;
    public static final int FORTIFY_REMOVE_INFLUENCE = 15;
    public static final int FORTIFY_RESISTANCE = 5;
    public static final int RESISTANCE_MAX = 80;
    public static final int RESISTANCE_MIN = 5;

    public static final int FLIP_THRESHOLD = 100;
    public static final int FLIP_LEAD = 20;
    public static final int FLIP_RESET_INFLUENCE = 30;

    public static final double SHENG_COMBO_MULTIPLIER = 1.20;
    public static final double KE_COUNTER_MULTIPLIER = 1.25;
    public static final double WATER_SHIELD_FACTOR = 0.70;
    public static final double METAL_INCOME_FACTOR = 1.20;
    public static final int FIRE_DECAY = 6;

    public static final int WIN_CONTINENTS = 4;
    public static final int PROSPERITY_GOAL = 80;

    public static final double EVENT_CHANCE = 0.25;
}
