package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Utinni! (Dark) */
public class Card_1_276_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plans", "1_46"); // Death Star Plans
                    put("siesta", "1_51"); // Jawa Siesta
                    put("jawa", "1_12"); // Jawa
                    put("cape", "4_25"); // Hiding In The Garbage
                }},
                new HashMap<>() {{
                    put("card", "1_276"); // Utinni!
                    put("jawa", "1_182"); // Jawa
                    put("pack", "1_219"); // Jawa Pack
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("deadJawa", "1_242"); // Dead Jawa
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void UtinniDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Utinni!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Death Star Plans is at the Detention Block Corridor; your Jawa or the opponent's is there or elsewhere. */
    private VirtualTableScenario GetPlansScenario(boolean yourJawa, boolean sameLocation) {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(corridor, scn.GetLSCard("plans"));
        scn.MoveCardsToLocation(sameLocation ? corridor : scn.GetDSStartingLocation(), yourJawa ? scn.GetDSCard("jawa") : scn.GetLSCard("jawa"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void UtinniStealsAnUtinniEffectAtYourJawasLocationIntoYourHand() {
        var scn = GetPlansScenario(true, true);
        var plans = scn.GetLSCard("plans");
        scn.DSPlayCard(scn.GetDSCard("card"), "Steal");
        scn.DSChooseCard(plans);
        scn.PassAllResponses();
        assertTrue(scn.GetDSHand().contains(plans));
        assertEquals(scn.DS, plans.getOwner());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void UtinniNeedsYourJawaAtTheLocationOfTheUtinniEffect() {
        assertTrue(MayPlay(GetPlansScenario(true, true)));
        assertFalse(MayPlay(GetPlansScenario(true, false)));
        assertFalse(MayPlay(GetPlansScenario(false, true)));
    }

    private boolean MayPlay(VirtualTableScenario scn) {
        return scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void UtinniCancelsAnEffectOnTableWithJawaInItsName() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("siesta"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pack"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("siesta"), scn.GetDSCard("pack")));
        scn.DSChooseCard(scn.GetLSCard("siesta"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("siesta"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("pack"));
    }

    @Test
    public void UtinniDoesNotCancelAnotherEffect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cape"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(MayPlay(scn));
    }

    @Test
    public void UtinniCancelsAnInterruptWithJawaInItsNameBeingPlayed() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var jawa = scn.GetLSCard("jawa");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetDSFiller(2), jawa);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("deadJawa"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        scn.DSPlayCard(scn.GetDSCard("deadJawa"));
        scn.DSChooseCard(site);
        scn.DSChooseCard(jawa);
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertAtLocation(site, jawa);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("deadJawa"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }
}
