package com.gempukku.swccgo.cards.set8.light;

import static org.junit.Assert.assertFalse;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("carlson", "8_27");
                    put("orrimaarko", "8_23");
                    put("scout", "3_16");
                    put("scout2", "3_16");
                    put("luke", "1_19");
                    put("eisley", "1_133");
                    put("dune", "1_130");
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
    public void SergeantBrooksCarlsonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("carlson").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        assertEquals(3, card.getForfeit(), scn.epsilon);
    }

    @Test
    public void SergeantBrooksCarlsonHasLandspeedTwo() {
        var scn = GetScenario();
        var carlson = scn.GetLSCard("carlson");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), carlson);
        assertEquals(2, scn.GetLandspeed(carlson));
    }

    @Test
    public void SergeantBrooksCarlsonAddsOneToExistingImmunityOfYourScoutsPresentAtSameExteriorSite() {
        var scn = GetScenario();
        //test1: Orrimaarko (immune to attrition < 3) becomes immune to < 4
        //test2: a scout without immunity gains none
        //test3: no bonus at another site
        var carlson = scn.GetLSCard("carlson");
        var orrimaarko = scn.GetLSCard("orrimaarko");
        var scout = scn.GetLSCard("scout");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var query = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, orrimaarko, scout);
        float printed = query.getImmunityToAttritionLessThan(scn.gameState(), orrimaarko);
        assertTrue(printed > 0);
        scn.MoveCardsToLocation(site, carlson);
        assertEquals(printed + 1, query.getImmunityToAttritionLessThan(scn.gameState(), orrimaarko), scn.epsilon); //test1
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), scout), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), carlson);
        assertEquals(printed, query.getImmunityToAttritionLessThan(scn.gameState(), orrimaarko), scn.epsilon); //test3
    }

    @Test
    public void SergeantBrooksCarlsonLetsYourOtherScoutsMoveWithHimForFreeUsingLandspeedTwo() {
        var scn = GetScenario();
        //test1: your other scouts may go along, a non-scout may not
        //test2: two Rebel Scouts (landspeed 1) move two sites with him for 1 Force in total
        var carlson = scn.GetLSCard("carlson");
        var scout = scn.GetLSCard("scout");
        var scout2 = scn.GetLSCard("scout2");
        var luke = scn.GetLSCard("luke");
        var eisley = scn.GetLSCard("eisley");
        var dune = scn.GetLSCard("dune");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(eisley);
        scn.MoveLocationToTable(dune);
        var order = new ArrayList<>(java.util.List.of(site, eisley, dune));
        order.sort(java.util.Comparator.comparingInt(x -> x.getLocationZoneIndex()));
        var from = order.get(0);
        var to = order.get(2);
        assertFalse(scn.IsAdjacentTo(from, to));
        scn.MoveCardsToLocation(from, carlson, scout, scout2, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(carlson, "Move");
        scn.LSChooseCard(to);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSUseCardAction(carlson, "Move with other scouts");
        assertTrue(scn.LSHasCardChoicesAvailable(scout, scout2)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCards(scout, scout2);
        scn.PassAllResponses();

        assertAtLocation(to, carlson, scout, scout2); //test2
        assertAtLocation(from, luke);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void SergeantBrooksCarlsonMayMoveWithoutOtherScouts() {
        var scn = GetScenario();
        var carlson = scn.GetLSCard("carlson");
        var scout = scn.GetLSCard("scout");
        var eisley = scn.GetLSCard("eisley");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(site, carlson, scout);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(carlson, eisley);
        scn.PassAllResponses();

        assertAtLocation(eisley, carlson);
        assertAtLocation(site, scout);
    }

    @Test
    public void SergeantBrooksCarlsonDoesNotLetAScoutWhoAlreadyMovedMoveAgain() {
        var scn = GetScenario();
        var carlson = scn.GetLSCard("carlson");
        var scout = scn.GetLSCard("scout");
        var scout2 = scn.GetLSCard("scout2");
        var eisley = scn.GetLSCard("eisley");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, scout);
        scn.MoveCardsToLocation(site, carlson, scout2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scout, site);
        scn.PassAllResponses();
        assertAtLocation(site, scout);
        scn.DSPass();

        scn.LSUseCardAction(carlson, "Move");
        scn.LSChooseCard(eisley);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSUseCardAction(carlson, "Move with other scouts");
        assertFalse(scn.LSHasCardChoiceAvailable(scout));
        scn.LSChooseCards(scout2);
        scn.PassAllResponses();
        assertAtLocation(eisley, carlson, scout2);
        assertAtLocation(site, scout);
    }
}
