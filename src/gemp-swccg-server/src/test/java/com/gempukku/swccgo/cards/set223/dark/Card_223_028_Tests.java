package com.gempukku.swccgo.cards.set223.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Your Eyes Can Deceive You */
public class Card_223_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                    put("room", "1_139"); // Yavin 4: Massassi War Room
                }},
                new HashMap<>() {{
                    put("card", "223_28"); // Your Eyes Can Deceive You
                    put("trooper", "1_194"); // Stormtrooper
                    put("snowtrooper", "3_91"); // Snowtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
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
    public void YourEyesCanDeceiveYouStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Your Eyes Can Deceive You", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YourEyesCanDeceiveYouTakesOneOfTopTwoCardsIntoHandWithC3POAtNonBattleground() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        Peek(scn, true);
        scn.DSUseCardAction(card, "Peek");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInHand(vader);
        assertFalse(scn.GetDSHand().contains(tarkin));
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void YourEyesCanDeceiveYouOffersNothingWithC3POAtBattleground() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        Peek(scn, false);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void YourEyesCanDeceiveYouProtectsForceDrainsAtBattlegroundsWhileOccupyingTwo() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var trooper = scn.GetDSCard("trooper");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToLocation(dsSite, trooper);
        assertFalse(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.gameState(), dsSite, null, VirtualTableScenario.LS, VirtualTableScenario.DS));
        scn.MoveCardsToLocation(lsSite, snowtrooper);
        assertTrue(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.gameState(), dsSite, null, VirtualTableScenario.LS, VirtualTableScenario.DS));
    }

    private void Peek(VirtualTableScenario scn, boolean atNonBattleground) {
        var room = scn.GetLSCard("room");
        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(atNonBattleground ? room : scn.GetDSStartingLocation(), scn.GetLSCard("threepio"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
    }
}
