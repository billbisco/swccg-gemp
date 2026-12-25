package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** An Inkling Of Its Destructive Potential */
public class Card_209_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "209_41"); // An Inkling Of Its Destructive Potential
                    put("epic", "209_45"); // Commence Primary Ignition
                    put("krennic", "207_20"); // Director Orson Krennic
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("deathstar", "2_143"); // Death Star
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AnInklingOfItsDestructivePotentialStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("An Inkling Of Its Destructive Potential", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AnInklingOfItsDestructivePotentialTakesSetNineEpicEventIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.SkipToDSTurn();
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("epic"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take a [Set 9] Epic Event");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("epic"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("epic"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void AnInklingOfItsDestructivePotentialFlipsSetYourCourseForAlderaanUntilEndOfTurnWithKrennicOnDeathStar() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("krennic"));
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "111_6");
        scn.gameState().addCardToZone(objective, Zone.SIDE_OF_TABLE, scn.DS, true, false, false);
        objective.setObjectiveDeploymentComplete(true);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Flip");
        scn.PassAllResponses();
        assertTrue(objective.isFlipped());
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(objective.isFlipped());
    }
}
