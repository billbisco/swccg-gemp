package com.gempukku.swccgo.cards.set1117.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1117_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grimtaash", "2_49");
                }},
                new HashMap<>() {{
                    put("plans", "1117_11");
                    put("sunsdown", "1_230");
                    put("tatooine", "1_289");
                    put("cantina", "1_290");
                    put("marketplace2", "12_176");
                    put("echocc", "3_145");
                    put("clouds", "5_174");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("clone1", "1117_19");
                    put("clone2", "1117_19");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("rifle1", "1_317");
                    put("rifle2", "1_317");
                    put("barrier1", "1_249");
                    put("barrier2", "1_249");
                    put("vader", "1_168");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ASithsPlansVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("plans").getBlueprint();
        assertEquals("A Sith's Plans", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        assertTrue(bp.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.DSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.DSGetADParamAsList("selectable").get(index));
    }

    private static final String DOWNLOAD = "Deploy a location";

    private VirtualTableScenario withPlansOnMarketplace() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("plans"));
        return scn;
    }

    @Test
    public void ASithsPlansVDeploysOnASiteButNotASystem() {
        var scn = GetScenario();
        var plans = scn.GetDSCard("plans");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(plans);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(plans);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tatooine")));
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), plans));
    }

    @Test
    public void ASithsPlansVCancelsSunsdownAsItIsPlayed() {
        var scn = withPlansOnMarketplace();
        var sunsdown = scn.GetDSCard("sunsdown");
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(sunsdown);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(sunsdown);
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(sunsdown));
    }

    @Test
    public void ASithsPlansVCancelsSunsdownAlreadyOnTable() {
        var scn = withPlansOnMarketplace();
        var sunsdown = scn.GetDSCard("sunsdown");
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.AttachCardsTo(scn.GetDSCard("tatooine"), sunsdown);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSLostPile().contains(sunsdown));
    }

    /** Light Side plays Grimtaash (its 4-Force "duplicates are lost" use) against the given Dark Side hand. */
    private VirtualTableScenario grimtaash(VirtualTableScenario scn, String... hand) {
        var grimtaash = scn.GetLSCard("grimtaash");
        for (String card : hand) {
            scn.MoveCardsToDSHand(scn.GetDSCard(card));
        }
        scn.MoveCardsToLSHand(grimtaash);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(hand.length, scn.GetDSHandCount());
        scn.LSPlayCard(grimtaash, "Reveal opponent's hand");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        // Dark Side chooses the order in which its duplicates go to the Lost Pile
        while (scn.DSDecisionAvailable("Choose card to put on Lost Pile")) {
            scn.DSDecided("temp0");
            scn.PassAllResponses();
        }
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        return scn;
    }

    private void assertLost(VirtualTableScenario scn, boolean lost, String... cards) {
        for (String card : cards) {
            assertEquals(lost, scn.GetDSLostPile().contains(scn.GetDSCard(card)));
            assertEquals(!lost, scn.GetDSHand().contains(scn.GetDSCard(card)));
        }
    }

    @Test
    public void ASithsPlansVProtectsNonUniqueCardsFromGrimtaashWithEightCardsInHand() {
        var scn = grimtaash(withPlansOnMarketplace(), "st1", "st2", "tie1", "tie2", "rifle1", "rifle2", "barrier1", "barrier2");
        assertLost(scn, false, "st1", "st2", "tie1", "tie2", "rifle1", "rifle2");
        // Interrupts are not on the list
        assertLost(scn, true, "barrier1", "barrier2");
    }

    @Test
    public void ASithsPlansVDoesNotProtectWithNineCardsInHand() {
        var scn = grimtaash(withPlansOnMarketplace(), "st1", "st2", "tie1", "tie2", "rifle1", "rifle2", "barrier1", "barrier2", "vader");
        assertLost(scn, true, "st1", "st2", "tie1", "tie2", "rifle1", "rifle2", "barrier1", "barrier2");
        assertLost(scn, false, "vader");
    }

    @Test
    public void ASithsPlansVDoesNotProtectClones() {
        var scn = grimtaash(withPlansOnMarketplace(), "clone1", "clone2", "st1", "st2");
        assertLost(scn, true, "clone1", "clone2");
        assertLost(scn, false, "st1", "st2");
    }

    @Test
    public void GrimtaashLosesNonUniqueDuplicatesWithoutASithsPlansV() {
        var scn = GetScenario();
        scn.StartGame();
        assertLost(grimtaash(scn, "st1", "st2"), true, "st1", "st2");
    }

    @Test
    public void ASithsPlansVUsesTwoForceToDeployBattlegroundPlanetLocationOncePerTurn() {
        var scn = withPlansOnMarketplace();
        var plans = scn.GetDSCard("plans");
        var cantina = scn.GetDSCard("cantina");
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(plans, DOWNLOAD);
        scn.PassForceUseResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertTrue(canSelect(scn, cantina));
        assertTrue(canSelect(scn, scn.GetDSCard("tatooine"))); // a battleground planet system is a planet location
        assertFalse(canSelect(scn, scn.GetDSCard("echocc"))); // war room
        assertFalse(canSelect(scn, scn.GetDSCard("clouds"))); // sector
        assertFalse(canSelect(scn, scn.GetDSCard("marketplace2"))); // title already on table
        scn.DSChooseCard(cantina);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, cantina);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(plans, DOWNLOAD));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(plans, DOWNLOAD));
    }

    @Test
    public void ASithsPlansVMayNotDeployLocationWithOneForce() {
        var scn = withPlansOnMarketplace();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("plans"), DOWNLOAD));
    }
}
