package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r2", "2_15");
                    put("chamber", "6_81");
                    put("cantina", "1_128");
                    put("luke", "1_19");
                    put("dune", "1_130");
                    put("gift", "6_52");
                }},
                new HashMap<>() {{
                    put("raider", "1_196");
                    put("stormtrooper", "1_194");
                    put("tarkin", "1_179");
                }},
                30, 30,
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
    public void AGiftStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("gift").getBlueprint();

        assertEquals("A Gift", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    private void MoveDroidIntoChamber(VirtualTableScenario scn, PhysicalCardImpl gift, PhysicalCardImpl r2, PhysicalCardImpl from, PhysicalCardImpl chamber) {
        scn.MoveCardsToLSHand(gift);
        scn.MoveCardsToLocation(from, r2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(r2, chamber);
        scn.PassForceUseResponses();
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.DSPass();
    }

    @Test
    public void AGiftDeploysOnDroidJustMovedToAudienceChamberWhoGoesUndercover() {
        var scn = GetScenario();
        var r2 = scn.GetLSCard("r2");
        var chamber = scn.GetLSCard("chamber");
        var dune = scn.GetLSCard("dune");
        var gift = scn.GetLSCard("gift");

        scn.StartGame();
        //test1: attached to the droid; test2: droid is an Undercover spy
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(dune);
        MoveDroidIntoChamber(scn, gift, r2, dune, chamber);
        scn.LSPlayCard(gift);
        scn.LSChooseCard(r2);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(r2, gift)); //test1
        assertTrue(r2.isUndercover()); //test2
    }

    @Test
    public void AGiftReducesOpponentsForceDrainsAndBattleDestinyWhereverOpponentHasAnAlien() {
        var scn = GetScenario();
        var r2 = scn.GetLSCard("r2");
        var chamber = scn.GetLSCard("chamber");
        var cantina = scn.GetLSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var dune = scn.GetLSCard("dune");
        var gift = scn.GetLSCard("gift");
        var raider = scn.GetDSCard("raider");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        //test1: drain -1 with an alien; test2: not without one; test3: battle destiny -2
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(dune);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, raider);
        scn.MoveCardsToLocation(chamber, stormtrooper);
        var query = scn.game().getModifiersQuerying();
        assertEquals(2, query.getForceDrainAmount(scn.gameState(), cantina, VirtualTableScenario.DS), scn.epsilon);
        MoveDroidIntoChamber(scn, gift, r2, dune, chamber);
        scn.LSPlayCard(gift);
        scn.LSChooseCard(r2);
        scn.PassAllResponses();
        assertEquals(1, query.getForceDrainAmount(scn.gameState(), cantina, VirtualTableScenario.DS), scn.epsilon); //test1
        assertEquals(2, query.getForceDrainAmount(scn.gameState(), chamber, VirtualTableScenario.DS), scn.epsilon); //test2
        scn.MoveCardsToLocation(cantina, tarkin, luke);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(5);
        scn.DSInitiateBattle(cantina);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3, scn.GetDSTotalDestiny()); //test3
    }

    @Test
    public void AGiftIsCanceledWhenDroidLeavesTatooine() {
        var scn = GetScenario();
        var r2 = scn.GetLSCard("r2");
        var chamber = scn.GetLSCard("chamber");
        var dune = scn.GetLSCard("dune");
        var gift = scn.GetLSCard("gift");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(dune);
        MoveDroidIntoChamber(scn, gift, r2, dune, chamber);
        scn.LSPlayCard(gift);
        scn.LSChooseCard(r2);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r2);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(scn.IsAttachedTo(r2, gift));
        assertInZone(Zone.LOST_PILE, gift);
    }
}
