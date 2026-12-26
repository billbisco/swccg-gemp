package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.DestinyType;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.DestinyDrawnResult;

import java.time.LocalDate;

/**
 * Set: Coruscant
 * Type: Objective
 * Title: The Hyperdrive Generator's Gone / We'll Need A New One
 * Text state: o (as printed, 8 August 2001; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of the printed state 12_89o (Card12_089o): flipping 12_89o loads 12_89o_BACK. Printed text from
 * wiki.swccg.com [[The Hyperdrive Generator's Gone / We'll Need A New One]] (Decipher archive scan): "Whenever you draw
 * battle destiny, may retrieve 1 Force". The Players Committee's errata (bare Card12_089_BACK) needs a completed,
 * non-substituted draw.
 * <p>
 * As printed, every battle destiny you draw offers the retrieval when it is drawn: a substituted destiny value is a
 * destiny draw (Advanced Rulebook, Substituted Destinies), and a canceled draw still counts as a draw unless it is
 * redrawn (Advanced Rulebook, Canceled And/Or Redrawn Destiny Draws), in which case the redraw counts instead.
 * Superseded by the Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older).
 */
public class Card12_089o_BACK extends Card12_089_BACK {
    public Card12_089o_BACK() {
        super();
        setGameText("While this side up, your unique (•) Republic characters are power +1 and forfeit +2. Aliens may not have their deploy cost modified and Imperials deploy +1 to Tatooine sites. Whenever you draw battle destiny, may retrieve 1 Force (Force retrieved in this way may be taken into hand.) While Queen's Royal Starship at a planet system, once during each of opponent's control phases may activate up to 2 Force. Once during each of your control phases, opponent loses 1 Force for each battleground site you occupy with a senator.");
        setTextState(new TextState("12_89_BACK", "Printed", "Coruscant printing (Decipher, 8 August 2001)",
                LocalDate.of(2001, 8, 8), LocalDate.of(2007, 7, 6)));
    }

    @Override
    protected boolean isRetrievalTrigger(SwccgGame game, EffectResult effectResult, String playerId) {
        if (!TriggerConditions.isDestinyJustDrawnBy(game, effectResult, playerId, true))
            return false;
        DestinyDrawnResult result = (DestinyDrawnResult) effectResult;
        return result.getDestinyType() == DestinyType.BATTLE_DESTINY
                && !result.isCanceledAndRedrawn();
    }
}
