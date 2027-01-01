package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_213_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ahsoka", "211_59");
                    put("ezra", "210_14");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("chamber", "213_28");
                    put("vader", "1_168");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MalachorSithTempleUpperChamberStatsAreCorrect() {
        /**
         * Title: Malachor: Sith Temple Upper Chamber
         * Side: Dark
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Underground, Interior Site, Planet, Virtual Set 13, Light Force, Dark Force
         * Set: Virtual Set 13
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("chamber").getBlueprint();

        assertEquals("Malachor: Sith Temple Upper Chamber", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.UNDERGROUND);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("chamber"), Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("chamber"), Icon.DARK_FORCE));
        assertEquals("While Ahsoka alone (or with Ezra) here, she is power +2.", card.getLocationLightSideGameText());
        assertEquals("Force drain +1 here. While Vader alone here, he is power +2.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Chamber() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        return scn;
    }

    @Test
    public void MalachorSithTempleUpperChamberIsForceDrainPlusOneForDarkSide() {
        var scn = Chamber();
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(1 + 1, DSDrain(scn, scn.GetDSCard("chamber")));
    }

    @Test
    public void MalachorSithTempleUpperChamberIsNotForceDrainPlusOneForLightSide() {
        var scn = Chamber();
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(2, LSDrain(scn, scn.GetDSCard("chamber")));
    }

    @Test
    public void MalachorSithTempleUpperChamberMakesVaderPowerPlusTwoWhileAloneHere() {
        //test1: alone here, also against an opponent; test2: with your other character; test3: alone elsewhere; test4: another character
        var scn = Chamber();
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        assertEquals(6 + 2, scn.GetPower(scn.GetDSCard("vader"))); //test1
        assertEquals(1, scn.GetPower(scn.GetLSCard("trooper")));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("storm"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader"))); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader"))); //test3
        assertEquals(1, scn.GetPower(scn.GetDSCard("storm"))); //test4
    }

    @Test
    public void MalachorSithTempleUpperChamberMakesAhsokaPowerPlusTwoWhileAloneOrWithEzraHere() {
        //test1: alone; test2: with Ezra; test3: with another character; test4: with Ezra and another; test5: elsewhere
        var scn = Chamber();
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("ahsoka"));
        assertEquals(5 + 2, scn.GetPower(scn.GetLSCard("ahsoka"))); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("ezra"));
        assertEquals(5 + 2, scn.GetPower(scn.GetLSCard("ahsoka"))); //test2
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("trooper"));
        assertEquals(5 + 2, scn.GetPower(scn.GetLSCard("ahsoka"))); //test4
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ezra"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("ahsoka"))); //test3
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ahsoka"), scn.GetLSCard("ezra"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("ahsoka"))); //test5
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }
}
