package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_601_221_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("narra", "601_221");
                    put("zev", "3_27");
                    put("dack", "3_4");
                    put("rebel", "1_28");
                    put("yavin", "1_135");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("eisley", "1_295");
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
    public void CommanderNarraStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("narra").getBlueprint();

        assertEquals("Commander Narra", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.PILOT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void CommanderNarraAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var narra = scn.GetLSCard("narra");
        var yavin = scn.GetLSCard("yavin");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, falcon);
        scn.BoardAsPilot(falcon, narra);
        assertEquals(3 + 2, scn.GetPower(falcon));
    }

    @Test
    public void CommanderNarraDrawsOneBattleDestinyAndAddsOneToAttritionHere() {
        var scn = GetScenario();
        var narra = scn.GetLSCard("narra");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: draws one battle destiny with ability 2; test2: attrition is 3 + 1
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, narra, trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny()); //test1
        scn.SkipToDamageSegment(true);
        assertEquals(3 + 1, scn.GetUnpaidDSAttrition()); //test2
    }

    @Test
    public void CommanderNarraDrawsTopCardOfReserveDeckWhenRogueSquadronPilotDeploysToSameOrRelatedSiteOncePerTurn() {
        var scn = GetScenario();
        var narra = scn.GetLSCard("narra");
        var zev = scn.GetLSCard("zev");
        var dack = scn.GetLSCard("dack");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var eisley = scn.GetDSCard("eisley");
        var dsSite = scn.GetDSStartingLocation();

        //test1: related site; test2: once; test3: other characters do not
        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(dsSite, narra);
        scn.MoveCardsToLocation(eisley, trooper);
        scn.MoveCardsToLSHand(zev, dack, rebel);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(dsSite);
        scn.PassResponses("Use 1 Force");
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(narra)); //test3
        scn.PassAllResponses();
        scn.DSPass();
        int hand = scn.GetLSHandCount();
        scn.LSDeployCard(zev);
        scn.LSChooseCard(eisley);
        scn.PassResponses("Use 2 Force");
        scn.DSPass();
        scn.LSUseCardAction(narra);
        scn.PassAllResponses();
        assertEquals(hand - 1 + 1, scn.GetLSHandCount()); //test1
        scn.DSPass();
        scn.LSDeployCard(dack);
        scn.LSChooseCard(dsSite);
        scn.PassResponses("Use 2 Force");
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(narra)); //test2
    }
}
