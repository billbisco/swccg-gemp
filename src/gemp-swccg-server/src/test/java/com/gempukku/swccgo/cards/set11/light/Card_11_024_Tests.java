package com.gempukku.swccgo.cards.set11.light;

import static com.gempukku.swccgo.framework.Assertions.*;

import com.gempukku.swccgo.common.Zone;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_24");
                    put("arena", "11_44");
                    put("podracer", "11_47");
                }},
                new HashMap<>() {{
                    put("dud", "11_96");
                    put("trooper", "1_194");
                    put("darkrace", "11_79");
                }},
                60, 60,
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
    public void BoontaEvePodraceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Boonta Eve Podrace", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.EPIC_EVENT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void setUp(VirtualTableScenario scn) {
        var arena = scn.GetLSCard("arena");
        var card = scn.GetLSCard("card");
        var podracer = scn.GetLSCard("podracer");
        var dud = scn.GetDSCard("dud");
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, card, podracer, dud);
    }

    @Test
    public void BoontaEvePodraceDeploysOnPodraceArena() {
        var scn = GetScenario();
        var arena = scn.GetLSCard("arena");
        var card = scn.GetLSCard("card");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoiceAvailable(arena));
        assertFalse(scn.LSHasCardChoiceAvailable(dsite));
    }

    private void startRace(VirtualTableScenario scn) {
        var card = scn.GetLSCard("card");
        setUp(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(card, "Initiate a Podrace");
        scn.PassAllResponses();
        scn.LSPass();
    }

    @Test
    public void BoontaEvePodraceEachPlayerDrawsOneRaceDestinyDuringOpponentsControlPhase() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        startRace(scn);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.DSUseCardAction(card, "Draw race destiny");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(8, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.DS), scn.epsilon); //Dud Bolt's Podracer adds 1
        scn.LSUseCardAction(card, "Draw race destiny");
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseYes(); //Anakin's Podracer draws 2 instead of 1
        scn.PassAllResponses();
        assertEquals(6, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.LS), scn.epsilon);
    }

    @Test
    public void BoontaEvePodraceWinnerIsOverTwentyFourAndRetrievesSixWhileLoserLosesSix() {
        //test1: 18 is not enough; test2: 26 wins, 6 Force retrieved; test3: loser loses 6 Force; test4: race destinies to Used Pile and Podracers lost
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var dud = scn.GetDSCard("dud");
        var mq = scn.game().getModifiersQuerying();

        startRace(scn);
        for (int destiny : new int[] {6, 5, 4}) {
            var stacked = scn.GetDSDestiny(destiny);
            scn.StackCardsOn(dud, stacked);
            stacked.setRaceDestinyForPlayer(scn.DS);
        }
        assertEquals(18, mq.getHighestRaceTotal(scn.gameState(), scn.DS), scn.epsilon);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.gameState().isDuringPodrace()); //test1

        scn.SkipToDSTurn(Phase.CONTROL);
        for (int i = 0; i < 8; i++) scn.MoveCardsToTopOfDSLostPile(scn.GetTopOfDSReserveDeck());
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(card, "Draw race destiny");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(26, mq.getHighestRaceTotal(scn.gameState(), scn.DS), scn.epsilon);
        int darkLost = scn.GetDSLostPileCount();
        int lightLost = scn.GetLSLostPileCount();
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose card to put on Used Pile");
        for (int destiny : new int[] {7, 6, 5}) {
            scn.DSChooseCard(scn.GetDSDestiny(destiny));
            scn.PassAllResponses();
        }
        assertFalse(scn.gameState().isDuringPodrace());
        assertEquals(darkLost - 6 + 1, scn.GetDSLostPileCount()); //test2
        assertEquals(lightLost + 6 + 1, scn.GetLSLostPileCount()); //test3
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSDestiny(7))); //test4
        assertInZone(Zone.LOST_PILE, dud);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("podracer"));
    }
}
