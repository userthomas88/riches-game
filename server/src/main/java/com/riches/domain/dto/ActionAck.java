package com.riches.domain.dto;

import com.riches.domain.GameState;

/** Every mutating endpoint returns the fresh state plus an idempotency flag. */
public class ActionAck {

    private GameState state;
    private boolean deduplicated;

    public ActionAck() {
    }

    public ActionAck(GameState state, boolean deduplicated) {
        this.state = state;
        this.deduplicated = deduplicated;
    }

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public boolean isDeduplicated() {
        return deduplicated;
    }

    public void setDeduplicated(boolean deduplicated) {
        this.deduplicated = deduplicated;
    }
}
