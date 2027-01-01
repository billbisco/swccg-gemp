package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1104_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("stalker", "1104_48");
                    put("probe", "1104_43");
                    put("hoth", "3_143");
                    put("ice", "3_148");
                    put("other", "213_8"); // ID9 Probe Droid: no [Hoth]
                    put("printed", "3_90"); // Probe Droid: [Hoth], not Virtual
                    put("system", "1_289");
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
    public void StalkerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stalker").getBlueprint();

        assertEquals("Stalker", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(7, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
            add(Keyword.DEATH_SQUADRON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void StalkerDeploysHothProbeDroidToRelatedSiteFromReserveDeck() {
        var scn = GetScenario();
        var stalker = scn.GetDSCard("stalker");
        var probe = scn.GetDSCard("probe");
        var hoth = scn.GetDSCard("hoth");
        var ice = scn.GetDSCard("ice");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(ice);
        scn.MoveCardsToLocation(hoth, stalker);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(probe);
        assertTrue(scn.DSCardActionAvailable(stalker, "Deploy [Hoth] Probe Droid from Reserve Deck"));
        scn.DSUseCardAction(stalker, "Deploy [Hoth] Probe Droid from Reserve Deck");
        scn.PassAllResponses();
        scn.PassCardAndForceUseResponses();
        scn.DSChooseCard(probe);
        scn.PassAllResponses();
        assertEquals(ice, probe.getAtLocation());
    }

    @Test
    public void StalkerDoesNotOfferProbeDroidSearchDuringControlPhase() {
        var scn = GetScenario();
        var stalker = scn.GetDSCard("stalker");
        var probe = scn.GetDSCard("probe");
        var hoth = scn.GetDSCard("hoth");
        var ice = scn.GetDSCard("ice");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(ice);
        scn.MoveCardsToLocation(hoth, stalker);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(probe);
        assertFalse(scn.DSCardActionAvailable(stalker, "Deploy [Hoth] Probe Droid from Reserve Deck"));
    }

    @Test
    public void StalkerDoesNotDeployProbeDroidWithoutHothIcon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("ice"));
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetDSCard("stalker"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("probe"), scn.GetDSCard("printed"), scn.GetDSCard("other"));
        scn.DSUseCardAction(scn.GetDSCard("stalker"), "Probe Droid");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("printed"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("ice"), scn.GetDSCard("printed"));
    }

    @Test
    public void StalkerPermanentPilotProvidesAbilityTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("stalker"));
        assertEquals(8, scn.GetPower(scn.GetDSCard("stalker")));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("system")));
    }

    @Test
    public void StalkerHoldsSixPilotsEightPassengersTwoVehiclesAndFourTies() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stalker").getBlueprint();
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(4, card.getStarfighterOrTIECapacity());
    }
}
