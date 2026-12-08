package com.riches.domain;

import com.riches.domain.enums.Owner;

/** One battle-log line. The frontend replays AI entries with a small delay. */
public class LogEntry {

    private int turn;
    private Owner actor;
    private String kind;
    private String text;

    public LogEntry() {
    }

    public LogEntry(int turn, Owner actor, String kind, String text) {
        this.turn = turn;
        this.actor = actor;
        this.kind = kind;
        this.text = text;
    }

    public int getTurn() {
        return turn;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public Owner getActor() {
        return actor;
    }

    public void setActor(Owner actor) {
        this.actor = actor;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
