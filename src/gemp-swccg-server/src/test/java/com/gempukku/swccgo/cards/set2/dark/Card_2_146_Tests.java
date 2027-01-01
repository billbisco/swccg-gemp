package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_2_146_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("chewie", "2_3");
                    put("xwing", "1_146");
                    put("dantooine", "1_122");
                    put("chewie2", "8_2");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("kashyyyk", "2_146");
                    put("tie", "1_304");
                }},
                40,
                40,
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
    public void KashyyykStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kashyyyk").getBlueprint();

        assertEquals("Kashyyyk", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
assertEquals(6, card.getParsec());
    }

    @Test
    public void KashyyykAddsOneToForceDrainAndWeakensWookieesWhileDarkSideControls() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var xwing = scn.GetLSCard("xwing");
        var han = scn.GetLSCard("han");
        var kashyyyk = scn.GetDSCard("kashyyyk");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: Wookiees unchanged when Dark Side does not control
        //test2: forfeit -3 anywhere, other characters unchanged
        //test3: Force drain +1
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(dsSite, chewie, han);
        scn.MoveCardsToLocation(kashyyyk, xwing, tie);
        assertEquals(6, scn.GetForfeit(chewie)); //test1
        scn.MoveCardsToTopOfOwnReserveDeck(xwing);
        assertEquals(6 - 3, scn.GetForfeit(chewie)); //test2
        assertEquals(6, scn.GetForfeit(han)); //test2
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), kashyyyk, scn.DS), scn.epsilon); //test3
    }

    @Test
    public void KashyyykAddsTwoToPowerAndForfeitOfLightStarshipWithWookieeAboard() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var chewie = scn.GetLSCard("chewie");
        var xwing = scn.GetLSCard("xwing");
        var dantooine = scn.GetLSCard("dantooine");
        var kashyyyk = scn.GetDSCard("kashyyyk");

        scn.StartGame();
        //test1: Wookiee aboard at another system
        //test2: Wookiee aboard here
        //test3: no Wookiee aboard here
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, falcon);
        scn.BoardAsPilot(falcon, chewie);
        int power = scn.GetPower(falcon);
        assertEquals(7, scn.GetForfeit(falcon)); //test1
        scn.MoveCardsToLocation(kashyyyk, falcon, xwing);
        assertEquals(power + 2, scn.GetPower(falcon)); //test2
        assertEquals(7 + 2, scn.GetForfeit(falcon)); //test2
        assertEquals(3, scn.GetPower(xwing)); //test3
        assertEquals(4, scn.GetForfeit(xwing)); //test3
    }
}
