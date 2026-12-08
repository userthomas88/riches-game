package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.ActionType;
import com.riches.domain.enums.Difficulty;
import com.riches.domain.enums.Element;
import com.riches.domain.enums.Owner;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Heuristic rival: defend exposed land, grow the weakest holding, then
 * penetrate the softest target. HARD mode leans into ke-cycle counters.
 */
@Component
public class AiStrategy {

    private final Random random;

    public AiStrategy() {
        this.random = new Random();
    }

    public AiStrategy(Random random) {
        this.random = random;
    }

    public void run(GameState state, GameEngine engine) {
        while (state.getAiAp() > 0 && state.getWinner() == null) {
            if (tryFortify(state, engine)) {
                continue;
            }
            if (state.getAiGold() > 100 && random.nextDouble() < 0.6 && tryUpgrade(state, engine)) {
                continue;
            }
            if (!tryInfiltrate(state, engine)) {
                break;
            }
        }
    }

    private boolean tryFortify(GameState state, GameEngine engine) {
        if (state.getAiGold() < RuleConfig.FORTIFY_COST) {
            return false;
        }
        List<Continent> exposed = state.getContinents().stream()
                .filter(c -> c.getOwner() == Owner.AI && c.getPlayerInfluence() >= 50)
                .max(Comparator.comparingInt(Continent::getPlayerInfluence))
                .stream().toList();
        if (exposed.isEmpty()) {
            return false;
        }
        engine.applyAction(state, Owner.AI, ActionType.FORTIFY, exposed.get(0).getCode(), null);
        return true;
    }

    private boolean tryUpgrade(GameState state, GameEngine engine) {
        List<Continent> own = state.getContinents().stream()
                .filter(c -> c.getOwner() == Owner.AI && c.getLevel() < RuleConfig.MAX_LEVEL)
                .sorted(Comparator.comparingInt(Continent::getLevel))
                .toList();
        for (Continent c : own) {
            int cost = RuleConfig.UPGRADE_COST_BASE * c.getLevel();
            if (state.getAiGold() >= cost) {
                engine.applyAction(state, Owner.AI, ActionType.UPGRADE, c.getCode(), null);
                return true;
            }
        }
        return false;
    }

    private boolean tryInfiltrate(GameState state, GameEngine engine) {
        List<Continent> targets = state.getContinents().stream()
                .filter(c -> c.getOwner() != Owner.AI)
                .sorted(Comparator.comparingInt(Continent::getResistance))
                .toList();
        if (targets.isEmpty()) {
            return false;
        }
        Continent target = targets.get(0);
        Element element = chooseElement(state, target);
        if (element == null || state.getAiGold() < element.getCost()) {
            element = Element.FIRE;
            if (state.getAiGold() < element.getCost()) {
                return false;
            }
        }
        engine.applyAction(state, Owner.AI, ActionType.INFILTRATE, target.getCode(), element);
        return true;
    }

    private Element chooseElement(GameState state, Continent target) {
        if (state.getDifficulty() == Difficulty.HARD
                && state.getLastPlayerElement() != null && random.nextDouble() < 0.35) {
            for (Element e : Element.values()) {
                if (e.overcomes() == state.getLastPlayerElement() && state.getAiGold() >= e.getCost()) {
                    return e;
                }
            }
        }
        if (target.getResistance() >= 30 && state.getAiGold() >= Element.WOOD.getCost()) {
            return Element.WOOD;
        }
        double roll = random.nextDouble();
        if (roll < 0.35 && state.getAiGold() >= Element.METAL.getCost()) {
            return Element.METAL;
        }
        if (roll < 0.60 && state.getAiGold() >= Element.EARTH.getCost()) {
            return Element.EARTH;
        }
        if (roll < 0.80 && state.getAiGold() >= Element.WATER.getCost()) {
            return Element.WATER;
        }
        return Element.FIRE;
    }
}
