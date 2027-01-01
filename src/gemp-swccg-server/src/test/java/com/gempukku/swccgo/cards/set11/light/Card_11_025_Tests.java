package com.gempukku.swccgo.cards.set11.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** I Did It! */
public class Card_11_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("podrace", "11_24"); // Boonta Eve Podrace
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                    put("han", "1_11"); // Han Solo
                    put("yavin", "1_135"); // Yavin 4
                    put("bottom", "1_152"); // Blaster
                    put("card", "11_25"); // I Did It!
                }},
                new HashMap<>() {{
                    put("podrace", "11_79"); // Boonta Eve Podrace
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IDidItStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I Did It!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void IDidItDeploysOnlyIfYouHaveWonAPodrace() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void IDidItPlacesYourBoontaEvePodraceOutOfPlayToRetrieveFourForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("podrace"), scn.GetDSCard("podrace"));
        for (int i = 1; i <= 6; ++i)
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
        scn.SkipToLSTurn();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "out of play");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("podrace")));
        scn.LSChooseCard(scn.GetLSCard("podrace"));
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("podrace").getZone());
        assertEquals(2, scn.GetLSLostPileCount());
    }

    private VirtualTableScenario Occupy(boolean system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        if (system) {
            scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("han"));
        }
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("bottom"), scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToLSTurn();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void IDidItPutsTheBottomCardOfYourLostPileOnYourForcePile() {
        var scn = Occupy(true);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Force Pile");
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("bottom"), scn.GetTopOfLSForcePile());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Force Pile"));
        var noSystem = Occupy(false);
        assertFalse(noSystem.LSCardActionAvailable(noSystem.GetLSCard("card"), "Force Pile"));
    }

    @Test
    public void IDidItOpponentLosesTwoForceOrTheForcePileMovesToUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.DRAW);
        int life = scn.GetDSLifeForceRemaining(), force = scn.GetDSForcePileCount();
        assertTrue(force > 0);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetMultipleChoices().size());
        scn.DSChoose("Used Pile");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(life, scn.GetDSLifeForceRemaining());
    }
}
