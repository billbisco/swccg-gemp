package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("walex", "209_7");
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon (not a snub fighter)
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("kessel", "1_288"); // Kessel
                    put("dantooine", "1_282"); // Dantooine
                    put("vader", "1_168"); // Darth Vader
                    put("invisible", "211_23"); // Invisible Hand (not Imperial)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralWalexBlissexStatsAreCorrect() {
        /**
         * Title: General Walex Blissex
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 1
         * Ability: 2
         * Forfeit: 3
         * Icons: Rebel, Death Star Ii, Virtual Set 9
         * Keywords: General
         * Set: Virtual Set 9
         * Lore: Engineer who worked with Jan Dodonna to design the A-wing starfighter. Given honorary rank due to his service to the Rebellion.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("walex").getBlueprint();

        assertEquals("General Walex Blissex", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Engineer who worked with Jan Dodonna to design the A-wing starfighter. Given honorary rank due to his service to the Rebellion.", card.getLore());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean warRoom, String second, String dark) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(warRoom ? scn.GetLSCard("warroom") : scn.GetDSStartingLocation(), scn.GetLSCard("walex"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetLSCard("xwing"), scn.GetLSCard(second), scn.GetDSCard(dark));
        scn.BoardAsPilot(scn.GetDSCard(dark), scn.GetDSCard("vader"));
        return scn;
    }

    private int MoveCost(boolean warRoom, String second, String dark) {
        var scn = Table(warRoom, second, dark);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.MOVE);
        int pile = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard(dark), scn.GetDSCard("dantooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(dark));
        return pile - scn.GetDSForcePileCount();
    }

    @Test
    public void GeneralWalexBlissexMakesImperialStarshipsUseOneMoreForceToMoveAwayFromTwoSnubFighters() {
        assertEquals(2, MoveCost(true, "xwing2", "destroyer"));
        assertEquals(1, MoveCost(false, "xwing2", "destroyer"));
        assertEquals(1, MoveCost(true, "falcon", "destroyer"));
        assertEquals(1, MoveCost(true, "xwing2", "invisible"));
    }

    private VirtualTableScenario Battle(boolean warRoom, String second) {
        var scn = Table(warRoom, second, "destroyer");
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("kessel"));
        return scn;
    }

    @Test
    public void GeneralWalexBlissexLimitsOpponentToOneBattleDestinyWhichYouMayNotCancel() {
        var scn = Battle(true, "xwing2");
        assertEquals(1, scn.GetDSBattleDestinyLimit());
        assertTrue(scn.game().getModifiersQuerying().mayNotCancelBattleDestinyDraws(scn.gameState(), VirtualTableScenario.DS, VirtualTableScenario.LS, false));
        assertFalse(scn.game().getModifiersQuerying().mayNotCancelBattleDestinyDraws(scn.gameState(), VirtualTableScenario.LS, VirtualTableScenario.LS, false));
        for (boolean warRoom : new boolean[]{true, false}) {
            scn = Battle(warRoom, warRoom ? "falcon" : "xwing2");
            assertTrue(scn.GetDSBattleDestinyLimit() > 1);
            assertFalse(scn.game().getModifiersQuerying().mayNotCancelBattleDestinyDraws(scn.gameState(), VirtualTableScenario.DS, VirtualTableScenario.LS, false));
        }
    }
}
