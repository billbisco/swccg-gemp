package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.Icon;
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

/** Anakin's Podracer */
public class Card_11_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("race", "11_24"); // Boonta Eve Podrace
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("didit", "11_25"); // I Did It!
                    put("card", "11_47"); // Anakin's Podracer
                }},
                new HashMap<>() {{
                    put("dud", "11_96"); // Dud Bolt's Podracer
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AnakinsPodracerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Anakin's Podracer", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.PODRACER);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** The Podrace starts in Dark Side's control phase, when both players draw; Dark Side is ahead with 5 + 1 if asked. */
    private VirtualTableScenario Race(boolean behind) {
        var scn = GetScenario();
        scn.StartGame();
        var arena = scn.GetLSCard("arena");
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, scn.GetLSCard("race"), scn.GetLSCard("card"), scn.GetDSCard("dud"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetLSCard("race"), "Initiate a Podrace");
        scn.PassAllResponses();
        if (behind) {
            var five = scn.GetDSDestiny(5);
            scn.StackCardsOn(scn.GetDSCard("dud"), five);
            five.setRaceDestinyForPlayer(scn.DS);
            scn.SkipToLSTurn(Phase.DRAW);
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSPass();
        }
        return scn;
    }

    private float Total(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.LS);
    }

    @Test
    public void AnakinsPodracerDeploysOnPodraceArena() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("arena"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("arena"), scn.GetLSCard("card"));
    }

    @Test
    public void AnakinsPodracerDrawsTwoRaceDestinies() {
        var scn = Race(false);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("race"), "Draw race destiny");
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(3 + 3, Total(scn), VirtualTableScenario.epsilon);
    }

    @Test
    public void AnakinsPodracerDrawsThreeAndChoosesTwoAfterBeingBehindInItsDrawPhase() {
        var scn = Race(true);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("race"), "Draw race destiny");
        scn.PassAllResponsesUntil("Choose 2 destiny");
        assertEquals(3, scn.GetCurrentDecision().getDecisionParameters().get("cardId").length);
        // The 4 and the 3, drawn before the 1
        scn.LSDecided("temp0,temp1");
        for (int i = 0; i < 2; ++i) {
            scn.PassAllResponses();
            scn.LSChooseYes();
        }
        scn.PassAllResponses();
        assertEquals(4 + 3, Total(scn), VirtualTableScenario.epsilon);
        assertEquals(2, scn.GetLSCard("card").getCardsStacked().size());
    }

    @Test
    public void AnakinsPodracerTakesIDidItIntoHandOncePerGame() {
        var scn = Race(false);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("didit"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("didit"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("didit"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Take card into hand"));
    }
}
