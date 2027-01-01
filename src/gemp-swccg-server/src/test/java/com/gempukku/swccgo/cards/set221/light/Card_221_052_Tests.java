package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_221_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("christophsis", "221_52");
                    put("acclamator", "200_59"); // Acclamator-Class Assault Ship ([Clone Army])
                    put("xwing", "1_146"); // X-wing
                    put("ben", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("hand", "211_23"); // Invisible Hand ([Separatist])
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304"); // TIE/ln
                    put("other", "1_282"); // Dantooine
                    put("tatooine", "1_289"); // Tatooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ChristophsisStatsAreCorrect() {
        /**
         * Title: Christophsis
         * Side: Light
         * Type: Location
         * Subtype: System
         * Uniqueness: UNIQUE
         * Parsec: 6
         * Icons: Dark Force x1, Light Force x2, Clone Army, Episode I, Planet, Virtual Set 21
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("christophsis").getBlueprint();

        assertEquals("Christophsis", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(6, card.getParsec(), scn.epsilon);
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("christophsis"), Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("christophsis"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("christophsis"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        return scn;
    }

    private int DarkDeployCost(String light, String dark) {
        var scn = Table();
        if (light != null) scn.MoveCardsToLocation(scn.GetLSCard("christophsis"), scn.GetLSCard(light));
        if (dark != null) scn.MoveCardsToLocation(scn.GetLSCard("christophsis"), scn.GetDSCard(dark));
        scn.MoveCardsToDSHand(scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("destroyer"), scn.GetLSCard("christophsis"));
        return pile - scn.GetDSForcePileCount();
    }

    @Test
    public void ChristophsisLightSideOccupyingWithCloneArmyStarshipMakesOpponentUseOneMoreForceToDeployStarship() {
        //test1: occupied with a [Clone Army] starship, controlled or not; test2: with another starship
        assertEquals(9, DarkDeployCost("acclamator", null)); //test1
        assertEquals(9, DarkDeployCost("acclamator", "tie")); //test1
        assertEquals(8, DarkDeployCost("xwing", null)); //test2
        assertEquals(8, DarkDeployCost(null, null));
    }

    private int LightDeployCost(String light, String dark) {
        var scn = Table();
        if (light != null) scn.MoveCardsToLocation(scn.GetLSCard("christophsis"), scn.GetLSCard(light));
        if (dark != null) scn.MoveCardsToLocation(scn.GetLSCard("christophsis"), scn.GetDSCard(dark));
        scn.MoveCardsToLSHand(scn.GetLSCard("ben"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("ben"), scn.GetLSCard("christophsis"));
        return pile - scn.GetLSForcePileCount();
    }

    @Test
    public void ChristophsisDarkSideControllingWithSeparatistStarshipMakesOpponentUseOneMoreForceToDeployStarship() {
        //test1: controlled with a [Separatist] starship; test2: occupied only; test3: controlled with another starship
        assertEquals(3, LightDeployCost(null, "hand")); //test1
        assertEquals(2, LightDeployCost("xwing", "hand")); //test2
        assertEquals(2, LightDeployCost(null, "tie")); //test3
    }

    private int MoveCost(String light) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("christophsis"), scn.GetLSCard(light));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        int pile = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("destroyer"), scn.GetLSCard("christophsis"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("christophsis"), scn.GetDSCard("destroyer"));
        return pile - scn.GetDSForcePileCount();
    }

    @Test
    public void ChristophsisLightSideMakesOpponentUseOneMoreForceToMoveStarshipHere() {
        assertEquals(2, MoveCost("acclamator"));
        assertEquals(1, MoveCost("xwing"));
    }

    @Test
    public void ChristophsisDarkSideMakesOpponentUseOneMoreForceToMoveStarshipHere() {
        for (boolean separatist : new boolean[]{true, false}) {
            var scn = Table();
            scn.MoveCardsToLocation(scn.GetLSCard("christophsis"), separatist ? scn.GetDSCard("hand") : scn.GetDSCard("destroyer"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("acclamator"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            scn.SkipToPhase(Phase.MOVE);
            int pile = scn.GetLSForcePileCount();
            scn.LSMoveCard(scn.GetLSCard("acclamator"), scn.GetLSCard("christophsis"));
            scn.PassAllResponses();
            assertAtLocation(scn.GetLSCard("christophsis"), scn.GetLSCard("acclamator"));
            assertEquals(separatist ? 2 : 1, pile - scn.GetLSForcePileCount());
        }
    }
}
