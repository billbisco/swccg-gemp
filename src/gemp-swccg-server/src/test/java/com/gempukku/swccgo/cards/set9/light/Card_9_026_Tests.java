package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("brit", "9_26");
                    put("panno", "9_27");
                    put("leia", "1_17");
                    put("scout", "8_5");
                    put("luke", "1_19");
                    put("warroom", "1_139");
                    put("throne", "1_138");
                    put("bay", "1_136");
                    put("yavin", "1_135");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("counter", "1_238");
                    put("tie", "1_304");
                    put("trooper", "1_194");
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
    public void MajorOlanderBritStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("brit").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MajorOlanderBritPowerAndForfeitPlusOneWhilePresentWithMajorPanno() {
        var scn = GetScenario();
        //test1: alone 2 and 3
        //test2: with Panno at the same site 3 and 4; Panno gets nothing
        //test3: Panno at another site does not count
        var brit = scn.GetLSCard("brit");
        var panno = scn.GetLSCard("panno");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, brit);
        assertEquals(2, scn.GetPower(brit)); //test1
        assertEquals(3, scn.GetForfeit(brit));
        scn.MoveCardsToLocation(site, panno);
        assertEquals(3, scn.GetPower(brit)); //test2
        assertEquals(4, scn.GetForfeit(brit));
        assertEquals(2, scn.GetPower(panno));
        assertEquals(4, scn.GetForfeit(panno));
        scn.MoveCardsToLocation(chasm, panno);
        assertEquals(2, scn.GetPower(brit)); //test3
        assertEquals(3, scn.GetForfeit(brit));
    }

    @Test
    public void MajorOlanderBritAddsOneBattleDestinyWithMajorPannoAtASite() {
        var scn = GetScenario();
        //test1: their total ability of 3 would not draw any
        var brit = scn.GetLSCard("brit");
        var panno = scn.GetLSCard("panno");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, brit, panno, trooper);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetLSBattleDestinyCount()); //test1
    }

    @Test
    public void MajorOlanderBritAddsNoBattleDestinyWithoutMajorPanno() {
        var scn = GetScenario();
        var brit = scn.GetLSCard("brit");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, brit, trooper);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void MajorOlanderBritAddsNoBattleDestinyWithMajorPannoAtASystem() {
        var scn = GetScenario();
        //test1: passengers do not add ability for drawing battle destiny
        var brit = scn.GetLSCard("brit");
        var panno = scn.GetLSCard("panno");
        var yavin = scn.GetLSCard("yavin");
        var corvette = scn.GetLSCard("corvette");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, corvette, tie);
        scn.BoardAsPassenger(corvette, brit, panno);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        assertEquals(0, scn.GetLSBattleDestinyCount()); //test1
    }

    /** Light Side drains at the Yavin 4 docking bay with the drainer there and Dark Side plays Counter Assault; returns the number of destinies Counter Assault drew. */
    private int LSDrainsYavinDockingBayAndDSPlaysCounterAssault(VirtualTableScenario scn, PhysicalCardImpl britSite, PhysicalCardImpl drainer) {
        var brit = scn.GetLSCard("brit");
        var bay = scn.GetLSCard("bay");
        var counter = scn.GetDSCard("counter");
        scn.MoveLocationToTable(bay);
        if (britSite != bay)
        scn.MoveLocationToTable(britSite);
        scn.MoveCardsToLocation(britSite, brit);
        scn.MoveCardsToLocation(bay, drainer);
        scn.MoveCardsToDSHand(counter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.LSForceDrainAt(bay);
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSPlayCard(counter);
        scn.PassAllResponses();
        return reserve - scn.GetDSReserveDeckCount();
    }

    @Test
    public void MajorOlanderBritCancelsCounterAssaultAtRelatedSiteWithYourSpy() {
        var scn = GetScenario();
        //test1: Counter Assault has no effect
        //test2: the Force drain goes on
        var leia = scn.GetLSCard("leia");
        var warroom = scn.GetLSCard("warroom");

        scn.StartGame();
        int drawn = LSDrainsYavinDockingBayAndDSPlaysCounterAssault(scn, warroom, leia);
        assertEquals(0, drawn); //test1
        scn.DSExpectDecision("Force to lose"); //test2
    }

    @Test
    public void MajorOlanderBritCancelsCounterAssaultAtRelatedSiteWithYourScout() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var warroom = scn.GetLSCard("warroom");

        scn.StartGame();
        int drawn = LSDrainsYavinDockingBayAndDSPlaysCounterAssault(scn, warroom, scout);
        assertEquals(0, drawn);
        scn.DSExpectDecision("Force to lose");
    }

    @Test
    public void MajorOlanderBritDoesNotCancelCounterAssaultWithoutYourSpyOrScoutThere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var warroom = scn.GetLSCard("warroom");

        scn.StartGame();
        int drawn = LSDrainsYavinDockingBayAndDSPlaysCounterAssault(scn, warroom, luke);
        assertEquals(1, drawn);
    }

    @Test
    public void MajorOlanderBritDoesNotCancelCounterAssaultAwayFromScompLink() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var throne = scn.GetLSCard("throne");

        scn.StartGame();
        int drawn = LSDrainsYavinDockingBayAndDSPlaysCounterAssault(scn, throne, leia);
        assertEquals(1, drawn);
    }
}
