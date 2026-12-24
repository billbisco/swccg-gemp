package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1107_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("luck", "1107_3");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void GamblersLuckStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luck").getBlueprint();

        assertEquals("Gambler's Luck", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Dark Side's control phase; Han and Leia (power 3 each) face a Stormtrooper (power 1) and Darth Vader (power 6). */
    private void playLuck(VirtualTableScenario scn, int[] yours, int[] opponents) {
        var luck = scn.GetLSCard("luck");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(luck);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        for (int destiny : yours) {
            scn.PrepareLSDestiny(destiny);
        }
        for (int destiny : opponents) {
            scn.PrepareDSDestiny(destiny);
        }
        scn.DSPass();
        scn.LSPlayCard(luck);
        if (opponents.length == 0) {
            for (var card : new ArrayList<>(scn.GetDSReserveDeck())) {
                scn.MoveOutOfPlay((PhysicalCardImpl) card);
            }
        }
        scn.PassAllResponsesUntil("");
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void GamblersLuckWinnerMayLoseAnOpponentsCharacterWhosePrintedPowerMatchesADraw() {
        var scn = GetScenario();
        playLuck(scn, new int[]{6, 5, 3}, new int[]{1, 1, 1});
        scn.LSExpectDecision("Choose character to be lost");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        // the trooper's power 1 was drawn by the loser only; Han and Leia (power 3) are your own
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("stormtrooper"), scn.GetLSCard("han"), scn.GetLSCard("leia")));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("vader"));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luck")));
    }

    @Test
    public void GamblersLuckWinnerMayDeclineToTarget() {
        var scn = GetScenario();
        playLuck(scn, new int[]{6, 5, 3}, new int[]{1, 1, 1});
        scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
    }

    @Test
    public void GamblersLuckOpponentTargetsYourCharacterWhenTheyWin() {
        var scn = GetScenario();
        playLuck(scn, new int[]{6, 0, 0}, new int[]{3, 5, 5});
        scn.DSExpectDecision("Choose character to be lost");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetLSCard("leia")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("leia")));
    }

    @Test
    public void GamblersLuckHasNoWinnerOnATie() {
        var scn = GetScenario();
        playLuck(scn, new int[]{6, 1, 1}, new int[]{3, 3, 2});
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luck"));
    }

    @Test
    public void GamblersLuckIsWonWhenOpponentCannotDrawDestiny() {
        var scn = GetScenario();
        playLuck(scn, new int[]{6, 0, 0}, new int[0]);
        scn.LSExpectDecision("Choose character to be lost");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
    }

    @Test
    public void GamblersLuckNeedsYourGamblerAndOpponentsControlPhase() {
        var scn = GetScenario();
        var luck = scn.GetLSCard("luck");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(luck);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(luck));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(luck));
    }
}
