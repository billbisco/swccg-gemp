package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("desanne", "5_96");
                    put("bay", "1_291");
                    put("lambda", "8_168");
                    put("tie", "1_304");
                    put("devastator", "1_301");
                    put("tatooine", "1_289");
                    put("trooper", "1_194");
                    put("cruiser", "1_302");
                }},
                10,
                10,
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
    public void CommanderDesanneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("desanne").getBlueprint();

        assertEquals("Commander Desanne", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.PILOT);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    @Test
    public void CommanderDesanneAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var desanne = scn.GetDSCard("desanne");
        var tatooine = scn.GetDSCard("tatooine");
        var cruiser = scn.GetDSCard("cruiser");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, cruiser);
        scn.BoardAsPassenger(cruiser, desanne);
        float power = scn.GetPower(cruiser);
        scn.MoveCardsToTopOfOwnLostPile(desanne);
        scn.BoardAsPilot(cruiser, desanne);
        assertEquals(power + 2, scn.GetPower(cruiser), scn.epsilon);
    }

    @Test
    public void CommanderDesanneTakesLambdaShuttleIntoHandOnceDuringYourControlPhase() {
        var scn = GetScenario();
        var desanne = scn.GetDSCard("desanne");
        var lambda = scn.GetDSCard("lambda");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, desanne);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(lambda, tie);
        scn.DSUseCardAction(desanne);
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(lambda);
        scn.PassAllResponses();
        assertInHand(lambda);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(desanne));
    }

    @Test
    public void CommanderDesanneMakesYourShuttlingFromSameLocationFree() {
        var scn = GetScenario();
        var desanne = scn.GetDSCard("desanne");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        scn.MoveCardsToLocation(dsSite, desanne, trooper);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(trooper, "Shuttle");
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(devastator, trooper));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void CommanderDesanneShuttlingAwayFromHimIsNotFree() {
        var scn = GetScenario();
        var desanne = scn.GetDSCard("desanne");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToLocation(lsSite, desanne);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(trooper, "Shuttle");
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(devastator, trooper));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void CommanderDesanneMakesYourLandingAndTakingOffAtSameLocationFree() {
        var scn = GetScenario();
        var desanne = scn.GetDSCard("desanne");
        var bay = scn.GetDSCard("bay");
        var tie = scn.GetDSCard("tie");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, desanne);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(tie, "Land");
        scn.DSChooseCard(bay);
        scn.PassAllResponses();
        assertAtLocation(bay, tie);
        assertEquals(force, scn.GetDSForcePileCount());
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.MOVE);
        force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(tie, "Take off");
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, tie);
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
