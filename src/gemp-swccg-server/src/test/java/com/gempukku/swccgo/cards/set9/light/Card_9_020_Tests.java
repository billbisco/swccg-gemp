package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kian", "9_20");
                    put("gray2", "9_70");
                    put("gold4", "7_142");
                    put("red5", "2_71");
                    put("xwing", "1_146");
                    put("cannon", "7_162");
                    put("biggs", "1_3");
                    put("speeder", "3_66");
                    put("marketplace", "12_85");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KinKianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kian").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GRAY_SQUADRON);
            add(Keyword.GUNNER);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    @Test
    public void KinKianAddsOneToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        //test1: a starship
        //test2: a vehicle
        var kian = scn.GetLSCard("kian");
        var red5 = scn.GetLSCard("red5");
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("marketplace"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red5);
        scn.MoveCardsToLocation(scn.GetLSCard("marketplace"), speeder);
        scn.BoardAsPilot(red5, kian);
        assertEquals(3 + 1, scn.GetPower(red5)); //test1
        scn.MoveCardsToLSHand(kian);
        scn.BoardAsPilot(speeder, kian);
        assertEquals(3 + 1, scn.GetPower(speeder)); //test2
    }

    /** Light Side fires an X-wing Laser Cannon for free at a TIE of maneuver 3 and draws the destiny. */
    private void LSFiresCannonAtTie(VirtualTableScenario scn, PhysicalCardImpl starship, int destiny) {
        var cannon = scn.GetLSCard("cannon");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, tie);
        scn.AttachCardsTo(starship, cannon);
        assertEquals(3, scn.GetManeuver(tie));
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(tie);
        scn.LSDecided(0);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void KinKianAddsTwoToWeaponDestinyDrawsOfYourStarshipHeIsAboard() {
        var scn = GetScenario();
        //test1: 2 + 2 is more than maneuver 3
        var kian = scn.GetLSCard("kian");
        var red5 = scn.GetLSCard("red5");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red5);
        scn.BoardAsPilot(red5, kian);
        LSFiresCannonAtTie(scn, red5, 2);
        assertTrue(tie.isHit()); //test1
    }

    @Test
    public void KinKianAddsNoMoreThanTwoToWeaponDestinyDraws() {
        var scn = GetScenario();
        //test1: 1 + 2 is not more than maneuver 3
        var kian = scn.GetLSCard("kian");
        var red5 = scn.GetLSCard("red5");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red5);
        scn.BoardAsPilot(red5, kian);
        LSFiresCannonAtTie(scn, red5, 1);
        assertFalse(tie.isHit()); //test1
    }

    @Test
    public void KinKianDoesNotAddToWeaponDestinyDrawsOfAnotherStarship() {
        var scn = GetScenario();
        var kian = scn.GetLSCard("kian");
        var red5 = scn.GetLSCard("red5");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red5, xwing);
        scn.BoardAsPilot(red5, kian);
        LSFiresCannonAtTie(scn, xwing, 2);
        assertFalse(tie.isHit());
    }

    private int LSForceDrainAtTibrin(VirtualTableScenario scn) {
        var system = scn.GetLSStartingLocation();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(system);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void KinKianAddsOneToYourForceDrainsWhereHeIsAboardUniqueGraySquadronYwing() {
        var scn = GetScenario();
        //test1: also as a passenger
        var kian = scn.GetLSCard("kian");
        var gray2 = scn.GetLSCard("gray2");
        var biggs = scn.GetLSCard("biggs");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), gray2);
        scn.BoardAsPilot(gray2, biggs);
        scn.BoardAsPassenger(gray2, kian);
        assertEquals(1 + 1, LSForceDrainAtTibrin(scn)); //test1
    }

    @Test
    public void KinKianDoesNotAddToForceDrainsAboardOtherYwing() {
        var scn = GetScenario();
        var kian = scn.GetLSCard("kian");
        var gold4 = scn.GetLSCard("gold4");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), gold4);
        scn.BoardAsPilot(gold4, kian);
        assertEquals(1, LSForceDrainAtTibrin(scn));
    }

    @Test
    public void KinKianDoesNotAddToForceDrainsAtOtherSystems() {
        var scn = GetScenario();
        var kian = scn.GetLSCard("kian");
        var gray2 = scn.GetLSCard("gray2");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gray2);
        scn.BoardAsPilot(gray2, kian);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
        assertEquals(1, LSForceDrainAtTibrin(scn));
    }
}
