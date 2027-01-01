package com.gempukku.swccgo.cards.set101.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Death Star: Docking Control Room 327 */
public class Card_101_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("dodonna", "1_10"); // General Dodonna
                }},
                new HashMap<>() {{
                    put("controlRoom", "101_4");
                    put("bay", "1_285"); // Docking Bay 327
                    put("bay94", "1_291"); // Docking Bay 94
                    put("storm", "1_194"); // Stormtrooper
                    put("war", "1_287"); // Death Star: War Room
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
    public void DeathStarDockingControlRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("controlRoom").getBlueprint();
        
        assertEquals("Death Star: Docking Control Room 327", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE_INTRO_TWO_PLAYER, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DeathStarDockingControlRoomDarkSideMayDeployADockingBayFromReserveDeckIfTheyControl() {
        var scn = GetScenario();
        //test1: docking bays only
        var controlRoom = scn.GetDSCard("controlRoom");
        var bay = scn.GetDSCard("bay");
        var bay94 = scn.GetDSCard("bay94");
        var storm = scn.GetDSCard("storm");
        var war = scn.GetDSCard("war");
        scn.StartGame();
        scn.MoveLocationToTable(controlRoom);
        scn.MoveCardsToLocation(controlRoom, storm);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(bay, bay94, war);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(controlRoom);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(bay, bay94)); //test1
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(bay94);
        scn.PassAllResponses();
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bay94);
    }

    @Test
    public void DeathStarDockingControlRoomDarkSideMayNotDeployADockingBayWithoutControl() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var controlRoom = scn.GetDSCard("controlRoom");
        var bay = scn.GetDSCard("bay");
        var bay94 = scn.GetDSCard("bay94");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        scn.MoveLocationToTable(controlRoom);
        scn.MoveCardsToLocation(controlRoom, storm, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(bay, bay94);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(controlRoom));
    }

    private int GetLightSideForceDrain(String rebel) {
        var scn = GetScenario();
        var controlRoom = scn.GetDSCard("controlRoom");
        scn.StartGame();
        scn.MoveLocationToTable(controlRoom);
        scn.MoveCardsToLocation(controlRoom, scn.GetLSCard(rebel));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(controlRoom);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void DeathStarDockingControlRoomLightSideForceDrainPlusTwoWithARebelOfAbilityMoreThanTwoPresent() {
        var scn = GetScenario();
        //test1: Luke, ability 4
        //test2: General Dodonna, ability 2
        assertEquals(1 + 2, GetLightSideForceDrain("luke")); //test1
        assertEquals(1, GetLightSideForceDrain("dodonna")); //test2
    }
}
