package com.riches.domain.enums;

/** Turn state machine. Only PLAYER_TURN accepts client actions. */
public enum Phase {
    PLAYER_TURN,
    AI_TURN,
    FINISHED
}
