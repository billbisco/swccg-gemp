package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("trooper", "1_28");
                    put("clash", "5_38"); // Clash Of Sabers
                }},
                new HashMap<>() {{
                    put("guard", "211_60");
                    put("grievous", "203_27"); // General Grievous
                    put("hand", "211_23"); // Invisible Hand
                    put("bridge", "211_20"); // Invisible Hand: Bridge
                    put("dantooine", "1_282");
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IGMagnaGuardStatsAreCorrect() {
        /**
         * Title: IG MagnaGuard
         * Side: Dark
         * Type: Droid
         * Uniqueness: RESTRICTED_3
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Armor: 4
         * Forfeit: 4
         * Icons: Droid, Warrior, Presence, Separatist, Episode I, Virtual Set 11
         * Keywords: Assassin, Magnaguard
         * Set: Virtual Set 11
         * Lore: Assassin. Trade Federation.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("guard").getBlueprint();

        assertEquals("IG MagnaGuard", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Assassin. Trade Federation.", card.getLore());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.WARRIOR);
            add(Icon.PRESENCE);
            add(Icon.SEPARATIST);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BATTLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASSASSIN);
            add(Keyword.MAGNAGUARD);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void IGMagnaGuardMakesGrievousDefenseValuePlusTwoHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("grievous"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("guard"));
        int before = scn.GetDefense(scn.GetDSCard("grievous"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"));
        assertEquals(before + 2, scn.GetDefense(scn.GetDSCard("grievous")));
    }

    private int BattleDestinies(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship), scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(scn.GetDSCard(ship), scn.GetDSCard("guard"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void IGMagnaGuardAboardInvisibleHandDrawsOneBattleDestinyIfUnableToOtherwise() {
        assertEquals(1, BattleDestinies("hand"));
        assertEquals(0, BattleDestinies("destroyer"));
    }

    @Test
    public void IGMagnaGuardAtInvisibleHandSiteDrawsOneBattleDestinyIfUnableToOtherwise() {
        for (boolean aboard : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("bridge"));
            var site = aboard ? scn.GetDSCard("bridge") : scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("guard"), scn.GetLSCard("trooper"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            assertEquals(aboard ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void IGMagnaGuardAboardInvisibleHandMakesCharactersHereImmuneToClashOfSabers() {
        //test1: at an Invisible Hand site; test2: at another site; test3: aboard the starship at a system; test4: not characters elsewhere
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("bridge"));
        scn.MoveCardsToLocation(scn.GetDSCard("bridge"), scn.GetDSCard("guard"), scn.GetDSCard("vader"));
        assertTrue(ImmuneTo(scn, scn.GetDSCard("vader"), Title.Clash_Of_Sabers)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"), scn.GetDSCard("vader"));
        assertFalse(ImmuneTo(scn, scn.GetDSCard("vader"), Title.Clash_Of_Sabers)); //test2
        scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("hand"));
        scn.BoardAsPassenger(scn.GetDSCard("hand"), scn.GetDSCard("guard"));
        scn.BoardAsPilot(scn.GetDSCard("hand"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("grievous"));
        assertTrue(ImmuneTo(scn, scn.GetDSCard("vader"), Title.Clash_Of_Sabers)); //test3
        assertFalse(ImmuneTo(scn, scn.GetDSCard("grievous"), Title.Clash_Of_Sabers)); //test4
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }
}
