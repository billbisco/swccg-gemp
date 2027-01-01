package com.gempukku.swccgo.cards.set14.light;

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

import static org.junit.Assert.assertEquals;

/** Officer Ellberger */
public class Card_14_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_21"); // Officer Ellberger
                    put("bravo5", "14_57"); // Bravo 5
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("starfighter", "12_181"); // Droid Starfighter
                    put("tatooine", "1_289"); // Tatooine
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OfficerEllbergerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Officer Ellberger", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.THEED_PALACE);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void OfficerEllbergerAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
        int power = scn.GetPower(scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("xwing")));
    }

    /** Attrition against Dark Side when Light Side draws 3 for battle destiny and would draw 4 for attrition. */
    private int GetAttritionAgainstDarkSide(String ship, boolean droidStarfighter) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetLSCard("bravo5"), scn.GetDSCard("destroyer"));
        if (droidStarfighter)
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("starfighter"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard(ship.equals("xwing") ? "bravo5" : "xwing"), scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        scn.PassAllResponses();
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void OfficerEllbergerAddsOneDestinyToAttritionWhilePilotingBravo5AtSameSystemAsDroidStarfighter() {
        assertEquals(3 + 4, GetAttritionAgainstDarkSide("bravo5", true));
        assertEquals(3, GetAttritionAgainstDarkSide("bravo5", false));
        assertEquals(3, GetAttritionAgainstDarkSide("xwing", true));
    }
}
