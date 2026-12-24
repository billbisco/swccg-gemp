package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1116_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "1116_13");
                    put("wookiee", "7_50");
                    put("leia", "1_17");
                    put("ship", "1_140");
                    put("vehicle", "102_4");
                    put("kashyyyk", "1116_15");
                    put("forest", "1116_16");
                    put("grrr", "1116_14");
                    put("memorial", "7_3");
                    put("h1", "1_28");
                    put("h2", "1_28");
                    put("h3", "1_28");
                    put("h4", "1_28");
                    put("h5", "1_28");
                    put("h6", "1_28");
                    put("h7", "1_28");
                    put("h8", "1_28");
                }},
                new HashMap<>() {{
                    put("motti", "1_164");
                    put("snoova", "10_48");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                }},
                30,
                30,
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
    public void ChewbaccaOfKashyyykStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chewie").getBlueprint();
        assertEquals("Chewbacca Of Kashyyyk", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertEquals("Wookiee scout. Volunteered for Han's Endor strike team. Keeps his distance, but doesn't look like he's keeping his distance. Always thinks with his stomach.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.CHEWIE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void DeployForCost(boolean toKashyyyk, int cost) {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToHand(chewie);
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        var site = toKashyyyk ? forest : scn.GetLSStartingLocation();
        scn.LSDeployCard(chewie);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, chewie);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void ChewbaccaOfKashyyykDeploysForFourToKashyyyk() {
        DeployForCost(true, 4);
    }

    @Test
    public void ChewbaccaOfKashyyykDeploysForSixElsewhere() {
        DeployForCost(false, 6);
    }

    @Test
    public void ChewbaccaOfKashyyykAddsTwoToPowerOfWhatHePilots() {
        var scn = GetScenario();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var ship = scn.GetLSCard("ship");
        var vehicle = scn.GetLSCard("vehicle");
        var chewie = scn.GetLSCard("chewie");
        scn.StartGame();
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, ship);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vehicle);
        scn.BoardAsPassenger(ship, chewie);
        assertEquals(5, scn.GetPower(ship));
        scn.MoveCardsToLSHand(chewie);
        scn.BoardAsPilot(vehicle, chewie);
        assertEquals(4, scn.GetPower(vehicle));
    }

    private void CheckStack(String host, int bonus) {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var snoova = scn.GetDSCard("snoova");
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard(host));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee, snoova, leia);
        int power = scn.GetPower(wookiee), forfeit = scn.GetForfeit(wookiee);
        int dsPower = scn.GetPower(snoova), dsForfeit = scn.GetForfeit(snoova);
        scn.StackCardsOn(scn.GetLSCard(host), scn.GetLSCard("chewie"));
        assertEquals(power + bonus, scn.GetPower(wookiee));
        assertEquals(forfeit + bonus, scn.GetForfeit(wookiee));
        assertEquals(dsPower + bonus, scn.GetPower(snoova));
        assertEquals(dsForfeit + bonus, scn.GetForfeit(snoova));
        assertEquals(3, scn.GetPower(leia));
        assertEquals(6, scn.GetForfeit(leia));
    }

    @Test
    public void ChewbaccaOfKashyyykStackedOnGrrrghrrrghBoostsAllWookiees() {
        CheckStack("grrr", 1);
    }

    @Test
    public void ChewbaccaOfKashyyykStackedElsewhereDoesNotBoostWookiees() {
        CheckStack("memorial", 0);
    }

    @Test
    public void ChewbaccaOfKashyyykInPlayDoesNotBoostWookiees() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("grrr"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee);
        int power = scn.GetPower(wookiee);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        assertEquals(power, scn.GetPower(wookiee));
        assertEquals(7, scn.GetPower(scn.GetLSCard("chewie")));
    }

    private void FireAtChewie(int destiny, boolean hit) {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, chewie, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), rifle);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(7, scn.GetPower(chewie));
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(chewie);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertEquals(hit, chewie.isHit());
        assertEquals(hit ? 14 : 7, scn.GetPower(chewie));
    }

    @Test
    public void ChewbaccaOfKashyyykPowerIsDoubledWhileHit() {
        FireAtChewie(4, true);
    }

    @Test
    public void ChewbaccaOfKashyyykPowerIsNotDoubledByAMiss() {
        FireAtChewie(3, false);
    }

    private VirtualTableScenario BattleWithHand(int cardsInHand, String yours, String theirs, boolean chewieElsewhere) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(yours), scn.GetDSCard(theirs));
        if (chewieElsewhere)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"));
        scn.SkipToDSTurn(Phase.BATTLE);
        while (scn.GetLSHandCount() > 0)
            scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) scn.GetLSHand().getFirst());
        for (int i = 1; i <= cardsInHand; i++)
            scn.MoveCardsToLSHand(scn.GetLSCard("h" + i));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.PassDestinyDrawResponses();
        return scn;
    }

    @Test
    public void ChewbaccaOfKashyyykAddsOneDestinyToTotalPowerWithEightCardsInHand() {
        var scn = BattleWithHand(8, "chewie", "trooper", false);
        assertEquals(10, scn.GetLSTotalPower());
    }

    @Test
    public void ChewbaccaOfKashyyykAddsNoDestinyWithSevenCardsInHand() {
        var scn = BattleWithHand(7, "chewie", "trooper", false);
        assertEquals(7, scn.GetLSTotalPower());
    }

    @Test
    public void ChewbaccaOfKashyyykAddsDestinyToBattleOfYourOtherWookieeElsewhere() {
        var scn = BattleWithHand(8, "wookiee", "trooper", true);
        // Wookiee 4, +1 with an Imperial, destiny 3
        assertEquals(8, scn.GetLSTotalPower());
    }

    @Test
    public void ChewbaccaOfKashyyykAddsNoDestinyToBattleWithoutAWookiee() {
        var scn = BattleWithHand(8, "leia", "trooper", true);
        assertEquals(3, scn.GetLSTotalPower());
    }

    @Test
    public void ChewbaccaOfKashyyykAddsNoDestinyToBattleWithOnlyOpponentsWookiee() {
        var scn = BattleWithHand(8, "leia", "snoova", true);
        assertEquals(3, scn.GetLSTotalPower());
    }
}
