package com.gempukku.swccgo.cards.set2281.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Slave I, Symbol Of Fear: original version of 1281_23 (Virtual Block 8.1 release sheet (2012-05-11)). Anything Goes only. */
public class Card_2281_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("slave", "2281_23");
                    put("boba", "1281_3");
                    put("oldBoba", "5_91");
                    put("dantooine", "1_282");
                }},
                40, 40,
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
    public void SlaveISymbolOfFearStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("slave").getBlueprint();

        assertEquals("Slave I, Symbol Of Fear", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_8);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private int forceSpentAboard(VirtualTableScenario scn, PhysicalCardImpl pilot) {
        var slave = scn.GetDSCard("slave");
        var dantooine = scn.GetDSCard("dantooine");
        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, slave);
        scn.MoveCardsToDSHand(pilot);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(slave);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(slave, pilot));
        return force - scn.GetDSForcePileCount();
    }


    @Test
    public void SlaveISymbolOfFearLetsAVirtualBlock8FettDeployAboardForTwoLess() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        assertEquals(2, forceSpentAboard(scn, boba)); //4 printed
    }

    @Test
    public void SlaveISymbolOfFearDoesNotReduceAnotherFettsDeployCost() {
        var scn = GetScenario();
        var oldBoba = scn.GetDSCard("oldBoba");
        assertEquals(5, forceSpentAboard(scn, oldBoba));
    }

    @Test
    public void SlaveISymbolOfFearIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var slave = scn.GetDSCard("slave");
        var boba = scn.GetDSCard("boba");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, slave);
        scn.BoardAsPilot(slave, boba);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), slave), scn.epsilon);
        assertEquals(2, slave.getBlueprint().getPilotCapacity());
        assertEquals(2, slave.getBlueprint().getPassengerCapacity());
    }

    @Test
    public void SlaveISymbolOfFearIsRevealedFromHandToDeployWithAVirtualBlock8Fett() {
        var scn = GetScenario();
        var slave = scn.GetDSCard("slave");
        var boba = scn.GetDSCard("boba");
        var oldBoba = scn.GetDSCard("oldBoba");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToDSHand(slave);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(boba, oldBoba);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(slave, "Reveal to deploy with a Fett");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //not the Cloud City Boba Fett
        scn.DSChooseCard(boba);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(slave, boba));
        assertEquals(force - 6, scn.GetDSForcePileCount()); //4 for Slave I, 4-2 for Boba Fett
    }

    @Test
    public void SlaveISymbolOfFearVersionIdentityAndText() {
        assertVersion("2281_23", "1281_23", "Slave I, Symbol Of Fear",
                "May reveal from hand to ▲ a [Virtual Block 8] Fett and deploy both simultaneously. May add 2 pilots and 2 passengers. Any [Virtual Block 8] Fett deploys -2 aboard. Immune to attrition < 5.",
                "", java.time.LocalDate.of(2012, 5, 11), java.time.LocalDate.of(2012, 7, 21));
        assertSameCard("2281_23", "1281_23");
    }

    static float fettCostAboard(String slaveId, String fettId) {
        var scn = new com.gempukku.swccgo.framework.VirtualTableScenario(
                new java.util.HashMap<>(),
                new java.util.HashMap<>() {{
                    put("slave", slaveId);
                    put("boba", fettId);
                    put("system", "1_289");
                }},
                20, 20,
                com.gempukku.swccgo.framework.StartingSetup.DefaultLSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields,
                com.gempukku.swccgo.framework.VirtualTableScenario.Open);
        var slave = scn.GetDSCard("slave");
        var boba = scn.GetDSCard("boba");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), slave);
        scn.MoveCardsToDSHand(boba);
        return scn.game().getModifiersQuerying().getDeployCost(scn.game().getGameState(), boba, boba, slave, false, null, false, 0, null, false);
    }

    private static final String CLOUD_CITY_BOBA = "5_91";    // Boba Fett (Cloud City): a Fett without the [Virtual Block 8] icon
    private static final String PREPARED_HUNTER = "601_2";   // Boba Fett, Prepared Hunter: a [Virtual Block 8] Fett

    /** Release-sheet slip (batch B20): "Any [Virtual Block 8] Fett deploys -2 aboard" — a Fett without the icon pays full cost. */
    @Test
    public void SlaveISymbolOfFearOriginalOnlyVirtualBlock8FettsDeployMinus2Aboard() {
        float printed = new com.gempukku.swccgo.game.SwccgCardBlueprintLibrary().getSwccgoCardBlueprint(PREPARED_HUNTER).getDeployCost();
        org.junit.Assert.assertEquals(printed - 2, fettCostAboard("2281_23", PREPARED_HUNTER), 0.01f);
        org.junit.Assert.assertEquals(fettCostAboard("1281_23", CLOUD_CITY_BOBA), fettCostAboard("2281_23", CLOUD_CITY_BOBA), 0.01f);
        org.junit.Assert.assertEquals(fettCostAboard("1281_23", PREPARED_HUNTER), fettCostAboard("2281_23", PREPARED_HUNTER), 0.01f);
    }
}
