package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ForfeitCardFromHandEffect;

import java.time.LocalDate;

/**
 * Mantellian Savrip as printed (Premiere): the cards are forfeited from hand.
 */
public class Card1_055o extends Card1_055 {
    public Card1_055o() {
        super();
        setLore("Dejarik game uses holograms of mythological and real creatures from across the galaxy. The hulking Mantellian savrip is a nasty predator from Ord Mantell.");
        setGameText("Use 3 Force to deploy on your side of table (free if C-3PO on table). After losing any battle: characters, starships and vehicles may be forfeited directly from your hand (for forfeit value) to reduce attrition or battle damage.");
        setTextState(new TextState("1_55", "Printed",
                "Premiere printing (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2024, 10, 15)));
    }

    @Override
    protected String getActionText() {
        return "Forfeit a card from hand";
    }

    @Override
    protected void appendCardLeavesHand(OptionalGameTextTriggerAction action, String playerId, SwccgGame game, PhysicalCard selectedCard) {
        action.appendEffect(
                new ForfeitCardFromHandEffect(action, selectedCard));
    }
}
