package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.Difficulty;
import com.riches.domain.enums.Owner;
import com.riches.domain.enums.Phase;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TurnProcessorTest {

    private TurnProcessor processorWithSeed(long seed) {
        Random random = new Random(seed);
        AiStrategy ai = new AiStrategy(random);
        EventResolver events = new EventResolver(random);
        return new TurnProcessor(new GameEngine(), ai, events);
    }

    @RepeatedTest(5)
    void fullGameTerminatesAndKeepsInvariants() {
        GameState state = GameFactory.newGame(Difficulty.HARD);
        TurnProcessor processor = processorWithSeed(42);

        int guard = 0;
        while (state.getPhase() != Phase.FINISHED && guard++ < GameState.MAX_TURNS + 2) {
            // Player uses every AP on the cheapest affordable infiltration.
            while (state.getPlayerAp() > 0 && state.getWinner() == null) {
                if (state.getPlayerGold() < com.riches.domain.enums.Element.FIRE.getCost()) {
                    break;
                }
                Continent target = state.getContinents().stream()
                        .filter(c -> c.getOwner() != Owner.PLAYER)
                        .min(java.util.Comparator.comparingInt(Continent::getResistance))
                        .orElseThrow();
                new GameEngine().applyAction(state, Owner.PLAYER,
                        com.riches.domain.enums.ActionType.INFILTRATE,
                        target.getCode(), com.riches.domain.enums.Element.FIRE);
            }
            if (state.getWinner() != null) {
                break;
            }
            processor.endTurn(state);
            assertInvariants(state);
        }

        assertEquals(Phase.FINISHED, state.getPhase());
        assertNotNull(state.getWinner());
        assertTrue(state.getTurn() <= GameState.MAX_TURNS);
    }

    @Test
    void endTurnRefillsApAndPaysIncome() {
        GameState state = GameFactory.newGame(Difficulty.NORMAL);
        TurnProcessor processor = processorWithSeed(7);
        int goldBefore = state.getPlayerGold();

        processor.endTurn(state);

        assertEquals(2, state.getTurn());
        assertEquals(Phase.PLAYER_TURN, state.getPhase());
        // Unused AP banks up to the cap: 3 carried over + 3 refilled = 6.
        assertEquals(RuleConfig.AP_MAX, state.getPlayerAp());
        // Player owns Asia (24/turn), so gold must grow.
        assertTrue(state.getPlayerGold() >= goldBefore + 24);
        assertTrue(state.getPlayerGold() >= 0 && state.getAiGold() >= 0);
    }

    private void assertInvariants(GameState state) {
        for (Continent c : state.getContinents()) {
            assertTrue(c.getPlayerInfluence() >= 0 && c.getPlayerInfluence() <= 100,
                    "player influence out of bounds on " + c.getCode());
            assertTrue(c.getAiInfluence() >= 0 && c.getAiInfluence() <= 100,
                    "ai influence out of bounds on " + c.getCode());
            assertTrue(c.getLevel() >= 1 && c.getLevel() <= RuleConfig.MAX_LEVEL);
        }
        assertTrue(state.getPlayerAp() >= 0 && state.getAiAp() >= 0);
        assertTrue(state.getPlayerGold() >= 0 && state.getAiGold() >= 0);
    }
}
