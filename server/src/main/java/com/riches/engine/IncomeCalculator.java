package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.Owner;

/** End-of-turn gold settlement, including METAL buffs and the AI difficulty modifier. */
public final class IncomeCalculator {

    private IncomeCalculator() {
    }

    public static int incomeOf(GameState state, Owner side) {
        int total = 0;
        for (Continent c : state.getContinents()) {
            if (c.getOwner() == side) {
                int income = c.incomePerTurn();
                if (c.isMetalIncomeBuff()) {
                    income = (int) Math.round(income * RuleConfig.METAL_INCOME_FACTOR);
                }
                total += income;
            }
        }
        if (side == Owner.AI) {
            total = (int) Math.round(total * state.getDifficulty().getAiIncomeMultiplier());
        }
        return total;
    }

    public static void settle(GameState state) {
        state.setPlayerGold(state.getPlayerGold() + incomeOf(state, Owner.PLAYER));
        state.setAiGold(state.getAiGold() + incomeOf(state, Owner.AI));

        state.setPlayerAp(Math.min(RuleConfig.AP_MAX, state.getPlayerAp() + RuleConfig.AP_PER_TURN));
        state.setAiAp(Math.min(RuleConfig.AP_MAX, state.getAiAp() + RuleConfig.AP_PER_TURN));

        for (Continent c : state.getContinents()) {
            c.setMetalIncomeBuff(false);
            // Shields live exactly one opponent turn.
            if (c.getShieldOwner() != null && c.getShieldExpiresTurn() <= state.getTurn()) {
                c.setShieldOwner(null);
            }
        }
    }
}
