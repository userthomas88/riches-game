package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.Owner;
import org.springframework.stereotype.Component;

import java.util.Random;

/** Thematic random events, all non-violent and economy-focused. */
@Component
public class EventResolver {

    private final Random random;

    public EventResolver() {
        this.random = new Random();
    }

    public EventResolver(Random random) {
        this.random = random;
    }

    public void maybeResolve(GameState state) {
        state.setLastEvent(null);
        if (random.nextDouble() > RuleConfig.EVENT_CHANCE) {
            return;
        }
        int roll = random.nextInt(4);
        switch (roll) {
            case 0 -> {
                state.setPlayerGold(state.getPlayerGold() + 40);
                publish(state, "技术革新：你的产业效率提升，获得 40 金币");
            }
            case 1 -> {
                state.setPlayerGold(state.getPlayerGold() + 40);
                state.setAiGold(state.getAiGold() + 40);
                publish(state, "贸易协定：双方扩大开放，各获得 40 金币");
            }
            case 2 -> {
                state.setPlayerGold(Math.max(0, state.getPlayerGold() - 15));
                state.setAiGold(Math.max(0, state.getAiGold() - 15));
                publish(state, "金融波动：市场短期震荡，双方各损失 15 金币");
            }
            default -> {
                for (Continent c : state.getContinents()) {
                    if (c.getOwner() == Owner.NEUTRAL) {
                        c.addInfluence(Owner.PLAYER, 8);
                    }
                }
                publish(state, "公益热潮：你的援助项目赢得中立大洲好感，影响力 +8");
            }
        }
    }

    private void publish(GameState state, String text) {
        state.setLastEvent(text);
        state.addLog(Owner.NEUTRAL, "EVENT", "【事件】" + text);
    }
}
