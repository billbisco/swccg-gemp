package com.gempukku.swccgo.rules.creatures;

import com.gempukku.swccgo.cards.textstates.OlderVmTexts;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.FerocityModifier;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Packs of creatures. Advanced Rulebook 1.7.1 and 2.0, chapter 9, "Creatures - Packhunters": "The lead creature is ferocity +X,
 * and each other creature is defense value +X"; also chapter 6, "Attacks - Packhunters Attacking". The current Advanced
 * Rulebook (2023) has only parasites and non-parasites; chapter 6, "Attacks - Creatures Attacking", lets each attack
 * separately. So only the formats of the older rulebooks have packs.
 */
public class PackRuleTests {
    private VirtualTableScenario scenario(String format) {
        var scn = new VirtualTableScenario(new HashMap<>() {{
            put("han", "1_11"); put("chewie", "2_3"); put("scurrier1", "7_52"); put("scurrier2", "7_52");
        }}, new HashMap<>() {{
            put("wart1", "7_213"); put("wart2", "7_213"); put("wart3", "7_213"); put("wampa", "3_93");
        }}, 20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, format);
        scn.StartGame();
        return scn;
    }

    private static float ferocity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getFerocity(scn.gameState(), card, null);
    }

    private static float defense(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getDefenseValue(scn.gameState(), card);
    }

    private static void finish(VirtualTableScenario scn) {
        scn.PassAllResponses();
        if (scn.gameState().getAttackState() != null) {
            scn.PassWeaponsSegmentActions();
            scn.PassAllResponses();
        }
    }

    @Test
    public void OnlyTheFormatsOfTheOlderRulebooksHavePacks() {
        for (String code : List.of("legacy", "premiere_ovs15", "premiere_ovs16", "premiere_ovs17", "premiere_block_6_1", "premiere_block_7_1",
                "premiere_block_7_3", "premiere_block_8_2", "premiere_block_8_3", "premiere_block_9_1"))
            assertTrue(code, VirtualTableScenario._formatLibrary.getFormat(code).hasPackRule());
        for (String code : List.of("open", "anything_goes", "premiere_se", "premiere_ovs9"))
            assertFalse(code, VirtualTableScenario._formatLibrary.getFormat(code).hasPackRule());
    }

    @Test
    public void ThePackAttacksOnceWithTheFerocityOfItsLeadCreature() {
        var scn = scenario("legacy");
        var site = scn.GetDSStartingLocation();
        var wart1 = scn.GetDSCard("wart1");
        var wart2 = scn.GetDSCard("wart2");
        var han = scn.GetLSCard("han");
        scn.MoveCardsToLocation(site, wart1, wart2, han);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(2, ferocity(scn, wart1), scn.epsilon);
        float defense = defense(scn, wart2);

        scn.DSUseCardAction(wart1);
        scn.PassAllResponses();
        var attack = scn.gameState().getAttackState();
        assertTrue(attack.getCardsAttacking().contains(wart1) && attack.getCardsAttacking().contains(wart2));
        assertEquals(2 + 2, ferocity(scn, wart1), scn.epsilon);
        assertEquals(0, ferocity(scn, wart2), scn.epsilon);
        assertEquals(defense, defense(scn, wart1), scn.epsilon);
        assertEquals(defense + 2, defense(scn, wart2), scn.epsilon);

        // 4 against Han's power of 3: one Rock Wart alone would not defeat him
        finish(scn);
        assertInZone(Zone.TOP_OF_LOST_PILE, han);
        assertEquals(2, ferocity(scn, wart2), scn.epsilon);
    }

    @Test
    public void EveryCreatureOfThePackHasMadeItsAttackForTheTurn() {
        var scn = scenario("legacy");
        var wart1 = scn.GetDSCard("wart1");
        var wart2 = scn.GetDSCard("wart2");
        var chewie = scn.GetLSCard("chewie");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wart1, wart2, chewie);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardActionAvailable(wart2));
        scn.DSUseCardAction(wart1);
        finish(scn);
        assertAtLocation(scn.GetDSStartingLocation(), chewie, wart1, wart2);
        while (!scn.GetDecidingPlayer().equals(VirtualTableScenario.DS)) scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(wart1));
        assertFalse(scn.DSCardActionAvailable(wart2));
    }

    @Test
    public void AtTheEndOfTheBattlePhaseThePackAttacksOnce() {
        var scn = scenario("legacy");
        var wart1 = scn.GetDSCard("wart1");
        var wart2 = scn.GetDSCard("wart2");
        var chewie = scn.GetLSCard("chewie");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wart1, wart2, chewie);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        scn.LSPass();
        int attacks = 0;
        boolean during = false;
        for (int i = 0; i < 60 && scn.GetCurrentPhase() == Phase.BATTLE; i++) {
            boolean now = scn.gameState().getAttackState() != null;
            if (now && !during) attacks++;
            during = now;
            if (scn.DSDecisionAvailable("required responses")) scn.DSChooseAction("Initiate attack");
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(1, attacks);
        assertAtLocation(scn.GetDSStartingLocation(), chewie, wart1, wart2);
    }

    @Test
    public void OnlyTheMostFerociousCreatureLeads() {
        var scn = scenario("legacy");
        var wart1 = scn.GetDSCard("wart1");
        var wart2 = scn.GetDSCard("wart2");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wart1, wart2, scn.GetLSCard("chewie"));
        scn.ApplyAdHocModifier(new FerocityModifier(scn.GetDSStartingLocation(), Filters.sameCardId(wart2), 1));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(wart1));
        assertTrue(scn.DSCardActionAvailable(wart2));
    }

    @Test
    public void AnAttackOnAPackIsAlwaysOnItsLeadCreatureAndOnlyThatIsLost() {
        var scn = scenario("legacy");
        var site = scn.GetDSStartingLocation();
        var wart1 = scn.GetDSCard("wart1");
        var wart2 = scn.GetDSCard("wart2");
        var wart3 = scn.GetDSCard("wart3");
        scn.MoveCardsToLocation(site, wart1, wart2, wart3);
        scn.ApplyAdHocModifier(new FerocityModifier(site, Filters.sameCardId(wart3), 1));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSChooseAction("Initiate attack on creature");
        scn.PassAllResponses();
        var attack = scn.gameState().getAttackState();
        assertEquals(3, attack.getCardsDefending().size());
        assertEquals(wart3, attack.getDefendingCreature());
        assertEquals(3 + 3, ferocity(scn, wart3), scn.epsilon);
        // Ferocity 6 and its own defense value, not that of the others
        assertEquals(6 + defense(scn, wart3), scn.game().getModifiersQuerying().getAttackTotal(scn.gameState(), true), scn.epsilon);
        scn.PrepareLSDestiny(7);
        scn.PassWeaponsSegmentActions();
        for (int i = 0; i < 20 && scn.gameState().getAttackState() != null; i++) {
            if (scn.LSDecisionAvailable("Do you want to draw")) scn.LSChooseYes();
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.TOP_OF_LOST_PILE, wart3);
        assertAtLocation(site, wart1, wart2);
    }

    @Test
    public void InCurrentFormatsEachCreatureAttacksSeparately() {
        var scn = scenario("open");
        var wart1 = scn.GetDSCard("wart1");
        var wart2 = scn.GetDSCard("wart2");
        var han = scn.GetLSCard("han");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wart1, wart2, han);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(wart1);
        scn.PassAllResponses();
        assertEquals(List.of(wart1), List.copyOf(scn.gameState().getAttackState().getCardsAttacking()));
        assertEquals(2, ferocity(scn, wart1), scn.epsilon);
        finish(scn);
        assertAtLocation(scn.GetDSStartingLocation(), han);
        while (!scn.GetDecidingPlayer().equals(VirtualTableScenario.DS)) scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(wart2));
    }

    @Test
    public void ThePackDefeatsAnotherCreatureWithItsLeadCreature() {
        for (String format : List.of("legacy", "open")) {
            var scn = scenario(format);
            var wart = scn.GetDSCard("wart1");
            var scurrier1 = scn.GetLSCard("scurrier1");
            var scurrier2 = scn.GetLSCard("scurrier2");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wart, scurrier1, scurrier2);
            boolean pack = format.equals("legacy");
            for (int i = 0; i < 40 && wart.getZone() == Zone.AT_LOCATION; i++) {
                if (scn.LSDecisionAvailable("Choose lead creature")) scn.LSChooseCard(scurrier1);
                else OlderVmTexts.step(scn);
            }
            for (int i = 0; i < 10 && scn.gameState().getAttackState() != null; i++) OlderVmTexts.step(scn);
            assertEquals(format, Zone.LOST_PILE, OlderVmTexts.zone(wart));
            // Alone it is 2 against 2, both are lost; a pack of two is 4 against 3
            int left = (scurrier1.getZone() == Zone.AT_LOCATION ? 1 : 0) + (scurrier2.getZone() == Zone.AT_LOCATION ? 1 : 0);
            assertEquals(format, pack ? 2 : 1, left);
        }
    }

    /** "Being the same species is determined by card title" (Advanced Rulebook, "Creatures - Selective"), not by the type line. */
    @Test
    public void SelectiveCreaturesOfDifferentSpeciesAttackEachOther() {
        for (String[] two : new String[][]{{"4_5", "4_111"}, {"7_52", "7_213"}, {"4_7", "4_113"}, {"7_52", "7_52"}}) {
            var scn = OlderVmTexts.scenario("L:one=" + two[0], (two[1].equals("7_52") ? "L" : "D") + ":two=" + two[1], "L:jungle=1_137");
            var one = scn.GetLSCard("one");
            var other = two[1].equals("7_52") ? scn.GetLSCard("two") : scn.GetDSCard("two");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("jungle"));
            scn.MoveCardsToLocation(scn.GetLSCard("jungle"), one, other);
            boolean attacked = false;
            for (int i = 0; i < 20 && scn.GetCurrentPhase().ordinal() < Phase.BATTLE.ordinal(); i++) {
                attacked |= scn.gameState().getAttackState() != null || one.getZone() != Zone.AT_LOCATION || other.getZone() != Zone.AT_LOCATION;
                OlderVmTexts.step(scn);
            }
            assertEquals(two[0] + " " + two[1], !one.getTitle().equals(other.getTitle()), attacked);
        }
    }
}
