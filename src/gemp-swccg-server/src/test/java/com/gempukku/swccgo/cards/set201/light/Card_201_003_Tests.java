package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("melas", "201_3");
                    put("speeder", "224_21"); // StarSpeeder 3000
                    put("xwing", "1_146");
                    put("trooper", "1_28");
                    put("card1", "1_72");
                    put("card2", "1_74");
                    put("corvette", "1_140"); // Corellian Corvette
                    put("yavin", "1_135"); // Yavin 4
                    put("hoth", "3_55"); // Hoth
                    put("corridor", "224_13"); // Cloud City: Lower Corridor
                }},
                new HashMap<>() {{
                    put("speeder1000", "224_7"); // StarSpeeder 1000
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MelasStatsAreCorrect() {
        /**
         * Title: Melas
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 2
         * Ability: 4
         * Forfeit: 4
         * Icons: Alien, Special Edition, Pilot, Virtual Set 1
         * Keywords: Smuggler
         * Species: Sarkan
         * Set: Virtual Set 1
         * Lore: Sarkan smuggler. Smokes an Essoomian gruu pipe to heighten awareness. Exiled from his home planet of Sarka for displaying curiosity in other aliens. Misses his homeworld.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("melas").getBlueprint();

        assertEquals("Melas", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Sarkan smuggler. Smokes an Essoomian gruu pipe to heighten awareness. Exiled from his home planet of Sarka for displaying curiosity in other aliens. Misses his homeworld.", card.getLore());
        assertEquals(Species.SARKAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void MelasAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("corvette"));
        int power = scn.GetPower(scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("melas"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("corvette")));
    }

    @Test
    public void MelasMakesYourStarSpeedersDestinyPlusTwo() {
        var scn = Start();
        assertEquals(4, scn.GetDestiny(scn.GetLSCard("speeder")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("melas"));
        assertEquals(6, scn.GetDestiny(scn.GetLSCard("speeder")));
        assertEquals(2, scn.GetDestiny(scn.GetLSCard("xwing")));
        assertEquals(4, scn.GetDestiny(scn.GetDSCard("speeder1000")));
    }

    private int CostToMove(String ship, boolean melas) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        if (melas) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("melas"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard(ship));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard(ship), scn.GetLSCard("hoth"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("hoth"), scn.GetLSCard(ship));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MelasLetsYourStarSpeedersMoveForFree() {
        assertEquals(0, CostToMove("speeder", true));
        assertEquals(1, CostToMove("speeder", false));
        assertEquals(1, CostToMove("xwing", true));
    }

    @Test
    public void MelasMaySmokePipeOncePerTurn() {
        //test1: a card from hand goes to Used Pile; test2: power and defense value +2, may not move; test3: once per turn; test4: until end of turn
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("melas"), scn.GetLSCard("trooper"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card1"), scn.GetLSCard("card2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int power = scn.GetPower(scn.GetLSCard("melas")), defense = scn.GetDefense(scn.GetLSCard("melas"));
        scn.LSUseCardAction(scn.GetLSCard("melas"), "Place card from hand");
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card1")); //test1
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("melas"))); //test2
        assertEquals(defense + 2, scn.GetDefense(scn.GetLSCard("melas")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("melas"), "Place card from hand")); //test3
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("trooper")));
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("melas")));
        scn.SkipToDSTurn();
        assertEquals(power, scn.GetPower(scn.GetLSCard("melas"))); //test4
        assertEquals(defense, scn.GetDefense(scn.GetLSCard("melas")));
    }

    @Test
    public void MelasNeedsCardInHandToSmokePipe() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("melas"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(0, scn.GetLSHandCount());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("melas"), "Place card from hand"));
    }
}
