package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_262_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("sense", "1_109");
                    put("gold5", "1_142");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("srf", "7_262");
                    put("srf2", "7_262");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("bomber", "4_173");
                    put("black3", "1_300");
                    put("destroyer", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ShortRangeFightersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("srf").getBlueprint();

        assertEquals("Short Range Fighters", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Target(VirtualTableScenario scn, PhysicalCardImpl starfighter, int destiny) {
        var srf = scn.GetDSCard("srf");
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(srf, "Target");
        scn.DSChooseCard(starfighter);
        scn.PassAllResponses();
    }

    private void StartWithThreeTies(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        var srf = scn.GetDSCard("srf");
        var srf2 = scn.GetDSCard("srf2");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        var bomber = scn.GetDSCard("bomber");
        var black3 = scn.GetDSCard("black3");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tie1, tie2, tie3, bomber, black3, destroyer, xwing);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.MoveCardsToDSHand(srf, srf2);
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void ShortRangeFightersRetrievesForceForEachCopyWhenDestinyIsLess() {
        var scn = GetScenario();
        //test1: any non-unique starfighter, not a unique one or a capital starship
        //test2: three copies on table, destiny 2: three Force retrieved
        var xwing = scn.GetLSCard("xwing");
        var srf = scn.GetDSCard("srf");
        var tie1 = scn.GetDSCard("tie1");
        var bomber = scn.GetDSCard("bomber");
        var black3 = scn.GetDSCard("black3");
        var destroyer = scn.GetDSCard("destroyer");

        StartWithThreeTies(scn);
        int lost = scn.GetDSLostPileCount();
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(srf, "Target");
        assertTrue(scn.DSHasCardChoicesAvailable(tie1, bomber, xwing)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(black3, destroyer));
        scn.DSChooseCard(tie1);
        scn.PassAllResponses();
        assertEquals(lost - 3, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void ShortRangeFightersRetrievesNothingWhenDestinyEqualsNumberOfCopies() {
        var scn = GetScenario();
        var tie1 = scn.GetDSCard("tie1");

        StartWithThreeTies(scn);
        int lost = scn.GetDSLostPileCount();
        Target(scn, tie1, 3);
        assertEquals(lost, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void ShortRangeFightersDoesNotCountOpponentsCopies() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");

        StartWithThreeTies(scn);
        int lost = scn.GetDSLostPileCount();
        Target(scn, xwing, 0);
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void ShortRangeFightersTargetsStarfighterOnlyOncePerGame() {
        var scn = GetScenario();
        //test1: the other function may still be played
        var srf2 = scn.GetDSCard("srf2");
        var tie1 = scn.GetDSCard("tie1");

        StartWithThreeTies(scn);
        Target(scn, tie1, 2);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(srf2, "Take card into hand")); //test1
        assertFalse(scn.DSCardPlayAvailable(srf2, "Target"));
    }

    @Test
    public void ShortRangeFightersTakesNonUniqueStarfighterIntoHandFromReserveDeck() {
        var scn = GetScenario();
        //test1: the bomber and the three TIE fighters, not the unique starfighter or the capital starship
        var srf = scn.GetDSCard("srf");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        var bomber = scn.GetDSCard("bomber");
        var black3 = scn.GetDSCard("black3");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToDSHand(srf);
        scn.MoveCardsToBottomOfDSReserveDeck(bomber, black3, destroyer, tie1, tie2, tie3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(srf, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(4, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(bomber);
        scn.PassAllResponses();
        assertInHand(bomber);
        assertInZone(Zone.TOP_OF_USED_PILE, srf);
    }

    @Test
    public void ShortRangeFightersIsImmuneToSenseOnlyWhenRetrievingForce() {
        var scn = GetScenario();
        //test1: retrieving Force
        //test2: taking a starfighter into hand
        var sense = scn.GetLSCard("sense");
        var gold5 = scn.GetLSCard("gold5");
        var luke = scn.GetLSCard("luke");
        var srf = scn.GetDSCard("srf");
        var srf2 = scn.GetDSCard("srf2");
        var tie1 = scn.GetDSCard("tie1");

        StartWithThreeTies(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), gold5);
        scn.BoardAsPilot(gold5, luke);
        scn.MoveCardsToLSHand(sense);
        scn.LSActivateForceCheat(2);
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(srf, "Target");
        scn.DSChooseCard(tie1);
        scn.LSExpectDecision("optional response");
        assertFalse(scn.LSCardPlayAvailable(sense)); //test1
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(srf2, "Take card into hand");
        assertTrue(scn.LSCardPlayAvailable(sense)); //test2
    }
}
