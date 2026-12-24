package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_8_119_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scramble", "4_37");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "8_119");
                    put("scout", "8_92");
                    put("blaster", "8_179");
                    put("comlink", "1_201");
                    put("rack", "1_211");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("vader", "1_168");
                    put("imp", "1_317");
                    put("gear2", "1_210");
                }},
                15, 15,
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
    public void BikerScoutGearStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Deploys the card, passes the opponent's action, and returns how much Force that used. The target is null for a card that deploys on table. */
    private int DSForceSpentToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        if (target != null) {
            scn.DSChooseCard(target);
        }
        scn.PassAllResponses();
        scn.LSPass();
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void BikerScoutGearGivesBikerScoutsArmorThree() {
        var scn = GetScenario();
        //test1: defense value 3 instead of ability 1
        //test2: a stormtrooper is unchanged
        var scout = scn.GetDSCard("scout");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout, trooper);
        assertEquals(1, scn.GetDefense(scout));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertEquals(3, scn.GetDefense(scout)); //test1
        assertEquals(1, scn.GetDefense(trooper)); //test2
    }

    @Test
    public void BikerScoutGearMakesScoutBlasterComlinkAndBlasterRackDeployFree() {
        var scn = GetScenario();
        //test1: free with it
        //test2: Comlink costs 1 without it
        var gear = scn.GetDSCard("card");
        var scout = scn.GetDSCard("scout");
        var blaster = scn.GetDSCard("blaster");
        var comlink = scn.GetDSCard("comlink");
        var rack = scn.GetDSCard("rack");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout, trooper);
        scn.MoveCardsToDSHand(comlink, blaster, rack);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, DSForceSpentToDeploy(scn, comlink, trooper)); //test2
        scn.MoveCardsToDSHand(comlink);
        scn.MoveCardsToDSSideOfTable(gear);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(0, DSForceSpentToDeploy(scn, comlink, trooper)); //test1
        assertEquals(0, DSForceSpentToDeploy(scn, blaster, trooper));
        assertEquals(0, DSForceSpentToDeploy(scn, rack, null));
    }

    /** Vader (+1 to each battle destiny) battles Luke and draws the card; returns the total. */
    private int BattleDestinyWhenDrawing(PhysicalCardImpl drawn, VirtualTableScenario scn, boolean withGear) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (withGear) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        }
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(drawn);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void BikerScoutGearAddsTwoToThoseCardsWhenDrawnForBattleDestiny() {
        //test1: Comlink (3) is 5, plus Vader's 1
        //test2: a Blaster Rifle (3) stays 3, plus Vader's 1
        //test3: Comlink without Biker Scout Gear
        var scn = GetScenario();
        assertEquals(6, BattleDestinyWhenDrawing(scn.GetDSCard("comlink"), scn, true)); //test1
        var scn2 = GetScenario();
        assertEquals(4, BattleDestinyWhenDrawing(scn2.GetDSCard("rifle"), scn2, true)); //test2
        var scn3 = GetScenario();
        assertEquals(4, BattleDestinyWhenDrawing(scn3.GetDSCard("comlink"), scn3, false)); //test3
    }

    @Test
    public void BikerScoutGearMakesBikerScoutsImmuneToScramble() {
        var scn = GetScenario();
        //test1: Scramble keeps the scout's ability from counting for battle destiny
        //test2: with the gear it counts
        var scout = scn.GetDSCard("scout");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("scramble"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout);
        assertEquals(0, scn.GetBattleDestinyAbility(scout)); //test1
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertEquals(1, scn.GetBattleDestinyAbility(scout)); //test2
    }

    @Test
    public void BikerScoutGearIsImmuneToAlter() {
        var scn = GetScenario();
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }
}
