package com.riches.domain;

import com.riches.domain.enums.Owner;

/**
 * Mutable per-continent game state. Hotspot coordinates (x/y) are percentages
 * of the map box so the frontend can position click targets responsively.
 */
public class Continent {

    private String code;
    private String nameCn;
    private String marker;
    private double x;
    private double y;
    private int baseIncome;
    private int resistance;
    private int level = 1;
    private int playerInfluence;
    private int aiInfluence;
    private Owner owner = Owner.NEUTRAL;

    /** Pending FIRE decay applied to each side at end-of-turn settlement. */
    private int decayPlayer;
    private int decayAi;

    /** WATER shield: infiltration against this side is weakened until the turn expires. */
    private Owner shieldOwner;
    private int shieldExpiresTurn;

    /** METAL action grants +20% income on this continent for the current turn. */
    private boolean metalIncomeBuff;

    /** Permanent prosperity granted by METAL/EARTH actions. */
    private int prosperityBonus;

    public Continent() {
    }

    public Continent(String code, String nameCn, String marker, double x, double y,
                     int baseIncome, int resistance) {
        this.code = code;
        this.nameCn = nameCn;
        this.marker = marker;
        this.x = x;
        this.y = y;
        this.baseIncome = baseIncome;
        this.resistance = resistance;
    }

    public int incomePerTurn() {
        return baseIncome * level;
    }

    public int prosperity() {
        return (level - 1) * 20 + (owner != Owner.NEUTRAL ? 20 : 0) + prosperityBonus;
    }

    public int influenceOf(Owner side) {
        return side == Owner.PLAYER ? playerInfluence : aiInfluence;
    }

    public void addInfluence(Owner side, int delta) {
        if (side == Owner.PLAYER) {
            playerInfluence = clamp(playerInfluence + delta);
        } else if (side == Owner.AI) {
            aiInfluence = clamp(aiInfluence + delta);
        }
    }

    public static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNameCn() {
        return nameCn;
    }

    public void setNameCn(String nameCn) {
        this.nameCn = nameCn;
    }

    public String getMarker() {
        return marker;
    }

    public void setMarker(String marker) {
        this.marker = marker;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getBaseIncome() {
        return baseIncome;
    }

    public void setBaseIncome(int baseIncome) {
        this.baseIncome = baseIncome;
    }

    public int getResistance() {
        return resistance;
    }

    public void setResistance(int resistance) {
        this.resistance = resistance;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getPlayerInfluence() {
        return playerInfluence;
    }

    public void setPlayerInfluence(int playerInfluence) {
        this.playerInfluence = playerInfluence;
    }

    public int getAiInfluence() {
        return aiInfluence;
    }

    public void setAiInfluence(int aiInfluence) {
        this.aiInfluence = aiInfluence;
    }

    public Owner getOwner() {
        return owner;
    }

    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    public int getDecayPlayer() {
        return decayPlayer;
    }

    public void setDecayPlayer(int decayPlayer) {
        this.decayPlayer = decayPlayer;
    }

    public int getDecayAi() {
        return decayAi;
    }

    public void setDecayAi(int decayAi) {
        this.decayAi = decayAi;
    }

    public Owner getShieldOwner() {
        return shieldOwner;
    }

    public void setShieldOwner(Owner shieldOwner) {
        this.shieldOwner = shieldOwner;
    }

    public int getShieldExpiresTurn() {
        return shieldExpiresTurn;
    }

    public void setShieldExpiresTurn(int shieldExpiresTurn) {
        this.shieldExpiresTurn = shieldExpiresTurn;
    }

    public boolean isMetalIncomeBuff() {
        return metalIncomeBuff;
    }

    public void setMetalIncomeBuff(boolean metalIncomeBuff) {
        this.metalIncomeBuff = metalIncomeBuff;
    }

    public int getProsperityBonus() {
        return prosperityBonus;
    }

    public void setProsperityBonus(int prosperityBonus) {
        this.prosperityBonus = prosperityBonus;
    }
}
