package com.gempukku.swccgo.senatebattle;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.PrintedSenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.Senator;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import com.gempukku.swccgo.senatebattle.SenateBattleTableTests.Battle;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Senate Politics by the printed rules. */
public class PrintedSenateBattleTests {
    private static final String LIGHT = "light", DARK = "~dark";
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    /** A turn of this side with an empty hand on both sides and 10 Force each. */
    private static Battle turn(String first) {
        for (long seed = 1; seed < 200; seed++) {
            Battle battle = new Battle("amidala", "lottdod", SenateBattleTable.FULL_GAME, SenateBattleMotions.get().all(), true, seed, false, true);
            if (!battle.asked().equals(first))
                continue;
            assertEquals("nobody is asked for a position", "turn", battle.table.getAsk(first));
            for (String seat : List.of(LIGHT, DARK)) {
                battle.emptyHand(seat);
                battle.force(seat, 10);
            }
            return battle;
        }
        throw new AssertionError(first + " never begins");
    }

    /** Asks again after something was changed behind the side's back. */
    private static void refresh(Battle battle, String seat) {
        List<PhysicalCard> hand = new ArrayList<>(battle.game.getGameState().getHand(seat));
        battle.force(seat, 11);
        battle.choose(seat, "draw");
        for (PhysicalCard card : new ArrayList<>(battle.game.getGameState().getHand(seat)))
            if (!hand.contains(card)) {
                battle.game.getGameState().removeCardsFromZone(List.of(card));
                battle.game.getGameState().addCardToTopOfZone(card, Zone.RESERVE_DECK, seat);
            }
    }

    private static PrintedSenateBattleTable table(Battle battle) {
        return (PrintedSenateBattleTable) battle.table;
    }

    @Test
    public void whatIsPrintedIsWhatCounts() {
        PrintedSenateBattleTable table = table(turn(LIGHT));
        for (Politician politician : Politician.values()) {
            SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(politician.getBlueprintId());
            String name = politician.name();
            assertEquals(name + " is a senator", card.hasKeyword(Keyword.SENATOR), PrintedSenateBattleTable.isSenator(politician));
            boolean leader = card.hasKeyword(Keyword.LEADER) && card.getAbility() < 4;
            if (PrintedSenateBattleTable.isLeaderOfWar(politician)) {
                assertTrue(name, leader);
                assertEquals("+2 from each Objective", 4, table.politicsOf(politician));
            } else if (card.hasPoliticsAttribute())
                assertEquals(name, card.getPolitics(), table.politicsOf(politician), 0.01);
            else
                assertEquals(name, 0, table.politicsOf(politician));
            for (Agenda agenda : Agenda.values())
                assertEquals(name + " " + agenda, printed(card, agenda), table.agendasOf(politician).contains(agenda));
            assertFalse(name, table.textOf(politician).isEmpty());
        }
    }

    /** "Agendas: justice, peace." */
    private static boolean printed(SwccgCardBlueprint card, Agenda agenda) {
        String text = card.getGameText() == null ? "" : card.getGameText();
        return text.startsWith("Agenda") && text.substring(0, text.indexOf('.')).contains(agenda.getHumanReadable().toLowerCase());
    }

    @Test
    public void everyDeckIsPlayable() {
        for (SenateBattleLeaders.Entry leader : SenateBattleLeaders.get().all()) {
            assertEquals(leader.getId(), 26, leader.getPrintedCards().size());
            assertFalse(leader.getId(), leader.getPrintedCards().contains(leader.getPolitician().getBlueprintId()));
            int senators = 0;
            for (String card : leader.getPrintedCards()) {
                Politician politician = Politician.forBlueprint(card);
                assertTrue(card, politician != null || Tactic.forBlueprint(card) != null);
                assertEquals(leader.getSide(), LIBRARY.getSwccgoCardBlueprint(card).getSide());
                assertTrue(leader.getId() + " " + card, Collections.frequency(leader.getPrintedCards(), card) <= 2);
                senators += politician != null && PrintedSenateBattleTable.isSenator(politician) ? 1 : 0;
                // drains, bribes and borrowed texts are not in this version
                assertFalse(card, politician == null && Set.of(Tactic.OUTRAGE, Tactic.DEFER, Tactic.CREDITS, Tactic.REDRAW, Tactic.WIPE_THEM_OUT, Tactic.BODYGUARD, Tactic.BRAIN_DEAD, Tactic.KEDER).contains(Tactic.forBlueprint(card)));
            }
            assertTrue(leader.getId() + " has " + senators, senators >= 7);
        }
    }

