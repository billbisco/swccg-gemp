package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_601_178_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fivedee", "601_178");
                    put("motti", "1_164");
                    put("vader", "1_168");
                    put("destroyer", "1_302");
                    put("tatooine", "1_289");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void FiveDSixRASevenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fivedee").getBlueprint();

        assertEquals("5D6-RA-7 (Fivedesix)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PILOT);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SERVANT);
        }});
    }

    @Test
    public void FiveDSixRASevenAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var fivedee = scn.GetDSCard("fivedee");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.BoardAsPilot(destroyer, fivedee);
        assertEquals(10, scn.GetPower(destroyer));
    }

    @Test
    public void FiveDSixRASevenPowerPlusOneWhileWithYourLeader() {
        var scn = GetScenario();
        var fivedee = scn.GetDSCard("fivedee");
        var motti = scn.GetDSCard("motti");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, fivedee, trooper);
        assertEquals(2, scn.GetPower(fivedee));
        scn.MoveCardsToLocation(dsSite, motti);
        assertEquals(3, scn.GetPower(fivedee));
    }

    private VirtualTableScenario OpponentDrawsBattleDestinyOf(int destiny, boolean atScompLink) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(atScompLink ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard("fivedee"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW");
        scn.PassResponses("ABOUT_TO_DRAW");
        scn.LSPass();
        return scn;
    }

    @Test
    public void FiveDSixRASevenAtScompLinkUsesDestinyDrawnByOpponent() {
        //test1: 1-3 activates 1 Force; test2: 4-6 draws a card; test3: 0 or 7 retrieves 1 Force
        for (int destiny : new int[] { 1, 3 }) {
            var scn = OpponentDrawsBattleDestinyOf(destiny, true);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("fivedee"), "Activate 1 Force");
            scn.PassAllResponses();
            assertEquals(force + 1, scn.GetDSForcePileCount()); //test1
        }
        for (int destiny : new int[] { 4, 6 }) {
            var scn = OpponentDrawsBattleDestinyOf(destiny, true);
            int hand = scn.GetDSHandCount();
            scn.DSUseCardAction(scn.GetDSCard("fivedee"), "Draw top card");
            scn.PassAllResponses();
            assertEquals(hand + 1, scn.GetDSHandCount()); //test2
        }
        for (int destiny : new int[] { 0, 7 }) {
            var scn = OpponentDrawsBattleDestinyOf(destiny, true);
            int lost = scn.GetDSLostPileCount();
            scn.DSUseCardAction(scn.GetDSCard("fivedee"), "Retrieve 1 Force");
            scn.PassAllResponses();
            assertEquals(lost - 1, scn.GetDSLostPileCount()); //test3
        }
    }

    @Test
    public void FiveDSixRASevenDoesNothingAwayFromScompLink() {
        var scn = OpponentDrawsBattleDestinyOf(3, false);
        var fivedee = scn.GetDSCard("fivedee");
        assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardActionAvailable(fivedee));
    }
}
