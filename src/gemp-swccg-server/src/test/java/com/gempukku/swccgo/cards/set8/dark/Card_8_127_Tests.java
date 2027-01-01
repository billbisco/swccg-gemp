package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_127_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("dense", "8_72");
                    put("great", "8_74");
                    put("alter", "1_71");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("rumors", "8_127");
                    put("endor", "8_157");
                    put("dark", "8_161");
                    put("clearing", "8_164");
                    put("tatooine", "1_289");
                    put("isd1", "1_302");
                    put("isd2", "1_302");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("pack", "1_219");
                }},
                20, 20,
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
    public void OminousRumorsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rumors").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void OminousRumorsDeploysOnEndorSystemForTwoForce() {
        var scn = GetScenario();
        //test1: the opponent only occupying an Endor site together with Dark Side does not matter
        var luke = scn.GetLSCard("luke");
        var rumors = scn.GetDSCard("rumors");
        var endor = scn.GetDSCard("endor");
        var dark = scn.GetDSCard("dark");
        var tatooine = scn.GetDSCard("tatooine");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(dark, luke, trooper1);
        scn.MoveCardsToDSHand(rumors);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rumors);
        assertFalse(scn.DSHasCardChoiceAvailable(tatooine));
        scn.DSChooseCard(endor);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(endor, rumors));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void OminousRumorsCannotDeployIfOpponentControlsAnEndorSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rumors = scn.GetDSCard("rumors");
        var endor = scn.GetDSCard("endor");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, luke);
        scn.MoveCardsToDSHand(rumors);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSExpectDecision("Choose Deploy action");
        assertFalse(scn.DSDeployAvailable(rumors));
    }

    /** The Effect on Endor; Dark Side has a Star Destroyer at Tatooine and at Yavin 4 and is in the control phase. */
    private void DSControlsSystems(VirtualTableScenario scn) {
        var yavin = scn.GetLSCard("yavin");
        var rumors = scn.GetDSCard("rumors");
        var endor = scn.GetDSCard("endor");
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var tatooine = scn.GetDSCard("tatooine");
        var isd1 = scn.GetDSCard("isd1");
        var isd2 = scn.GetDSCard("isd2");
        scn.MoveLocationToTable(endor);
        scn.AttachCardsTo(endor, rumors);
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(clearing);
        scn.MoveCardsToLocation(tatooine, isd1);
        scn.MoveCardsToLocation(yavin, isd2);
    }

    /** Dark Side drains at the system, adding 2 or not, and the drain comes to this total. */
    private void DSDrains(VirtualTableScenario scn, PhysicalCardImpl system, boolean add, int total) {
        var rumors = scn.GetDSCard("rumors");
        scn.DSForceDrainAt(system);
        scn.LSPass();
        scn.DSExpectDecision("ptional responses");
        if (add)
        scn.DSUseCardAction(rumors, "Add 2");
        else
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(total, scn.GetForceDrainTotal());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
    }

    @Test
    public void OminousRumorsAddsTwoToForceDrainAtOneOtherBattlegroundSystemPerEndorSiteOccupied() {
        var scn = GetScenario();
        //test1: with one Endor site occupied, Tatooine gets 1 + 2
        //test2: then not available at Yavin 4
        var yavin = scn.GetLSCard("yavin");
        var rumors = scn.GetDSCard("rumors");
        var dark = scn.GetDSCard("dark");
        var tatooine = scn.GetDSCard("tatooine");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        DSControlsSystems(scn);
        scn.MoveCardsToLocation(dark, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        DSDrains(scn, tatooine, true, 3); //test1
        scn.DSForceDrainAt(yavin);
        scn.LSPass();
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardActionAvailable(rumors)); //test2
    }

    @Test
    public void OminousRumorsAddsTwoAtTwoSystemsWithTwoEndorSitesOccupied() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var tatooine = scn.GetDSCard("tatooine");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        DSControlsSystems(scn);
        scn.MoveCardsToLocation(dark, trooper1);
        scn.MoveCardsToLocation(clearing, trooper2);
        scn.SkipToPhase(Phase.CONTROL);
        DSDrains(scn, tatooine, true, 3);
        DSDrains(scn, yavin, true, 4);
    }

    @Test
    public void OminousRumorsMayBeSavedForAnotherSystem() {
        var scn = GetScenario();
        //test1: declined at Tatooine, used at Yavin 4
        var yavin = scn.GetLSCard("yavin");
        var dark = scn.GetDSCard("dark");
        var tatooine = scn.GetDSCard("tatooine");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        DSControlsSystems(scn);
        scn.MoveCardsToLocation(dark, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        DSDrains(scn, tatooine, false, 1);
        DSDrains(scn, yavin, true, 4); //test1
    }

    @Test
    public void OminousRumorsAddsNothingWithoutAnEndorSiteOccupied() {
        var scn = GetScenario();
        var rumors = scn.GetDSCard("rumors");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        DSControlsSystems(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(tatooine);
        scn.LSPass();
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardActionAvailable(rumors));
    }

    @Test
    public void OminousRumorsAddsNothingAtEndorSystemItself() {
        var scn = GetScenario();
        var rumors = scn.GetDSCard("rumors");
        var endor = scn.GetDSCard("endor");
        var dark = scn.GetDSCard("dark");
        var isd1 = scn.GetDSCard("isd1");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.AttachCardsTo(endor, rumors);
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(endor, isd1);
        scn.MoveCardsToLocation(dark, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(endor);
        scn.LSPass();
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardActionAvailable(rumors));
    }

    @Test
    public void OminousRumorsIsCanceledIfOpponentControlsThreeEndorSites() {
        var scn = GetScenario();
        //test1: not with two
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var rumors = scn.GetDSCard("rumors");
        var endor = scn.GetDSCard("endor");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.AttachCardsTo(endor, rumors);
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(great);
        scn.MoveCardsToLocation(dark, luke);
        scn.MoveCardsToLocation(dense, leia);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(endor, rumors)); //test1
        scn.MoveCardsToLocation(great, han);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, rumors);
    }

    @Test
    public void OminousRumorsIsImmuneToAlter() {
        var scn = GetScenario();
        //test1: Jawa Pack may be targeted, this may not
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetLSCard("alter");
        var rumors = scn.GetDSCard("rumors");
        var endor = scn.GetDSCard("endor");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(endor);
        scn.AttachCardsTo(endor, rumors);
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLocation(chasm, luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        assertTrue(scn.LSHasCardChoiceAvailable(pack)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(rumors));
    }
}
