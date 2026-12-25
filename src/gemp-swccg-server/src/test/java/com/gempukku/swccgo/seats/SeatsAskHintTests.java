package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hints on cards for passing in advance: docs/multiplayer-study/passing-cards.md. */
public class SeatsAskHintTests extends SeatsCardScenario {

    @Test
    public void AskedWhenYouGainFromWhatHappensBetweenOthers() throws Exception {
        //test1: Imbalance & Kintan Strider: p3's Luke is lost in p2's turn, far from p1. "When it concerns me" asks p1, "Quick" does not
        for (AskingSettings.Preset preset : AskingSettings.Preset.values()) {
            freeForAll(new Side[]{D, D, L}, "p1", "200_122", "p2", TROOPER, "p3", LUKE);
            table.inHand("p1", "200_122");
            PhysicalCard lost = table.state().getReserveDeck("p1").get(0);
            table.state().removeCardsFromZone(Collections.singleton(lost));
            table.state().addCardToTopOfZone(lost, Zone.LOST_PILE, "p1");
            PhysicalCard site = table.site(), trooper = table.at(site, "p2", TROOPER), luke = table.at(site, "p3", LUKE);
            table.playTo("p2", Phase.CONTROL);
            table.feedback.getAsking("p1").setPreset(preset);
            table.willPerform("p2", trooper, action -> new LoseCardFromTableEffect(action, luke));
            boolean[] offered = {false}, asked = {false};
            assertTrue(table.pending(), table.playUntil(() -> {
                offered[0] |= isOffered("p1", "Regenerate top-most character");
                asked[0] |= offered[0] && !table.feedback.isToBePassed("p1");
                return offered[0] || table.state().getCurrentPhase() == Phase.MOVE;
            }, 200));
            assertTrue(table.state().getLostPile("p3").contains(luke));
            assertTrue(preset.name(), offered[0]);
            assertEquals(preset.name(), preset != AskingSettings.Preset.QUICK, asked[0]);
        }
    }

    private boolean isOfferedLike(String action) {
        return table.feedback.getAwaitingDecision("p1") != null && table.actions("p1").stream().anyMatch(text -> text.startsWith(action));
    }

    /** Whether p1 is asked, with "When it concerns me", at the first chance to do this in the turns of p2 and p3. */
    private boolean isAsked(String action) {
        table.feedback.getAsking("p1").setPreset(AskingSettings.Preset.CONCERNS_ME);
        assertTrue(table.playUntil(() -> isOfferedLike(action) && !table.state().getCurrentPlayerId().equals("p1"), 2000));
        return !table.feedback.isToBePassed("p1");
    }

    @Test
    public void AskedForWhatCanOnlyBeDoneNow() throws Exception {
        //test2: Drop!, "at end of a turn, if opponent has 15 or more cards in hand"
        freeForAll(new Side[]{D, L, L}, "p1", "220_2");
        onSideOfTable("p1", "220_2");
        table.giveForce("p1", 4);
        setCards("p3", Zone.HAND, 17);
        assertTrue(isAsked("Remove cards from opponent's hand"));
    }

    @Test
    public void NotAskedForWhatHappensByItself() throws Exception {
        //test3: Legendary Starfighter, "once during each of opponent's move phases": passed, and p3 loses the Force when the phase ends
        freeForAll(new Side[]{L, D, D}, "p1", "7_68,1_143");
        PhysicalCard falcon = table.at(table.site(), "p1", "1_143"), card = table.take("p1", "7_68");
        card.setWhileInPlayData(new WhileInPlayData().againstOpponent("p3"));
        table.state().attachCard(card, falcon);
        assertFalse(isAsked("Make p3 lose"));
        int before = table.state().getLostPile("p3").size();
        assertTrue(table.playUntil(() -> table.state().getCurrentPhase() == Phase.DRAW, 200));
        assertTrue(table.state().getLostPile("p3").size() > before);
    }
}
