package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_221_071_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("resolute", "221_71");
                    put("anakin", "216_21"); // Anakin Skywalker, Jedi Knight
                    put("yularen", "221_45"); // Admiral Yularen
                    put("pilot", "1_27"); // Rebel Pilot
                    put("clone", "210_9"); // Clone Trooper ([Clone Army])
                    put("trooper", "1_28");
                    put("tatooine", "1_127");
                }},
                new HashMap<>(),
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ResoluteStatsAreCorrect() {
        /**
         * Title: Resolute
         * Side: Light
         * Type: Starship
         * Subtype: CAPITAL
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 6
         * Power: 7
         * Armor: 6
         * Hyperspeed: 4
         * Forfeit: 7
         * Icons: Starship, Scomp Link, Republic, Clone Army, Pilot, Nav Computer, Episode I, Virtual Set 21
         * Keywords: Ship Docking Capability
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("resolute").getBlueprint();

        assertEquals("Resolute", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SCOMP_LINK);
            add(Icon.REPUBLIC);
            add(Icon.CLONE_ARMY);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.VENATOR_CLASS_ATTACK_CRUISER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Aboard(String pilot, boolean asPilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("resolute"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("clone"), scn.GetLSCard("trooper"));
        if (pilot != null && asPilot) scn.BoardAsPilot(scn.GetLSCard("resolute"), scn.GetLSCard(pilot));
        else if (pilot != null) scn.BoardAsPassenger(scn.GetLSCard("resolute"), scn.GetLSCard(pilot));
        return scn;
    }

    @Test
    public void ResoluteCarriesFivePilotsPassengersVehiclesAndStarfighters() {
        var card = GetScenario().GetLSCard("resolute").getBlueprint();
        assertEquals(5, card.getPilotCapacity());
        assertEquals(5, card.getPassengerCapacity());
        assertEquals(5, card.getVehicleCapacity());
        assertEquals(5, card.getStarfighterOrTIECapacity());
    }

    @Test
    public void ResolutePermanentPilotProvidesAbilityOfTwo() {
        var scn = Aboard(null, true);
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("tatooine")));
    }

    @Test
    public void ResoluteIsImmuneToAttritionLessThanFiveOnlyWhileAnakinOrYularenPiloting() {
        //test1: Anakin or Yularen; test2: another pilot; test3: Yularen as a passenger
        for (String pilot : new String[]{"anakin", "yularen"}) {
            var scn = Aboard(pilot, true);
            assertEquals(5, ImmunityLessThan(scn, scn.GetLSCard("resolute")), scn.epsilon); //test1
        }
        var scn = Aboard("pilot", true);
        assertEquals(0, ImmunityLessThan(scn, scn.GetLSCard("resolute")), scn.epsilon); //test2
        scn = Aboard("yularen", false);
        assertEquals(0, ImmunityLessThan(scn, scn.GetLSCard("resolute")), scn.epsilon); //test3
    }

    @Test
    public void ResoluteAddsOneToPowerOfYourCloneArmyCardsAtRelatedSitesOnlyWhileAnakinOrYularenPiloting() {
        //test1: a [Clone Army] card; test2: another card; test3: with another pilot
        for (String pilot : new String[]{"anakin", "yularen"}) {
            var scn = Aboard(pilot, true);
            assertEquals(2 + 1, scn.GetPower(scn.GetLSCard("clone")), scn.epsilon); //test1
            assertEquals(1, scn.GetPower(scn.GetLSCard("trooper")), scn.epsilon); //test2
        }
        var scn = Aboard("pilot", true);
        assertEquals(2, scn.GetPower(scn.GetLSCard("clone")), scn.epsilon); //test3
    }

    @Test
    public void ResoluteDoesNotAddToPowerAtUnrelatedSite() {
        var scn = Aboard("yularen", true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("clone"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("clone")), scn.epsilon);
    }

    private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
