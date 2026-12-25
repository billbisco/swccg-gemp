package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Let The Wookiee Win
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Let The Wookiee Win]]; superseded by the Decipher Glossary Supplement errata (29 January 2002) (its first errata, November 1998, kept this clause).
 * As printed it plays after the battle ("If a Wookiee survived a battle you just lost"), and any Wookiee that survived
 * counts, not only yours. The current card plays when you just lost the battle, before the damage segment.
 */
public class Card2_053o extends Card2_053 {
    public Card2_053o() {
        super();
        setGameText("During a 'dejarik battle,' add one battle destiny. OR If a Wookiee survived a battle you just lost, deploy on one opponent's character of ability < 5 present. Character is Disarmed (power -1 and may no longer carry weapons).");
        setTextState(new TextState("2_53", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected boolean isDisarmMoment(SwccgGame game, EffectResult effectResult, String playerId) {
        return TriggerConditions.battleEnding(game, effectResult)
                && game.getGameState().getBattleState().isLoser(playerId);
    }

    @Override
    protected Filter getWookieeFilter(PhysicalCard self) {
        return Filters.and(Filters.Wookiee, Filters.participatingInBattle);
    }
}
