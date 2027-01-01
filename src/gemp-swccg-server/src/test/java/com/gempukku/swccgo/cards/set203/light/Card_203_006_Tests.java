package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_203_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kanan", "203_6");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("speeder", "3_67");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("imperial", "1_194");
                    put("alien", "6_126");
                    put("xizor", "10_45");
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
    public void KananJarrusStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kanan").getBlueprint();

        assertEquals("Kanan Jarrus", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_3);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PADAWAN);
        }});
    }

    @Test
    public void KananJarrusAddsOneToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var kanan = scn.GetLSCard("kanan");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder);
        scn.BoardAsPilot(speeder, kanan);
        assertEquals(4, scn.GetPower(speeder));
    }

    @Test
    public void KananJarrusCancelsImmunityToAttritionHereWhilePresentWithAnImperialOrTwoRebels() {
        var scn = GetScenario();
        var kanan = scn.GetLSCard("kanan");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var imperial = scn.GetDSCard("imperial");
        var xizor = scn.GetDSCard("xizor");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, xizor, kanan, rebel);
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), xizor));
        scn.MoveCardsToLocation(dsSite, rebel2);
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), xizor));
        scn.MoveCardsToLocation(lsSite, rebel, rebel2);
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), xizor));
        scn.MoveCardsToLocation(dsSite, imperial);
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), xizor));
    }
}
