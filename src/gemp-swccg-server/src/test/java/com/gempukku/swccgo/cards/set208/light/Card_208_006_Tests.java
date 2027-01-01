package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rieekan", "208_6");
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("yavin", "1_135"); // Yavin 4
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room
                    put("corvette", "1_140"); // Corellian Corvette
                    put("corvette2", "1_140");
                    put("xwing", "1_146");
                    put("speeder", "104_3"); // Rebel Snowspeeder
                    put("trooper", "1_28"); // Rebel Trooper
                    put("nadon", "1_20"); // Momaw Nadon (an alien)
                    put("tibrin", "6_87"); // Tibrin
                    put("command", "3_57"); // Hoth: Echo Command Center (War Room)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("battery", "1_323"); // Turbolaser Battery
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralCarlistRieekanStatsAreCorrect() {
        /**
         * Title: General Carlist Rieekan
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: Rebel, Hoth, Warrior, Virtual Set 8
         * Keywords: General, Leader
         * Set: Virtual Set 8
         * Lore: One of the original founders of the Rebel Alliance. Former civilian strategist with the House of Organa. Somber leader of Echo Base.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("rieekan").getBlueprint();

        assertEquals("General Carlist Rieekan", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("One of the original founders of the Rebel Alliance. Former civilian strategist with the House of Organa. Somber leader of Echo Base.", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GeneralCarlistRieekanDeploysMinusOneOnlyToWarRoom() {
        for (boolean toWarRoom : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("warroom"));
            scn.MoveCardsToLSHand(scn.GetLSCard("rieekan"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSActivateForceCheat(5);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCard(scn.GetLSCard("rieekan"));
            scn.LSChooseCard(toWarRoom ? scn.GetLSCard("warroom") : scn.GetLSStartingLocation());
            scn.PassAllResponses();
            assertEquals(force - (toWarRoom ? 2 : 3), scn.GetLSForcePileCount());
        }
    }

    private VirtualTableScenario BattleAt(boolean atRebelBase, boolean rieekanAtWarRoom) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        var system = atRebelBase ? scn.GetLSCard("yavin") : scn.GetLSCard("tibrin");
        scn.MoveCardsToLocation(rieekanAtWarRoom ? scn.GetLSCard("warroom") : scn.GetLSStartingLocation(), scn.GetLSCard("rieekan"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("corvette"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.DSUseCardAction(scn.GetDSCard("battery"));
        return scn;
    }

    @Test
    public void GeneralCarlistRieekanAtWarRoomProtectsYourCapitalStarshipsAtRebelBaseSystemsFromWeapons() {
        //test1: a capital starship at Yavin 4 may not be targeted, a starfighter may; test2: at another system it may
        //test3: and with him elsewhere
        var scn = BattleAt(true, true);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("corvette"))); //test1
        scn = BattleAt(false, true);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("corvette"))); //test2
        scn = BattleAt(true, false);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("corvette"))); //test3
    }

    private int ForceUsedToMove(boolean rieekanAtWarRoom, String card, String from, String to) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        for (String site : List.of("command", "perimeter", "ridge")) scn.MoveLocationToTable(scn.GetLSCard(site));
        var warRoom = card.equals("speeder") ? scn.GetLSCard("command") : scn.GetLSCard("warroom");
        scn.MoveCardsToLocation(rieekanAtWarRoom ? warRoom : scn.GetLSCard("dunes"), scn.GetLSCard("rieekan"));
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard(card), scn.GetLSCard(to));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard(to), scn.GetLSCard(card));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void GeneralCarlistRieekanAtWarRoomLetsRebelsAndT47sMoveForFreeBetweenRebelBaseLocations() {
        //test1: a Rebel, from a related site to the War Room and back; test2: a T-47; test3: not an alien
        //test4: not when he is elsewhere
        assertEquals(0, ForceUsedToMove(true, "trooper", "throne", "warroom")); //test1
        assertEquals(0, ForceUsedToMove(true, "trooper", "warroom", "throne"));
        assertEquals(0, ForceUsedToMove(true, "speeder", "ridge", "perimeter")); //test2
        assertEquals(1, ForceUsedToMove(true, "nadon", "throne", "warroom")); //test3
        assertEquals(1, ForceUsedToMove(false, "trooper", "throne", "warroom")); //test4
    }
}
