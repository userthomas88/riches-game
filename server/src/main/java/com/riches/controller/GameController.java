package com.riches.controller;

import com.riches.domain.GameState;
import com.riches.domain.dto.ActionAck;
import com.riches.domain.dto.Requests;
import com.riches.service.GameService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Versioned, idempotent game API. Additive changes stay on /v1; breaking ones go /v2. */
@RestController
@RequestMapping("/api/v1/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    public GameState create(@RequestBody(required = false) Requests.CreateGameRequest request) {
        return gameService.createGame(request);
    }

    @GetMapping("/{id}")
    public GameState get(@PathVariable String id) {
        return gameService.getGame(id);
    }

    @PostMapping("/{id}/actions")
    public ActionAck action(@PathVariable String id, @Valid @RequestBody Requests.ActionRequest request) {
        return gameService.performAction(id, request);
    }

    @PostMapping("/{id}/end-turn")
    public ActionAck endTurn(@PathVariable String id,
                             @RequestBody(required = false) Requests.EndTurnRequest request) {
        return gameService.endTurn(id, request);
    }
}
