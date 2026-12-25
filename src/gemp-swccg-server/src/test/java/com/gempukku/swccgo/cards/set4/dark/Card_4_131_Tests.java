package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

/** Shot In The Dark */
public class Card_4_131_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "4_131"); // Shot In The Dark
                    put("mynock", "4_110"); // Mynock
                    put("trooper", "3_91"); // Snowtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ShotInTheDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Shot In The Dark", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ShotInTheDarkLosesOneForceToDrawTopCardOncePerTurn() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(trooper);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(card, "Draw top card");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();
        assertInHand(trooper);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void ShotInTheDarkMayDeployDrawnSpaceCreatureForFree() {
        var scn = GetScenario();
        var mynock = scn.GetDSCard("mynock");
        var dsSite = scn.GetDSStartingLocation();

        DrawMynock(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseYes();
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, mynock);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ShotInTheDarkKeepsDrawnSpaceCreatureInHandWhenDeclined() {
        var scn = GetScenario();
        var mynock = scn.GetDSCard("mynock");

        DrawMynock(scn);
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInHand(mynock);
    }

    private void DrawMynock(VirtualTableScenario scn) {
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("mynock"));
        scn.DSUseCardAction(card, "Draw top card");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();
    }
}
