package com.riches.engine;

import com.riches.domain.Continent;
import com.riches.domain.GameState;
import com.riches.domain.enums.ActionType;
import com.riches.domain.enums.Element;
import com.riches.domain.enums.Owner;
import com.riches.domain.enums.Phase;
import org.springframework.stereotype.Component;

/**
 * Applies validated actions for either side. Pure domain logic apart from the
 * Spring stereotype; every mutation is covered by the engine unit tests.
 */
@Component
public class GameEngine {

    public void applyAction(GameState state, Owner actor, ActionType type, String continentCode, Element element) {
        if (state.getPhase() == Phase.FINISHED || state.getWinner() != null) {
            throw new RuleException("GAME_FINISHED", "对局已结束，不能再执行行动");
        }
        if (apOf(state, actor) <= 0) {
            throw new RuleException("INSUFFICIENT_RESOURCE", "行动点不足，请结束回合");
        }
        Continent c = state.continent(continentCode);
        if (c == null) {
            throw new RuleException("UNKNOWN_CONTINENT", "未知大洲代码: " + continentCode);
        }

        switch (type) {
            case UPGRADE -> applyUpgrade(state, c, actor);
            case FORTIFY -> applyFortify(state, c, actor);
            case INFILTRATE -> applyInfiltrate(state, c, actor, element);
        }

        spendAp(state, actor);
        if (actor == Owner.PLAYER) {
            WinChecker.checkControl(state);
        }
    }

    private void applyUpgrade(GameState state, Continent c, Owner actor) {
        if (c.getOwner() != actor) {
            throw new RuleException("INVALID_TARGET", "只能升级自己控制的大洲");
        }
        if (c.getLevel() >= RuleConfig.MAX_LEVEL) {
            throw new RuleException("MAX_LEVEL", "该大洲已达到最高等级");
        }
        int cost = RuleConfig.UPGRADE_COST_BASE * c.getLevel();
        spendGold(state, actor, cost);
        c.setLevel(c.getLevel() + 1);
        c.setResistance(Math.min(RuleConfig.RESISTANCE_MAX, c.getResistance() + RuleConfig.UPGRADE_RESISTANCE));
        state.addLog(actor, "UPGRADE",
                ContinentFlips.sideName(actor) + " 升级 " + c.getNameCn() + " 至 Lv." + c.getLevel()
                        + "，产金 " + c.incomePerTurn() + "/回合（-" + cost + " 金）");
    }

    private void applyFortify(GameState state, Continent c, Owner actor) {
        if (c.getOwner() != actor) {
            throw new RuleException("INVALID_TARGET", "只能加固自己控制的大洲");
        }
        spendGold(state, actor, RuleConfig.FORTIFY_COST);
        Owner opponent = InfluenceResolver.opponentOf(actor);
        int before = c.influenceOf(opponent);
        c.addInfluence(opponent, -RuleConfig.FORTIFY_REMOVE_INFLUENCE);
        int removed = before - c.influenceOf(opponent);
        c.setResistance(Math.min(RuleConfig.RESISTANCE_MAX, c.getResistance() + RuleConfig.FORTIFY_RESISTANCE));
        state.addLog(actor, "FORTIFY",
                ContinentFlips.sideName(actor) + " 加固 " + c.getNameCn() + "，清除对方影响力 "
                        + removed + "，抵抗提升（-" + RuleConfig.FORTIFY_COST + " 金）");
    }

    private void applyInfiltrate(GameState state, Continent c, Owner actor, Element element) {
        if (element == null) {
            throw new RuleException("UNKNOWN_ELEMENT", "渗透行动必须指定五行属性");
        }
        if (c.getOwner() == actor) {
            throw new RuleException("INVALID_TARGET", "己方大洲请使用升级或加固");
        }
        spendGold(state, actor, element.getCost());
        int gain = InfluenceResolver.resolve(state, c, actor, element);
        if (actor == Owner.PLAYER) {
            state.setLastPlayerElement(element);
        } else {
            state.setLastAiElement(element);
        }
        state.addLog(actor, "INFILTRATE",
                ContinentFlips.sideName(actor) + " 对 " + c.getNameCn() + " 发动【" + element.getLabelCn()
                        + "·" + element.getActionCn() + "】，影响力 +" + gain + "（-" + element.getCost() + " 金）");
        ContinentFlips.checkFlip(state, c);
    }

    private void spendGold(GameState state, Owner actor, int cost) {
        int gold = actor == Owner.PLAYER ? state.getPlayerGold() : state.getAiGold();
        if (gold < cost) {
            throw new RuleException("INSUFFICIENT_RESOURCE",
                    "金币不足，需要 " + cost + "，当前 " + gold);
        }
        if (actor == Owner.PLAYER) {
            state.setPlayerGold(gold - cost);
        } else {
            state.setAiGold(gold - cost);
        }
    }

    private int apOf(GameState state, Owner actor) {
        return actor == Owner.PLAYER ? state.getPlayerAp() : state.getAiAp();
    }

    private void spendAp(GameState state, Owner actor) {
        if (actor == Owner.PLAYER) {
            state.setPlayerAp(state.getPlayerAp() - 1);
        } else {
            state.setAiAp(state.getAiAp() - 1);
        }
    }
}
