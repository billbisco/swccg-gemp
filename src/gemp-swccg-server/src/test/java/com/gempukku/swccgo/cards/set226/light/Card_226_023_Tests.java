package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Mapuzo: Underground Corridor */
public class Card_226_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("survivor", "226_24"); // Obi-Wan Kenobi, Jedi In Exile
                    put("luke", "1_19"); // Luke Skywalker
                    put("jabiim", "226_15"); // Jabiim: Path Operations Center
                    put("card", "226_23"); // Mapuzo: Underground Corridor
                }},
                new HashMap<>() {{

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
    public void MapuzoUndergroundCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Mapuzo: Underground Corridor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.UNDERGROUND);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void MapuzoUndergroundCorridorLetsJediSurvivorMoveToJabiimSiteOrOpponentsBattlegroundSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("jabiim"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("survivor"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("jabiim"), scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("jabiim"));
        scn.LSChooseCard(scn.GetLSCard("survivor"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("jabiim"), scn.GetLSCard("survivor"));
    }

    @Test
    public void MapuzoUndergroundCorridorDoesNotMoveOtherCharacters() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("jabiim"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
