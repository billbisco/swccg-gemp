package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Dagobah: Training Area */
public class Card_4_088_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("test", "4_77"); // Great Warrior
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("card", "4_88"); // Dagobah: Training Area
                }},
                new HashMap<>() {{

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
    public void DagobahTrainingAreaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dagobah: Training Area", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void DagobahTrainingAreaLetsLightSideTakeJediTestIntoHandOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("test"), scn.GetLSCard("trooper"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("test"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("test"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Take"));
    }
    private VirtualTableScenario DrainHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("card"));
        return scn;
    }
    @Test
    public void DagobahTrainingAreaLetsDarkSideCancelForceDrainHereForOneForce() {
        var scn = DrainHere();
        int force = scn.GetDSForcePileCount();
        int life = scn.GetDSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(life, scn.GetDSLifeForceRemaining());
        assertFalse(scn.IsActiveForceDrain());
    }
    @Test
    public void DagobahTrainingAreaCancelMayBeDeclined() {
        var scn = DrainHere();
        assertTrue(scn.DSCardActionAvailable(scn.GetLSCard("card"), "Cancel"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }
}
