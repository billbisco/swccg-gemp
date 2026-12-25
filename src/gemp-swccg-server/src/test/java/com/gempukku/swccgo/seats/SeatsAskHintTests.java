package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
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
}
