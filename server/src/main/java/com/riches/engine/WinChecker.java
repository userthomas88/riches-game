package com.riches.engine;

import com.riches.domain.GameState;
import com.riches.domain.enums.Owner;
import com.riches.domain.enums.Phase;

/** Control victory, shared-prosperity victory and the 30-turn score verdict. */
public final class WinChecker {

    private WinChecker() {
    }

    public static void checkControl(GameState state) {
        if (state.getWinner() != null) {
            return;
        }
        if (state.continentsOwnedBy(Owner.PLAYER) >= RuleConfig.WIN_CONTINENTS) {
            finish(state, Owner.PLAYER, "控制胜利：你已掌握六大洲中的四个");
        } else if (state.continentsOwnedBy(Owner.AI) >= RuleConfig.WIN_CONTINENTS) {
            finish(state, Owner.AI, "控制失败：AI 抢先掌握了四个大洲");
        }
    }

    public static void checkEndOfTurn(GameState state) {
        if (state.getWinner() != null) {
            return;
        }
        boolean prosperityGoal = state.globalProsperity() >= RuleConfig.PROSPERITY_GOAL;
        boolean timeUp = state.getTurn() >= GameState.MAX_TURNS;
        if (!prosperityGoal && !timeUp) {
            return;
        }
        Owner winner = score(state);
        String reason = prosperityGoal
                ? "共同富裕目标达成（全球繁荣度 " + state.globalProsperity() + "%），"
                : "30 回合时限到，";
        finish(state, winner, reason + ContinentFlips.sideName(winner) + " 总分领先获胜");
    }

    private static Owner score(GameState state) {
        long playerLands = state.continentsOwnedBy(Owner.PLAYER);
        long aiLands = state.continentsOwnedBy(Owner.AI);
        if (playerLands != aiLands) {
            return playerLands > aiLands ? Owner.PLAYER : Owner.AI;
        }
        int playerInfluence = state.totalInfluenceOf(Owner.PLAYER);
        int aiInfluence = state.totalInfluenceOf(Owner.AI);
        if (playerInfluence != aiInfluence) {
            return playerInfluence > aiInfluence ? Owner.PLAYER : Owner.AI;
        }
        if (state.getPlayerGold() != state.getAiGold()) {
            return state.getPlayerGold() > state.getAiGold() ? Owner.PLAYER : Owner.AI;
        }
        return Owner.PLAYER;
    }

    private static void finish(GameState state, Owner winner, String reason) {
        state.setWinner(winner);
        state.setPhase(Phase.FINISHED);
        state.addLog(Owner.NEUTRAL, "GAME_OVER", reason);
    }
}
