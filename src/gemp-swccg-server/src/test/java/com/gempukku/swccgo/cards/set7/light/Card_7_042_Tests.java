package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Sergeant Hollis */
public class Card_7_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sergeantHollis", "7_42");
                    put("trooper", "3_6"); // Echo Base Trooper
                    put("rebel", "1_28"); // Rebel Trooper
                    put("ambush", "7_101"); // Rebel Ambush
                    put("perimeter", "3_56"); // Defensive Perimeter
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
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
    public void SergeantHollisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sergeantHollis").getBlueprint();
        
        assertEquals("Sergeant Hollis", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ECHO_BASE_TROOPER);
        }});
    }

    private int GetBattleDestinies(String companion) {
        var scn = GetScenario();
        var sergeantHollis = scn.GetLSCard("sergeantHollis");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, sergeantHollis, scn.GetLSCard(companion), storm);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void SergeantHollisAddsOneBattleDestinyInBattleWithAnotherEchoBaseTrooper() {
        var scn = GetScenario();
        assertEquals(1, GetBattleDestinies("trooper"));
        assertEquals(0, GetBattleDestinies("rebel"));
    }

    @Test
    public void SergeantHollisPowerMinusOneWhenNotOnHoth() {
        var scn = GetScenario();
        var sergeantHollis = scn.GetLSCard("sergeantHollis");
        var perimeter = scn.GetLSCard("perimeter");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, sergeantHollis);
        assertEquals(2, scn.GetPower(sergeantHollis));
        scn.MoveCardsToLocation(dstart, sergeantHollis);
        assertEquals(2 - 1, scn.GetPower(sergeantHollis));
    }

    @Test
    public void SergeantHollisTakesRebelAmbushIntoHandOnceDuringEachOfYourControlPhases() {
        var scn = GetScenario();
        var sergeantHollis = scn.GetLSCard("sergeantHollis");
        var ambush = scn.GetLSCard("ambush");
        var luke = scn.GetLSCard("luke");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, sergeantHollis);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(ambush, luke);
        scn.LSUseCardAction(sergeantHollis);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(ambush);
        scn.PassAllResponses();
        assertInHand(ambush);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(sergeantHollis));
    }
}
