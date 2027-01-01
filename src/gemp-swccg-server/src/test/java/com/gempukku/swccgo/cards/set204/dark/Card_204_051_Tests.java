package com.gempukku.swccgo.cards.set204.dark;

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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Jakku */
public class Card_204_051_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blue1", "211_35"); // Tallie Lintra In Blue 1
                    put("xwing", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "204_51"); // Jakku
                    put("shuttle", "204_55"); // Kylo Ren's Command Shuttle
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JakkuStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jakku", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_4);
        }});
        assertEquals(List.of(2, 1), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetLightDraws(String... extra) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("xwing"), scn.GetDSCard("isd"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        for (String card : extra) scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard(card));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("card"));
        return scn.GetLSBattleDestinyLimit();
    }

    @Test
    public void JakkuLimitsLightSideToOneBattleDestinyWithoutResistanceHere() {
        assertEquals(1, GetLightDraws());
        assertTrue(GetLightDraws("blue1") > 1);
    }

    private int GetForceToMove(String starship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard(starship));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard(starship), scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard(starship));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void JakkuLetsYourFirstOrderStarshipsMoveFromHereForFree() {
        assertEquals(0, GetForceToMove("shuttle"));
        assertEquals(1, GetForceToMove("isd"));
    }
}
