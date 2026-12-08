package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.Difficulty;
import com.riches.domain.enums.Owner;
import com.riches.domain.enums.Phase;

import java.util.List;
import java.util.UUID;

/** Builds the initial six-continent board. Hotspot percentages mirror 55map.png. */
public final class GameFactory {

    private GameFactory() {
    }

    public static GameState newGame(Difficulty difficulty) {
        GameState state = new GameState();
        state.setId(UUID.randomUUID().toString());
        state.setTurn(1);
        state.setPhase(Phase.PLAYER_TURN);
        state.setDifficulty(difficulty == null ? Difficulty.NORMAL : difficulty);
        state.setPlayerGold(RuleConfig.START_GOLD);
        state.setAiGold(RuleConfig.START_GOLD);
        state.setPlayerAp(RuleConfig.AP_PER_TURN);
        state.setAiAp(RuleConfig.AP_PER_TURN);

        Continent asia = new Continent("AS", "亚洲", "5,6", 75, 45, 24, 20);
        asia.setOwner(Owner.PLAYER);
        asia.setPlayerInfluence(60);

        Continent europe = new Continent("EU", "欧洲", "9", 52, 40, 26, 35);
        Continent africa = new Continent("AF", "非洲", "0,1", 53, 62, 16, 15);

        Continent northAmerica = new Continent("NA", "北美洲", "7", 12, 38, 26, 30);
        northAmerica.setOwner(Owner.AI);
        northAmerica.setAiInfluence(60);

        Continent southAmerica = new Continent("SA", "南美洲", "8", 27, 70, 18, 25);
        Continent oceania = new Continent("OC", "大洋洲", "—", 82, 78, 14, 20);

        state.setContinents(List.of(asia, europe, africa, northAmerica, southAmerica, oceania));
        state.addLog(Owner.NEUTRAL, "SYSTEM", "对局开始：你掌控亚洲，AI 掌控北美洲，让世界一起变富吧！");
        return state;
    }
}
