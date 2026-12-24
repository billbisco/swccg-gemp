package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1114_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("dominator", "1114_25");
                    put("system", "1_282");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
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
    public void DominatorStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dominator").getBlueprint();
        assertEquals("Dominator", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.STARSHIP); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DominatorMayBeRevealedFromHandToPlaceOnUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        var dominator = scn.GetDSCard("dominator");
        scn.MoveCardsToDSHand(dominator);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(dominator, "Used Pile");
        scn.PassAllResponses();
        assertEquals(dominator, scn.GetTopOfDSUsedPile());
    }

    @Test
    public void DominatorIsDestinyPlusTwoWhenDrawnForDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("dominator"));
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    @Test
    public void DominatorPermanentPilotProvidesAbilityTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("dominator"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("dominator")));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("system")));
    }

    @Test
    public void DominatorHoldsTwoPilotsFourPassengersAndTwoTies() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dominator").getBlueprint();
        assertEquals(2, card.getPilotCapacity());
        assertEquals(4, card.getPassengerCapacity());
        assertEquals(2, card.getStarfighterOrTIECapacity());
        assertEquals(0, card.getVehicleCapacity());
    }
}
