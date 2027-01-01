package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_202_002_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("slave", "12_180");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("raider", "202_2");
                    put("raider2", "202_2");
                    put("raiderOld", "112_5"); // Palace Raider
                    put("trooper", "1_28");
                    put("crawler", "1_150"); // Sandcrawler (transport vehicle)
                    put("ywing", "1_147");
                    put("tibrin", "6_87");
                    put("eisley", "1_133");
                }},
                new HashMap<>() {{
                    put("junkyard", "12_178"); // Tatooine: Watto's Junkyard
                    put("watto", "11_65"); // Watto
                    put("espa", "11_93"); // Tatooine: Mos Espa
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void PalaceRaiderStatsAreCorrect() {
        /**
         * Title: Palace Raider
         * Side: Light
         * Type: Alien
         * Uniqueness: UNRESTRICTED
         * Destiny: 2
         * Deploy: 2
         * Power: 1
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Premium, Pilot, Warrior, Virtual Set 2
         * Keywords: Smuggler
         * Set: Virtual Set 2
         * Lore: Smugglers from many worlds are hunted by the Empire for providing arms and supplies to the Alliance. The Outer Rim is their refuge.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("raider").getBlueprint();

        assertEquals("Palace Raider", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Smugglers from many worlds are hunted by the Empire for providing arms and supplies to the Alliance. The Outer Rim is their refuge.", card.getLore());
        assertEquals(ExpansionSet.SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start(boolean slave) {
        var scn = GetScenario();
        scn.StartGame();
        if (slave) {
            var objective = scn.GetDSCard("slave");
            scn.MoveCardsToDSSideOfTable(objective);
            objective.setObjectiveDeploymentComplete(true);
            scn.gameState().flipCard(scn.game(), objective, true);
            assertTrue(objective.isFlipped());
            scn.MoveLocationToTable(scn.GetDSCard("junkyard"));
            scn.MoveLocationToTable(scn.GetDSCard("espa"));
            scn.MoveCardsToLocation(scn.GetDSCard("junkyard"), scn.GetDSCard("watto"));
            scn.MoveCardsToLocation(scn.GetDSCard("espa"), scn.GetDSCard("st1"));
        }
        return scn;
    }

    private int CostToDeploy(String card, boolean slave, boolean raiderOnTable) {
        var scn = Start(slave);
        if (raiderOnTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("raider2"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard(card));
        return pile - scn.GetLSForcePileCount();
    }

    // You're A Slave? itself makes non-unique aliens such as Palace Raiders deploy +3
    @Test
    public void PalaceRaiderDeploysForThreeLessWhileYoureASlaveOnTable() {
        assertEquals(2, CostToDeploy("raider", false, false));
        assertEquals(2 + 3 - 3, CostToDeploy("raider", true, false));
        assertEquals(2 + 3, CostToDeploy("raiderOld", true, false));
    }

    @Test
    public void PalaceRaiderReducesOtherPalaceRaidersWhileYoureASlaveOnTable() {
        assertEquals(2, CostToDeploy("raiderOld", false, true));
        assertEquals(2 + 3 - 3, CostToDeploy("raiderOld", true, true));
        assertEquals(1, CostToDeploy("trooper", true, true));
    }

    @Test
    public void PalaceRaiderDrivingVehicleMakesItStronger() {
        //test1: driving; test2: another driver; test3: as a passenger
        var scn = Start(false);
        var crawler = scn.GetLSCard("crawler");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler);
        scn.BoardAsPilot(crawler, scn.GetLSCard("trooper"));
        assertEquals(3, scn.GetPower(crawler)); //test2
        assertEquals(3, scn.GetDefense(crawler));
        scn.BoardAsPassenger(crawler, scn.GetLSCard("raider"));
        assertEquals(3, scn.GetPower(crawler)); //test3
        assertEquals(3, scn.GetDefense(crawler));
        scn = Start(false);
        crawler = scn.GetLSCard("crawler");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler);
        scn.BoardAsPilot(crawler, scn.GetLSCard("raider"));
        assertEquals(6, scn.GetPower(crawler)); //test1
        assertEquals(4, scn.GetDefense(crawler));
    }

    @Test
    public void PalaceRaiderAddsTwoToPowerOfStarshipHePilots() {
        var scn = Start(false);
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("ywing"));
        int power = scn.GetPower(scn.GetLSCard("ywing"));
        int maneuver = scn.GetManeuver(scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("raider"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ywing")));
        assertEquals(maneuver, scn.GetManeuver(scn.GetLSCard("ywing")));
    }

    private int CostToMove(String driver) {
        var scn = Start(false);
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("crawler"));
        scn.BoardAsPilot(scn.GetLSCard("crawler"), scn.GetLSCard(driver));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        int pile = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("crawler"), scn.GetLSCard("eisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("crawler"));
        return pile - scn.GetLSForcePileCount();
    }

    @Test
    public void PalaceRaiderDrivenVehicleMovesForFree() {
        assertEquals(0, CostToMove("raider"));
        assertEquals(1, CostToMove("trooper"));
    }
}
