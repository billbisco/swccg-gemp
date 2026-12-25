package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Kashyyyk: Work Settlement #121 */
public class Card_216_033_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_33"); // Kashyyyk: Work Settlement #121
                    put("falls", "216_32"); // Kashyyyk: Sacred Falls (Forest)
                    put("chewie", "2_3"); // Chewbacca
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
    public void KashyyykWorkSettlement121StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kashyyyk: Work Settlement #121", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_16);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void KashyyykWorkSettlement121AddsOneToForfeitOfOwnWookieesAtKashyyykSitesWhileOccupying() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("falls"));
        scn.MoveCardsToLocation(scn.GetLSCard("falls"), scn.GetLSCard("chewie"));
        int forfeit = scn.GetForfeit(scn.GetLSCard("chewie"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(forfeit + 1, scn.GetForfeit(scn.GetLSCard("chewie")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    @Test
    public void KashyyykWorkSettlement121ReducesPowerOfOpponentsWookieesAtKashyyykSitesWhileDarkSideControls() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("falls"));
        scn.MoveCardsToLocation(scn.GetLSCard("falls"), scn.GetLSCard("chewie"));
        int power = scn.GetPower(scn.GetLSCard("chewie"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        assertEquals(power - 1, scn.GetPower(scn.GetLSCard("chewie")));
    }
}
