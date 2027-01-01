package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Yavin 4: Massassi Headquarters */
public class Card_7_134_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_134"); // Yavin 4: Massassi Headquarters
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("jungle", "1_137"); // Yavin 4: Jungle
                    put("run", "2_42"); // Attack Run
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MassassiHeadquartersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yavin 4: Massassi Headquarters", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MassassiHeadquartersAddsTwoToAttackRunTotalWhenLightSideControls() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("run"));
        assertEquals(10, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), scn.GetLSCard("run"), 10), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(12, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), scn.GetLSCard("run"), 10), scn.epsilon);
    }

    @Test
    public void MassassiHeadquartersSubtractsFourFromAttackRunTotalWhenDarkSideOccupies() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("run"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        assertEquals(6, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), scn.GetLSCard("run"), 10), scn.epsilon);
    }

    @Test
    public void MassassiHeadquartersMayNotBeSeparatedFromInteriorYavin4Sites() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jungle"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("jungle"));
        scn.PassAllResponses();
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("card"), scn.GetLSCard("warroom")));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("card"), scn.GetLSCard("jungle")));
        assertFalse(scn.IsAdjacentTo(scn.GetLSCard("jungle"), scn.GetLSCard("warroom")));
    }
}
