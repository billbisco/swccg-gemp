package com.gempukku.swccgo.cards.set107.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_107_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "107_2");
                    put("warroom", "1_139");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                    put("alien", "6_10");
                }},
                new HashMap<>() {{
                    put("dswarroom", "1_287");
                    put("trooper", "1_194");
                    put("isd", "1_302");
                    put("zuckuss", "4_107");
                }},
                60, 60,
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
    public void MonMothmaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Mon Mothma", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.SENATOR);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MON_MOTHMA);
        }});
        assertEquals(ExpansionSet.SECOND_ANTHOLOGY, card.getExpansionSet());
        assertEquals(Rarity.PV, card.getRarity());
    }

    private int opponentsBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl monMothmaAt, boolean atSystem) {
        var warroom = scn.GetLSCard("warroom");
        var dswarroom = scn.GetDSCard("dswarroom");
        var kessel = scn.GetLSCard("kessel");
        var card = scn.GetLSCard("card");
        var isd = scn.GetDSCard("isd");
        var xwing = scn.GetLSCard("xwing");
        var zuckuss = scn.GetDSCard("zuckuss");
        var lsite = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveLocationToTable(dswarroom);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(monMothmaAt, card);
        scn.MoveCardsToLocation(kessel, isd, xwing);
        if (atSystem) scn.BoardAsPilot(isd, zuckuss); else scn.MoveCardsToLocation(lsite, zuckuss, luke);
        scn.SkipToPhase(Phase.BATTLE);
        var location = atSystem ? kessel : lsite;
        scn.DSStartBattleAndSkipToWeaponsSegment(location);
        scn.PrepareDSDestiny(4);
        scn.SkipToPowerSegment();
        dbg(scn);
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void MonMothmaAtYourWarRoomSubtractsOneFromOpponentsBattleDestinyAtSystems() {
        var scn = GetScenario();
        var warroom = scn.GetLSCard("warroom");

        assertEquals(3, opponentsBattleDestiny(scn, warroom, true));
    }

    @Test
    public void MonMothmaDoesNotSubtractFromBattleDestinyAtSites() {
        var scn = GetScenario();
        var warroom = scn.GetLSCard("warroom");

        assertEquals(4, opponentsBattleDestiny(scn, warroom, false));
    }

    @Test
    public void MonMothmaDoesNotSubtractWhileAtOpponentsWarRoom() {
        var scn = GetScenario();
        var dswarroom = scn.GetDSCard("dswarroom");

        assertEquals(4, opponentsBattleDestiny(scn, dswarroom, true));
    }

    @Test
    public void MonMothmaAtYourWarRoomAddsTwoToForfeitOfNonUniqueRebels() {
        var scn = GetScenario();
        var warroom = scn.GetLSCard("warroom");
        var card = scn.GetLSCard("card");
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var alien = scn.GetLSCard("alien");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLocation(warroom, card);
        scn.MoveCardsToLocation(lsite, rebel, luke, alien);
        assertEquals(4, scn.GetForfeit(rebel));
        assertEquals(7, scn.GetForfeit(luke));
        assertEquals((int) alien.getBlueprint().getForfeit().floatValue(), scn.GetForfeit(alien));
        scn.MoveCardsToLocation(dsite, card);
        assertEquals(2, scn.GetForfeit(rebel));
    }

    @Test
    public void MonMothmaDeploysOneNonUniqueRebelFromReserveDeck() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var card = scn.GetLSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var alien = scn.GetLSCard("alien");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(rebel, luke, alien);
        scn.LSUseCardAction(card, "Deploy card from Reserve Deck");
        scn.LSChooseCard(rebel);
        scn.LSChooseCard(dsite);
        scn.PassAllResponses();
        assertAtLocation(dsite, rebel);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
    }

    private static void dbg(VirtualTableScenario scn) {
        for (String p : new String[]{scn.DS, scn.LS}) {
            var d = scn.GetAwaitingDecision(p);
            if (d == null) continue;
            var a = d.getDecisionParameters();
            var b = new StringBuilder();
            for (String k : new String[]{"actionText", "results", "cardId", "blueprintId", "selectable", "max"}) if (a.get(k) != null) b.append(" ").append(k).append("=").append(String.join(",", a.get(k)));
            System.out.println("DBG " + scn.GetCurrentPhase() + " " + p + " " + d.getText() + b);
        }
    }
}
