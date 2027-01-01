package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("escape", "5_57");
                    put("tube", "1_148");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("tube2", "1_148");
                    put("gallery", "5_80");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void LiftTubeEscapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("escape").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side starts a battle at the Chasm Walkway against Luke, a Lift Tube and Leia aboard it, with another Cloud City site adjacent. */
    private void DSStartsBattleAtChasmWalkway(VirtualTableScenario scn) {
        var escape = scn.GetLSCard("escape");
        var tube = scn.GetLSCard("tube");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var gallery = scn.GetLSCard("gallery");
        var vader = scn.GetDSCard("vader");
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(gallery);
        assertTrue(scn.IsAdjacentTo(chasm, gallery));
        scn.MoveCardsToLocation(chasm, vader, luke, tube);
        scn.BoardAsPassenger(tube, leia);
        scn.MoveCardsToLSHand(escape);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(chasm, "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void LiftTubeEscapeMovesLiftTubeAwayAsAReactFromBattleOpponentJustInitiated() {
        var scn = GetScenario();
        //test1: Leia aboard escapes with it; Luke stays
        var escape = scn.GetLSCard("escape");
        var tube = scn.GetLSCard("tube");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var gallery = scn.GetLSCard("gallery");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        DSStartsBattleAtChasmWalkway(scn);
        scn.LSPlayCard(escape, "Move Lift Tube away");
        scn.LSChooseCard(tube);
        scn.PassAllResponsesUntil("before regular move");
        scn.LSPass();
        scn.PassAllResponsesUntil("after regular move");
        scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(gallery, tube);
        assertTrue(scn.IsAboard(tube, leia));
        assertAtLocation(chasm, luke); //test1
        assertInZone(Zone.USED_PILE, escape);
    }

    @Test
    public void LiftTubeEscapeCannotMoveLiftTubeAwayFromBattleYouInitiate() {
        var scn = GetScenario();
        var escape = scn.GetLSCard("escape");
        var tube = scn.GetLSCard("tube");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var gallery = scn.GetLSCard("gallery");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(gallery);
        scn.MoveCardsToLocation(chasm, vader, luke, tube);
        scn.BoardAsPassenger(tube, leia);
        scn.MoveCardsToLSHand(escape);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(chasm, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("ptional responses");
        assertFalse(scn.LSCardPlayAvailable(escape, "Move Lift Tube away"));
    }

    @Test
    public void LiftTubeEscapePlacesYourUnoccupiedLiftTubeInUsedPile() {
        var scn = GetScenario();
        //test1: not the one Leia is aboard
        var escape = scn.GetLSCard("escape");
        var tube = scn.GetLSCard("tube");
        var leia = scn.GetLSCard("leia");
        var tube2 = scn.GetLSCard("tube2");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, tube, tube2);
        scn.BoardAsPassenger(tube2, leia);
        scn.MoveCardsToLSHand(escape);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(escape, "unoccupied");
        assertTrue(scn.LSHasCardChoiceAvailable(tube));
        assertFalse(scn.LSHasCardChoiceAvailable(tube2)); //test1
        scn.LSChooseCard(tube);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, tube, escape);
        assertAtLocation(chasm, tube2);
    }

    @Test
    public void LiftTubeEscapeTakesLiftTubeIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var escape = scn.GetLSCard("escape");
        var tube = scn.GetLSCard("tube");
        var tube2 = scn.GetLSCard("tube2");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, tube2);
        scn.MoveCardsToLSHand(escape);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(tube);
        scn.LSPlayCard(escape, "into hand");
        scn.PassAllResponsesUntil("");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(tube);
        scn.PassAllResponses();
        assertInHand(tube);
        assertInZone(Zone.USED_PILE, escape);
    }
}
