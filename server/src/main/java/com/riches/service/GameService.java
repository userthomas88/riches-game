package com.riches.service;

import com.riches.domain.GameState;
import com.riches.domain.dto.ActionAck;
import com.riches.domain.dto.Requests;
import com.riches.domain.enums.Owner;
import com.riches.domain.enums.Phase;
import com.riches.engine.GameFactory;
import com.riches.engine.RuleException;
import com.riches.engine.TurnProcessor;
import com.riches.engine.GameEngine;
import com.riches.persistence.SnapshotStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Transactional use-case boundary: load snapshot -> enforce phase -> engine -> save. */
@Service
public class GameService {

    private final SnapshotStore store;
    private final GameEngine engine;
    private final TurnProcessor turnProcessor;

    public GameService(SnapshotStore store, GameEngine engine, TurnProcessor turnProcessor) {
        this.store = store;
        this.engine = engine;
        this.turnProcessor = turnProcessor;
    }

    public GameState createGame(Requests.CreateGameRequest request) {
        GameState state = GameFactory.newGame(request == null ? null : request.getDifficulty());
        return store.save(state);
    }

    public GameState getGame(String id) {
        return store.load(id).orElseThrow(() -> notFound(id));
    }

    public ActionAck performAction(String id, Requests.ActionRequest request) {
        GameState state = getGame(id);

        if (state.getProcessedActionIds().contains(request.getActionId())) {
            return new ActionAck(state, true);
        }
        if (state.getPhase() != Phase.PLAYER_TURN) {
            throw new ApiException(HttpStatus.CONFLICT, "INVALID_PHASE", "当前不是玩家回合", false);
        }
        try {
            engine.applyAction(state, Owner.PLAYER, request.getType(),
                    request.getContinentCode(), request.getElement());
        } catch (RuleException e) {
            throw toApi(e);
        }
        state.getProcessedActionIds().add(request.getActionId());
        return new ActionAck(store.save(state), false);
    }

    public ActionAck endTurn(String id, Requests.EndTurnRequest request) {
        GameState state = getGame(id);
        String actionId = request != null && request.getActionId() != null && !request.getActionId().isBlank()
                ? request.getActionId()
                : UUID.randomUUID().toString();

        if (state.getProcessedActionIds().contains(actionId)) {
            return new ActionAck(state, true);
        }
        try {
            turnProcessor.endTurn(state);
        } catch (RuleException e) {
            throw toApi(e);
        }
        state.getProcessedActionIds().add(actionId);
        return new ActionAck(store.save(state), false);
    }

    private ApiException toApi(RuleException e) {
        boolean retryable = "INSUFFICIENT_RESOURCE".equals(e.getCode());
        return new ApiException(HttpStatus.CONFLICT, e.getCode(), e.getMessage(), retryable);
    }

    private ApiException notFound(String id) {
        return new ApiException(HttpStatus.NOT_FOUND, "GAME_NOT_FOUND",
                "对局不存在或已过期: " + id, false);
    }
}
