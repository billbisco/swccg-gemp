package com.gempukku.swccgo.cards.set1281.dark;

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

/** Slave I, Symbol Of Fear (1281_23): the current (Legacy) card. */
public class Card_1281_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("slave", "1281_23");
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

    /** PC website card list text (2012-07-21, PC-E1): the latest version under Bill's option (b). GEMP's earlier text was no published version. */
    @Test
    public void SlaveISymbolOfFearCurrentCardIsTheLatestText() {
        assertCurrentCard("1281_23", "Slave I, Symbol Of Fear",
                "May reveal from hand to take a [Virtual Block 8] Fett from Reserve Deck; reshuffle; and deploy both simultaneously. May add 2 pilots and 2 passengers. Your [Virtual Block 8] Fetts deploy -2 aboard. Immune to attrition < 5.");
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
}
