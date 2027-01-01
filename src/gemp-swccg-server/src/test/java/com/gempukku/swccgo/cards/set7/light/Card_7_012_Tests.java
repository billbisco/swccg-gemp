package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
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

public class Card_7_012_Tests {
    /** The printing under test; other printings that play the same run these tests too. */
    protected String CardId() {
        return "7_12";
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", CardId());
                    put("rogue3", "3_68");
                    put("xwing", "1_146");
                    put("onePass", "3_47");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void CommanderWedgeAntillesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wedge").getBlueprint();

        assertEquals("Commander Wedge Antilles", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    @Test
    public void CommanderWedgeAntillesAddsThreeToPowerAndTwoToManeuverOfRogue3AndDrawsBattleDestiny() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var rogue3 = scn.GetLSCard("rogue3");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, rogue3, vader);
        scn.BoardAsPilot(rogue3, wedge);
        assertEquals(6, scn.GetPower(rogue3));
        assertEquals(6, scn.GetManeuver(rogue3));
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void CommanderWedgeAntillesAddsOnlyPowerToOtherStarshipPiloted() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing);
        scn.BoardAsPilot(xwing, wedge);
        assertEquals(6, scn.GetPower(xwing));
        assertEquals(4, scn.GetManeuver(xwing));
    }

    @Test
    public void CommanderWedgeAntillesTakesOneMorePassIntoHandForTwoForce() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var onePass = scn.GetLSCard("onePass");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, wedge);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(onePass);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(wedge, "Take card");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(onePass);
        scn.PassAllResponses();
        assertInHand(onePass);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }
}
