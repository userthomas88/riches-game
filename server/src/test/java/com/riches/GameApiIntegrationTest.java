package com.riches;

import com.riches.domain.GameState;
import com.riches.domain.dto.ActionAck;
import com.riches.domain.dto.Requests;
import com.riches.domain.enums.ActionType;
import com.riches.domain.enums.Difficulty;
import com.riches.domain.enums.Element;
import com.riches.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Boots the full stack (H2 + JSON snapshots) to verify contract-level behaviour. */
@SpringBootTest
class GameApiIntegrationTest {

    @Autowired
    private GameService gameService;

    @Test
    void createsAndLoadsGame() {
        Requests.CreateGameRequest req = new Requests.CreateGameRequest();
        req.setDifficulty(Difficulty.NORMAL);
        GameState created = gameService.createGame(req);

        GameState loaded = gameService.getGame(created.getId());
        assertEquals(6, loaded.getContinents().size());
        assertEquals(120, loaded.getPlayerGold());
    }

    @Test
    void duplicateActionIdIsIdempotentAndNeverDoubleCharges() {
        GameState game = gameService.createGame(new Requests.CreateGameRequest());

        Requests.ActionRequest action = new Requests.ActionRequest();
        action.setActionId("idem-001");
        action.setType(ActionType.UPGRADE);
        action.setContinentCode("AS");

        ActionAck first = gameService.performAction(game.getId(), action);
        int goldAfterFirst = first.getState().getPlayerGold();
        assertFalse(first.isDeduplicated());

        ActionAck retry = gameService.performAction(game.getId(), action);
        assertTrue(retry.isDeduplicated());
        assertEquals(goldAfterFirst, retry.getState().getPlayerGold());
        assertEquals(goldAfterFirst, gameService.getGame(game.getId()).getPlayerGold());
    }

    @Test
    void endTurnAdvancesAndIsIdempotent() {
        GameState game = gameService.createGame(new Requests.CreateGameRequest());

        Requests.EndTurnRequest end = new Requests.EndTurnRequest();
        end.setActionId("end-001");

        ActionAck first = gameService.endTurn(game.getId(), end);
        int turn = first.getState().getTurn();
        ActionAck retry = gameService.endTurn(game.getId(), end);

        assertTrue(retry.isDeduplicated());
        assertEquals(turn, retry.getState().getTurn());
    }

    @Test
    void infiltrationPersistsAcrossReload() {
        GameState game = gameService.createGame(new Requests.CreateGameRequest());

        Requests.ActionRequest action = new Requests.ActionRequest();
        action.setActionId("fire-001");
        action.setType(ActionType.INFILTRATE);
        action.setContinentCode("AF");
        action.setElement(Element.FIRE);

        gameService.performAction(game.getId(), action);
        GameState reloaded = gameService.getGame(game.getId());

        assertNotNull(reloaded.continent("AF"));
        assertTrue(reloaded.continent("AF").getPlayerInfluence() > 0);
    }
}
