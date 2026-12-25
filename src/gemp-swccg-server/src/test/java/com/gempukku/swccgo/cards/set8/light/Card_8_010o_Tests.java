package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_010o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scout", "8_10o");
                    put("page", "8_19");
                    put("rebelScout", "3_16");
                    put("han", "1_11");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ancient", "8_158");
                    put("dark", "8_161");
                    put("bunker", "8_160");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void EndorScoutTrooperPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scout").getBlueprint();

        assertEquals("Endor Scout Trooper", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TROOPER);
            add(Keyword.SCOUT);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    private float immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }


    @Test
    public void EndorScoutTrooperPrintedIsPowerMinusOneWhileNotOnEndor() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scout);
        assertEquals(1, scn.GetPower(scout));
        scn.MoveCardsToLocation(dark, scout);
        assertEquals(2, scn.GetPower(scout));
    }

    @Test
    public void EndorScoutTrooperPrintedMakesPageAndScoutsAtSameAndAdjacentExteriorSitesImmuneToAttritionLessThanTwo() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var page = scn.GetLSCard("page");
        var rebelScout = scn.GetLSCard("rebelScout");
        var trooper = scn.GetLSCard("trooper");
        var han = scn.GetLSCard("han");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        assertTrue(scn.IsAdjacentTo(dark, ancient));
        scn.MoveCardsToLocation(dark, scout, trooper);
        scn.MoveCardsToLocation(ancient, page, rebelScout, han);
        assertEquals(2, immunity(scn, scout), scn.epsilon);
        assertEquals(2, immunity(scn, page), scn.epsilon); //ability 3, but named
        assertEquals(2, immunity(scn, rebelScout), scn.epsilon);
        assertEquals(0, immunity(scn, trooper), scn.epsilon); //not a scout
        assertEquals(0, immunity(scn, han), scn.epsilon);
    }

    @Test
    public void EndorScoutTrooperPrintedGivesNoImmunityToScoutsAtDistantOrInteriorSites() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var rebelScout = scn.GetLSCard("rebelScout");
        var page = scn.GetLSCard("page");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(ancient, scout);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rebelScout);
        scn.MoveCardsToLocation(bunker, page);
        assertEquals(0, immunity(scn, rebelScout), scn.epsilon);
        assertEquals(0, immunity(scn, page), scn.epsilon);
    }

    @Test
    public void EndorScoutTrooperPrintedNotOnEndorGivesNoImmunity() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var rebelScout = scn.GetLSCard("rebelScout");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scout, rebelScout);
        assertEquals(0, immunity(scn, scout), scn.epsilon);
        assertEquals(0, immunity(scn, rebelScout), scn.epsilon);
    }
}
