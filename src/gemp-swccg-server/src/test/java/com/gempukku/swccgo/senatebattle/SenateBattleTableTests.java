package com.gempukku.swccgo.senatebattle;

import com.gempukku.swccgo.ai.senatebattle.SenateBattleAi;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.senatebattle.Delegation;
import com.gempukku.swccgo.logic.senatebattle.EffectOnTable;
import com.gempukku.swccgo.logic.senatebattle.Issue;
import com.gempukku.swccgo.logic.senatebattle.Motion;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.Position;
import com.gempukku.swccgo.logic.senatebattle.PrintedSenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleEvent;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleOption;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.Senator;
import com.gempukku.swccgo.logic.senatebattle.Standing;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import com.gempukku.swccgo.logic.senatebattle.Twist;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.timing.processes.senatebattle.SenateBattleProcess;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Senate Battles played headless on the real game engine: every pairing to the end, the rules, and what each card does. */
public class SenateBattleTableTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String LIGHT = "light";
    private static final String DARK = "~dark";

    /** Nobody cares for this motion but those with a conscience on the issue. */
    private static Motion motion(Issue issue, Twist twist, Agenda... forIt) {
        return new Motion("TEST", "6_139", "Rancor", issue, "That it is so.", List.of(forIt), List.of(), twist);
    }

    private static Motion plain() {
        return motion(Issue.HEALTH, Twist.NONE);
    }

    static class Battle {
        final DefaultSwccgGame game;
        final DefaultUserFeedback feedback = new DefaultUserFeedback();
        final SenateBattleTable table;
        final Map<String, SenateBattleAi> players = new HashMap<>();
        int decisions;

        Battle(String light, String dark, int target, List<Motion> motions, boolean everyCard, long seed) {
            this(light, dark, target, motions, everyCard, seed, false);
        }

        /** @param everyCard true for a deck of one of each card of the side, instead of the leader's own */
        Battle(String light, String dark, int target, List<Motion> motions, boolean everyCard, long seed, boolean tutorial) {
            this(light, dark, target, motions, everyCard, seed, tutorial, false);
        }

        /** @param printed by the printed rules */
        Battle(String light, String dark, int target, List<Motion> motions, boolean everyCard, long seed, boolean tutorial, boolean printed) {
            Map<String, SwccgDeck> decks = new HashMap<>();
            SenateBattleLeaders.Entry one = SenateBattleLeaders.get().byId(light), other = SenateBattleLeaders.get().byId(dark);
            decks.put(LIGHT, one.deck(LIGHT, printed));
            decks.put(DARK, other.deck(DARK, printed));
            if (everyCard)
                for (SenateBattleLeaders.Entry leader : List.of(one, other)) {
                    SwccgDeck deck = new SwccgDeck("every card");
                    for (Politician politician : Politician.values())
                        if (politician.getSide() == leader.getSide() && (printed || !politician.isPrintedOnly()))
                            deck.addCard(politician.getBlueprintId());
                    for (Tactic tactic : Tactic.values()) {
                        String id = leader.getSide() == Side.LIGHT ? tactic.getLight() : tactic.getDark();
                        if (id != null)
                            deck.addCard(id);
                    }
                    decks.put(leader == one ? LIGHT : DARK, deck);
                }
            game = new DefaultSwccgGame(FORMATS.getFormat("open"), decks, feedback, LIBRARY, new HashMap<>(Map.of(LIGHT, 0, DARK, 0)), false);
            feedback.setGame(game);
            game.getGameState().setRandomSeed(seed);
            SenateBattleDialogue script = new SenateBattleDialogue(SenateBattleMotions.get(), SenateBattleDialogue.load()) {
                @Override
                public int banters(Motion motion) {
                    return motion.getId().equals("TEST") ? 0 : super.banters(motion);
                }

                @Override
                public String closing(SenateBattleTable table, Motion motion, Position position, Politician speaker, Random random) {
                    return motion.getId().equals("TEST") ? null : super.closing(table, motion, position, speaker, random);
                }

                @Override
                public String torn(SenateBattleTable table, Motion motion, Senator senator, Random random) {
                    return motion.getId().equals("TEST") ? null : super.torn(table, motion, senator, random);
                }

                @Override
                public String headline(Motion motion, boolean carried) {
                    return motion.getId().equals("TEST") ? null : super.headline(motion, carried);
                }
            };
            table = printed ? new PrintedSenateBattleTable(one.atTable(LIGHT, false), other.atTable(DARK, true), target, motions, script)
                    : new SenateBattleTable(one.atTable(LIGHT, false), other.atTable(DARK, true), target, motions, script);
            table.setTutorial(tutorial);
            game.setSenateBattleTable(table);
            for (String seat : List.of(LIGHT, DARK)) {
                SenateBattleAi ai = new SenateBattleAi(new Random(seed));
                ai.setGame(game);
                players.put(seat, ai);
            }
            game.startGame();
        }

        Delegation side(String seat) {
            return table.getDelegation(seat);
        }

        String asked() {
            return feedback.getUsersPendingDecision().iterator().next();
        }

        void answer(String seat, int index) {
            AwaitingDecision decision = feedback.getAwaitingDecision(seat);
            feedback.participantDecided(seat);
            try {
                decision.decisionMade(String.valueOf(index));
            } catch (DecisionResultInvalidException e) {
                throw new AssertionError(e);
            }
            game.carryOutPendingActionsUntilDecisionNeeded();
        }

        SenateBattleOption option(String seat, String action, int target) {
            List<SenateBattleOption> options = table.getOptions(seat);
            if (options != null)
                for (SenateBattleOption option : options)
                    if (option.action().equals(action) && (target == 0 || option.target() == target))
                        return option;
            return null;
        }

        boolean can(String seat, String action) {
            return option(seat, action, 0) != null;
        }

        boolean can(String seat, String action, Senator target) {
            return option(seat, action, target.getCardId()) != null;
        }

        void choose(String seat, String action) {
            choose(seat, action, null);
        }

        void choose(String seat, String action, Senator target) {
            assertNotNull(seat + " is asked nothing; " + feedback.getUsersPendingDecision(), table.getOptions(seat));
            SenateBattleOption option = option(seat, action, target == null ? 0 : target.getCardId());
            assertNotNull(action + " is not among " + table.getOptions(seat), option);
            answer(seat, table.getOptions(seat).indexOf(option));
        }

        void chooseValue(String seat, String action, int value) {
            for (SenateBattleOption option : table.getOptions(seat))
                if (option.action().equals(action) && option.value() != null && option.value() == value) {
                    answer(seat, table.getOptions(seat).indexOf(option));
                    return;
                }
            throw new AssertionError(action + " " + value);
        }

        void chooseCard(String seat, String blueprintId) {
            for (SenateBattleOption option : table.getOptions(seat))
                if (option.card() != null && option.card().blueprintId().equals(blueprintId)) {
                    answer(seat, table.getOptions(seat).indexOf(option));
                    return;
                }
            throw new AssertionError(blueprintId + " is not among " + table.getOptions(seat));
        }

        void end(String seat) {
            choose(seat, "end");
        }

        /** Both turns are over, and nobody has cards for the battle. */
        void endBoth(String first) {
            end(first);
            end(first.equals(LIGHT) ? DARK : LIGHT);
        }

        /** A card of this side that is not at the Senate. */
        PhysicalCard find(String seat, String blueprintId) {
            for (PhysicalCard card : game.getGameState().getAllPermanentCards())
                if (card.getOwner().equals(seat) && card.getBlueprintId(true).equals(blueprintId) && card.getZone() != Zone.SIDE_OF_TABLE && card.getZone() != Zone.OUT_OF_PLAY)
                    return card;
            throw new AssertionError("No " + blueprintId);
        }

        PhysicalCard toHand(String seat, String blueprintId) {
            PhysicalCard card = find(seat, blueprintId);
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().addCardToZone(card, Zone.HAND, seat);
            return card;
        }

        PhysicalCard toHand(String seat, Tactic tactic) {
            return toHand(seat, seat.equals(LIGHT) ? tactic.getLight() : tactic.getDark());
        }

        PhysicalCard toHand(String seat, Politician politician) {
            return toHand(seat, politician.getBlueprintId());
        }

        void emptyHand(String seat) {
            for (PhysicalCard card : new ArrayList<>(game.getGameState().getHand(seat))) {
                game.getGameState().removeCardsFromZone(List.of(card));
                game.getGameState().addCardToTopOfZone(card, Zone.RESERVE_DECK, seat);
            }
        }

        /** The next destinies of a side, by cards of its own deck. */
        void next(String seat, int... destinies) {
            int force = force(seat);
            for (int i = destinies.length - 1; i >= 0; i--) {
                PhysicalCard found = null;
                List<PhysicalCard> reserve = game.getGameState().getReserveDeck(seat);
                for (int k = destinies.length - 1 - i; k < reserve.size() && found == null; k++)
                    if (Math.round(SenateBattleProcess.destinyNumber(reserve.get(k))) == destinies[i])
                        found = reserve.get(k);
                // it may have been activated: another card takes its place
                for (PhysicalCard card : new ArrayList<>(game.getGameState().getForcePile(seat)))
                    if (found == null && Math.round(SenateBattleProcess.destinyNumber(card)) == destinies[i]) {
                        found = card;
                        PhysicalCard instead = reserve.get(reserve.size() - 1);
                        game.getGameState().removeCardsFromZone(List.of(instead));
                        game.getGameState().addCardToTopOfZone(instead, Zone.FORCE_PILE, seat);
                    }
                assertNotNull("No destiny " + destinies[i], found);
                game.getGameState().removeCardsFromZone(List.of(found));
                game.getGameState().addCardToTopOfZone(found, Zone.RESERVE_DECK, seat);
            }
            assertEquals(force, force(seat));
        }

        Senator joins(String seat, Politician politician) {
            PhysicalCard card = find(seat, politician.getBlueprintId());
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, seat);
            Senator senator = new Senator(card, politician, false);
            side(seat).join(senator);
            return senator;
        }

        void effect(String seat, Tactic tactic) {
            PhysicalCard card = find(seat, seat.equals(LIGHT) ? tactic.getLight() : tactic.getDark());
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, seat);
            side(seat).addEffect(new EffectOnTable(card, tactic));
        }

        int hand(String seat) {
            return game.getGameState().getHand(seat).size();
        }

        int force(String seat) {
            return game.getGameState().getForcePile(seat).size();
        }

        void force(String seat, int amount) {
            while (force(seat) != amount) {
                boolean more = force(seat) < amount;
                PhysicalCard card = more ? game.getGameState().getReserveDeck(seat).get(game.getGameState().getReserveDeckSize(seat) - 1) : game.getGameState().getTopOfForcePile(seat);
                game.getGameState().removeCardsFromZone(List.of(card));
                game.getGameState().addCardToTopOfZone(card, more ? Zone.FORCE_PILE : Zone.USED_PILE, seat);
            }
        }

        SenateBattleEvent last(String type) {
            SenateBattleEvent found = null;
            for (SenateBattleEvent event : table.getEvents())
                if (event.getType().equals(type))
                    found = event;
            assertNotNull("No " + type, found);
            return found;
        }

        int count(String type, String seat) {
            int count = 0;
            for (SenateBattleEvent event : table.getEvents())
                if (event.getType().equals(type) && (seat == null || seat.equals(event.getSeat())))
                    count++;
            return count;
        }

        /** Plays to the end; a side without a computer answers at random. */
        void playToTheEnd(Set<String> computers, Random random) {
            while (game.getWinner() == null) {
                String seat = asked();
                List<SenateBattleOption> options = table.getOptions(seat);
                assertFalse(options.isEmpty());
                assertTrue("a question with one answer: " + options, options.size() > 1 || options.get(0).kind().equals("end"));
                for (Delegation side : table.getDelegations()) {
                    assertTrue(side.getFloor().size() <= table.seats());
                    assertTrue(side.getFloor().get(0).isLeader() && !side.getFloor().get(0).hasCrossed());
                    assertTrue(side.getDamage() >= 0);
                }
                answer(seat, computers.contains(seat) ? Integer.parseInt(players.get(seat).decide(seat, feedback.getAwaitingDecision(seat), game.getGameState())) : random.nextInt(options.size()));
                assertTrue("this never ends", ++decisions < 3000);
            }
            assertEquals(game.getWinner(), table.getWinner());
        }
    }

    /** The first side is asked in its turn, both hands are empty, both have 10 Force, and the first side is for the motion. */
    private static Battle turn(String first, String light, String dark, Motion motion) {
        for (long seed = 1; ; seed++) {
            Battle battle = new Battle(light, dark, SenateBattleTable.FULL_GAME, List.of(motion), true, seed);
            if (!battle.asked().equals(first))
                continue;
            assertEquals("position", battle.table.getAsk(first));
            for (String seat : List.of(LIGHT, DARK)) {
                battle.emptyHand(seat);
                battle.force(seat, 10);
            }
            battle.choose(first, "for");
            return battle;
        }
    }

    private static Battle turn(String first) {
        return turn(first, "amidala", "lottdod", plain());
    }

    /** Asks the side again after something was put on the table behind its back. */
    private static void again(Battle battle, String seat) {
        battle.force(seat, 10);
        battle.next(seat, battle.game.getGameState().getReserveDeck(seat).stream().mapToInt(c -> Math.round(SenateBattleProcess.destinyNumber(c))).findFirst().orElse(3));
        battle.choose(seat, "draw");
        battle.emptyHand(seat);
        battle.force(seat, 10);
    }

    // ---- whole games

    @Test
    public void everyPairingComesToAnEnd() {
        long seed = 100;
        for (SenateBattleLeaders.Entry light : SenateBattleLeaders.get().all())
            if (light.getSide() == Side.LIGHT)
                for (SenateBattleLeaders.Entry dark : SenateBattleLeaders.get().opponentsOf(light))
                    for (int target : new int[]{SenateBattleTable.FULL_GAME, SenateBattleTable.QUICK_GAME}) {
                        Battle battle = new Battle(light.getId(), dark.getId(), target, SenateBattleMotions.get().all(), false, seed++);
                        battle.playToTheEnd(Set.of(LIGHT, DARK), new Random(seed));
                        int number = battle.table.getNumber();
                        assertTrue(number >= target && number <= SenateBattleTable.MOST_MOTIONS);
                        Delegation winner = battle.side(battle.game.getWinner()), loser = battle.table.getOther(winner);
                        assertTrue(winner.getDamage() < loser.getDamage() || (winner.getDamage() == loser.getDamage() && winner.getBattlesWon() > loser.getBattlesWon()) || number == SenateBattleTable.MOST_MOTIONS);
                        assertEquals(1, battle.count("finish", null));
                    }
    }

    @Test
    public void aFirstGameBringsWhatThereIsToLearn() {
        long seed = 1;
        for (SenateBattleLeaders.Entry leader : SenateBattleLeaders.get().all())
            for (SenateBattleLeaders.Entry other : SenateBattleLeaders.get().opponentsOf(leader)) {
                if (leader.getSide() == Side.DARK)
                    continue; // LIGHT sits first in these tests; both sides are prepared by the same rules
                Battle battle = new Battle(leader.getId(), other.getId(), SenateBattleTable.QUICK_GAME, SenateBattleMotions.get().all(), false, seed++, true);
                assertEquals("the learner proposes", LIGHT, battle.asked());
                assertEquals("position", battle.table.getAsk(LIGHT));
                assertEquals(0, battle.count("initiative", null));
                for (Motion motion : battle.table.getAgenda())
                    assertEquals(Twist.NONE, motion.getTwist());
                int senators = 0, theirs = 0;
                for (PhysicalCard card : battle.game.getGameState().getHand(LIGHT))
                    senators += Politician.forBlueprint(card.getBlueprintId(true)) != null ? 1 : 0;
                for (PhysicalCard card : battle.game.getGameState().getHand(DARK))
                    theirs += Politician.forBlueprint(card.getBlueprintId(true)) != null ? 1 : 0;
                assertEquals(8, battle.game.getGameState().getHand(LIGHT).size());
                assertEquals(5, senators);
                assertEquals(2, theirs);
                assertEquals(8, battle.force(LIGHT));
                int most = 0;
                for (Position position : Position.values()) {
                    int message = 0;
                    for (PhysicalCard card : battle.game.getGameState().getHand(LIGHT)) {
                        Politician politician = Politician.forBlueprint(card.getBlueprintId(true));
                        message += politician != null && battle.table.getMotion().standing(politician, position) == Standing.MESSAGE ? 1 : 0;
                    }
                    most = Math.max(most, message);
                }
                assertTrue(leader.getId() + ": somebody is on message", most >= 2);
                battle.playToTheEnd(Set.of(LIGHT, DARK), new Random(seed));
            }
    }

    @Test
    public void aCopyInHandIsMentionedWhenForfeiting() {
        Battle battle = null;
        String found = null;
        for (int seed = 0; seed < 40 && found == null; seed++) {
            battle = new Battle("palpatine", "orn", SenateBattleTable.FULL_GAME, SenateBattleMotions.get().all(), false, seed);
            while (battle.game.getWinner() == null && found == null) {
                String seat = battle.asked();
                for (SenateBattleOption option : battle.table.getOptions(seat))
                    if (option.kind().equals("forfeit")) {
                        Politician politician = Politician.forBlueprint(option.card().blueprintId());
                        boolean copy = battle.game.getGameState().getHand(seat).stream().anyMatch(c -> Politician.forBlueprint(c.getBlueprintId(true)) == politician);
                        assertEquals(copy, option.detail().endsWith("You have another copy in hand."));
                        if (copy)
                            found = option.detail();
                    }
                battle.answer(seat, Integer.parseInt(battle.players.get(seat).decide(seat, battle.feedback.getAwaitingDecision(seat), battle.game.getGameState())));
            }
        }
        assertNotNull(found);
    }

    @Test
    public void withTheSameDamageTheSideThatWonMoreMotionsWins() {
        int decided = 0;
        for (int seed = 0; seed < 40; seed++) {
            Battle battle = new Battle("horox", "aksmoe", SenateBattleTable.QUICK_GAME, SenateBattleMotions.get().all(), false, seed);
            battle.playToTheEnd(Set.of(LIGHT, DARK), new Random(seed));
            Delegation winner = battle.side(battle.game.getWinner()), loser = battle.table.getOther(winner);
            if (winner.getDamage() == loser.getDamage() && winner.getBattlesWon() > loser.getBattlesWon() && battle.last("finish").getText().contains("more motions won"))
                decided++;
        }
        assertTrue(decided > 0);
    }

    @Test
    public void whoeverCrossesTheFloorSaysWhy() {
        int crossings = 0;
        for (int seed = 0; seed < 20; seed++) {
            Battle battle = new Battle("palpatine", "orn", SenateBattleTable.FULL_GAME, SenateBattleMotions.get().all(), false, seed);
            battle.playToTheEnd(Set.of(LIGHT, DARK), new Random(seed));
            for (SenateBattleEvent event : battle.table.getEvents())
                if (event.getType().equals("cross")) {
                    assertNotNull(event.getText(), event.getExtra().get("line"));
                    crossings++;
                }
        }
        assertTrue(crossings > 0);
    }

    @Test
    public void anyAnswersComeToAnEnd() {
        for (int seed = 0; seed < 60; seed++)
            new Battle(seed % 2 == 0 ? "horox" : "palpatine", seed % 3 == 0 ? "orn" : "passel", SenateBattleTable.FULL_GAME, SenateBattleMotions.get().all(), seed % 4 < 2, seed).playToTheEnd(Set.of(), new Random(seed));
    }

    @Test
    public void theComputerIsBetterThanChance() {
        int won = 0;
        for (int seed = 0; seed < 40; seed++) {
            String computer = seed % 2 == 0 ? LIGHT : DARK;
            Battle battle = new Battle("amidala", "aksmoe", SenateBattleTable.FULL_GAME, SenateBattleMotions.get().all(), false, seed);
            battle.playToTheEnd(Set.of(computer), new Random(seed));
            won += computer.equals(battle.game.getWinner()) ? 1 : 0;
        }
        assertTrue("won " + won + " of 40", won >= 32);
    }

    @Test
    public void theAgendaIsMixed() {
        for (int seed = 0; seed < 30; seed++) {
            List<Motion> agenda = new Battle("amidala", "orn", SenateBattleTable.FULL_GAME, SenateBattleMotions.get().all(), false, seed).table.getAgenda();
            assertEquals(SenateBattleTable.MOST_MOTIONS, agenda.size());
            Set<Twist> twists = EnumSet.noneOf(Twist.class);
            for (int i = 0; i < agenda.size(); i++) {
                assertTrue("a twist comes once", agenda.get(i).getTwist() == Twist.NONE || twists.add(agenda.get(i).getTwist()));
                if (i > 0)
                    assertNotEquals("not the same issue twice running", agenda.get(i - 1).getIssue(), agenda.get(i).getIssue());
            }
            assertEquals("no motion twice", agenda.size(), new HashSet<>(agenda).size());
        }
    }

    // ---- where everybody stands

    @Test
    public void everyIssueDividesBothSides() {
        for (Issue issue : Issue.values())
            for (Side side : new Side[]{Side.LIGHT, Side.DARK})
                for (Position position : Position.values()) {
                    boolean found = false;
                    for (Politician politician : Politician.values())
                        found |= politician.getSide() == side && politician.getConscience().get(issue) == position;
                    assertTrue(side + " has nobody " + position + " " + issue, found);
                }
        for (Politician politician : Politician.values())
            assertTrue(politician.name(), politician.isPrintedOnly() || politician.getConscience().size() >= 1 && politician.getConscience().size() <= 2);
    }

    @Test
    public void aMotionCanBeBadForItsIssue() {
        Motion good = new Motion("A", "6_139", "Rancor", Issue.SCIENCE, "That we count.", List.of(), List.of(), Twist.NONE, Position.FOR);
        Motion bad = new Motion("B", "6_139", "Rancor", Issue.SCIENCE, "That numbers be banned.", List.of(Agenda.JUSTICE), List.of(), Twist.NONE, Position.AGAINST);
        assertEquals(Standing.MESSAGE, good.standing(Politician.VALORUM, Position.FOR));
        assertEquals("the conscience is stronger than the agenda", Standing.TORN, bad.standing(Politician.VALORUM, Position.FOR));
        assertEquals(Standing.MESSAGE, bad.standing(Politician.VALORUM, Position.AGAINST));
        assertEquals(Standing.MESSAGE, bad.standing(Politician.YARUA, Position.FOR));
        assertEquals(Standing.MESSAGE, bad.standing(Politician.AMIDALA, Position.FOR));
        assertEquals(Standing.PLAIN, bad.standing(Politician.AMIDALA, Position.AGAINST));
        for (Motion motion : SenateBattleMotions.get().all())
            for (Politician politician : Politician.values())
                assertEquals(politician.getConscience().containsKey(motion.getIssue()), motion.getConscience(politician) != null);
    }

    @Test
    public void onMessageIsTwoMoreAndTheTornCrossTheFloor() {
        Battle battle = turn(LIGHT, "amidala", "lottdod", motion(Issue.CREATURE_RIGHTS, Twist.NONE, Agenda.ORDER));
        Senator mas = battle.joins(LIGHT, Politician.MAS_AMEDDA), liana = battle.joins(LIGHT, Politician.LIANA_MERIAN);
        assertEquals(5, battle.table.politics(mas));
        assertEquals(2, battle.table.politics(liana));
        assertTrue(battle.table.isWavering(battle.side(LIGHT), liana));
        assertEquals(9, battle.table.politics(battle.side(LIGHT)));
        again(battle, LIGHT);
        assertTrue(battle.can(LIGHT, "whip", liana));
        assertFalse("nobody needs to whip those on message", battle.can(LIGHT, "whip", mas));
        battle.endBoth(LIGHT);
        SenateBattleEvent cross = battle.last("cross");
        assertEquals(LIGHT, cross.getSeat());
        assertEquals(DARK, cross.getExtra().get("to"));
        assertEquals(7, cross.getState().get(LIGHT).politics());
        assertEquals("Lott Dod 4 and Liana Merian 2", 6, cross.getState().get(DARK).politics());
        assertEquals(6, cross.getState().get(DARK).ability());
        assertNotNull(cross.getExtra().get("line"));
    }

    @Test
    public void whoeverHasCrossedCannotBeForfeitedAndComesHome() {
        Battle battle = turn(LIGHT, "amidala", "lottdod", motion(Issue.CREATURE_RIGHTS, Twist.NONE));
        Senator liana = battle.joins(LIGHT, Politician.LIANA_MERIAN);
        battle.joins(DARK, Politician.AKS_MOE);
        battle.next(LIGHT, 1);
        battle.next(DARK, 5);
        battle.end(LIGHT);
        battle.next(LIGHT, 1);
        battle.next(DARK, 5);
        battle.end(DARK);
        assertEquals("nobody was there to forfeit", 0, battle.count("forfeit", LIGHT));
        assertEquals(1, battle.count("home", LIGHT));
        assertFalse(liana.hasCrossed());
        assertTrue(battle.side(LIGHT).getFloor().contains(liana));
        assertEquals("8 at most", SenateBattleTable.MOST_DIFFERENCE + 1, battle.side(LIGHT).getDamage());
    }

    @Test
    public void aWhipKeepsTheTorn() {
        Battle battle = turn(LIGHT, "amidala", "lottdod", motion(Issue.CREATURE_RIGHTS, Twist.NONE));
        Senator liana = battle.joins(LIGHT, Politician.LIANA_MERIAN);
        again(battle, LIGHT);
        battle.choose(LIGHT, "whip", liana);
        assertEquals(9, battle.force(LIGHT));
        assertTrue(liana.isWhipped());
        assertFalse(battle.can(LIGHT, "whip"));
        battle.end(LIGHT);
        assertEquals("a whip is 2 more against lobbying", 4, (int) battle.option(DARK, "lobby", liana.getCardId()).value());
        battle.end(DARK);
        assertEquals(0, battle.count("cross", null));
    }

    @Test
    public void lobbying() {
        Battle battle = turn(LIGHT, "amidala", "lottdod", motion(Issue.HEALTH, Twist.NONE, Agenda.BLOCKADE));
        Senator passel = battle.joins(DARK, Politician.PASSEL_ARGENTE), tikkes = battle.joins(DARK, Politician.TIKKES), leader = battle.side(DARK).getLeaderOnFloor();
        again(battle, LIGHT);
        assertFalse("not a leader", battle.can(LIGHT, "lobby", leader));
        assertEquals("Passel is one more for each of theirs", 3, (int) battle.option(LIGHT, "lobby", passel.getCardId()).value());
        assertTrue("says how likely it is", battle.option(LIGHT, "lobby", passel.getCardId()).detail().matches("Draw a card\\. If its number is higher than 3, .*(Chance: \\d+ in \\d+|You know your next card: it is( not)?)\\."));
        battle.next(LIGHT, 3);
        battle.choose(LIGHT, "lobby", tikkes);
        assertEquals(8, battle.force(LIGHT));
        assertEquals(true, battle.last("lobby").getExtra().get("success"));
        assertTrue(tikkes.hasCrossed());
        assertEquals(4, battle.table.politics(battle.side(LIGHT)));
        assertFalse("once a motion", battle.can(LIGHT, "lobby"));

        battle = turn(LIGHT);
        tikkes = battle.joins(DARK, Politician.TIKKES);
        again(battle, LIGHT);
        battle.next(LIGHT, 2);
        battle.choose(LIGHT, "lobby", tikkes);
        assertFalse("it takes more than the politics", tikkes.hasCrossed());
    }

    @Test
    public void onMessageOrLeiaCannotBeLobbied() {
        Battle battle = turn(DARK, "amidala", "lottdod", new Motion("TEST", "6_139", "Rancor", Issue.HEALTH, "That it is so.", List.of(), List.of(Agenda.ORDER), Twist.NONE));
        Senator mas = battle.joins(LIGHT, Politician.MAS_AMEDDA), leia = battle.joins(LIGHT, Politician.LEIA), yarua = battle.joins(LIGHT, Politician.YARUA);
        battle.toHand(DARK, Tactic.ACCUSATIONS);
        refresh(battle, DARK);
        battle.choose(DARK, "accusations", mas);
        assertFalse(battle.can(DARK, "lobby", mas));
        assertFalse(battle.can(DARK, "lobby", leia));
        assertTrue(battle.can(DARK, "lobby", yarua));
    }

    // ---- turns

    @Test
    public void deployingAndDrawing() {
        Battle battle = turn(LIGHT);
        battle.toHand(LIGHT, Politician.MAS_AMEDDA);
        battle.toHand(LIGHT, Politician.VALORUM);
        battle.toHand(LIGHT, Politician.LEIA);
        battle.toHand(LIGHT, Politician.YARUA);
        battle.choose(LIGHT, "draw");
        battle.emptyHand(LIGHT);
        battle.toHand(LIGHT, Politician.MAS_AMEDDA);
        battle.toHand(LIGHT, Politician.VALORUM);
        battle.toHand(LIGHT, Politician.LEIA);
        battle.toHand(LIGHT, Politician.YARUA);
        battle.force(LIGHT, 11);
        battle.choose(LIGHT, "draw");
        assertEquals(10, battle.force(LIGHT));
        battle.chooseCard(LIGHT, Politician.VALORUM.getBlueprintId());
        assertEquals("at the printed cost", 6, battle.force(LIGHT));
        battle.chooseCard(LIGHT, Politician.MAS_AMEDDA.getBlueprintId());
        battle.chooseCard(LIGHT, Politician.LEIA.getBlueprintId());
        assertEquals(4, battle.side(LIGHT).getFloor().size());
        battle.force(LIGHT, 5);
        battle.choose(LIGHT, "draw");
        assertFalse("4 at most", battle.can(LIGHT, "deploy"));
    }

    @Test
    public void aMotionBringsForceAndCards() {
        Battle battle = turn(LIGHT);
        int dark = battle.force(DARK), light = battle.force(LIGHT);
        battle.next(LIGHT, 3);
        battle.next(DARK, 3);
        battle.endBoth(LIGHT);
        assertEquals(2, battle.table.getNumber());
        assertEquals("the other side proposes", DARK, battle.table.getProposer().getSeat());
        assertTrue(battle.table.isBehind(battle.side(DARK)));
        assertEquals(light + 6, battle.force(LIGHT));
        assertEquals("and 2 more for the side that is behind", dark + 8, battle.force(DARK));
        assertEquals(2, battle.hand(LIGHT));
        assertEquals(3, battle.hand(DARK));
    }

    // ---- the battle

    @Test
    public void totalsAttritionAndDamage() {
        Battle battle = turn(LIGHT);
        Senator mas = battle.joins(LIGHT, Politician.MAS_AMEDDA), sio = battle.joins(LIGHT, Politician.SIO_BIBBLE);
        battle.joins(DARK, Politician.AKS_MOE);
        battle.end(LIGHT);
        battle.next(LIGHT, 2);
        battle.next(DARK, 5);
        battle.end(DARK);
        SenateBattleEvent totals = battle.last("totals");
        assertEquals(DARK, totals.getSeat());
        assertEquals("2, 3 and 1, and a destiny of 2", 8, totals.getExtra().get(LIGHT));
        assertEquals("4 and 3, and a destiny of 5", 12, totals.getExtra().get(DARK));
        assertEquals("4, and 1 for Aks Moe", 5, totals.getExtra().get("damage"));
        assertEquals("forfeit", battle.table.getAsk(LIGHT));
        assertEquals(5, battle.side(LIGHT).getAttrition());
        assertFalse("attrition comes first", battle.can(LIGHT, "take"));
        assertFalse("not the leader", battle.can(LIGHT, "forfeit", battle.side(LIGHT).getLeaderOnFloor()));
        battle.choose(LIGHT, "forfeit", sio);
        assertEquals(Zone.LOST_PILE, sio.getCard().getZone() == Zone.TOP_OF_LOST_PILE ? Zone.LOST_PILE : sio.getCard().getZone());
        assertEquals("forfeit counts for both", 0, battle.side(LIGHT).getDamage());
        assertTrue(battle.side(LIGHT).getFloor().contains(mas));
        assertEquals("the winner satisfies attrition too, and there was only one to choose", 1, battle.count("forfeit", DARK));
        assertEquals("defeated", false, battle.last("result").getExtra().get("carried"));
    }

    @Test
    public void damageCanBeTakenOnceAttritionIsSatisfied() {
        Battle battle = turn(DARK);
        battle.joins(LIGHT, Politician.TENDAU_BENDON);
        battle.joins(LIGHT, Politician.YARUA);
        battle.joins(DARK, Politician.AKS_MOE);
        battle.joins(DARK, Politician.PASSEL_ARGENTE);
        battle.end(DARK);
        battle.next(LIGHT, 1);
        battle.next(DARK, 4);
        battle.end(LIGHT);
        // 7 against 16: 8 at most, and 1 for Aks Moe
        assertEquals(9, battle.last("totals").getExtra().get("damage"));
        battle.choose(LIGHT, "forfeit");
        assertEquals(5, battle.side(LIGHT).getBattleDamage());
        assertEquals(0, battle.side(LIGHT).getAttrition());
        battle.choose(LIGHT, "take");
        assertEquals(5, battle.side(LIGHT).getDamage());
        battle.choose(DARK, "forfeit");
        assertEquals(1, battle.count("forfeit", LIGHT));
        assertEquals(true, battle.last("result").getExtra().get("carried"));
    }

    @Test
    public void itTakesAbilityToDrawBattleDestiny() {
        Battle battle = turn(LIGHT);
        battle.endBoth(LIGHT);
        assertEquals(1, battle.count("destiny", LIGHT));
        assertEquals("Lott Dod alone has ability 3", 0, battle.count("destiny", DARK));
    }

    @Test
    public void aTieDefeatsTheMotionAndCostsNothing() {
        Battle battle = turn(LIGHT, "palpatine", "lottdod", plain());
        battle.joins(DARK, Politician.TIKKES);
        battle.end(LIGHT);
        battle.next(LIGHT, 3);
        battle.next(DARK, 1);
        battle.end(DARK);
        assertNull(battle.last("totals").getSeat());
        assertEquals(1, battle.count("tie", null));
        assertEquals(false, battle.last("result").getExtra().get("carried"));
        assertEquals(0, battle.side(LIGHT).getDamage() + battle.side(DARK).getDamage());
    }

    // ---- twists

    private static Battle twist(Twist twist) {
        return turn(LIGHT, "amidala", "lottdod", motion(Issue.CREATURE_RIGHTS, twist));
    }

    @Test
    public void feedingTime() {
        Battle battle = twist(Twist.FEEDING_TIME);
        Senator sio = battle.joins(LIGHT, Politician.SIO_BIBBLE);
        battle.joins(LIGHT, Politician.MAS_AMEDDA);
        battle.joins(DARK, Politician.AKS_MOE);
        battle.end(LIGHT);
        battle.next(LIGHT, 1);
        battle.next(DARK, 5);
        battle.end(DARK);
        battle.choose(LIGHT, "forfeit", battle.side(LIGHT).find(Politician.MAS_AMEDDA));
        if (LIGHT.equals(battle.asked()) && "forfeit".equals(battle.table.getAsk(LIGHT)))
            battle.choose(LIGHT, "take");
        assertEquals(sio.getPolitician().getBlueprintId(), battle.last("eaten").getCard().blueprintId());
        assertEquals(1, battle.side(LIGHT).getFloor().size());
    }

    @Test
    public void powerLossOpenBarAndTheirForce() {
        for (Twist twist : new Twist[]{Twist.POWER_LOSS, Twist.OPEN_BAR, Twist.NONE}) {
            Battle battle = new Battle("amidala", "lottdod", 4, List.of(motion(Issue.SPORT, twist)), false, 5);
            for (String seat : List.of(LIGHT, DARK)) {
                assertEquals(twist.name(), twist == Twist.POWER_LOSS ? 5 : 8, battle.force(seat));
                assertEquals(twist.name(), twist == Twist.OPEN_BAR ? 9 : 8, battle.hand(seat));
            }
        }
    }

    @Test
    public void numbersAreBanned() {
        Battle battle = twist(Twist.NUMBERS_BANNED);
        battle.joins(DARK, Politician.AKS_MOE);
        battle.end(LIGHT);
        battle.next(LIGHT, 1);
        battle.next(DARK, 6);
        battle.end(DARK);
        assertEquals(5, battle.last("totals").getExtra().get(LIGHT));
        assertEquals(10, battle.last("totals").getExtra().get(DARK));
    }

    @Test
    public void photoFinishAndRecount() {
        Battle battle = twist(Twist.PHOTO_FINISH);
        battle.endBoth(LIGHT);
        assertEquals(2, battle.count("destiny", LIGHT));
        assertEquals(1, battle.count("destiny", DARK));
        battle = twist(Twist.RECOUNT);
        battle.endBoth(LIGHT);
        assertEquals("behind by 2 to 4", 2, battle.count("destiny", LIGHT));
        assertEquals(0, battle.count("destiny", DARK));
    }

    @Test
    public void maintenance() {
        Battle battle = null;
        for (long seed = 1; battle == null; seed++) {
            battle = new Battle("amidala", "lottdod", 4, List.of(motion(Issue.SPORT, Twist.MAINTENANCE)), true, seed);
            if (!battle.asked().equals(LIGHT))
                battle = null;
        }
        Senator tendau = battle.joins(LIGHT, Politician.TENDAU_BENDON), sio = battle.joins(LIGHT, Politician.SIO_BIBBLE);
        Senator orn = battle.joins(DARK, Politician.ORN_FREE_TAA);
        battle.force(LIGHT, 5);
        battle.force(DARK, 0);
        battle.choose(LIGHT, "for");
        assertEquals("maintenance", battle.table.getAsk(LIGHT));
        battle.choose(LIGHT, "pay", tendau);
        battle.choose(LIGHT, "home", sio);
        assertEquals(4, battle.force(LIGHT));
        assertTrue(battle.side(LIGHT).getFloor().contains(tendau));
        assertEquals(Zone.HAND, sio.getCard().getZone());
        assertEquals("without Force there is no choice", Zone.HAND, orn.getCard().getZone());
        assertEquals("turn", battle.table.getAsk(LIGHT));
    }

    @Test
    public void highStakesAndLandslide() {
        Battle battle = twist(Twist.HIGH_STAKES);
        battle.end(LIGHT);
        battle.next(LIGHT, 5);
        battle.end(DARK);
        assertEquals("7 to 4, and 3", 6, battle.side(DARK).getDamage());
        battle = twist(Twist.LANDSLIDE);
        battle.end(LIGHT);
        battle.next(LIGHT, 3);
        battle.end(DARK);
        SenateBattleEvent totals = battle.last("totals");
        assertEquals(6, totals.getState().get(DARK).attrition());
    }

    @Test
    public void aFilibusterStopsInterruptsInTheBattleOnly() {
        Battle battle = twist(Twist.FILIBUSTER);
        battle.toHand(DARK, Tactic.WIPE_THEM_OUT);
        battle.toHand(LIGHT, Tactic.BOARD);
        battle.toHand(LIGHT, Tactic.ACCUSATIONS);
        battle.toHand(LIGHT, Tactic.BODYGUARD);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "accusations");
        battle.end(LIGHT);
        battle.end(DARK);
        assertEquals("the other side has an Effect", DARK, battle.asked());
        assertTrue(battle.can(DARK, "wipe_them_out"));
    }

    @Test
    public void freeVoteLeadersDebateSpendingLimitOpenLobby() {
        Battle battle = twist(Twist.FREE_VOTE);
        battle.joins(LIGHT, Politician.LIANA_MERIAN);
        again(battle, LIGHT);
        assertFalse(battle.can(LIGHT, "whip"));

        battle = twist(Twist.LEADERS_DEBATE);
        assertEquals(5, battle.table.politics(battle.side(LIGHT)));
        assertEquals(7, battle.table.politics(battle.side(DARK)));

        battle = twist(Twist.SPENDING_LIMIT);
        battle.choose(LIGHT, "draw");
        assertEquals(8, battle.force(LIGHT));
        battle.emptyHand(LIGHT);
        battle.toHand(LIGHT, Politician.MAS_AMEDDA);
        battle.choose(LIGHT, "draw");
        battle.chooseCard(LIGHT, Politician.MAS_AMEDDA.getBlueprintId());
        assertEquals("but not deploying", 4, battle.force(LIGHT));
        assertEquals(3, battle.table.lobbyCost());

        battle = twist(Twist.OPEN_LOBBY);
        Senator tikkes = battle.joins(DARK, Politician.TIKKES);
        again(battle, LIGHT);
        battle.next(LIGHT, 2, 2);
        battle.choose(LIGHT, "lobby", tikkes);
        assertEquals(10, battle.force(LIGHT));
        battle.choose(LIGHT, "lobby", tikkes);
        assertFalse("twice", battle.can(LIGHT, "lobby"));
    }

    // ---- game texts

    @Test
    public void amidalaRetrievesWithAMajority() {
        Battle battle = turn(LIGHT);
        battle.side(LIGHT).addDamage(5);
        again(battle, LIGHT);
        assertFalse("no majority", battle.can(LIGHT, "amidala"));
        battle.joins(LIGHT, Politician.VALORUM);
        again(battle, LIGHT);
        battle.choose(LIGHT, "amidala");
        assertEquals(3, battle.side(LIGHT).getDamage());
        assertFalse(battle.can(LIGHT, "amidala"));
    }

    @Test
    public void palpatineAddsTheirDestiny() {
        Battle battle = turn(LIGHT, "palpatine", "lottdod", plain());
        Senator amidala = battle.joins(LIGHT, Politician.AMIDALA);
        assertEquals(3, battle.table.politics(amidala));
        battle.joins(DARK, Politician.ORN_FREE_TAA);
        battle.force(LIGHT, 10);
        battle.end(LIGHT);
        battle.next(LIGHT, 1);
        battle.next(DARK, 5);
        battle.end(DARK);
        battle.choose(LIGHT, "palpatine");
        assertEquals("7, 1 and 5", 13, battle.last("totals").getExtra().get(LIGHT));
        assertEquals(9, battle.last("totals").getState().get(LIGHT).force());
        assertEquals("it does not count for attrition", 1, battle.last("totals").getState().get(DARK).attrition());
    }

    @Test
    public void valorumCancelsAndCanBeWeakened() {
        Battle battle = turn(DARK, "valorum", "lottdod", plain());
        battle.joins(DARK, Politician.TIKKES);
        battle.joins(LIGHT, Politician.PALPATINE);
        battle.chooseValue(DARK, "valorum", 3);
        assertEquals(7, battle.force(DARK));
        assertEquals(2, battle.table.politics(battle.side(LIGHT).getLeaderOnFloor()));
        assertFalse("once", battle.can(DARK, "valorum"));
        battle.joins(LIGHT, Politician.MAS_AMEDDA);
        battle.end(DARK);
        battle.next(DARK, 5);
        battle.end(LIGHT);
        battle.choose(LIGHT, "valorum");
        assertEquals(1, battle.count("cancelled", LIGHT));
        assertEquals(6, battle.last("totals").getExtra().get(DARK));
    }

    @Test
    public void lianaAsksForForce() {
        for (boolean pays : new boolean[]{true, false}) {
            Battle battle = turn(DARK);
            battle.joins(DARK, Politician.TIKKES);
            battle.joins(LIGHT, Politician.LIANA_MERIAN);
            battle.joins(LIGHT, Politician.VALORUM);
            battle.end(DARK);
            battle.next(DARK, 5);
            battle.end(LIGHT);
            battle.choose(LIGHT, "liana_merian");
            battle.choose(DARK, pays ? "pay" : "refuse");
            if (pays) {
                assertEquals(8, battle.force(DARK));
                battle.choose(LIGHT, "pass");
            }
            assertEquals(pays ? 11 : 6, battle.last("totals").getExtra().get(DARK));
        }
    }

    @Test
    public void yaruaRoarsAtTheRich() {
        Battle battle = turn(LIGHT, "yarua", "lottdod", plain());
        Senator taa = battle.joins(DARK, Politician.ORN_FREE_TAA);
        again(battle, LIGHT);
        battle.choose(LIGHT, "yarua", taa);
        assertEquals(0, battle.table.politics(taa));
        assertEquals(9, battle.force(LIGHT));
        assertFalse(battle.can(LIGHT, "yarua"));
    }

    @Test
    public void oneBattleDestinyOnly() {
        Battle battle = turn(LIGHT, "horox", "lottdod", plain());
        battle.joins(LIGHT, Politician.VALORUM);
        battle.joins(DARK, Politician.TIKKES);
        battle.side(DARK).addDestinyDraw();
        assertEquals(1, battle.table.battleDestinies(battle.side(DARK)));
        battle.side(LIGHT).find(Politician.VALORUM).setDiscredited();
        assertEquals("without a majority it does not work", 2, battle.table.battleDestinies(battle.side(DARK)));
        battle.joins(DARK, Politician.EDCEL_BAR_GANE);
        battle.side(LIGHT).addDestinyDraw();
        assertEquals(1, battle.table.battleDestinies(battle.side(LIGHT)));
    }

    @Test
    public void whoBringsForce() {
        Battle battle = turn(LIGHT);
        Delegation light = battle.side(LIGHT), dark = battle.side(DARK);
        battle.joins(LIGHT, Politician.MAS_AMEDDA);
        assertEquals(7, battle.table.activation(light));
        battle.joins(LIGHT, Politician.VALORUM);
        assertEquals(8, battle.table.activation(light));
        battle.joins(LIGHT, Politician.SIO_BIBBLE);
        assertEquals(10, battle.table.activation(light));
        battle.effect(LIGHT, Tactic.HOVERCAM);
        assertEquals(12, battle.table.activation(light));
        battle.joins(DARK, Politician.TIKKES);
        assertEquals(6, battle.table.activation(dark));
        for (Senator senator : light.getFloor())
            senator.setDiscredited();
        assertEquals("Tikkes has a majority now", 8, battle.table.activation(dark));
    }

    @Test
    public void whoAddsDamageAndAttrition() {
        Battle battle = turn(LIGHT);
        battle.joins(LIGHT, Politician.VALORUM);
        assertTrue(battle.table.damageBonus(battle.side(LIGHT)).isEmpty());
        battle.joins(LIGHT, Politician.SEI_TARIA);
        assertEquals(1, battle.table.damageBonus(battle.side(LIGHT)).size());
        for (Senator senator : battle.side(LIGHT).getFloor())
            senator.setDiscredited();
        battle.joins(DARK, Politician.TOONBUCK_TOORA);
        battle.joins(DARK, Politician.PASSEL_ARGENTE);
        assertEquals("Lott Dod, Toonbuck Toora and Passel Argente", 3, battle.table.attritionAgainst(battle.side(LIGHT)));
    }

    @Test
    public void tendauChangesTheHand() {
        Battle battle = turn(LIGHT);
        battle.joins(LIGHT, Politician.TENDAU_BENDON);
        battle.joins(LIGHT, Politician.VALORUM);
        battle.choose(LIGHT, "draw");
        battle.choose(LIGHT, "tendau_bendon");
        assertEquals(4, battle.hand(LIGHT));
    }

    @Test
    public void lottDodTakesFromTheForcePile() {
        Battle battle = turn(DARK);
        Senator rune = battle.joins(DARK, Politician.RUNE_HAAKO);
        assertEquals(8, battle.table.forfeit(rune));
        battle.choose(DARK, "lott_dod");
        assertEquals("pick", battle.table.getAsk(DARK));
        String wanted = battle.table.getOptions(DARK).get(1).card().blueprintId();
        battle.chooseCard(DARK, wanted);
        assertEquals(9, battle.force(DARK));
        assertEquals(wanted, battle.game.getGameState().getHand(DARK).get(0).getBlueprintId(true));
        assertTrue("only the player sees which", battle.last("took").isOnlyForSeat());
    }

    @Test
    public void ornTaaTakesTheDestinyIntoHand() {
        Battle battle = turn(DARK, "yarua", "orn", plain());
        battle.joins(DARK, Politician.TIKKES);
        battle.end(DARK);
        battle.next(DARK, 5);
        battle.end(LIGHT);
        battle.choose(DARK, "orn_free_taa");
        assertEquals("it still counts", 9, battle.last("totals").getExtra().get(DARK));
        assertEquals(1, battle.last("took").getCards().size());
    }

    @Test
    public void baskolYebYebAndPassel() {
        Battle battle = turn(DARK);
        battle.joins(DARK, Politician.BASKOL_YEESRIM);
        battle.joins(DARK, Politician.YEB_YEB_ADEMTHORN);
        Senator passel = battle.joins(DARK, Politician.PASSEL_ARGENTE);
        assertEquals(3, battle.table.politics(passel));
        battle.joins(LIGHT, Politician.SIO_BIBBLE);
        assertEquals(4, battle.table.politics(passel));
        again(battle, DARK);
        battle.choose(DARK, "baskol_yeesrim");
        assertEquals(1, battle.side(LIGHT).getDamage());
        PhysicalCard top = battle.game.getGameState().getTopOfReserveDeck(LIGHT);
        battle.choose(DARK, "yeb_yeb_ademthorn");
        assertTrue(battle.last("look").isOnlyForSeat());
        assertTrue(battle.side(DARK).knows(top));
        battle.choose(DARK, "lose");
        assertEquals(9, battle.force(DARK));
        assertTrue(battle.game.getGameState().getLostPile(LIGHT).contains(top));
    }

    @Test
    public void runeHaakoSaysANumber() {
        for (int said : new int[]{5, 4}) {
            Battle battle = turn(DARK, "amidala", "lottdod", motion(Issue.SPORT, Twist.NONE));
            battle.joins(DARK, Politician.RUNE_HAAKO);
            battle.end(DARK);
            battle.next(LIGHT, 5);
            battle.next(DARK, 1);
            battle.end(LIGHT);
            battle.choose(DARK, "rune_haako");
            assertEquals("number", battle.table.getAsk(DARK));
            battle.chooseValue(DARK, "number", said);
            assertEquals(said == 5 ? 2 : 7, battle.last("totals").getExtra().get(LIGHT));
        }
    }

    // ---- cards

    /** The first side has these cards in hand and is asked in its turn. */
    private static Battle with(String seat, Tactic... tactics) {
        Battle battle = turn(seat);
        for (Tactic tactic : tactics)
            battle.toHand(seat, tactic);
        return battle;
    }

    /** Lets the question be asked again, without a change. */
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

    @Test
    public void voteNowDrawsTheLead() {
        for (int destiny : new int[]{3, 2}) {
            Battle battle = with(LIGHT, Tactic.VOTE_NOW);
            refresh(battle, LIGHT);
            assertFalse("not without a lead", battle.can(LIGHT, "vote_now"));
            battle.joins(LIGHT, Politician.VALORUM);
            refresh(battle, LIGHT);
            battle.next(LIGHT, destiny);
            battle.choose(LIGHT, "vote_now");
            assertEquals("7 to 4", destiny > 2 ? 3 : 0, battle.hand(LIGHT));
        }
    }

    /** As in every game: a unique Interrupt once each turn, and a motion is a turn here. */
    @Test
    public void aUniqueInterruptIsPlayedOncePerMotion() {
        Battle battle = turn(LIGHT, "yarua", "lottdod", plain());
        PhysicalCard vote = battle.toHand(LIGHT, Tactic.VOTE_NOW);
        battle.joins(LIGHT, Politician.VALORUM);
        battle.joins(LIGHT, Politician.PALPATINE);
        refresh(battle, LIGHT);
        assertNull(battle.side(LIGHT).barredAsUnique(vote));
        battle.choose(LIGHT, "vote_now");
        // this deck has one of each card: the same one again stands for another copy
        battle.toHand(LIGHT, Tactic.VOTE_NOW);
        refresh(battle, LIGHT);
        assertFalse(battle.can(LIGHT, "vote_now"));
        assertEquals("played", battle.side(LIGHT).barredAsUnique(vote));
        battle.table.nextMotion(battle.side(LIGHT));
        assertNull("the next motion is another turn", battle.side(LIGHT).barredAsUnique(vote));
    }

    @Test
    public void uniqueEffectsAndSenatorsAreThereOnce() {
        Battle battle = turn(LIGHT);
        PhysicalCard add = battle.toHand(LIGHT, Tactic.ADD);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "add");
        EffectOnTable effect = battle.side(LIGHT).getEffects().get(0);
        effect.setSenator(battle.toHand(LIGHT, Politician.LEIA));
        assertEquals("also when it has been used", "table", battle.side(LIGHT).barredAsUnique(add));
        battle.joins(LIGHT, Politician.YARUA);
        assertEquals("here", battle.side(LIGHT).barredAsUnique(battle.game.getGameState().getAllPermanentCards().stream()
                .filter(c -> c.getOwner().equals(LIGHT) && Politician.YARUA.getBlueprintId().equals(c.getBlueprintId(true))).findFirst().orElseThrow()));
    }

    @Test
    public void mightOfTheRepublic() {
        Battle battle = with(LIGHT, Tactic.MIGHT);
        battle.side(LIGHT).addDamage(5);
        battle.joins(LIGHT, Politician.LEIA);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "might_retrieve");
        assertEquals(3, battle.side(LIGHT).getDamage());
        assertEquals(9, battle.force(LIGHT));

        battle = with(DARK, Tactic.MIGHT);
        refresh(battle, DARK);
        assertFalse("no damage to retrieve", battle.can(DARK, "might_retrieve"));
        battle.choose(DARK, "might_fetch");
        battle.chooseCard(DARK, battle.table.getOptions(DARK).get(0).card().blueprintId());
        assertEquals(1, battle.hand(DARK));
        assertNotNull(Politician.forBlueprint(battle.game.getGameState().getHand(DARK).get(0).getBlueprintId(true)));
    }

    @Test
    public void newLeadershipIsNeeded() {
        Battle battle = with(LIGHT, Tactic.LEADERSHIP);
        Senator leia = battle.joins(LIGHT, Politician.LEIA);
        Senator aks = battle.joins(DARK, Politician.AKS_MOE);
        refresh(battle, LIGHT);
        assertFalse(battle.can(LIGHT, "leadership_activate"));
        battle.choose(LIGHT, "leadership_send", aks);
        assertEquals("only one of ours could go", 1, battle.side(LIGHT).getFloor().size());
        assertEquals(1, battle.side(DARK).getFloor().size());
        assertTrue(battle.game.getGameState().getUsedPile(LIGHT).contains(leia.getCard()));

        battle = with(DARK, Tactic.LEADERSHIP);
        refresh(battle, DARK);
        battle.choose(DARK, "leadership_activate");
        assertEquals(11, battle.force(DARK));
    }

    @Test
    public void accusations() {
        Battle battle = with(DARK, Tactic.ACCUSATIONS);
        Senator valorum = battle.joins(LIGHT, Politician.VALORUM), leia = battle.joins(LIGHT, Politician.LEIA);
        refresh(battle, DARK);
        assertFalse("not Leia", battle.can(DARK, "accusations", leia));
        assertTrue("leaders too", battle.can(DARK, "accusations", battle.side(LIGHT).getLeaderOnFloor()));
        battle.choose(DARK, "accusations", valorum);
        assertEquals(0, battle.table.politics(valorum));
        assertFalse(battle.table.isTextActive(valorum));
        assertEquals("he is still able", 11, battle.table.ability(battle.side(LIGHT)));
    }

    @Test
    public void bribeAndPayroll() {
        Battle battle = with(LIGHT, Tactic.CREDITS);
        Senator lott = battle.side(DARK).getLeaderOnFloor(), passel = battle.joins(DARK, Politician.PASSEL_ARGENTE);
        refresh(battle, LIGHT);
        assertFalse("nobody shares an agenda", battle.can(LIGHT, "credits"));
        battle.joins(LIGHT, Politician.YARUA);
        refresh(battle, LIGHT);
        assertFalse(battle.can(LIGHT, "credits", lott));
        battle.choose(LIGHT, "credits", passel);
        assertTrue(passel.hasCrossed());
        assertEquals("politics 2 and 2 for ours", 6, battle.force(LIGHT));
        assertEquals("he is only himself over there", 6, battle.table.politics(battle.side(LIGHT)));

        battle = with(DARK, Tactic.PAYROLL);
        Senator horox = battle.joins(LIGHT, Politician.HOROX_RYYDER);
        refresh(battle, DARK);
        assertFalse(battle.can(DARK, "payroll"));
        battle.joins(DARK, Politician.ORN_FREE_TAA);
        refresh(battle, DARK);
        battle.choose(DARK, "payroll", horox);
        assertEquals(0, battle.table.politics(horox));
        assertEquals("4 and 2, and the 2 and 2 on message of Horox Ryyder", 10, battle.table.politics(battle.side(DARK)));
        assertEquals(8, battle.force(DARK));
    }

    @Test
    public void plea() {
        Battle battle = with(LIGHT, Tactic.CREDITS);
        battle.joins(LIGHT, Politician.YARUA);
        Senator orn = battle.joins(DARK, Politician.ORN_FREE_TAA);
        battle.effect(DARK, Tactic.OUTRAGE);
        battle.toHand(DARK, Politician.TIKKES);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "credits", orn);
        assertEquals("response", battle.table.getAsk(DARK));
        battle.choose(DARK, "outrage_use");
        assertFalse(orn.hasCrossed());
        assertEquals(0, battle.hand(DARK));
        assertTrue(battle.side(DARK).getEffects().get(0).isUsed());
    }

    @Test
    public void securityControlAndHovercamStay() {
        Battle battle = with(LIGHT, Tactic.SECURITY_CONTROL, Tactic.HOVERCAM);
        Senator leia = battle.joins(LIGHT, Politician.LEIA);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "security_control");
        battle.choose(LIGHT, "hovercam");
        assertEquals(8, battle.table.forfeit(leia));
        assertEquals(2, battle.side(LIGHT).getEffects().size());
        assertEquals(2, battle.count("effect", LIGHT));
    }

    @Test
    public void kederTheBlack() {
        for (int destiny : new int[]{3, 2}) {
            Battle battle = with(DARK, Tactic.KEDER);
            Senator mas = battle.joins(LIGHT, Politician.MAS_AMEDDA);
            refresh(battle, DARK);
            battle.next(DARK, destiny);
            battle.choose(DARK, "keder", mas);
            assertEquals(destiny != 3, battle.side(LIGHT).getFloor().contains(mas));
            assertEquals(destiny == 3 ? 1 : 0, battle.game.getGameState().getLostPile(DARK).size());
        }
    }

    @Test
    public void boardDrawsTwo() {
        Battle battle = with(DARK, Tactic.BOARD);
        refresh(battle, DARK);
        battle.choose(DARK, "board");
        assertEquals(2, battle.hand(DARK));
    }

    @Test
    public void alterRemovesAnEffect() {
        for (int destiny : new int[]{3, 5}) {
            Battle battle = with(LIGHT, Tactic.ALTER);
            refresh(battle, LIGHT);
            assertFalse(battle.can(LIGHT, "alter"));
            battle.effect(DARK, Tactic.SUBTRACT);
            refresh(battle, LIGHT);
            battle.next(LIGHT, destiny);
            battle.choose(LIGHT, "alter");
            assertEquals("Amidala has ability 4", destiny < 4 ? 0 : 1, battle.side(DARK).getEffects().size());
        }
    }

    @Test
    public void politicalEffectsChangeADestiny() {
        Battle battle = turn(LIGHT);
        battle.toHand(LIGHT, Tactic.ADD);
        battle.toHand(LIGHT, Tactic.DEFER);
        refresh(battle, LIGHT);
        battle.choose(LIGHT, "add");
        battle.choose(LIGHT, "defer");
        assertEquals("deployed, not used", 2, battle.side(LIGHT).getEffects().size());
        battle.toHand(LIGHT, Politician.LEIA);
        battle.toHand(LIGHT, Politician.YARUA);
        battle.effect(DARK, Tactic.SUBTRACT);
        battle.toHand(DARK, Politician.TIKKES);
        battle.end(LIGHT);
        battle.next(LIGHT, 5);
        battle.end(DARK);
        battle.choose(LIGHT, "defer_use");
        battle.choose(LIGHT, "add_use");
        assertEquals(8, battle.table.getDrawn().getValue());
        battle.choose(DARK, "subtract_use");
        assertEquals("2, 5, 3 and -3", 7, battle.last("totals").getExtra().get(LIGHT));
        assertEquals("3, and 2 for the Political Effect", 5, battle.last("totals").getExtra().get("damage"));
        assertEquals(0, battle.game.getGameState().getHand(LIGHT).stream().filter(c -> c.getBlueprintId(true).equals(Politician.LEIA.getBlueprintId())).count());
    }

    @Test
    public void iveDecidedToGoBack() {
        Battle battle = turn(DARK);
        Senator sio = battle.joins(LIGHT, Politician.SIO_BIBBLE);
        battle.toHand(LIGHT, Tactic.GO_BACK);
        refresh(battle, DARK);
        battle.next(DARK, 5);
        battle.choose(DARK, "lobby", sio);
        assertTrue(sio.hasCrossed());
        battle.end(DARK);
        battle.choose(LIGHT, "go_back", sio);
        assertEquals("even one who has crossed", Zone.HAND, sio.getCard().getZone());
        assertEquals(1, battle.side(LIGHT).getFloor().size());

        battle = turn(DARK);
        battle.toHand(LIGHT, Tactic.GO_BACK);
        battle.endBoth(DARK);
        battle.choose(LIGHT, "go_back_destiny");
        assertEquals(2, battle.count("destiny", LIGHT));
        assertEquals("politics 0", (int) (Integer) battle.last("totals").getExtra().get(LIGHT), battle.last("totals").getState().get(LIGHT).destiny());
    }

    @Test
    public void stayHere() {
        Battle battle = turn(LIGHT);
        battle.toHand(LIGHT, Tactic.STAY_HERE);
        battle.joins(DARK, Politician.TIKKES);
        battle.joins(LIGHT, Politician.YARUA);
        battle.end(LIGHT);
        battle.next(LIGHT, 4, 1);
        battle.next(DARK, 5);
        battle.end(DARK);
        assertFalse("justice and taxation are not enough", battle.can(LIGHT, "stay_here", battle.side(LIGHT).find(Politician.YARUA)));
        battle.choose(LIGHT, "stay_here");
        assertEquals("2, 2, 4 and 1", 9, battle.last("totals").getExtra().get(LIGHT));
        assertEquals("5 less 4", 1, battle.last("totals").getState().get(LIGHT).attrition());
    }

    @Test
    public void oneMoreBattleDestiny() {
        Battle battle = turn(LIGHT);
        battle.toHand(LIGHT, Tactic.BODYGUARD);
        battle.toHand(DARK, Tactic.WIPE_THEM_OUT);
        battle.endBoth(LIGHT);
        battle.choose(LIGHT, "bodyguard");
        battle.choose(DARK, "wipe_them_out");
        assertEquals(2, battle.count("destiny", LIGHT));
        assertEquals("one without the ability for more", 1, battle.count("destiny", DARK));
        assertEquals(9, battle.last("totals").getState().get(LIGHT).force());
    }

    @Test
    public void anotherDestiny() {
        Battle battle = turn(LIGHT);
        battle.toHand(LIGHT, Tactic.REDRAW);
        battle.end(LIGHT);
        battle.next(LIGHT, 1, 5);
        battle.end(DARK);
        battle.choose(LIGHT, "redraw");
        assertEquals(2, battle.count("destiny", LIGHT));
        assertEquals("the first one does not count", 7, battle.last("totals").getExtra().get(LIGHT));
    }

    @Test
    public void wereLeaving() {
        Battle battle = turn(DARK);
        PhysicalCard card = battle.toHand(LIGHT, Tactic.LEAVING);
        battle.joins(DARK, Politician.AKS_MOE);
        battle.end(DARK);
        battle.next(LIGHT, 1);
        battle.next(DARK, 5);
        battle.end(LIGHT);
        battle.choose(LIGHT, "leaving");
        assertEquals(0, battle.side(LIGHT).getDamage());
        assertEquals(Zone.OUT_OF_PLAY, card.getZone());
    }

    @Test
    public void areYouBrainDead() {
        Battle battle = turn(DARK);
        battle.toHand(LIGHT, Tactic.BRAIN_DEAD);
        Senator yarua = battle.joins(LIGHT, Politician.YARUA);
        battle.joins(DARK, Politician.AKS_MOE);
        battle.joins(DARK, Politician.TIKKES);
        battle.end(DARK);
        battle.next(LIGHT, 1);
        battle.next(DARK, 5);
        battle.end(LIGHT);
        // 5 to 14 is 9 and 1 for Aks Moe; Yarua is worth 4 and the card 3
        battle.choose(LIGHT, "brain_dead");
        assertEquals(3, battle.side(LIGHT).getDamage());
        assertFalse(battle.game.getGameState().getLostPile(LIGHT).contains(yarua.getCard()));
    }

    @Test
    public void senseCancelsAnInterrupt() {
        for (int destiny : new int[]{2, 5}) {
            Battle battle = with(DARK, Tactic.BOARD);
            battle.toHand(LIGHT, Tactic.SENSE);
            refresh(battle, DARK);
            battle.next(LIGHT, destiny);
            battle.choose(DARK, "board");
            assertEquals("response", battle.table.getAsk(LIGHT));
            battle.choose(LIGHT, "sense");
            assertEquals(destiny < 4 ? 0 : 2, battle.hand(DARK));
        }
    }

    // ---- what is said

    @Test
    public void aLineIsFollowedByItsReply() {
        Battle battle = new Battle("yarua", "lottdod", SenateBattleTable.FULL_GAME, SenateBattleMotions.get().all(), false, 11);
        battle.playToTheEnd(Set.of(LIGHT, DARK), new Random(1));
        SenateBattleEvent line = null;
        int pairs = 0;
        for (SenateBattleEvent event : battle.table.getEvents()) {
            if (line != null) {
                assertEquals("banter", event.getType());
                assertEquals(true, event.getExtra().get("reply"));
                assertNotEquals(line.getSeat(), event.getSeat());
                line = null;
                pairs++;
            } else if (event.getType().equals("banter")) {
                assertEquals(false, event.getExtra().get("reply"));
                line = event;
            }
            assertNotNull(event.getType() + " has no text", event.getText());
            assertEquals(2, event.getState().size());
        }
        assertTrue(pairs >= 4 * 2);
        assertNotNull(battle.last("result").getExtra().get("headline"));
    }
}
