package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Great Shot, Kid! (printed) */
public class Card_11_018o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_18o"); // ?
                    put("red5", "2_71"); // Red 5
                    put("xwing", "1_146"); // X-wing
                    put("pilot", "1_27"); // Rebel Pilot
                    put("tatooine", "1_127"); // Tatooine
                    put("lost1", "1_28"); // Rebel Trooper
                    put("lost2", "1_28"); // Rebel Trooper
                    put("lost3", "1_28"); // Rebel Trooper
                    put("lost4", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("deathstar", "2_143"); // Death Star
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GreatShotKidPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Great Shot, Kid!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side's deploy phase with the Death Star on table, 'blown away' or not, and an X-wing on top of Reserve Deck. */
    private VirtualTableScenario GetDeployPhase(boolean blownAway) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        if (blownAway) {
            scn.game().getModifiersQuerying().blownAway(scn.GetDSCard("deathstar"));
            scn.GetDSCard("deathstar").setBlownAway(true);
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("xwing"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"), scn.GetLSCard("lost3"), scn.GetLSCard("lost4"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void GreatShotKidPrintedDeploysStarshipFreeFromReserveDeckOncePerTurnWhenDeathStarBlownAway() {
        var scn = GetDeployPhase(true);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy starship from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(4, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy starship"));
    }

    @Test
    public void GreatShotKidPrintedDoesNothingBeforeDeathStarBlownAway() {
        var scn = GetDeployPhase(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void GreatShotKidPrintedIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetLSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }
}
