package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_120_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("verrack", "1230_120");
                    put("homeone", "9_74");
                    put("tatooine", "1_127");
                    put("ackbar", "9_6");
                    put("haashn", "9_25"); // another Mon Calamari
                    put("corvette", "1_140");
                    put("xwing", "1_146"); // maneuver 4
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("cannon", "9_181"); // hits if destiny > defense value
                    put("devastator", "1_301");
                    put("tarkin", "1_179");
                }},
                10, 10,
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
    public void CaptainVerrackStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("verrack").getBlueprint();

        assertEquals("Captain Verrack", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Mon Calamari computer technician. Expert in power systems. His skills are desperately needed by Rebel fleet. Gunner.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUNNER);
            add(Keyword.CAPTAIN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CaptainVerrackAddsTwoToPowerOfAStarCruiserHePilots() {
        var scn = GetScenario();
        var verrack = scn.GetLSCard("verrack");
        var homeone = scn.GetLSCard("homeone");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, homeone);
        scn.BoardAsPilot(homeone, verrack);
        assertEquals(11, scn.GetPower(homeone));
    }

    @Test
    public void CaptainVerrackAddsOneToPowerOfOtherStarshipsHePilots() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, corvette);
        int power = scn.GetPower(corvette);
        scn.BoardAsPilot(corvette, scn.GetLSCard("verrack"));
        assertEquals(power + 1, scn.GetPower(corvette));
    }

    @Test
    public void CaptainVerrackOtherMonCalamariAtSameSystemAreForfeitPlusTwo() {
        var scn = GetScenario();
        var verrack = scn.GetLSCard("verrack");
        var haashn = scn.GetLSCard("haashn");
        var han = scn.GetLSCard("han");
        var homeone = scn.GetLSCard("homeone");
        var corvette = scn.GetLSCard("corvette");
        var tatooine = scn.GetLSCard("tatooine");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, homeone, corvette);

        //test1: aboard another starship at the same system
        //test2: himself and other species unaffected
        //test3: at a site with him, not at a system
        scn.BoardAsPilot(corvette, verrack);
        scn.BoardAsPilot(homeone, haashn, han);
        assertEquals(5, scn.GetForfeit(haashn)); //test1
        assertEquals(4, scn.GetForfeit(verrack)); //test2
        assertEquals(6, scn.GetForfeit(han)); //test2
        scn.MoveCardsToLocation(site, verrack, haashn);
        assertEquals(3, scn.GetForfeit(haashn)); //test3
    }

    /** Devastator draws a battle destiny of 5 against Light Side at Tatooine. */
    private int opponentsBattleDestinyWithVerrackAboard(String verracksShip, boolean withAckbar) {
        var scn = GetScenario();
        var tatooine = scn.GetLSCard("tatooine");
        var ship = scn.GetLSCard(verracksShip);
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship, scn.GetDSCard("devastator"));
        scn.BoardAsPilot(ship, scn.GetLSCard("verrack"), scn.GetLSCard("luke"));
        if (withAckbar)
            scn.BoardAsPassenger(ship, scn.GetLSCard("ackbar"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("tarkin"));
        scn.DSActivateForceCheat(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.DSExpectDecision("battle destiny?");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("battle destiny?");
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        assertEquals(3, scn.GetLSTotalDestiny());
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void CaptainVerrackAboardStarCruiserMakesOnlyOpponentsBattleDestinyMinusTwo() {
        assertEquals(3, opponentsBattleDestinyWithVerrackAboard("homeone", false));
    }

    @Test
    public void CaptainVerrackAboardOtherStarshipWithAckbarMakesOpponentsBattleDestinyMinusTwo() {
        assertEquals(3, opponentsBattleDestinyWithVerrackAboard("corvette", true));
    }

    @Test
    public void CaptainVerrackAboardOtherStarshipWithoutAckbarDoesNotReduceBattleDestiny() {
        assertEquals(5, opponentsBattleDestinyWithVerrackAboard("corvette", false));
    }

    /** A TIE cannon draws weapon destiny 6 against an X-wing (defense value 4). */
    private boolean tieCannonHitsWithVerrackAboard(String verracksShip) {
        var scn = GetScenario();
        var tatooine = scn.GetLSCard("tatooine");
        var ship = scn.GetLSCard(verracksShip);
        var tie = scn.GetDSCard("tie");
        var cannon = scn.GetDSCard("cannon");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship, xwing, tie);
        scn.BoardAsPilot(ship, scn.GetLSCard("verrack"));
        scn.AttachCardsTo(tie, cannon);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(xwing);
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw();
        return xwing.isHit();
    }

    @Test
    public void CaptainVerrackAboardStarCruiserMakesOpponentsWeaponDestinyMinusTwo() {
        assertFalse(tieCannonHitsWithVerrackAboard("homeone"));
    }

    @Test
    public void CaptainVerrackAboardOtherStarshipDoesNotReduceWeaponDestiny() {
        assertTrue(tieCannonHitsWithVerrackAboard("corvette"));
    }
}
