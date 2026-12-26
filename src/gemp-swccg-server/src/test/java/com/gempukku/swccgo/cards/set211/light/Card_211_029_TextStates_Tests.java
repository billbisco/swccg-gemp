package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Make Ten Men Feel Like A Hundred: as first printed (211_29o) and PC-E1 (211_29o1).
 */
public class Card_211_029_TextStates_Tests {
    private static VirtualTableScenario onTable(String men) {
        var scn = start("men=" + men + " saw=209_12 leia=1_17 han=1_11 vault=209_25", "");
        scn.MoveLocationToTable(scn.GetLSCard("vault"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("men"));
        return scn;
    }

    private static int cost(String men, String character, boolean toScarif) {
        var scn = onTable(men);
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard(character), toScarif ? scn.GetLSCard("vault") : scn.GetLSStartingLocation());
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MakeTenMenPrintedTextMakesRebelSpiesDeployForOneLessEverywhere() {
        //Leia Organa, a spy, costs 3; Han Solo is no spy
        assertEquals(2, cost("211_29o", "leia", false));
        assertEquals(2, cost("211_29o", "leia", true));
        assertEquals(3, cost("211_29o1", "leia", false));
        assertEquals(2, cost("211_29o1", "leia", true));
        assertEquals(3, cost("211_29", "leia", false));
        assertEquals(cost("211_29", "han", false), cost("211_29o", "han", false));
    }

    @Test
    public void MakeTenMenOlderTextsTakeSawFromReserveDeckAndMakeHimAResistanceAgent() {
        //test1: once per game; test2: a Resistance Agent and spy; test3: the current card does neither, though he is a spy
        for (String men : new String[]{"211_29o", "211_29o1"}) {
            var scn = onTable(men);
            var saw = scn.GetLSCard("saw");
            scn.LSActivateForceCheat(8);
            scn.SkipToLSTurn(Phase.DEPLOY);
            inReserveDeck(scn, saw);
            scn.LSUseCardAction(scn.GetLSCard("men"), "Deploy Saw");
            for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) {
                if (mayChoose(scn, LS, saw))
                    scn.LSChooseCard(saw);
                else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("vault")))
                    scn.LSChooseCard(scn.GetLSCard("vault"));
                else
                    step(scn);
            }
            assertAtLocation(scn.GetLSCard("vault"), saw);
            assertTrue(scn.HasKeyword(saw, Keyword.SPY)); //test2
            assertTrue(scn.HasKeyword(saw, Keyword.RESISTANCE_AGENT));
            scn.MoveCardsToTopOfLSReserveDeck(saw);
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("men"), "Deploy Saw")); //test1
        }
        var scn = onTable("211_29");
        scn.MoveCardsToLocation(scn.GetLSCard("vault"), scn.GetLSCard("saw"));
        assertTrue(scn.HasKeyword(scn.GetLSCard("saw"), Keyword.SPY)); //test3
        assertFalse(scn.HasKeyword(scn.GetLSCard("saw"), Keyword.RESISTANCE_AGENT));
    }

    @Test
    public void MakeTenMenTextStates() {
        assertState(onTable("211_29o").GetLSCard("men").getBlueprint(), "211_29", "Printed", LocalDate.of(2019, 8, 2), "If Stardust on table, deploy on table. Saw is a Resistance Agent and spy. Once per game, may [download] Saw. Rebel spies are deploy -1. Once per battle, if you just drew a Rebel spy for destiny, may retrieve 1 Force. Nightfall is canceled. [Immune to Alter.]");
        assertState(onTable("211_29o1").GetLSCard("men").getBlueprint(), "211_29", "PC-E1", LocalDate.of(2020, 3, 22), "If Stardust on table, deploy on table. Saw is a Resistance Agent and spy. Once per game, may [download] Saw. Rebel spies deploy -1 to Scarif. Once per battle, if you just drew a Rebel spy for destiny, may retrieve 1 Force. Nightfall is canceled. [Immune to Alter.]");
    }
}