    @Test
    public void theObjectiveFlipsWithTheSenators() {
        Battle battle = turn(LIGHT);
        PrintedSenateBattleTable table = table(battle);
        assertEquals("12_88", table.getObjective(battle.side(LIGHT)));
        assertEquals("12_179", table.getObjective(battle.side(DARK)));
        battle.joins(LIGHT, Politician.YARUA);
        battle.joins(LIGHT, Politician.LEIA);
        refresh(battle, LIGHT);
        assertFalse("two senators without a peace agenda; Amidala is none", table.isFlipped(battle.side(LIGHT)));
        battle.joins(LIGHT, Politician.TENDAU_BENDON);
        refresh(battle, LIGHT);
        assertTrue("three senators", table.isFlipped(battle.side(LIGHT)));
        assertEquals("12_88_BACK", table.getObjective(battle.side(LIGHT)));
        assertNotNull(battle.last("flip"));
        battle.side(LIGHT).leave(battle.side(LIGHT).find(Politician.YARUA));
        refresh(battle, LIGHT);
        assertTrue("two are enough to keep it", table.isFlipped(battle.side(LIGHT)));
        battle.side(LIGHT).leave(battle.side(LIGHT).find(Politician.LEIA));
        refresh(battle, LIGHT);
        assertFalse(table.isFlipped(battle.side(LIGHT)));
    }

    @Test
    public void twoSenatorsFlipItWithTheRightAgenda() {
        Battle battle = turn(DARK);
        battle.joins(DARK, Politician.YEB_YEB_ADEMTHORN);
        refresh(battle, DARK);
        assertTrue("Lott Dod has a blockade agenda", table(battle).isFlipped(battle.side(DARK)));
    }

    @Test
    public void theFlippedObjectiveFetchesAttacksAndClears() {
        Battle battle = turn(LIGHT);
        battle.effect(LIGHT, Tactic.SUBTRACT);
        PhysicalCard senator = battle.toHand(LIGHT, Politician.HOROX_RYYDER);
        battle.game.getGameState().removeCardsFromZone(List.of(senator));
        battle.game.getGameState().addCardToZone(senator, Zone.SIDE_OF_TABLE, LIGHT);
        battle.side(LIGHT).getEffects().get(0).setSenator(senator);
        battle.joins(LIGHT, Politician.YARUA);
        battle.joins(LIGHT, Politician.TENDAU_BENDON);
        battle.toHand(DARK, Tactic.VOTE_NOW);
        battle.toHand(DARK, Tactic.MIGHT);
        battle.toHand(DARK, Tactic.ADD);
        refresh(battle, LIGHT);
        assertTrue("an order agenda is on it", battle.can(LIGHT, "effect_12_40_theirs"));
        battle.choose(LIGHT, "objective_random");
        assertEquals(1, battle.hand(DARK));
        assertEquals(7, battle.force(LIGHT));
        assertFalse("once in a turn", battle.can(LIGHT, "objective_random"));
        battle.choose(LIGHT, "objective_fetch");
        battle.chooseCard(LIGHT, "12_48");
        assertEquals(1, battle.hand(LIGHT));
        battle.choose(LIGHT, "objective_clear");
        assertFalse("it can be used again", battle.side(LIGHT).getEffects().get(0).isUsed());
        assertFalse(senator.getZone() == Zone.SIDE_OF_TABLE);
        assertFalse(battle.can(LIGHT, "effect_12_40_theirs"));
    }

