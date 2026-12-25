package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_10_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bait", "1_1");
                    put("trooper", "1_28");
                    put("handi", "1_11");
                }},
                new HashMap<>() {{
                    put("jabba", "6_109");
                    put("boba", "5_91");
                }},
                15,
                15,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.CarbonChamberObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void JabbasPrizeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("prize").getBlueprint();

        assertEquals("Jabba's Prize", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(0, card.getAbility(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.HAN);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void JabbasPrizeDeploysFrozenAndImprisonedAtSecurityTower() {
        var scn = GetScenario();
        var prize = scn.GetDSCard("prize");
        var tower = scn.GetDSCard("tower");

        scn.StartGame();
        assertTrue(prize.isCaptive());
        assertTrue(prize.isFrozen());
        assertTrue(prize.isImprisoned());
        assertTrue(scn.IsAttachedTo(tower, prize) || prize.getAtLocation() == tower);
        System.out.println("\n["+scn.GetDecidingPlayer()+scn.GetCurrentDecision().getText()+scn.GetAvailableActions(scn.GetDecidingPlayer())+prize.getZone()+prize.getAttachedTo());
    }
}
