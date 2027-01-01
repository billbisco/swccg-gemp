package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_205_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("narthax", "7_205");
                    put("snow", "3_91");
                    put("warrior", "1_194");
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("storm", "3_104");
                    put("precise", "1_265");
                    put("blaster1", "1_317");
                    put("blaster2", "1_317");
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
    public void SergeantNarthaxStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("narthax").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SNOWTROOPER);
        }});
    }

    @Test
    public void SergeantNarthaxIsPowerMinusOneWhenNotOnHoth() {
        var scn = GetScenario();
        var narthax = scn.GetDSCard("narthax");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, narthax);
        assertEquals(3, scn.GetPower(narthax));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), narthax);
        assertEquals(3 - 1, scn.GetPower(narthax));
    }

    private void CheckBattleDestinies(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl companion, int count) {
        var luke = scn.GetLSCard("luke");
        var narthax = scn.GetDSCard("narthax");
        scn.MoveCardsToLocation(site, narthax, companion, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(count, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void SergeantNarthaxAddsOneBattleDestinyInBattleOnHothWithAnotherSnowtrooper() {
        var scn = GetScenario();
        var snow = scn.GetDSCard("snow");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        CheckBattleDestinies(scn, perimeter, snow, 1);
    }

    @Test
    public void SergeantNarthaxAddsNoBattleDestinyWithoutAnotherSnowtrooper() {
        var scn = GetScenario();
        var warrior = scn.GetDSCard("warrior");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        CheckBattleDestinies(scn, perimeter, warrior, 0);
    }

    @Test
    public void SergeantNarthaxAddsNoBattleDestinyWhenNotOnHoth() {
        var scn = GetScenario();
        var snow = scn.GetDSCard("snow");

        scn.StartGame();
        CheckBattleDestinies(scn, scn.GetDSStartingLocation(), snow, 0);
    }

    private void PutIceStormOnNorthRidge(VirtualTableScenario scn, PhysicalCardImpl narthaxsSite) {
        var luke = scn.GetLSCard("luke");
        var narthax = scn.GetDSCard("narthax");
        var snow = scn.GetDSCard("snow");
        var warrior = scn.GetDSCard("warrior");
        var ridge = scn.GetDSCard("ridge");
        var storm = scn.GetDSCard("storm");
        scn.MoveCardsToLocation(narthaxsSite, narthax);
        scn.MoveCardsToLocation(ridge, snow, warrior, luke);
        scn.AttachCardsTo(ridge, storm);
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void SergeantNarthaxMakesYourSnowtroopersImmuneToIceStormWhileOnHoth() {
        var scn = GetScenario();
        //test1: a snowtrooper at any site, but no other character
        var luke = scn.GetLSCard("luke");
        var snow = scn.GetDSCard("snow");
        var warrior = scn.GetDSCard("warrior");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        PutIceStormOnNorthRidge(scn, perimeter);
        assertFalse(snow.isMissing()); //test1
        assertTrue(warrior.isMissing());
        assertTrue(luke.isMissing());
    }

    @Test
    public void SergeantNarthaxDoesNotMakeSnowtroopersImmuneToIceStormWhenNotOnHoth() {
        var scn = GetScenario();
        var snow = scn.GetDSCard("snow");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        PutIceStormOnNorthRidge(scn, scn.GetDSStartingLocation());
        assertTrue(snow.isMissing());
    }

    private void PlayPreciseAttackAt(VirtualTableScenario scn, PhysicalCardImpl battleSite, PhysicalCardImpl narthaxsSite) {
        var luke = scn.GetLSCard("luke");
        var narthax = scn.GetDSCard("narthax");
        var snow = scn.GetDSCard("snow");
        var warrior = scn.GetDSCard("warrior");
        var precise = scn.GetDSCard("precise");
        var blaster1 = scn.GetDSCard("blaster1");
        var blaster2 = scn.GetDSCard("blaster2");
        scn.MoveCardsToLocation(narthaxsSite, narthax);
        scn.MoveCardsToLocation(battleSite, snow, warrior, luke);
        scn.AttachCardsTo(snow, blaster1);
        scn.AttachCardsTo(warrior, blaster2);
        scn.MoveCardsToDSHand(precise);
        scn.DSStartBattleAndSkipToWeaponsSegment(battleSite);
        scn.EnsureDSForcePile(4);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(precise);
        scn.DSChooseCard(luke);
        scn.DSChooseCards(blaster1, blaster2);
        scn.PassAllResponses();
        scn.DSExpectDecision("applies first");
        scn.DSChooseCard(blaster1);
        scn.PassAllResponses();
    }

    @Test
    public void SergeantNarthaxMakesPreciseAttackAtRelatedSiteUsedInterrupt() {
        var scn = GetScenario();
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var precise = scn.GetDSCard("precise");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        PlayPreciseAttackAt(scn, perimeter, ridge);
        assertInZone(Zone.USED_PILE, precise);
    }

    @Test
    public void SergeantNarthaxLeavesPreciseAttackElsewhereALostInterrupt() {
        var scn = GetScenario();
        var perimeter = scn.GetDSCard("perimeter");
        var precise = scn.GetDSCard("precise");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        PlayPreciseAttackAt(scn, scn.GetDSStartingLocation(), perimeter);
        assertInZone(Zone.LOST_PILE, precise);
    }
}
