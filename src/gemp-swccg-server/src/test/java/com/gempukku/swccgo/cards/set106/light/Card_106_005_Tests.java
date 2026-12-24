package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** It's A Hit! */
public class Card_106_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hit", "106_5"); // It's A Hit!
                    put("tatooine", "1_127"); // Tatooine
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                    put("xwing", "1_146"); // X-wing
                    put("red3", "1_145"); // Red 3
                    put("frigate", "9_80"); // Nebulon-B Frigate
                }},
                new HashMap<>() {{
                    put("counter", "1_238"); // Counter Assault
                    put("elis", "1_243"); // Elis Helrot
                    put("limited", "1_255"); // Limited Resources
                    put("scan", "1_266"); // Scanning Crew
                    put("tie", "1_304"); // TIE Fighter
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ItsAHitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hit").getBlueprint();

        assertEquals("It's A Hit!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    private VirtualTableScenario GetTatooineScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("camp"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hit"));
        return scn;
    }

    @Test
    public void ItsAHitUsedCancelsForceDrainAtSiteRelatedToSystemYouControl() {
        var scn = GetTatooineScenario();
        var hit = scn.GetLSCard("hit");
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSCard("camp"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("camp"));
        scn.LSPlayUsedInterrupt(hit);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertInZone(Zone.TOP_OF_USED_PILE, hit);
    }

    @Test
    public void ItsAHitUsedNeedsControlOfTheRelatedSystem() {
        //test1: the system is occupied by both players
        //test2: the drain is at an unrelated site
        for (int test = 1; test <= 2; ++test) {
            var scn = GetTatooineScenario();
            var site = test == 1 ? scn.GetLSCard("camp") : scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
            if (test == 1)
                scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("tie"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(site);
            scn.LSExpectDecision("FORCE_DRAIN_INITIATED");
            assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hit")));
        }
    }

    private void assertCanceled(VirtualTableScenario scn, String name) {
        var hit = scn.GetLSCard("hit");
        // costs come before the Interrupt can be answered
        while (!scn.LSDecisionAvailable("Playing")) {
            if (scn.DSDecisionAvailable("Do you want to use"))
                scn.DSChooseYes();
            else
                scn.PassResponses();
        }
        assertTrue(scn.LSPlayLostInterruptAvailable(hit));
        scn.LSPlayLostInterrupt(hit);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard(name));
        assertInZone(Zone.LOST_PILE, hit);
    }

    @Test
    public void ItsAHitLostCancelsElisHelrot() {
        var scn = GetTatooineScenario();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(scn.GetDSCard("elis"));
        scn.EnsureDSForcePile(7);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("elis"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        while (!scn.LSAnyDecisionsAvailable())
            scn.DSChooseCard(scn.DSHasCardChoiceAvailable(vader) ? vader : scn.GetLSCard("camp"));
        assertCanceled(scn, "elis");
        assertAtLocation(scn.GetDSStartingLocation(), vader);
    }

    @Test
    public void ItsAHitLostCancelsLimitedResourcesAndScanningCrew() {
        for (String name : new String[]{"limited", "scan"}) {
            var scn = GetTatooineScenario();
            scn.MoveCardsToDSHand(scn.GetDSCard(name));
            scn.EnsureDSForcePile(2);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSPlayCard(scn.GetDSCard(name));
            assertCanceled(scn, name);
            assertFalse(scn.AwaitingLSForceLossPayment());
        }
    }

    @Test
    public void ItsAHitLostCancelsCounterAssault() {
        var scn = GetTatooineScenario();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("counter"));
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("counter"));
        scn.PassForceUseResponses();
        assertCanceled(scn, "counter");
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ItsAHitLostTakesNonUniqueStarfighterFromLostPileForThreeForce() {
        var scn = GetTatooineScenario();
        var hit = scn.GetLSCard("hit");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToTopOfOwnLostPile(xwing, scn.GetLSCard("red3"), scn.GetLSCard("frigate"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(3);
        scn.LSPlayCard(hit, "starfighter");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, xwing));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("red3"))); // unique
        assertFalse(LSMayChoose(scn, scn.GetLSCard("frigate"))); // capital starship
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertInHand(xwing);
        assertInZone(Zone.TOP_OF_LOST_PILE, hit);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void ItsAHitLostNeedsThreeForceToSearchLostPile() {
        var scn = GetTatooineScenario();
        scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hit")));
    }
}
