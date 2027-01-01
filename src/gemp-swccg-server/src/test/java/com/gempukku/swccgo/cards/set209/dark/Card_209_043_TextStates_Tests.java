package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.stepTo;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Shadows Of The Empire: as first printed (209_43o) and PC-E1 (209_43o1).
 */
public class Card_209_043_TextStates_Tests {
    private static VirtualTableScenario onTable(String shadows) {
        var scn = start("", "shadows=" + shadows + " coruscant=12_165 square=7_278 bay=12_166 emperor=9_109 bg1=1_293 bg2=1_290 st1=1_194 st2=1_194 st3=1_194");
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shadows"));
        return scn;
    }

    @Test
    public void ShadowsOfTheEmpireOlderTextsTakeACoruscantSiteFromReserveDeck() {
        //as first printed any Coruscant site for 1 Force; PC-E1 Imperial Square for 2 Force; the current card for 1
        for (String shadows : new String[]{"209_43o", "209_43o1", "209_43"}) {
            var scn = onTable(shadows);
            scn.DSActivateForceCheat(5);
            scn.SkipToPhase(Phase.DEPLOY);
            inReserveDeck(scn, scn.GetDSCard("square"), scn.GetDSCard("bay"));
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("shadows"), "from Reserve Deck");
            for (int i = 0; i < 10 && !mayChoose(scn, DS, scn.GetDSCard("square")); i++)
                step(scn);
            assertEquals(shadows, shadows.equals("209_43o"), mayChoose(scn, DS, scn.GetDSCard("bay")));
            assertEquals(shadows, shadows.equals("209_43o1") ? 2 : 1, force - scn.GetDSForcePileCount());
            scn.DSChooseCard(scn.GetDSCard("square"));
            for (int i = 0; i < 6 && scn.GetDSCard("square").getZone() != Zone.LOCATIONS; i++)
                step(scn);
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("square"));
        }
    }

    private static int lightSideLosesWhenDrawing(String shadows, String turn) {
        var scn = onTable(shadows);
        scn.MoveLocationToTable(scn.GetDSCard("square"));
        scn.MoveLocationToTable(scn.GetDSCard("bg1"));
        scn.MoveLocationToTable(scn.GetDSCard("bg2"));
        scn.MoveCardsToLocation(scn.GetDSCard("square"), scn.GetDSCard("emperor"));
        scn.MoveCardsToLocation(scn.GetDSCard("bg1"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("bg2"), scn.GetDSCard("st2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st3"));
        stepTo(scn, turn, Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        if (turn.equals(LS))
            scn.LSPass();
        int hand = scn.GetDSHandCount();
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("shadows"), "Draw top card of Force Pile");
        for (int i = 0; i < 12 && !scn.LSDecisionAvailable("Choose Deploy action") && !scn.DSDecisionAvailable("Choose Deploy action"); i++)
            step(scn);
        assertEquals(hand + 1, scn.GetDSHandCount());
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void ShadowsOfTheEmpirePrintedTextMakesOpponentLoseForceInEitherPlayersTurn() {
        assertEquals(1, lightSideLosesWhenDrawing("209_43o", DS));
        assertEquals(1, lightSideLosesWhenDrawing("209_43o", LS));
        assertEquals(1, lightSideLosesWhenDrawing("209_43o1", DS));
        assertEquals(0, lightSideLosesWhenDrawing("209_43o1", LS));
        assertEquals(0, lightSideLosesWhenDrawing("209_43", LS));
    }

    @Test
    public void ShadowsOfTheEmpireTextStates() {
        assertState(onTable("209_43o").GetDSCard("shadows").getBlueprint(), "209_43", "Printed", LocalDate.of(2018, 7, 6), "If Agents Of Black Sun on table, deploy on table. Once per turn, may use 1 Force to [download] a Coruscant site. Once per turn, if Emperor on Coruscant, may draw top card of Force Pile (if you occupy three battlegrounds, opponent also loses 1 Force). [Immune to Alter.]");
        assertState(onTable("209_43o1").GetDSCard("shadows").getBlueprint(), "209_43", "PC-E1", LocalDate.of(2018, 11, 1), "If Agents Of Black Sun on table, deploy on table. May use 2 Force to [download] Imperial Square. Once per turn, if Emperor on Coruscant, may draw top card of Force Pile (if during your turn and you occupy three battlegrounds, opponent also loses 1 Force). [Immune to Alter.]");
    }
}
