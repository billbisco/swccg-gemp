package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

/** DS-61-4 */
public class Card_2_088o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "2_88o");
                    put("black4", "2_151");
                    put("tie", "1_304");
                    put("scout", "3_156");
                    put("yavin", "1_296");
                    put("pilot", "1_257");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void DS614PrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("DS-61-4", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    @Test
    public void DS614PrintedAddsThreeToPowerOfStarshipHePilotsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(1 + 3, scn.GetPower(scn.GetDSCard("tie")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("scout")));
    }

    /** Dark Side's battle destiny draws when DS-61-4 pilots Black 4 or another TIE alone against an X-wing. */
    private int GetDraws(boolean onBlackFour) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), onBlackFour ? scn.GetDSCard("black4") : scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(onBlackFour ? scn.GetDSCard("black4") : scn.GetDSCard("tie"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("yavin"));
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void DS614PrintedDrawsOneBattleDestinyOnBlackFourIfNotAbleToOtherwise() {
        assertEquals(1, GetDraws(true));
        assertEquals(0, GetDraws(false));
    }

    @Test
    public void DS614PrintedTakesLonePilotIntoHandForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("pilot"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("pilot"), scn.GetDSCard("vader"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("pilot"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("pilot"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
