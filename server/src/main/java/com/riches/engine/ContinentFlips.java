package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.Owner;

/** Ownership change rule: influence 100+ and a lead of at least 20. */
public final class ContinentFlips {

    private ContinentFlips() {
    }

    public static boolean checkFlip(GameState state, Continent c) {
        Owner newOwner = null;
        if (c.getPlayerInfluence() >= RuleConfig.FLIP_THRESHOLD
                && c.getPlayerInfluence() - c.getAiInfluence() >= RuleConfig.FLIP_LEAD) {
            newOwner = Owner.PLAYER;
        } else if (c.getAiInfluence() >= RuleConfig.FLIP_THRESHOLD
                && c.getAiInfluence() - c.getPlayerInfluence() >= RuleConfig.FLIP_LEAD) {
            newOwner = Owner.AI;
        }
        if (newOwner == null || newOwner == c.getOwner()) {
            return false;
        }

        Owner previous = c.getOwner();
        c.setOwner(newOwner);
        if (newOwner == Owner.PLAYER) {
            c.setPlayerInfluence(RuleConfig.FLIP_RESET_INFLUENCE);
            c.setAiInfluence(0);
        } else {
            c.setAiInfluence(RuleConfig.FLIP_RESET_INFLUENCE);
            c.setPlayerInfluence(0);
        }
        c.setDecayPlayer(0);
        c.setDecayAi(0);
        c.setShieldOwner(null);
        state.addLog(newOwner, "FLIP",
                c.getNameCn() + " 易主！" + sideName(newOwner) + " 取得控制权（原归属：" + sideName(previous) + "）");
        return true;
    }

    public static String sideName(Owner owner) {
        return switch (owner) {
            case PLAYER -> "玩家";
            case AI -> "AI";
            case NEUTRAL -> "中立";
        };
    }
}
