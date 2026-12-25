package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Toonbuck Toora */
public class Card_12_123_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("bendon", "12_32"); // Tendau Bendon
                    put("palpatine", "12_28"); // Senator Palpatine
                }},
                new HashMap<>() {{
                    put("card", "12_123"); // Toonbuck Toora
                    put("vader", "1_168"); // Darth Vader
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("argente", "12_116"); // Passel Argente
                    put("tikkes", "12_122"); // Tikkes
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ToonbuckTooraStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Toonbuck Toora", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getPolitics(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SENATOR);
        }});
    }

    @Test
    public void ToonbuckTooraHasAmbitionTaxationAndWealthAgendas() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        assertTrue(Filters.and(Filters.ambition_agenda, Filters.taxation_agenda, Filters.wealth_agenda).accepts(scn.game(), scn.GetDSCard("card")));
        assertFalse(Filters.trade_agenda.accepts(scn.game(), scn.GetDSCard("card")));
    }

    private VirtualTableScenario GetAttrition(boolean majority, String senator) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"), scn.GetDSCard("argente"), scn.GetDSCard("tikkes"), scn.GetLSCard(senator));
        if (!majority) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("argente"), scn.GetDSCard("tikkes"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    @Test
    public void ToonbuckTooraAddsOneToAttritionForEachAmbitionAgendaAtGalacticSenate() {
        var scn = GetAttrition(true, "palpatine");
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Add 3 to attrition");
        scn.PassAllResponses();
        assertEquals(4 + 3, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void ToonbuckTooraMayNotAddToAttritionWithoutSenateMajority() {
        var scn = GetAttrition(false, "bendon");
        assertEquals(4, scn.GetUnpaidLSAttrition());
        scn.LSPass();
        scn.DSExpectDecision("INITIAL_ATTRITION_CALCULATED");
        assertFalse(scn.DSAnyActionsAvailable());
    }
}
