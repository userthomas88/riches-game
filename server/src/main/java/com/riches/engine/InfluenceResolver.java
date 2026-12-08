package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.Element;
import com.riches.domain.enums.Owner;

/**
 * Resolves one five-element infiltration: base power -> sheng combo -> ke counter
 * -> water shield -> local resistance mitigation, then element side effects.
 */
public final class InfluenceResolver {

    private InfluenceResolver() {
    }

    public static int resolve(GameState state, Continent c, Owner actor, Element element) {
        Owner opponent = opponentOf(actor);
        double power = element.getInfluencePower();

        Element ownLast = actor == Owner.PLAYER ? state.getLastPlayerElement() : state.getLastAiElement();
        if (ownLast != null && ownLast.generates() == element) {
            power *= RuleConfig.SHENG_COMBO_MULTIPLIER;
        }

        Element opponentLast = actor == Owner.PLAYER ? state.getLastAiElement() : state.getLastPlayerElement();
        if (opponentLast != null && element.overcomes() == opponentLast) {
            power *= RuleConfig.KE_COUNTER_MULTIPLIER;
        }

        if (c.getShieldOwner() == opponent && c.getShieldExpiresTurn() >= state.getTurn()) {
            power *= RuleConfig.WATER_SHIELD_FACTOR;
        }

        // Local resistance softens every channel; WOOD exists to bring it down first.
        power *= (100.0 - c.getResistance()) / 100.0;
        int gain = Math.max(1, (int) Math.round(power));
        c.addInfluence(actor, gain);

        applySideEffect(state, c, actor, element);
        return gain;
    }

    private static void applySideEffect(GameState state, Continent c, Owner actor, Element element) {
        switch (element) {
            case METAL -> {
                c.setProsperityBonus(c.getProsperityBonus() + element.getProsperityGain());
                c.setMetalIncomeBuff(true);
            }
            case WOOD -> c.setResistance(Math.max(RuleConfig.RESISTANCE_MIN,
                    c.getResistance() - RuleConfig.UPGRADE_RESISTANCE));
            case FIRE -> {
                if (actor == Owner.PLAYER) {
                    c.setDecayPlayer(c.getDecayPlayer() + RuleConfig.FIRE_DECAY);
                } else {
                    c.setDecayAi(c.getDecayAi() + RuleConfig.FIRE_DECAY);
                }
            }
            case EARTH -> c.setProsperityBonus(c.getProsperityBonus() + element.getProsperityGain());
            case WATER -> {
                c.setShieldOwner(actor);
                c.setShieldExpiresTurn(state.getTurn() + 1);
            }
        }
    }

    public static Owner opponentOf(Owner side) {
        return side == Owner.PLAYER ? Owner.AI : Owner.PLAYER;
    }
}
