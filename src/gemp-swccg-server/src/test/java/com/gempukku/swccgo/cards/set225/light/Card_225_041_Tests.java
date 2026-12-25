package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cloud City: Carbonite Chamber (V) */
public class Card_225_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "225_41"); // Cloud City: Carbonite Chamber
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("smoke", "5_69"); // Smoke Screen
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("easy", "5_112"); // All Too Easy
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityCarboniteChamberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cloud City: Carbonite Chamber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_25);
            add(Icon.CLOUD_CITY);
        }});
        assertEquals(List.of(1, 1), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void CloudCityCarboniteChamberAddsOneToYourForceDrainHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("card"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void CloudCityCarboniteChamberRetrievesSmokeScreenIntoHandDuringBattleHereOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("smoke"), scn.GetLSCard("leia"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Smoke Screen");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("smoke"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("smoke"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void CloudCityCarboniteChamberStopsAllTooEasyTargetingLukeOrJediHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetLSCard("leia"));
        var mayBeTargeted = Filters.canBeTargetedBy(scn.GetDSCard("easy"));
        assertFalse(mayBeTargeted.accepts(scn.game(), scn.GetLSCard("luke")));
        assertFalse(mayBeTargeted.accepts(scn.game(), scn.GetLSCard("obiwan")));
        assertTrue(mayBeTargeted.accepts(scn.game(), scn.GetLSCard("leia")));
    }
}
