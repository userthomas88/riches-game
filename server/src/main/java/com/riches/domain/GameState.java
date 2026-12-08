package com.riches.domain;

import com.riches.domain.enums.Difficulty;
import com.riches.domain.enums.Element;
import com.riches.domain.enums.Owner;
import com.riches.domain.enums.Phase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Authoritative game snapshot. The whole object is persisted as JSON in one
 * H2 row, so the engine stays framework-free and persistence stays trivial.
 */
public class GameState {

    public static final int MAX_LOGS = 40;
    public static final int MAX_TURNS = 30;

    private String id;
    private int turn = 1;
    private Phase phase = Phase.PLAYER_TURN;
    private Difficulty difficulty = Difficulty.NORMAL;

    private int playerGold;
    private int playerAp;
    private int aiGold;
    private int aiAp;

    private List<Continent> continents = new ArrayList<>();
    private List<LogEntry> logs = new ArrayList<>();
    private Set<String> processedActionIds = new HashSet<>();

    private Element lastPlayerElement;
    private Element lastAiElement;

    /** Text of the latest random event, surfaced as a pixel popup. */
    private String lastEvent;

    private Owner winner;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getTurn() {
        return turn;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public Phase getPhase() {
        return phase;
    }

    public void setPhase(Phase phase) {
        this.phase = phase;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int getPlayerGold() {
        return playerGold;
    }

    public void setPlayerGold(int playerGold) {
        this.playerGold = playerGold;
    }

    public int getPlayerAp() {
        return playerAp;
    }

    public void setPlayerAp(int playerAp) {
        this.playerAp = playerAp;
    }

    public int getAiGold() {
        return aiGold;
    }

    public void setAiGold(int aiGold) {
        this.aiGold = aiGold;
    }

    public int getAiAp() {
        return aiAp;
    }

    public void setAiAp(int aiAp) {
        this.aiAp = aiAp;
    }

    public List<Continent> getContinents() {
        return continents;
    }

    public void setContinents(List<Continent> continents) {
        this.continents = continents;
    }

    public List<LogEntry> getLogs() {
        return logs;
    }

    public void setLogs(List<LogEntry> logs) {
        this.logs = logs;
    }

    public Set<String> getProcessedActionIds() {
        return processedActionIds;
    }

    public void setProcessedActionIds(Set<String> processedActionIds) {
        this.processedActionIds = processedActionIds;
    }

    public Element getLastPlayerElement() {
        return lastPlayerElement;
    }

    public void setLastPlayerElement(Element lastPlayerElement) {
        this.lastPlayerElement = lastPlayerElement;
    }

    public Element getLastAiElement() {
        return lastAiElement;
    }

    public void setLastAiElement(Element aiElement) {
        this.lastAiElement = aiElement;
    }

    public String getLastEvent() {
        return lastEvent;
    }

    public void setLastEvent(String lastEvent) {
        this.lastEvent = lastEvent;
    }

    public Owner getWinner() {
        return winner;
    }

    public void setWinner(Owner winner) {
        this.winner = winner;
    }

    public Continent continent(String code) {
        return continents.stream()
                .filter(c -> c.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    public void addLog(Owner actor, String kind, String text) {
        logs.add(new LogEntry(turn, actor, kind, text));
        if (logs.size() > MAX_LOGS) {
            logs.subList(0, logs.size() - MAX_LOGS).clear();
        }
    }

    public int globalProsperity() {
        if (continents.isEmpty()) {
            return 0;
        }
        int sum = continents.stream().mapToInt(Continent::prosperity).sum();
        return Math.round((float) sum / continents.size());
    }

    public long continentsOwnedBy(Owner side) {
        return continents.stream().filter(c -> c.getOwner() == side).count();
    }

    public int totalInfluenceOf(Owner side) {
        return continents.stream().mapToInt(c -> c.influenceOf(side)).sum();
    }
}
