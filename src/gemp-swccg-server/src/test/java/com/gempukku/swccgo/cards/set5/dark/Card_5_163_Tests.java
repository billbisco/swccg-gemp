package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_163_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("fury", "5_29");
                    put("hut", "1_134");
                }},
                new HashMap<>() {{
                    put("beaten", "5_163");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("father", "5_118");
                    put("cantina", "1_290");
                }}
        );
    }

    @Test
    public void YouAreBeatenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("beaten").getBlueprint();

        assertEquals("You Are Beaten", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YouAreBeatenKeepsTargetFromMovingOrBattlingUntilEndOfYourNextTurn() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: costs 2 Force
        //test2: target cannot battle or move, another character still can move
        //test3: still in force on your next turn
        //test4: over after that turn
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(dsSite, vader, luke, trooper);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(beaten);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(beaten);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, beaten);

        scn.MoveCardsToTopOfOwnReserveDeck(trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(dsSite)); //test2
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(luke)); //test2
        assertTrue(scn.LSMoveAvailable(trooper)); //test2

        scn.MoveCardsToTopOfOwnReserveDeck(trooper);
        scn.SkipToDSTurn(Phase.BATTLE);
        assertFalse(scn.DSCanInitiateBattle(dsSite)); //test3

        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(dsSite)); //test4
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(luke)); //test4
    }

    @Test
    public void YouAreBeatenNeedsAWarriorWithALightsaberPresentAndTwoForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: warrior without a lightsaber
        //test2: lightsaber at another site
        //test3: 1 Force is not enough
        //test4: all present
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(dsSite, vader, luke);
        scn.MoveCardsToDSHand(beaten);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(beaten, "Prevent character")); //test1

        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardPlayAvailable(beaten, "Prevent character")); //test3

        scn.DSActivateForceCheat(1);
        scn.MoveCardsToLocation(cantina, luke);
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(scn.DSCardPlayAvailable(beaten, "Prevent character")); //test2

        scn.MoveCardsToLocation(dsSite, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(beaten, "Prevent character")); //test4
    }

    @Test
    public void YouAreBeatenTakesIAmYourFatherIntoHandForOneForce() {
        var scn = GetScenario();
        var beaten = scn.GetDSCard("beaten");
        var father = scn.GetDSCard("father");

        scn.StartGame();
        scn.MoveCardsToDSHand(beaten);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(father);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(beaten, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(father);
        scn.PassAllResponses();
        assertInHand(father);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, beaten);
    }

    @Test
    public void YouAreBeatenCancelsUncontrollableFury() {
        var scn = GetScenario();
        var fury = scn.GetLSCard("fury");
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vader);
        scn.MoveCardsToDSHand(beaten);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(beaten, "Cancel"));
        scn.AttachCardsTo(vader, fury);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(beaten, "Cancel");
        scn.DSChooseCard(fury);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, fury, beaten);
    }
}
