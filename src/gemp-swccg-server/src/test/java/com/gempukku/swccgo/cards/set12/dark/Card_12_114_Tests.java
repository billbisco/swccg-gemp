package com.gempukku.swccgo.cards.set12.dark;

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
import static org.junit.Assert.assertTrue;

public class Card_12_114_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("landspeeder", "1_149");
                }},
                new HashMap<>() {{
                    put("p59", "12_114");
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
    public void P59StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("p59").getBlueprint();

        assertEquals("P-59", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.DROID);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DESTROYER);
        }});
    }

    private VirtualTableScenario FiresAtLuke(int destiny) {
        var scn = GetScenario();
        var p59 = scn.GetDSCard("p59");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), p59, luke, scn.GetLSCard("landspeeder"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(p59);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, scn.GetLSCard("landspeeder")));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void P59TwinCannonsHitAndMakeOpponentLoseTwoForce() {
        //test1: destiny 4 + 1 > 4; test2: opponent loses 2 Force
        var scn = FiresAtLuke(4);
        var luke = scn.GetLSCard("luke");
        assertTrue(luke.isHit()); //test1
        int lost = scn.GetLSLostPileCount();
        scn.LSExpectDecision("Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test2
        assertFalse(scn.LSDecisionAvailable("Force to lose")); //test2
    }

    @Test
    public void P59TwinCannonsMissIfDestinyPlusOneDoesNotExceedDefenseValue() {
        var scn = FiresAtLuke(3);
        var luke = scn.GetLSCard("luke");
        assertFalse(luke.isHit());
        assertFalse(scn.LSDecisionAvailable("Force to lose"));
    }

    @Test
    public void P59DrawsOneBattleDestinyIfUnableToOtherwise() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var p59 = scn.GetDSCard("p59");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, p59, rebel);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    private boolean IsUnaffectedByAttritionOf(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("p59"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(destiny);
        scn.SkipToDamageSegment(true);
        return scn.DSDecisionAvailable("(if desired)");
    }

    @Test
    public void P59IsImmuneToAttritionLessThanFour() {
        //test1: attrition of 3; test2: attrition of 4
        assertTrue(IsUnaffectedByAttritionOf(3)); //test1
        assertFalse(IsUnaffectedByAttritionOf(4)); //test2
    }
}
