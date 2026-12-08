package com.riches.domain.enums;

/**
 * Five non-violent infiltration channels translated from the design doc's
 * Wu-Xing (wood/fire/earth/metal/water) framework.
 */
public enum Element {
    METAL("金", "投资建厂", 60, 18, 8),
    WOOD("木", "法治共建", 35, 12, 0),
    FIRE("火", "文化传播", 25, 22, 0),
    EARTH("土", "公益援助", 45, 14, 12),
    WATER("水", "治理交流", 50, 10, 0);

    private final String labelCn;
    private final String actionCn;
    private final int cost;
    private final int influencePower;
    private final int prosperityGain;

    Element(String labelCn, String actionCn, int cost, int influencePower, int prosperityGain) {
        this.labelCn = labelCn;
        this.actionCn = actionCn;
        this.cost = cost;
        this.influencePower = influencePower;
        this.prosperityGain = prosperityGain;
    }

    public String getLabelCn() {
        return labelCn;
    }

    public String getActionCn() {
        return actionCn;
    }

    public int getCost() {
        return cost;
    }

    public int getInfluencePower() {
        return influencePower;
    }

    public int getProsperityGain() {
        return prosperityGain;
    }

    /** Sheng cycle: WOOD -> FIRE -> EARTH -> METAL -> WATER -> WOOD. */
    public Element generates() {
        return switch (this) {
            case WOOD -> FIRE;
            case FIRE -> EARTH;
            case EARTH -> METAL;
            case METAL -> WATER;
            case WATER -> WOOD;
        };
    }

    /** Ke cycle: the element this one overcomes. METAL overcomes WOOD, etc. */
    public Element overcomes() {
        return switch (this) {
            case METAL -> WOOD;
            case WOOD -> EARTH;
            case EARTH -> WATER;
            case WATER -> FIRE;
            case FIRE -> METAL;
        };
    }
}
