package com.gempukku.swccgo.cards.set223.light;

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

/** Eyes In The Dark */
public class Card_223_037_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "223_37"); // Eyes In The Dark
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("rebel", "1_28"); // Rebel Trooper
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("room", "1_139"); // Yavin 4: Massassi War Room
                }},
                new HashMap<>() {{
                    put("lom", "4_91"); // 4-LOM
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
    public void EyesInTheDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Eyes In The Dark", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void EyesInTheDarkTakesOneOfTopTwoCardsIntoHandWith4LOMAtNonBattleground() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        Peek(scn, true);
        scn.LSUseCardAction(card, "Peek");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInHand(luke);
        assertFalse(scn.GetLSHand().contains(han));
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void EyesInTheDarkOffersNothingWith4LOMAtBattleground() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        Peek(scn, false);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void EyesInTheDarkProtectsForceDrainsAtBattlegroundsWhileOccupyingTwo() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var obi = scn.GetLSCard("obi");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToLocation(dsSite, rebel);
        assertFalse(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.gameState(), dsSite, null, VirtualTableScenario.DS, VirtualTableScenario.LS));
        scn.MoveCardsToLocation(lsSite, obi);
        assertTrue(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.gameState(), dsSite, null, VirtualTableScenario.DS, VirtualTableScenario.LS));
    }

    private void Peek(VirtualTableScenario scn, boolean atNonBattleground) {
        var room = scn.GetLSCard("room");
        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(atNonBattleground ? room : scn.GetDSStartingLocation(), scn.GetDSCard("lom"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("luke"), scn.GetLSCard("han"));
    }
}
