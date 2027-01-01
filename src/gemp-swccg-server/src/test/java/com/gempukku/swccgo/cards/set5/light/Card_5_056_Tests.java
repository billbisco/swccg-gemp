package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Keep Your Eyes Open */
public class Card_5_056_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_56"); // Keep Your Eyes Open
                    put("han", "1_11"); // Han Solo
                    put("chewie", "10_3"); // Chewbacca, Protector
                    put("leia", "1_17"); // Leia Organa
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KeepYourEyesOpenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Keep Your Eyes Open", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Dark Side initiates a battle at Chasm Walkway, next to Upper Plaza Corridor, against Han, Leia and Chewbacca. */
    private VirtualTableScenario GetBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("Battle just initiated"));
        return scn;
    }
    @Test
    public void KeepYourEyesOpenMovesAnyOfYourCharactersAwayAtNormalUseOfTheForce() {
        var scn = GetBattle();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "away");
        for (String name : new String[] {"han", "leia"}) {
            PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard(name)));
            scn.LSChooseCard(scn.GetLSCard(name));
            if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("plaza"))) scn.LSChooseCard(scn.GetLSCard("plaza"));
        }
        scn.PassAllResponses();
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("chewie"))) scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("plaza"), scn.GetLSCard("han"), scn.GetLSCard("leia"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void KeepYourEyesOpenMayNotMoveCardsAwayWithOnlyOneSmugglerInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions() || scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"), "away"));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
    @Test
    public void KeepYourEyesOpenGlancesAtEitherPlayersLostPileAndReplacesItUnshuffled() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToLSTurn(Phase.CONTROL);
        var before = new ArrayList<>(scn.GetDSLostPile());
        scn.LSPlayCard(scn.GetLSCard("card"), "Lost Pile");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetTopOfLSLostPile(), scn.GetTopOfDSLostPile()));
        scn.LSChooseCard(scn.GetTopOfDSLostPile());
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetCardChoiceCount());
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(before, new ArrayList<>(scn.GetDSLostPile()));
    }
}
