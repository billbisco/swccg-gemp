package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jedi Levitation (V): the first published text (200_54o) against today's card (200_54). */
public class Card_200_054_TextStates_Tests extends ModernTextStateSupport {
    private static final String LOST_FUNCTION = "Retrieve a non-[Maintenance] character into hand";

    private VirtualTableScenario start(String id) {
        var scn = table(cards("levitation=" + id, "second=" + id, "luke=1_19", "leia=1_17", "maintained=13_9"), cards("vader=1_168"));
        scn.MoveCardsToLSHand(scn.GetLSCard("levitation"), scn.GetLSCard("second"));
        return scn;
    }

    @Test
    public void JediLevitationOriginalText() {
        var card = identity("200_54o", "Printed", "USED: If you just drew a character for destiny, take that card into hand to cancel and redraw that destiny. LOST: Use 3 Force to retrieve a non-[Maintenance] character into hand.",
                Icon.INTERRUPT, Icon.DAGOBAH, Icon.VIRTUAL_SET_0);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
    }

    @Test
    public void JediLevitationOriginalRetrievesNonMaintenanceCharacterForThreeForceMoreThanOncePerGame() {
        var scn = start("200_54o");
        assertTrue(scn.GetLSCard("maintained").getBlueprint().hasIcon(Icon.MAINTENANCE));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("maintained"));
        stepTo(scn, LS, Phase.CONTROL);
        scn.LSActivateForceCheat(8);
        for (String[] turn : new String[][]{{"levitation", "luke"}, {"second", "leia"}}) {
            int force = scn.GetLSForcePileCount();
            scn.LSPlayCard(scn.GetLSCard(turn[0]), LOST_FUNCTION);
            for (int i = 0; i < 30 && !mayChoose(scn, LS, scn.GetLSCard(turn[1])); i++) step(scn);
            assertFalse(mayChoose(scn, LS, scn.GetLSCard("maintained")));
            scn.LSChooseCard(scn.GetLSCard(turn[1]));
            settle(scn);
            assertInHand(scn.GetLSCard(turn[1]));
            assertInZone(Zone.LOST_PILE, scn.GetLSCard(turn[0]));
            assertEquals(3, force - scn.GetLSForcePileCount());
            scn.DSPass();
        }
    }

    @Test
    public void JediLevitationTodayCostsFourAndMayTakeAMaintenanceCharacter() {
        var scn = start("200_54");
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("maintained"));
        scn.LSActivateForceCheat(8);
        stepTo(scn, LS, Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("levitation"), LOST_FUNCTION));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("levitation"));
        pick(scn, LS, scn.GetLSCard("maintained"));
        settle(scn);
        assertEquals(4, force - scn.GetLSForcePileCount());
    }

    @Test
    public void JediLevitationOriginalTakesDrawnCharacterIntoHandAndRedrawsTogether() {
        //test1: one action does both; test2: today's card offers either one
        for (String id : List.of("200_54o", "200_54")) {
            var scn = start(id);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            stepTo(scn, LS, Phase.BATTLE);
            scn.LSActivateForceCheat(4);
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
            scn.PrepareLSDestiny(5);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("leia"));
            if (!id.endsWith("o")) {
                refuse(offeredUntil(scn, LS, scn.GetLSCard("levitation"), "Take destiny card into hand and cause re-draw", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle())); //test2
                continue;
            }
            passUntil(scn, LS, scn.GetLSCard("levitation"), "Take destiny card into hand and cause re-draw");
            scn.LSPlayCard(scn.GetLSCard("levitation"), "Take destiny card into hand and cause re-draw");
            assertEquals(5, battleDestiny(scn, LS)); //test1
            assertInHand(scn.GetLSCard("leia"));
        }
    }
}