    @Test
    public void aSenatorComesBackFromAPoliticalEffect() {
        Battle battle = turn(LIGHT);
        battle.effect(LIGHT, Tactic.ADD);
        PhysicalCard senator = battle.toHand(LIGHT, Politician.YARUA);
        battle.game.getGameState().removeCardsFromZone(List.of(senator));
        battle.game.getGameState().addCardToZone(senator, Zone.SIDE_OF_TABLE, LIGHT);
        battle.side(LIGHT).getEffects().get(0).setSenator(senator);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "deploy_back");
        assertNotNull(battle.side(LIGHT).find(Politician.YARUA));
        assertFalse(battle.side(LIGHT).getEffects().get(0).isUsed());
    }

    @Test
    public void onlySenatorsAndAmidalaGoOnPoliticalEffects() {
        Battle battle = turn(LIGHT);
        battle.effect(LIGHT, Tactic.ADD);
        battle.joins(LIGHT, Politician.PALPATINE);
        battle.toHand(LIGHT, Politician.VALORUM);
        battle.toHand(LIGHT, Politician.HOROX_RYYDER);
        battle.end(LIGHT);
        battle.end(DARK);
        assertEquals("drawn", battle.table.getAsk(LIGHT));
        assertEquals("Ryyder, not Valorum", 1, battle.table.getOptions(LIGHT).stream().filter(o -> o.action().equals("add_use")).count());
        int before = battle.table.getDrawn().getValue();
        battle.choose(LIGHT, "add_use");
        assertEquals(before + 3, battle.last("change").getExtra().get("value"));
    }

    @Test
    public void theRetrievalIsOncePerGameAndCannotBeSensed() {
        Battle battle = turn(LIGHT);
        battle.side(LIGHT).addDamage(9);
        battle.joins(LIGHT, Politician.PALPATINE);
        battle.joins(DARK, Politician.ORN_FREE_TAA);
        battle.toHand(DARK, Tactic.SENSE);
        battle.toHand(LIGHT, Tactic.MIGHT);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "might_retrieve");
        assertEquals("nobody is asked about Sense", LIGHT, battle.asked());
        assertEquals("one senator; Amidala is none", 8, battle.side(LIGHT).getDamage());
        battle.toHand(LIGHT, Tactic.MIGHT);
        battle.table.getDelegation(LIGHT);
        refresh(battle, LIGHT);
        assertFalse(battle.can(LIGHT, "might_retrieve"));
    }

    @Test
    public void accusationsAreLost() {
        Battle battle = turn(LIGHT);
        Senator target = battle.joins(DARK, Politician.TIKKES);
        PhysicalCard card = battle.toHand(LIGHT, Tactic.ACCUSATIONS);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "accusations", target);
        assertEquals(0, battle.table.politics(target));
        assertEquals(Zone.LOST_PILE, card.getZone() == Zone.TOP_OF_LOST_PILE ? Zone.LOST_PILE : card.getZone());
    }

    @Test
    public void theGuardHelpsASenatorAndHurtsRuneHaako() {
        Battle battle = turn(DARK);
        Senator orn = battle.joins(DARK, Politician.ORN_FREE_TAA), rune = battle.joins(DARK, Politician.RUNE_HAAKO);
        assertEquals("Lott Dod: +2", 8, battle.table.forfeit(rune));
        battle.joins(DARK, Politician.GUARD_DARK);
        refresh(battle, DARK);
        assertEquals("without politics", 0, battle.table.forfeit(rune));
        battle.choose(DARK, "guard_dark", orn);
        assertEquals(4, battle.table.politics(orn));
        assertFalse("once in a turn", battle.can(DARK, "guard_dark"));
    }

    @Test
    public void lobbyingWorksOnEverybodyWithPolitics() {
        Battle battle = turn(LIGHT);
        Senator tarkin = battle.joins(DARK, Politician.TARKIN), orn = battle.joins(DARK, Politician.ORN_FREE_TAA);
        refresh(battle, LIGHT);
        battle.next(LIGHT, 5);
        assertTrue(battle.can(LIGHT, "lobby", tarkin) && battle.can(LIGHT, "lobby", orn));
        battle.choose(LIGHT, "lobby", tarkin);
        assertTrue(tarkin.hasCrossed());
        assertEquals("Amidala and Tarkin", 2 + 4, battle.table.politics(battle.side(LIGHT)));
    }

    @Test
    public void leiaCountsForBothObjectives() {
        Battle battle = turn(LIGHT);
        assertEquals(4, battle.table.politics(battle.joins(LIGHT, Politician.LEIA)));
    }

    @Test
    public void amidalaIsImmuneToLittleAttrition() {
        Battle battle = turn(DARK);
        Senator orn = battle.joins(DARK, Politician.ORN_FREE_TAA), amidala = battle.side(LIGHT).getLeaderOnFloor();
        assertEquals(3, table(battle).immunity(amidala));
        assertEquals(0, table(battle).immunity(orn));
    }

    /** Ten decks against each other, by the computer and by chance: every game comes to an end. */
    @Test
    public void everyGameEnds() {
        int games = 0, flips = 0;
        for (SenateBattleLeaders.Entry light : SenateBattleLeaders.get().all())
            if (light.getSide() == Side.LIGHT)
                for (SenateBattleLeaders.Entry dark : SenateBattleLeaders.get().opponentsOf(light))
                    for (Set<String> clever : List.of(Set.of(LIGHT, DARK), Set.<String>of())) {
                        Battle battle = new Battle(light.getId(), dark.getId(), games % 2 == 0 ? 4 : 2, SenateBattleMotions.get().all(), false, 900 + games, false, true);
                        battle.playToTheEnd(clever, new Random(games));
                        assertNotNull(battle.game.getWinner());
                        for (String seat : List.of(LIGHT, DARK))
                            assertEquals("no card is gone", 27, battle.game.getGameState().getAllPermanentCards().stream().filter(c -> c.getOwner().equals(seat)).count());
                        flips += battle.count("flip", LIGHT) + battle.count("flip", DARK);
                        games++;
                    }
        assertTrue("the Objectives flip", flips > games);
    }
}
