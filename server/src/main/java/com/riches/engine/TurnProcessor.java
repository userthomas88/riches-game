package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.Owner;
import com.riches.domain.enums.Phase;
import org.springframework.stereotype.Component;

/**
 * End-of-turn pipeline: AI acts -> random event -> FIRE decay -> gold/AP
 * settlement -> verdict -> next turn. All mutations stay inside the engine.
 */
@Component
public class TurnProcessor {

    private final GameEngine engine;
    private final AiStrategy aiStrategy;
    private final EventResolver eventResolver;

    public TurnProcessor(GameEngine engine, AiStrategy aiStrategy, EventResolver eventResolver) {
        this.engine = engine;
        this.aiStrategy = aiStrategy;
        this.eventResolver = eventResolver;
    }

    public void endTurn(GameState state) {
        if (state.getPhase() != Phase.PLAYER_TURN) {
            throw new RuleException("INVALID_PHASE", "当前不是玩家回合，无法结束回合");
        }
        state.setPhase(Phase.AI_TURN);

        aiStrategy.run(state, engine);
        WinChecker.checkControl(state);
        if (state.getWinner() == null) {
            eventResolver.maybeResolve(state);
            applyFireDecay(state);
            IncomeCalculator.settle(state);
            state.setLastPlayerElement(null);
            state.setLastAiElement(null);
            WinChecker.checkEndOfTurn(state);
        }

        if (state.getWinner() == null) {
            state.setTurn(state.getTurn() + 1);
            state.setPhase(Phase.PLAYER_TURN);
        }
    }

    private void applyFireDecay(GameState state) {
        for (Continent c : state.getContinents()) {
            if (c.getDecayPlayer() > 0) {
                c.addInfluence(Owner.PLAYER, -c.getDecayPlayer());
                c.setDecayPlayer(0);
            }
            if (c.getDecayAi() > 0) {
                c.addInfluence(Owner.AI, -c.getDecayAi());
                c.setDecayAi(0);
            }
        }
    }
}
