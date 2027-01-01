package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_141_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "9_24");
                }},
                new HashMap<>() {{
                    put("match", "12_141");
                    put("maul", "11_54");
                    put("saber", "11_99");
                    put("strikes", "12_153");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TheyWillBeNoMatchForYouStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("match").getBlueprint();

        assertEquals("They Will Be No Match For You", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Hunt Down And Destroy The Jedi, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_297");
                put("holotheatre", "4_161");
                put("visage", "4_135");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private void Duel(VirtualTableScenario scn, int dark, int light) {
        var luke = scn.GetLSCard("luke");
        var maul = scn.GetDSCard("maul");
        var strikes = scn.GetDSCard("strikes");
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToDSHand(strikes);
        scn.MoveCardsToLocation(site, maul, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(dark);
        scn.PrepareDSDestiny(dark);
        scn.PrepareLSDestiny(light);
        scn.PrepareLSDestiny(light);
        scn.DSPlayCard(strikes, "Initiate duel");
        scn.DSChooseCard(luke);
        for (int i = 0; i < 5; i++) {
            scn.PassAllResponses();
        }
    }

    @Test
    public void TheyWillBeNoMatchForYouDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var match = scn.GetDSCard("match");

        scn.StartGame();
        scn.MoveCardsToDSHand(match);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(match);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, match);
        assertTrue(match.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void TheyWillBeNoMatchForYouAddsOneToEachOfMaulsDuelDestinyDrawsWhileArmedWithLightsaber() {
        var scn = GetScenario();
        //test1: 2 + 1 and 2 + 1 against 2 and 2
        var luke = scn.GetLSCard("luke");
        var match = scn.GetDSCard("match");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(match);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), maul);
        scn.AttachCardsTo(maul, saber);
        Duel(scn, 2, 2);
        assertInZone(Zone.TOP_OF_LOST_PILE, luke); //test1
        assertAtLocation(scn.GetLSStartingLocation(), maul);
    }

    @Test
    public void TheyWillBeNoMatchForYouAddsNothingWhileMaulIsNotArmedWithLightsaber() {
        var scn = GetScenario();
        //test1: 2 and 2 against 2 and 2: nobody is lost
        var luke = scn.GetLSCard("luke");
        var match = scn.GetDSCard("match");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(match);
        Duel(scn, 2, 2);
        assertAtLocation(scn.GetLSStartingLocation(), maul, luke); //test1
    }

    @Test
    public void TheyWillBeNoMatchForYouHuntDownAndDestroyTheJediIsNotPlacedOutOfPlayWhenMaulInitiatesDuel() {
        var scn = GetScenario();
        //test1: the Objective stays on table
        var luke = scn.GetLSCard("luke");
        var match = scn.GetDSCard("match");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(match);
        Duel(scn, 3, 2);
        assertInZone(Zone.TOP_OF_LOST_PILE, luke);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective")); //test1
    }

    @Test
    public void TheyWillBeNoMatchForYouIsNeededToKeepHuntDownAndDestroyTheJediOnTable() {
        var scn = GetScenario();

        scn.StartGame();
        Duel(scn, 3, 2);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("objective"));
    }
}
