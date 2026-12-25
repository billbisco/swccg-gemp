package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Yoda (V), printed text of the slip: deploy 3; training destinies +1 while mentoring; one Gimer Stick per turn. */
public class Card_1105_025_TextStates_Tests {
    @Test
    public void YodaPrintedTextAddsOneToTrainingDestinyWhileMentoringSoTheTestIsCompleted() {
        for (String id : new String[]{"1105_25o", "1105_25"}) {
            // Great Warrior: destiny + ability (5) has to be more than 12; 7 is drawn
            var scn = scenario("L:yoda=" + id, "L:luke=4_1", "L:test=4_77", "L:hut=4_89", "L:l1=1_28", "L:l2=1_28", "L:l3=1_28", "D:x=1_194");
            var yoda = scn.GetLSCard("yoda");
            var luke = scn.GetLSCard("luke");
            var test = scn.GetLSCard("test");
            var hut = scn.GetLSCard("hut");
            scn.StartGame();
            assertEquals(id, id.endsWith("o") ? 3 : 4, scn.GetDeployCost(yoda));
            scn.MoveLocationToTable(hut);
            scn.MoveCardsToLocation(hut, yoda, luke);
            scn.AttachCardsTo(hut, test);
            test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
            test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("l1"), scn.GetLSCard("l2"), scn.GetLSCard("l3"));
            scn.SkipToLSTurn(Phase.ACTIVATE);
            scn.LSActivateMaxForceAndPass();
            scn.PrepareLSDestiny(7);
            boolean[] attempted = new boolean[1];
            stepUntil(scn, () -> {
                if (offered(scn, scn.LS, "Attempt") || offered(scn, scn.LS, "Retrieve 3 Force")) {
                    attempted[0] = true;
                    scn.LSChooseAction(offered(scn, scn.LS, "Attempt") ? "Attempt" : "Retrieve 3 Force");
                }
                return scn.AwaitingLSControlPhaseActions();
            });
            assertTrue(attempted[0]);
            boolean original = id.endsWith("o");
            assertEquals(id, original, test.getJediTestStatus() == JediTestStatus.COMPLETED);
            assertEquals(id, original ? 0 : 3, scn.GetLSLostPile().stream().filter(card -> card.getBlueprintId(true).equals("1_28")).count());
        }
    }

    @Test
    public void YodaPrintedTextDeploysGimerStickOncePerTurn() {
        for (String id : new String[]{"1105_25o", "1105_25"}) {
            var scn = scenario("L:yoda=" + id, "L:stick=4_43", "D:x=1_194");
            var yoda = scn.GetLSCard("yoda");
            var stick = scn.GetLSCard("stick");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yoda);
            toPhase(scn, scn.LS, Phase.DEPLOY, 4);
            scn.MoveCardsToTopOfLSReserveDeck(stick);
            scn.LSUseCardAction(yoda, "Gimer Stick");
            stepUntil(scn, () -> selectable(scn, scn.LS, stick));
            scn.LSChooseCard(stick);
            again(scn, scn.LS);
            assertTrue(scn.IsAttachedTo(yoda, stick));
            assertEquals(id, !id.endsWith("o"), scn.LSCardActionAvailable(yoda, "Gimer Stick"));
        }
    }
}
