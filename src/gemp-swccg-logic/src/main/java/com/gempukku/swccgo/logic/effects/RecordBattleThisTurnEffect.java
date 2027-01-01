package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.BattleThisTurnRecord;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Records a completed battle this turn (participants, winner/loser, battle damage)
 * so cards such as Apology Accepted can evaluate "survived a battle you lost this turn"
 * after BattleState is cleared. Same kind of memory write as RecordCardsBeingPlayedEffect.
 */
public class RecordBattleThisTurnEffect extends AbstractSuccessfulEffect {

    /**
     * Creates an effect that records the current battle, if any, into the turn-scoped battle log.
     * @param action the action performing this effect
     */
    public RecordBattleThisTurnEffect(Action action) {
        super(action);
    }

    @Override
    public void doPlayEffect(SwccgGame game) {
        BattleState battleState = game.getGameState().getBattleState();
        if (battleState == null || battleState.isCanceled()) {
            return;
        }

        PhysicalCard location = battleState.getBattleLocation();
        if (location == null) {
            return;
        }

        Map<String, Float> battleDamageByPlayer = new HashMap<String, Float>();
        List<String> players = battleState.getSides() != null ? battleState.getSides().getPlayers() : Arrays.asList(game.getDarkPlayer(), game.getLightPlayer());
        List<String> winners = new ArrayList<String>(), losers = new ArrayList<String>();
        for (String player : players) {
            battleDamageByPlayer.put(player, battleState.getBaseBattleDamage(player));
            if (battleState.isWinner(player))
                winners.add(player);
            if (battleState.isLoser(player))
                losers.add(player);
        }

        Set<Integer> participantIds = new HashSet<Integer>();
        Collection<PhysicalCard> whenDetermined = battleState.getAllCardsParticipatingWhenResultDetermined();
        Collection<PhysicalCard> participants = (whenDetermined != null && !whenDetermined.isEmpty())
                ? whenDetermined
                : battleState.getAllCardsParticipating();
        if (participants != null) {
            for (PhysicalCard participant : participants) {
                if (participant != null) {
                    participantIds.add(participant.getCardId());
                }
            }
        }

        BattleThisTurnRecord record = new BattleThisTurnRecord(
                location.getCardId(),
                winners,
                losers,
                battleDamageByPlayer,
                participantIds);
        game.getModifiersQuerying().recordBattleThisTurn(record);

        // A lost battle's base battle damage is the power difference. 0 on the
        // loser (except takes-no-battle-damage) means the record is wrong.
        String loser = losers.isEmpty() ? null : losers.get(0);
        if (loser != null
                && record.getBattleDamageFor(loser) == 0f
                && !game.getModifiersQuerying().isTakesNoBattleDamage(game.getGameState(), loser)) {
            game.getGameState().sendMessage("Lost-battle record at "
                    + location.getTitle() + " has 0 battle damage for " + loser
                    + ". Please report this error.");
        }
    }
}
