package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgGameMediatorAccess;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * swccg-guild/work#1223: which cards from outside the deck go under a Starting Effect, and how many. The printed text of
 * the Reflections III effects (10), their Legacy versions (15) and the 2009 ones (12) says "cards", not only shields.
 */
public class StartingEffectOtherCardsTests {
    private static final String[] LIGHT_SHIELDS = {"13_1", "13_15", "13_16", "13_22", "13_3", "13_30", "13_35", "13_37",
            "13_38", "13_4", "13_44", "13_47", "13_49", "13_50", "13_6", "13_8"};

    private String minimum, maximum, botAnswer;
    private List<String> suggested;

    /** The Light player starts with this Starting Effect and these cards outside the deck, and picks these; null: the suggestion. */
    private VirtualTableScenario game(String effect, int shields, Map<String, String> others, Map<String, String> deck, String... pick) {
        var outsideDeck = new LinkedHashMap<String, String>();
        for (int i = 0; i < shields; i++)
            outsideDeck.put("s" + i, LIGHT_SHIELDS[i]);
        outsideDeck.putAll(others);
        var light = new HashMap<>(deck);
        light.put("effect", effect);
        var outside = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return outsideDeck; }

            @Override
            public void Setup(VirtualTableScenario scn) {
                var decision = scn.LSGetDecision();
                if (decision == null || !decision.getText().contains("to stack under"))
                    return;
                minimum = scn.LSGetADParamAsList("min").getFirst();
                maximum = scn.LSGetADParamAsList("max").getFirst();
                suggested = scn.LSGetADParamAsList("preselected");
                botAnswer = SwccgGameMediatorAccess.suggestedCards(decision);
                var chosen = new ArrayList<PhysicalCardImpl>();
                if (pick != null)
                    for (String key : pick)
                        chosen.add(scn.GetLSCard(key));
                else
                    for (int i = 0; i < Integer.parseInt(maximum) && i < shields; i++)
                        chosen.add(scn.GetLSCard("s" + i));
                scn.LSChooseCards(chosen.toArray(new PhysicalCardImpl[0]));
            }
        };
        var scn = new VirtualTableScenario(light, new HashMap<>(Map.of("trooper", "1_194")), 10, 10,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                outside, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    private static int stacked(VirtualTableScenario scn) {
        return scn.gameState().getStackedCards(scn.GetLSCard("effect")).size();
    }

    @Test
    public void TheLegacyEffectTakesFifteenOfSixteenShields() {
        var scn = game("601_39", 16, Map.of(), Map.of(), (String[]) null);
        assertEquals("15", maximum);
        assertEquals(15, stacked(scn));
        assertEquals(Zone.OUTSIDE_OF_DECK, scn.GetLSCard("s15").getZone());
    }

    @Test
    public void TheEffectOf2009TakesTwelveOfThirteenAndOneLessWithJabbasPrize() {
        var scn = game("2240_78", 13, Map.of(), Map.of(), (String[]) null);
        assertEquals("12", maximum);
        assertEquals(12, stacked(scn));
        //test2: Light Side Jabba's Prize takes the place of one card
        scn = game("2240_78", 13, Map.of("prize", "1261_67"), Map.of(), (String[]) null);
        assertEquals("11", maximum);
        assertEquals(11, stacked(scn));
    }

    @Test
    public void OnlyShieldsWithinTheNumberAreStackedWithoutAQuestion() {
        var scn = game("13_5", 9, Map.of(), Map.of(), (String[]) null);
        assertNull(maximum);
        assertEquals(9, stacked(scn));
    }

    @Test
    public void OtherCardsAreOfferedWithTheShieldsChosenAlready() {
        //test1: nobody loses a card that has to stay outside the deck by pressing Done
        var scn = game("13_5", 9, Map.of("tube", "1_148", "torps", "1_158"), Map.of(), (String[]) null);
        assertEquals("0", minimum);
        assertEquals("10", maximum);
        assertEquals(9, suggested.stream().filter("true"::equals).count());
        assertEquals(9, stacked(scn));
        assertEquals(Zone.OUTSIDE_OF_DECK, scn.GetLSCard("tube").getZone());
        assertEquals(Zone.OUTSIDE_OF_DECK, scn.GetLSCard("torps").getZone());
        //test2: a bot keeps the suggestion
        assertEquals(9, botAnswer.split(",").length);
        //test3: more shields than the number: that many are suggested
        game("13_5", 12, Map.of("torps", "1_158"), Map.of(), (String[]) null);
        assertEquals(10, suggested.stream().filter("true"::equals).count());
        //test4: no shields at all: nothing has to go under it
        scn = game("13_5", 0, Map.of("torps", "1_158"), Map.of());
        assertEquals("0", minimum);
        assertNull(botAnswer);
        assertEquals(0, stacked(scn));
        assertEquals(Zone.OUTSIDE_OF_DECK, scn.GetLSCard("torps").getZone());
    }

    @Test
    public void AdvancedPreparationDeploysTorpedoesThatStartedUnderTheEffect() {
        var scn = game("13_5", 9, Map.of("torps", "1_158"), Map.of("prep", "1103_2", "xwing", "1_146"),
                "s0", "s1", "s2", "torps");
        var effect = scn.GetLSCard("effect");
        var torps = scn.GetLSCard("torps");
        var xwing = scn.GetLSCard("xwing");
        assertEquals(4, stacked(scn));
        assertEquals(effect, torps.getStackedOn());

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
        scn.MoveCardsToLSHand(scn.GetLSCard("prep"));
        scn.SkipToLSTurn(Phase.CONTROL);
        //test1: the effect itself plays only Defensive Shields
        scn.LSUseCardAction(effect, "Play a Defensive Shield");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("s0")));
        assertFalse(scn.LSHasCardChoiceAvailable(torps));
        scn.LSChooseCard(scn.GetLSCard("s0"));
        scn.PassAllResponses();
        if (scn.DS.equals(scn.GetDecidingPlayer()))
            scn.DSPass();
        //test2: Advanced Preparation (V) finds the torpedoes there
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("prep"), "Deploy cards from under Starting Effect"));
    }
}
