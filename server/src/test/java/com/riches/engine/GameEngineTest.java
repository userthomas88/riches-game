package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.ActionType;
import com.riches.domain.enums.Difficulty;
import com.riches.domain.enums.Element;
import com.riches.domain.enums.Owner;
import com.riches.domain.enums.Phase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private GameState state;
    private final GameEngine engine = new GameEngine();

    @BeforeEach
    void setUp() {
        state = GameFactory.newGame(Difficulty.NORMAL);
    }

    @Test
    void upgradeCostsGoldRaisesLevelAndSpendsAp() {
        engine.applyAction(state, Owner.PLAYER, ActionType.UPGRADE, "AS", null);

        assertEquals(60, state.getPlayerGold());
        assertEquals(2, state.getPlayerAp());
        assertEquals(2, state.continent("AS").getLevel());
        assertEquals(48, state.continent("AS").incomePerTurn());
    }

    @Test
    void upgradeRejectsForeignContinent() {
        RuleException ex = assertThrows(RuleException.class,
                () -> engine.applyAction(state, Owner.PLAYER, ActionType.UPGRADE, "EU", null));
        assertEquals("INVALID_TARGET", ex.getCode());
    }

    @Test
    void infiltrateRejectsOwnContinent() {
        RuleException ex = assertThrows(RuleException.class,
                () -> engine.applyAction(state, Owner.PLAYER, ActionType.INFILTRATE, "AS", Element.FIRE));
        assertEquals("INVALID_TARGET", ex.getCode());
    }

    @Test
    void unknownContinentHasStableCode() {
        RuleException ex = assertThrows(RuleException.class,
                () -> engine.applyAction(state, Owner.PLAYER, ActionType.FORTIFY, "XX", null));
        assertEquals("UNKNOWN_CONTINENT", ex.getCode());
    }

    @Test
    void influenceFlipsAt100WithLeadAndResets() {
        Continent europe = state.continent("EU");
        europe.setPlayerInfluence(95);

        engine.applyAction(state, Owner.PLAYER, ActionType.INFILTRATE, "EU", Element.FIRE);

        assertEquals(Owner.PLAYER, europe.getOwner());
        assertEquals(RuleConfig.FLIP_RESET_INFLUENCE, europe.getPlayerInfluence());
        assertEquals(0, europe.getAiInfluence());
    }

    @Test
    void influenceNeverExceedsBounds() {
        Continent europe = state.continent("EU");
        europe.setPlayerInfluence(98);
        engine.applyAction(state, Owner.PLAYER, ActionType.INFILTRATE, "EU", Element.METAL);

        assertTrue(europe.getPlayerInfluence() <= 100);
        assertTrue(europe.getAiInfluence() >= 0);
    }

    @Test
    void woodReducesResistanceDownToFloor() {
        Continent africa = state.continent("AF");
        africa.setResistance(10);
        engine.applyAction(state, Owner.PLAYER, ActionType.INFILTRATE, "AF", Element.WOOD);

        assertEquals(RuleConfig.RESISTANCE_MIN, africa.getResistance());
    }

    @Test
    void actionsRejectedAfterFinish() {
        state.setPhase(Phase.FINISHED);
        state.setWinner(Owner.PLAYER);

        RuleException ex = assertThrows(RuleException.class,
                () -> engine.applyAction(state, Owner.PLAYER, ActionType.UPGRADE, "AS", null));
        assertEquals("GAME_FINISHED", ex.getCode());
    }

    @Test
    void zeroApRejectsAction() {
        state.setPlayerAp(0);
        RuleException ex = assertThrows(RuleException.class,
                () -> engine.applyAction(state, Owner.PLAYER, ActionType.UPGRADE, "AS", null));
        assertEquals("INSUFFICIENT_RESOURCE", ex.getCode());
    }

    @Test
    void fortifyRemovesOpponentInfluence() {
        Continent asia = state.continent("AS");
        asia.setAiInfluence(40);
        engine.applyAction(state, Owner.PLAYER, ActionType.FORTIFY, "AS", null);

        assertEquals(25, asia.getAiInfluence());
        assertEquals(80, state.getPlayerGold());
    }
}
