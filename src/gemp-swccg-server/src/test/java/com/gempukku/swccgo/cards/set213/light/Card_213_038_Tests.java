package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_213_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_38");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("xwing", "1_146");
                    put("biggs", "1_4");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("roll", "1_270");
                    put("star", "1_301");
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_127"),
                StartingSetup.DSStartingLocation("1_291"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void L337ElthreeThreesevenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("L3-37 (Elthree-Threeseven)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.L3_37);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.CUSTOM_PILOT_DROID);
        }});
    }

    @Test
    public void L337AddsToFreighterSheIsAboardOrStackedOn() {
        for (String where : new String[]{"aboard", "stacked"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("falcon"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
            int power = scn.GetPower(scn.GetLSCard("falcon"));
            int maneuver = scn.GetManeuver(scn.GetLSCard("falcon"));
            float hyperspeed = scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetLSCard("falcon"));
            if (where.equals("aboard"))
                scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
            else
                scn.StackCardsOn(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
            assertEquals(power + 1, scn.GetPower(scn.GetLSCard("falcon")));
            assertEquals(maneuver + 1, scn.GetManeuver(scn.GetLSCard("falcon")));
            assertEquals(hyperspeed + 1, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetLSCard("falcon")), scn.epsilon);
        }
    }

    @Test
    public void L337DoesNotChangeFreightersImmunityToAttrition() {
        for (String where : new String[]{"aboard", "stacked"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("falcon"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
            if (where.equals("aboard"))
                scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
            else
                scn.StackCardsOn(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
            assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("falcon")), scn.epsilon);
        }
    }

    @Test
    public void L337DoesNotAddToStarshipThatIsNotFreighter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing"));
        int maneuver = scn.GetManeuver(scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(maneuver, scn.GetManeuver(scn.GetLSCard("xwing")));
    }

    @Test
    public void L337IsStackedOnFreighterWhenForfeited() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("falcon"), scn.GetDSCard("star"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetStackedCards(scn.GetLSCard("falcon")).contains(scn.GetLSCard("card")));
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void L337MayBeLostToCancelInterruptTargetingFreighterSheIsAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("falcon"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("roll"));
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("roll"));
    }

    @Test
    public void L337MayBeLostToCancelInterruptTargetingFreighterSheIsStackedOn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("falcon"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.StackCardsOn(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("roll"));
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("roll"));
    }
}
