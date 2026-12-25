package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_8_157_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("corvetteTwo", "1_140");
                    put("ewok", "8_11");
                    put("luke", "1_19");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("endor", "8_157");
                    put("forest", "8_162");
                    put("carida", "8_156");
                    put("victory", "2_155");
                    put("imperialClass", "1_302");
                    put("tie", "1_304");
                    put("vader", "1_168");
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
    public void EndorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("endor").getBlueprint();

        assertEquals("Endor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(8, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EndorForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetDSCard("endor")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("endor")));
    }

    @Test
    public void EndorAddsOneToDarkSideTotalPowerForEachStarshipWhenControlled() {
        //test1: two starships at Endor
        //test2: contested, so not controlled
        //test3: starships elsewhere
        assertEquals(8, DarkPowerAtEndorSite(true, false)); //test1
        assertEquals(6, DarkPowerAtEndorSite(true, true)); //test2
        assertEquals(6, DarkPowerAtEndorSite(false, false)); //test3
    }

    /** Vader (power 6) battles at an Endor site. */
    private int DarkPowerAtEndorSite(boolean atEndor, boolean contested) {
        var scn = GetScenario();
        var endor = scn.GetDSCard("endor");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(atEndor ? endor : scn.GetDSCard("carida"), scn.GetDSCard("tie"), scn.GetDSCard("imperialClass"));
        if (contested)
            scn.MoveCardsToLocation(endor, scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(forest, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(forest);
        scn.PassAllResponses();
        scn.SkipToEndOfPowerSegment(false);
        return scn.GetDSTotalPower();
    }

    @Test
    public void EndorDoesNotAddPowerInBattlesElsewhere() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetDSCard("victory"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToEndOfPowerSegment(false);
        assertEquals(6, scn.GetDSTotalPower());
    }

    @Test
    public void EndorReducesLightSideForceDrainWithoutEwokOnEndor() {
        for (boolean ewokOnEndor : new boolean[]{false, true}) {
            var scn = GetScenario();
            var endor = scn.GetDSCard("endor");
            scn.StartGame();
            scn.MoveLocationToTable(endor);
            scn.MoveLocationToTable(scn.GetDSCard("forest"));
            scn.MoveCardsToLocation(endor, scn.GetLSCard("corvette"));
            scn.MoveCardsToLocation(ewokOnEndor ? scn.GetDSCard("forest") : scn.GetLSStartingLocation(), scn.GetLSCard("ewok"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(endor);
            scn.PassForceDrainStartResponses();
            assertEquals(ewokOnEndor ? 2 : 1, scn.GetForceDrainTotal());
        }
    }

    @Test
    public void EndorDoesNotReduceDarkSideForceDrain() {
        var scn = GetScenario();
        var endor = scn.GetDSCard("endor");
        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLocation(endor, scn.GetDSCard("victory"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(endor);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void EndorMakesLightSideStarshipsDeployForOneMore() {
        for (boolean toEndor : new boolean[]{true, false}) {
            var scn = GetScenario();
            var system = scn.GetDSCard(toEndor ? "endor" : "carida");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLSHand(scn.GetLSCard("corvette"));
            scn.EnsureLSForcePile(8);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("corvette"), system);
            assertEquals(force - (toEndor ? 5 : 4), scn.GetLSForcePileCount());
        }
    }

    @Test
    public void EndorMakesOnlyLightSideStarshipsMoveHereForOneMore() {
        var scn = GetScenario();
        var endor = scn.GetDSCard("endor");
        var tatooine = scn.GetLSCard("tatooine");
        var corvette = scn.GetLSCard("corvette");
        var victory = scn.GetDSCard("victory");
        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, corvette, victory);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.MOVE);
        int darkForce = scn.GetDSForcePileCount();
        scn.DSMoveCard(victory, endor);
        scn.PassAllResponses();
        assertAtLocation(endor, victory);
        assertEquals(darkForce - 1, scn.GetDSForcePileCount());
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.MOVE);
        int lightForce = scn.GetLSForcePileCount();
        scn.LSMoveCard(corvette, endor);
        scn.PassAllResponses();
        assertAtLocation(endor, corvette);
        assertEquals(lightForce - 2, scn.GetLSForcePileCount());
    }
}
