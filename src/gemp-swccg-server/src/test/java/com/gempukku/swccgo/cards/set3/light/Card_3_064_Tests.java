package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_3_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ord", "3_64");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("fett", "5_91");
                    put("trooper", "1_194");
                    put("motti", "1_164");
                    put("black2", "1_299");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OrdMantellStatsAreCorrect() {
        /**
         * Title: Ord Mantell
         * Side: Light
         * Type: Location
         * Subtype: SYSTEM
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Hoth, Planet, Light Force, Dark Force
         * Set: Hoth
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ord").getBlueprint();

        assertEquals("Ord Mantell", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("ord"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("ord"), Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void OrdMantellMakesOpponentsBountyHuntersForfeitMinusTwoIfYouControl() {
        //test1: you do not control; test2: you control; test3: only bounty hunters
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("ord"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"), scn.GetDSCard("trooper"));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("fett"))); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("ord"), scn.GetLSCard("xwing"));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("fett"))); //test2
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper"))); //test3
        scn.MoveCardsToLocation(scn.GetLSCard("ord"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("motti"));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("fett")));
    }

    private int Black2Power(boolean here, String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("ord"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(here ? scn.GetLSCard("ord") : scn.GetDSCard("dantooine"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard(pilot));
        return scn.GetPower(scn.GetDSCard("black2"));
    }

    @Test
    public void OrdMantellAddsOneMoreToPowerOfStarshipPilotedByOpponentsBountyHunterHere() {
        //test1: Boba Fett adds 3 and 1 more; test2: elsewhere only 3; test3: Motti is no bounty hunter
        assertEquals(1 + 3 + 1, Black2Power(true, "fett")); //test1
        assertEquals(1 + 3, Black2Power(false, "fett")); //test2
        assertEquals(1 + 2, Black2Power(true, "motti")); //test3
    }
}
