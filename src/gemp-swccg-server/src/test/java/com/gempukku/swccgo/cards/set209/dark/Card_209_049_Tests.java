package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Jedha: Jedha City */
public class Card_209_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("baze", "207_1"); // Baze Malbus With Cannon
                    put("chirrut", "207_2"); // Chirrut Imwe
                    put("saw", "209_12"); // Saw Gerrera
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "209_49"); // Jedha: Jedha City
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
    public void JedhaJedhaCityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jedha: Jedha City", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void JedhaJedhaCityBazeChirrutAndSawDeployForOneLessHereOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("baze"), scn.GetLSCard("chirrut"), scn.GetLSCard("saw"), scn.GetLSCard("luke"));
        assertEquals(3, CostTo(scn, scn.GetLSCard("baze"), scn.GetDSCard("card")), scn.epsilon);
        assertEquals(3, CostTo(scn, scn.GetLSCard("chirrut"), scn.GetDSCard("card")), scn.epsilon);
        assertEquals(3, CostTo(scn, scn.GetLSCard("saw"), scn.GetDSCard("card")), scn.epsilon);
        assertEquals(4, CostTo(scn, scn.GetLSCard("saw"), scn.GetDSStartingLocation()), scn.epsilon);
        assertEquals(CostTo(scn, scn.GetLSCard("luke"), scn.GetDSStartingLocation()), CostTo(scn, scn.GetLSCard("luke"), scn.GetDSCard("card")), scn.epsilon);
    }
    private float CostTo(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), character, character, site, false, null, false, 0, null, false);
    }
    @Test
    public void JedhaJedhaCityMayBeDeployedInsteadOfAlderaanBySetYourCourseForAlderaan() {
        var scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>(), 30, 30,
        StartingSetup.DefaultLSGroundLocation, SET_YOUR_COURSE,
        StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
        StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("city"));
        assertFalse(scn.GetDSCard("alderaan").getZone().isInPlay());
    }
    private static final StartingSetup SET_YOUR_COURSE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                    put("objective", "111_6"); // Set Your Course For Alderaan
                    put("star", "2_143"); // Death Star
                    put("bay", "1_285"); // Death Star: Docking Bay 327
                    put("alderaan", "1_281"); // Alderaan
                    put("city", "209_49"); // Jedha: Jedha City
                }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCard(scn.GetDSCard("city"));
        }
    };
}
