package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_69");
                    put("bunker", "8_70");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                15, 15,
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
    public void BackDoorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("card"), Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("card"), Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.ENDOR);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BackDoorLetsLightSideMoveFromHereToBunkerAndBackInOwnMovePhase() {
        var scn = GetScenario();
        //test1: from here to Bunker
        //test2: from Bunker to here, on the next turn
        var door = scn.GetLSCard("card");
        var bunker = scn.GetLSCard("bunker");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(door);
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(door, han);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(door));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(door, "Move from here to Bunker");
        scn.LSChooseCard(door);
        scn.LSChooseCard(bunker);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertAtLocation(bunker, han); //test1
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(door, "Move from Bunker to here");
        scn.LSChooseCard(bunker);
        scn.LSChooseCard(door);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertAtLocation(door, han); //test2
    }

    @Test
    public void BackDoorLetsDarkSideMoveOnlyWhileControllingBackDoor() {
        var scn = GetScenario();
        //test1: Vader in the Bunker, nobody at Back Door: no control, no move
        //test2: with a trooper controlling Back Door both directions are offered
        //test3: Light Side presence at Back Door takes the option away
        var door = scn.GetLSCard("card");
        var bunker = scn.GetLSCard("bunker");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(door);
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, vader);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(door)); //test1
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(door, trooper);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(door, "Move from here to Bunker")); //test2
        scn.DSUseCardAction(door, "Move from Bunker to here");
        scn.DSChooseCard(bunker);
        scn.DSChooseCard(door);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertAtLocation(door, vader);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(door, han);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(door)); //test3
    }
}
