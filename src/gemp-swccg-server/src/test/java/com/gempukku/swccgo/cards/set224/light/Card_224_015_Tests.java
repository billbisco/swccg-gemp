package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("madine", "224_15");
                    put("scout", "3_16");
                    put("solo", "8_15");
                    put("luke", "1_19");
                    put("critical", "9_49");
                    put("warRoom", "1_139");
                    put("mothma", "8_22");
                    put("ackbar", "9_6");
                    put("homeOne", "9_74");
                    put("yavin", "1_135");
                    put("echoScout", "8_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("destroyer", "1_302");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void GeneralCrixMadineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("madine").getBlueprint();

        assertEquals("General Crix Madine", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_24);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
            add(Keyword.SCOUT);
        }});
        assertEquals(Species.CORELLIAN, card.getSpecies());
    }

    @Test
    public void GeneralCrixMadineTakesScoutIntoHandOncePerDeployPhaseIfPresentAtBattleground() {
        var scn = GetScenario();
        var madine = scn.GetLSCard("madine");
        var scout = scn.GetLSCard("scout");
        var solo = scn.GetLSCard("solo");
        var luke = scn.GetLSCard("luke");
        var mothma = scn.GetLSCard("mothma");
        var dsSite = scn.GetDSStartingLocation();

        //test1: scouts of ability less than 3 and Endor scouts; test2: once
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, madine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scout, solo, luke, mothma);
        scn.LSUseCardAction(madine);
        assertTrue(scn.LSHasCardChoicesAvailable(scout, solo)); //test1
        scn.LSChooseCard(solo);
        scn.PassAllResponses();
        assertInHand(solo);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(madine)); //test2
    }

    @Test
    public void GeneralCrixMadineDoesNotSearchWhenNotAtBattleground() {
        var scn = GetScenario();
        var madine = scn.GetLSCard("madine");
        var warRoom = scn.GetLSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, madine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSExpectDecision("eploy");
        assertFalse(scn.LSCardActionAvailable(madine));
    }

    private VirtualTableScenario PlaysCriticalErrorDuringBattle(String where) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
        scn.MoveCardsToLSHand(scn.GetLSCard("critical"));
        scn.MoveCardsToLocation(scn.GetLSCard("warRoom"), scn.GetLSCard("mothma"));
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("homeOne"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(where.equals("madine") ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("madine"));
        if (where.equals("ackbar")) {
            scn.BoardAsPilot(scn.GetLSCard("homeOne"), scn.GetLSCard("ackbar"));
        }
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(3));
        scn.DSStartBattleAndSkipToWeaponsSegment(where.equals("ackbar") ? yavin : scn.GetDSStartingLocation());
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("critical"));
        return scn;
    }

    @Test
    public void GeneralCrixMadineRetrievesOneForceWhenCriticalErrorRevealedPlayedDuringBattleHereOrWithAckbar() {
        //test1: battle here; test2: battle at same system as Ackbar
        for (String where : new String[] { "madine", "ackbar" }) {
            var scn = PlaysCriticalErrorDuringBattle(where);
            int lost = scn.GetLSLostPileCount();
            scn.DSPass();
            scn.LSUseCardAction(scn.GetLSCard("madine"));
            scn.PassAllResponses();
            assertEquals(lost - 1, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void GeneralCrixMadineDoesNotRetrieveForceDuringBattleElsewhere() {
        var scn = PlaysCriticalErrorDuringBattle("neither");
        int lost = scn.GetLSLostPileCount();
        scn.PassAllResponses();
        assertEquals(lost, scn.GetLSLostPileCount());
    }
}
