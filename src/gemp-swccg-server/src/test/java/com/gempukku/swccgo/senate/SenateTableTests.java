package com.gempukku.swccgo.senate;

import com.gempukku.swccgo.ai.senate.SenateAi;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.senate.Delegate;
import com.gempukku.swccgo.logic.senate.Delegation;
import com.gempukku.swccgo.logic.senate.HouseRule;
import com.gempukku.swccgo.logic.senate.Law;
import com.gempukku.swccgo.logic.senate.Motion;
import com.gempukku.swccgo.logic.senate.Politician;
import com.gempukku.swccgo.logic.senate.SenateEvent;
import com.gempukku.swccgo.logic.senate.SenateOption;
import com.gempukku.swccgo.logic.senate.SenateTable;
import com.gempukku.swccgo.logic.senate.Tactic;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.timing.processes.senate.SenateGameProcess;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Senate debates played headless on the real game engine: every pairing to the end, the rules, and what each card does. */
public class SenateTableTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String LIGHT = "light";
    private static final String DARK = "~dark";

    private static class Debate {
        final DefaultSwccgGame game;
        final DefaultUserFeedback feedback = new DefaultUserFeedback();
        final SenateTable table;
        final Map<String, SenateAi> players = new HashMap<>();
        int decisions;

        /** @param everyCard true to add one of each card of its side to a deck, for trying them out */
        Debate(String light, String dark, int target, boolean everyCard, long seed) {
            Map<String, SwccgDeck> decks = new HashMap<>();
            decks.put(LIGHT, SenateLeaders.get().byId(light).deck(LIGHT));
            decks.put(DARK, SenateLeaders.get().byId(dark).deck(DARK));
            if (everyCard) {
                for (Tactic tactic : Tactic.values())
                    decks.get(tactic.ordinal() <= Tactic.SENSE_LIGHT.ordinal() ? LIGHT : DARK).addCard(tactic.getBlueprintId());
                for (Politician politician : Politician.values())
                    decks.get(politician.ordinal() <= Politician.LEIA.ordinal() ? LIGHT : DARK).addCard(politician.getBlueprintId());
            }
            game = new DefaultSwccgGame(FORMATS.getFormat("open"), decks, feedback, LIBRARY, new HashMap<>(Map.of(LIGHT, 0, DARK, 0)), false);
            feedback.setGame(game);
            game.getGameState().setRandomSeed(seed);
            table = new SenateTable(SenateLeaders.get().byId(light).atTable(LIGHT, false), SenateLeaders.get().byId(dark).atTable(DARK, true), target, new SenateDialogue());
            game.setSenateTable(table);
            for (String seat : List.of(LIGHT, DARK)) {
                SenateAi ai = new SenateAi(new Random(seed));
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

        SenateOption option(String seat, String action) {
            List<SenateOption> options = table.getOptions(seat);
            if (options != null)
                for (SenateOption option : options)
                    if (option.action().equals(action))
                        return option;
            return null;
        }

        void choose(String seat, String action) {
            assertNotNull(seat + " is asked nothing", table.getOptions(seat));
            SenateOption option = option(seat, action);
            assertNotNull(action + " is not among " + table.getOptions(seat), option);
            answer(seat, table.getOptions(seat).indexOf(option));
        }

        PhysicalCard find(String seat, String blueprintId) {
            for (PhysicalCard card : game.getGameState().getAllPermanentCards())
                if (card.getOwner().equals(seat) && card.getBlueprintId(true).equals(blueprintId) && card.getZone() != Zone.OUTSIDE_OF_DECK
                        && side(seat).getDelegate(card.getCardId()) == null)
                    return card;
            throw new AssertionError("No " + blueprintId);
        }

        void toHand(String seat, String blueprintId) {
            PhysicalCard card = find(seat, blueprintId);
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().addCardToZone(card, Zone.HAND, seat);
        }

        /** The next destinies of a side, by cards of its own deck. */
        void next(String seat, int... destinies) {
            for (int i = destinies.length - 1; i >= 0; i--) {
                PhysicalCard found = null;
                List<PhysicalCard> reserve = game.getGameState().getReserveDeck(seat);
                for (int k = destinies.length - 1 - i; k < reserve.size() && found == null; k++)
                    if (Math.round(SenateGameProcess.destinyNumber(reserve.get(k))) == destinies[i])
                        found = reserve.get(k);
                assertNotNull("No destiny " + destinies[i], found);
                game.getGameState().removeCardsFromZone(List.of(found));
                game.getGameState().addCardToTopOfZone(found, Zone.RESERVE_DECK, seat);
            }
        }

        void joins(String seat, Politician politician) {
            PhysicalCard card = find(seat, politician.getBlueprintId());
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, seat);
            side(seat).join(new Delegate(card, politician, false));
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

        SenateEvent last(String type) {
            SenateEvent found = null;
            for (SenateEvent event : table.getEvents())
                if (event.getType().equals(type))
                    found = event;
            return found;
        }

        Delegate delegate(String seat, Politician politician) {
            for (Delegate delegate : side(seat).getFloor())
                if (delegate.getPolitician() == politician)
                    return delegate;
            return null;
        }
    }

    /** What stands before the first turn of a debate. */
    private interface Setting {
        void prepare(Debate debate);
    }

    /** The first motion of a debate in which this side proposes: empty hands, 6 Force each, then what the test wants. */
    private static Debate firstMotion(String light, String dark, String proposer, Setting setting) {
        for (long seed = 1; ; seed++) {
            Debate debate = new Debate(light, dark, 3, true, seed);
            if (!debate.asked().equals(proposer))
                continue;
            for (String seat : List.of(LIGHT, DARK)) {
                for (PhysicalCard card : new ArrayList<>(debate.game.getGameState().getHand(seat))) {
                    debate.game.getGameState().removeCardsFromZone(List.of(card));
                    debate.game.getGameState().addCardToTopOfZone(card, Zone.USED_PILE, seat);
                }
                debate.force(seat, 6);
            }
            // a motion without a special rule
            List<SenateOption> options = debate.table.getOptions(proposer);
            SenateOption plain = null;
            for (SenateOption option : options)
                if (Motion.values()[option.value()].getRule() == HouseRule.NONE)
                    plain = option;
            if (plain == null)
                continue;
            setting.prepare(debate);
            // a card wanted in hand may have come from the Force Pile
            for (String seat : List.of(LIGHT, DARK))
                debate.force(seat, 6);
            debate.answer(proposer, options.indexOf(plain));
            return debate;
        }
    }

    private static Debate withCard(String seat, Tactic tactic, Setting setting) {
        return firstMotion("amidala", "orn", seat, debate -> {
            debate.toHand(seat, tactic.getBlueprintId());
            setting.prepare(debate);
        });
    }

    private static String action(Tactic tactic) {
        return tactic.getAction();
    }

    private static String other(String seat) {
        return seat.equals(LIGHT) ? DARK : LIGHT;
    }

    @Test
    public void everyPairingDebatesToTheEnd() {
        for (SenateLeaders.Entry light : SenateLeaders.get().all())
            for (SenateLeaders.Entry dark : SenateLeaders.get().opponentsOf(light)) {
                if (light.getSide() != Side.LIGHT)
                    continue;
                for (boolean random : new boolean[]{false, true}) {
                    Debate debate = new Debate(light.getId(), dark.getId(), 3, random, 7);
                    Random chance = new Random(3);
                    while (debate.game.getWinner() == null) {
                        assertFalse("Nobody is asked anything but the debate is not over", debate.feedback.getUsersPendingDecision().isEmpty());
                        String seat = debate.asked();
                        List<SenateOption> options = debate.table.getOptions(seat);
                        assertEquals(options.size(), debate.feedback.getAwaitingDecision(seat).getDecisionParameters().get("results").length);
                        debate.answer(seat, random ? chance.nextInt(options.size())
                                : Integer.parseInt(debate.players.get(seat).decide(seat, debate.feedback.getAwaitingDecision(seat), debate.game.getGameState())));
                        assertTrue("The debate seems stuck", ++debate.decisions < 3000);
                    }
                    assertEquals(debate.table.getWinner(), debate.game.getWinner());
                    assertEquals(3, debate.side(debate.game.getWinner()).getWins());
                    assertNotNull(debate.last("finish"));
                }
            }
    }

    @Test
    public void makingTheCaseIsWorthPoliticsAndTheAgenda() {
        Debate debate = firstMotion("valorum", "orn", LIGHT, d -> {
        });
        boolean onTopic = debate.table.isOnTopic(debate.side(LIGHT).getLeaderOnFloor());
        debate.choose(LIGHT, "case");
        assertEquals(5 + (onTopic ? SenateTable.AGENDA_BONUS : 0), debate.side(LIGHT).getVotes());
        assertEquals(SenateTable.CASE_RANCOR, debate.table.getRancor());
        assertEquals("each speaks once", false, debate.side(LIGHT).getLeaderOnFloor().canSpeak());
        assertEquals("now it is the other side's turn", DARK, debate.asked());
    }

    @Test
    public void thunderAddsADestinyToTheVotesAndToTheRancor() {
        Debate debate = firstMotion("amidala", "orn", LIGHT, d -> d.next(LIGHT, 5));
        debate.choose(LIGHT, "thunder");
        assertEquals(2 + 5, debate.side(LIGHT).getVotes());
        assertEquals(5, debate.table.getRancor());
    }

    @Test
    public void whoeverCausesTheUproarLosesTheMotion() {
        Debate debate = firstMotion("amidala", "orn", LIGHT, d -> {
            d.next(LIGHT, 5);
            d.table.setRancor(8);
            d.side(LIGHT).setVotes(30);
        });
        debate.choose(LIGHT, "thunder");
        assertNotNull(debate.last("uproar"));
        assertEquals(0, debate.side(LIGHT).getWins());
        assertEquals(1, debate.side(DARK).getWins());
        assertEquals("the side that lost proposes the next one", LIGHT, debate.table.getProposer().getSeat());
        assertTrue("a motion that was not carried is no law", debate.side(DARK).getLaws().isEmpty());
    }

    @Test
    public void aSpeechThatIsCertainToCauseAnUproarIsNotOffered() {
        Debate debate = firstMotion("amidala", "orn", LIGHT, d -> d.table.setRancor(10));
        debate.table.setRancor(debate.table.getPatience() - 1);
        debate.choose(LIGHT, "draw"); // asks again
        for (String action : List.of("case", "thunder", "accuse"))
            assertNull(action, debate.option(LIGHT, action));
        assertNotNull(debate.option(LIGHT, "yield"));
    }

    @Test
    public void anAccusationIsAnsweredWithAComeback() {
        for (boolean good : new boolean[]{true, false}) {
            Debate debate = firstMotion("amidala", "orn", LIGHT, d -> {
                d.next(LIGHT, 4);
                d.side(DARK).setVotes(10);
            });
            debate.choose(LIGHT, "accuse");
            assertEquals(SenateTable.ACCUSATION_RANCOR, debate.table.getRancor());
            assertEquals("comeback", debate.table.getAsk(DARK));
            List<SenateOption> comebacks = debate.table.getOptions(DARK);
            assertEquals(3, comebacks.size());
            for (int i = 0; i < 3; i++)
                if (comebacks.get(i).value() == (good ? 1 : 0)) {
                    debate.answer(DARK, i);
                    break;
                }
            // Amidala 2 and destiny 4 against Orn Free Taa 2 and a thick skin of 2, or 4 more after a good comeback
            assertEquals(good ? 0 : SenateTable.SHAME, debate.side(LIGHT).getVotes());
            assertEquals(good ? 10 + SenateTable.LAUGHS : 10 - SenateTable.SHAME, debate.side(DARK).getVotes());
            assertEquals(!good, debate.side(DARK).getLeaderOnFloor().isShamed());
        }
    }

    @Test
    public void whenBothYieldTheVotesAreCountedAndACarriedMotionIsLaw() {
        Debate debate = firstMotion("amidala", "orn", LIGHT, d -> d.side(LIGHT).setVotes(20));
        Motion motion = debate.table.getMotion();
        debate.choose(LIGHT, "yield");
        debate.choose(DARK, "yield");
        assertEquals(1, debate.side(LIGHT).getWins());
        assertEquals(List.of(motion), debate.side(LIGHT).getLaws());
        assertEquals("the other side proposes next", DARK, debate.table.getProposer().getSeat());
        assertEquals("everybody starts again", 0, debate.side(LIGHT).getVotes());
    }

    @Test
    public void aTieDefeatsTheMotionUnlessTheChancellorProposed() {
        for (String leader : List.of("amidala", "valorum")) {
            Debate debate = firstMotion(leader, "orn", LIGHT, d -> {
                d.next(LIGHT, 3);
                d.next(DARK, 3);
                d.side(DARK).setVotes(leader.equals("valorum") ? 1 : 0); // he adds 1 to his roll call
            });
            debate.choose(LIGHT, "yield");
            debate.choose(DARK, "yield");
            assertNotNull(debate.last("tie"));
            assertEquals(leader.equals("valorum") ? 1 : 0, debate.side(LIGHT).getWins());
        }
    }

    @Test
    public void delegatesTakeForceAndStay() {
        Debate debate = firstMotion("amidala", "orn", LIGHT, d -> d.toHand(LIGHT, Politician.PALPATINE.getBlueprintId()));
        debate.choose(LIGHT, "join");
        assertEquals(6 - Politician.PALPATINE.getCost(), debate.force(LIGHT));
        assertNotNull(debate.delegate(LIGHT, Politician.PALPATINE));
        assertEquals("he speaks well of her", 3, debate.table.politics(debate.side(LIGHT), debate.delegate(LIGHT, Politician.AMIDALA)));
        assertEquals("it is still their turn", LIGHT, debate.asked());
    }

    @Test
    public void lawsHelpTheSideThatCarriedThem() {
        Debate debate = firstMotion("amidala", "orn", LIGHT, d -> {
        });
        Delegation side = debate.side(LIGHT);
        int before = debate.table.speechValue(side, side.getLeaderOnFloor(), com.gempukku.swccgo.logic.senate.Tone.CASE);
        side.addLaw(Motion.ANOTHER_PATHETIC_LIFEFORM);
        assertEquals(before + 1, debate.table.speechValue(side, side.getLeaderOnFloor(), com.gempukku.swccgo.logic.senate.Tone.CASE));
        side.addLaw(Motion.SECURITY_CONTROL);
        assertEquals(2, debate.table.rollCallBonus(side));
        side.addLaw(Motion.SECURE_ROUTE);
        assertEquals(Politician.PALPATINE.getCost() - 1, debate.table.costToJoin(side, Politician.PALPATINE));
        Set<Law> light = EnumSet.noneOf(Law.class), dark = EnumSet.noneOf(Law.class);
        for (Motion motion : Motion.values())
            (motion.getSide() == Side.LIGHT ? light : dark).add(motion.getLaw());
        assertEquals("both sides can make every kind of law", EnumSet.allOf(Law.class), light);
        assertEquals(EnumSet.allOf(Law.class), dark);
    }

    // ---- what the leaders do

    @Test
    public void leadersHaveTheirWays() {
        Debate debate = firstMotion("palpatine", "orn", LIGHT, d -> d.table.setRancor(4));
        debate.choose(LIGHT, "stir");
        assertEquals(6, debate.table.getRancor());
        assertNull("once each motion", debate.option(LIGHT, "soothe"));

        debate = firstMotion("horox", "orn", LIGHT, d -> d.table.setRancor(4));
        debate.choose(LIGHT, "case");
        assertEquals(2, debate.table.getRancor());

        debate = firstMotion("valorum", "orn", LIGHT, d -> {
        });
        assertNull("the Chancellor never thunders", debate.option(LIGHT, "thunder"));

        debate = firstMotion("amidala", "orn", DARK, d -> {
        });
        debate.choose(DARK, "buy2");
        assertEquals(4, debate.side(DARK).getVotes());
        assertEquals(4, debate.force(DARK));

        debate = firstMotion("amidala", "lottdod", LIGHT, d -> d.next(LIGHT, 5));
        debate.choose(LIGHT, "thunder");
        debate.choose(DARK, "object");
        debate.choose(LIGHT, "pass");
        assertEquals(2 + 5 - 2, debate.side(LIGHT).getVotes());

        debate = firstMotion("amidala", "passel", DARK, d -> {
            d.next(DARK, 5);
            d.table.setRancor(8);
        });
        debate.choose(DARK, "thunder");
        assertNull("somebody else is blamed", debate.last("uproar"));
        assertEquals(0, debate.side(DARK).getVotes());

        debate = firstMotion("amidala", "aksmoe", LIGHT, d -> d.next(LIGHT, 5));
        debate.choose(LIGHT, "thunder");
        assertEquals("a commission first", 2 + 5 - 1, debate.side(LIGHT).getVotes());

        debate = firstMotion("amidala", "toonbuck", DARK, d -> {
        });
        debate.choose(DARK, "case");
        assertEquals(1, debate.game.getGameState().getHand(DARK).size());

        debate = firstMotion("yarua", "orn", LIGHT, d -> {
        });
        assertEquals(2 + 2, debate.table.accusationStrength(debate.side(LIGHT), debate.side(LIGHT).getLeaderOnFloor(), debate.side(DARK).getLeaderOnFloor()));
        assertEquals(2 - 2, debate.table.accusationStrength(debate.side(DARK), debate.side(DARK).getLeaderOnFloor(), debate.side(LIGHT).getLeaderOnFloor()));
    }

    // ---- cards against a speech

    @Test
    public void aDiscreditedSpeakerHasNoPolitics() {
        for (Tactic tactic : List.of(Tactic.BASELESS_ACCUSATIONS, Tactic.LITTLE_REAL_POWER)) {
            String seat = tactic == Tactic.BASELESS_ACCUSATIONS ? LIGHT : DARK, speaker = other(seat);
            Debate debate = firstMotion("amidala", "orn", speaker, d -> {
                d.toHand(seat, tactic.getBlueprintId());
                d.next(speaker, 4);
            });
            debate.choose(speaker, "thunder");
            debate.choose(seat, action(tactic));
            assertEquals(tactic.name(), 4, debate.side(speaker).getVotes());
        }
    }

    @Test
    public void hecklingCostsVotesAndRaisesTheRancor() {
        for (Tactic tactic : List.of(Tactic.ARE_YOU_BRAIN_DEAD, Tactic.KILL_THEM_IMMEDIATELY)) {
            String seat = tactic == Tactic.ARE_YOU_BRAIN_DEAD ? LIGHT : DARK, speaker = other(seat);
            Debate debate = firstMotion("amidala", "orn", speaker, d -> {
                d.toHand(seat, tactic.getBlueprintId());
                d.next(speaker, 4);
                d.next(seat, 3);
            });
            debate.choose(speaker, "thunder");
            debate.choose(seat, action(tactic));
            assertEquals(tactic.name(), 2 + 4 - 3, debate.side(speaker).getVotes());
            assertEquals(4 + 2, debate.table.getRancor());
        }
    }

    @Test
    public void someCardsMakeAnAccusationComeToNothing() {
        for (Tactic tactic : List.of(Tactic.MY_LOYAL_BODYGUARD, Tactic.TC_14)) {
            String seat = tactic == Tactic.MY_LOYAL_BODYGUARD ? LIGHT : DARK, accuser = other(seat);
            Debate debate = firstMotion("amidala", "orn", accuser, d -> d.toHand(seat, tactic.getBlueprintId()));
            debate.choose(accuser, "accuse");
            debate.choose(seat, action(tactic));
            assertFalse(debate.side(seat).getLeaderOnFloor().isShamed());
            assertNull(debate.last("verdict"));
            assertEquals("the debate goes on", seat, debate.asked());
        }
    }

    // ---- cards about a destiny just drawn

    @Test
    public void anotherDestinyIsDrawn() {
        for (Tactic tactic : List.of(Tactic.MINDFUL_OF_THE_FUTURE, Tactic.MASTERFUL_MOVE)) {
            String seat = tactic == Tactic.MINDFUL_OF_THE_FUTURE ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> d.next(seat, 2, 5));
            debate.choose(seat, "thunder");
            debate.choose(seat, action(tactic));
            assertEquals(tactic.name(), 2 + 5, debate.side(seat).getVotes());
            assertEquals(5, debate.table.getRancor());
        }
    }

    @Test
    public void dropKeepsTheDestinyOutOfTheRancor() {
        Debate debate = withCard(DARK, Tactic.DROP, d -> {
            d.next(DARK, 5);
            d.table.setRancor(8);
        });
        debate.choose(DARK, "thunder");
        debate.choose(DARK, "drop");
        assertEquals(7, debate.side(DARK).getVotes());
        assertEquals(8, debate.table.getRancor());
    }

    @Test
    public void stayHereCalmsTheChamberInTimeOrInATurn() {
        Debate debate = withCard(LIGHT, Tactic.STAY_HERE_WHERE_ITS_SAFE, d -> {
            d.next(LIGHT, 5, 4);
            d.table.setRancor(8);
        });
        debate.choose(LIGHT, "thunder");
        debate.choose(LIGHT, "stay_here_where_its_safe");
        assertNull(debate.last("uproar"));
        assertEquals(8 - 4 + 5, debate.table.getRancor());

        debate = withCard(LIGHT, Tactic.STAY_HERE_WHERE_ITS_SAFE, d -> {
            d.next(LIGHT, 4);
            d.table.setRancor(8);
        });
        debate.choose(LIGHT, "stay_here_where_its_safe");
        assertEquals(4, debate.table.getRancor());
    }

    // ---- cards in a turn

    @Test
    public void supportCountsInTheNextSpeech() {
        Map<Tactic, Integer> support = Map.of(Tactic.CORUSCANT_GUARD_LIGHT, 2, Tactic.CORUSCANT_GUARD_DARK, 2, Tactic.SPEAK_WITH_THE_JEDI_COUNCIL, 3, Tactic.WIPE_THEM_OUT, 4, Tactic.NO_CIVILITY_ONLY_POLITICS, 2);
        support.forEach((tactic, bonus) -> {
            String seat = tactic.ordinal() <= Tactic.SENSE_LIGHT.ordinal() ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> {
                d.next(seat, 1);
                d.table.setRancor(6);
            });
            debate.choose(seat, action(tactic));
            assertEquals(tactic.name(), (int) bonus, debate.side(seat).getNextBonus());
            assertEquals(tactic == Tactic.WIPE_THEM_OUT ? 7 : 6, debate.table.getRancor());
            debate.choose(seat, "thunder");
            assertEquals(tactic.name(), 2 + 1 + bonus, debate.side(seat).getVotes());
            assertEquals("only in one", 0, debate.side(seat).getNextBonus());
        });
    }

    @Test
    public void oneWhoHasSpokenMaySpeakAgain() {
        for (Tactic tactic : List.of(Tactic.IVE_DECIDED_TO_GO_BACK, Tactic.SQUABBLING_DELEGATES)) {
            String seat = tactic == Tactic.IVE_DECIDED_TO_GO_BACK ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> d.side(seat).getLeaderOnFloor().setSpoken(true));
            assertNull(debate.option(seat, "case"));
            debate.choose(seat, action(tactic));
            assertNotNull(tactic.name(), debate.option(seat, "case"));
        }
    }

    @Test
    public void aDelegateIsSentFor() {
        for (Tactic tactic : List.of(Tactic.MIGHT_OF_THE_REPUBLIC, Tactic.NEIMOIDIAN_ADVISOR)) {
            String seat = tactic == Tactic.MIGHT_OF_THE_REPUBLIC ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> {
            });
            debate.choose(seat, action(tactic));
            debate.choose(seat, "fetch");
            List<PhysicalCard> hand = debate.game.getGameState().getHand(seat);
            assertEquals(1, hand.size());
            assertNotNull(Politician.forBlueprint(hand.get(0).getBlueprintId(true)));
        }
    }

    @Test
    public void oneOfEachLeavesTheFloor() {
        for (Tactic tactic : List.of(Tactic.NEW_LEADERSHIP_IS_NEEDED, Tactic.THE_POINT_IS_CONCEDED)) {
            String seat = tactic == Tactic.NEW_LEADERSHIP_IS_NEEDED ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> {
                d.joins(LIGHT, Politician.SEI_TARIA);
                d.joins(DARK, Politician.LOTT_DOD);
                d.side(other(seat)).setVotes(5);
            });
            debate.choose(seat, action(tactic));
            assertEquals(tactic.name(), 1, debate.side(LIGHT).getFloor().size());
            assertEquals(tactic.name(), 1, debate.side(DARK).getFloor().size());
        }
    }

    @Test
    public void theVoteIsCalledAtOnce() {
        for (Tactic tactic : List.of(Tactic.VOTE_NOW_LIGHT, Tactic.VOTE_NOW_DARK)) {
            String seat = tactic == Tactic.VOTE_NOW_LIGHT ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> {
                d.side(seat).setVotes(20);
                for (int i = 0; i < 2; i++) {
                    d.side(LIGHT).spoke();
                    d.side(DARK).spoke();
                }
            });
            debate.choose(seat, action(tactic));
            assertEquals(tactic.name(), 1, debate.side(seat).getWins());
        }
        assertNull("not before both have spoken twice", withCard(LIGHT, Tactic.VOTE_NOW_LIGHT, d -> {
        }).option(LIGHT, "vote_now_light"));
    }

    @Test
    public void alterRepealsALaw() {
        for (Tactic tactic : List.of(Tactic.ALTER_LIGHT, Tactic.ALTER_DARK))
            for (int destiny : new int[]{4, 5}) {
                String seat = tactic == Tactic.ALTER_LIGHT ? LIGHT : DARK;
                Debate debate = withCard(seat, tactic, d -> {
                    d.side(other(seat)).addLaw(Motion.SECURE_ROUTE);
                    d.next(seat, destiny);
                });
                debate.choose(seat, action(tactic));
                assertEquals(tactic.name() + " " + destiny, destiny > SenateTable.SENSE ? 1 : 0, debate.side(other(seat)).getLaws().size());
            }
    }

    @Test
    public void theRancorIsChanged() {
        Map<Tactic, Integer> changes = Map.of(Tactic.CONTROL_LIGHT, -2, Tactic.CONTROL_DARK, -2, Tactic.KI_ADI_MUNDI, -4, Tactic.THE_PHANTOM_MENACE, 3);
        changes.forEach((tactic, change) -> {
            String seat = tactic.ordinal() <= Tactic.SENSE_LIGHT.ordinal() ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> d.table.setRancor(5));
            debate.choose(seat, action(tactic));
            assertEquals(tactic.name(), 5 + change, debate.table.getRancor());
        });
    }

    @Test
    public void twoCardsAreDrawn() {
        for (Tactic tactic : List.of(Tactic.WE_WISH_TO_BOARD_AT_ONCE, Tactic.WE_MUST_ACCELERATE_OUR_PLANS)) {
            String seat = tactic == Tactic.WE_WISH_TO_BOARD_AT_ONCE ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> {
            });
            debate.choose(seat, action(tactic));
            assertEquals(tactic.name(), 2, debate.game.getGameState().getHand(seat).size());
        }
    }

    @Test
    public void theCameraIsWorthAVoteASpeech() {
        for (Tactic tactic : List.of(Tactic.SENATE_HOVERCAM_LIGHT, Tactic.SENATE_HOVERCAM_DARK)) {
            String seat = tactic == Tactic.SENATE_HOVERCAM_LIGHT ? LIGHT : DARK;
            Debate debate = withCard(seat, tactic, d -> d.next(seat, 4));
            debate.choose(seat, action(tactic));
            debate.choose(seat, "thunder");
            assertEquals(tactic.name(), 2 + 1 + 4, debate.side(seat).getVotes());
        }
    }

    @Test
    public void aTragedyWinsVotesForWhoeverIsBehind() {
        Debate debate = withCard(LIGHT, Tactic.A_TRAGEDY_HAS_OCCURRED, d -> d.side(DARK).setVotes(6));
        debate.choose(LIGHT, "a_tragedy_has_occurred");
        assertEquals(3, debate.side(LIGHT).getVotes());
        assertEquals(2, debate.table.getRancor());
    }

    @Test
    public void nobodyThundersBeforeMaceWindu() {
        Debate debate = withCard(LIGHT, Tactic.MACE_WINDU, d -> {
        });
        debate.choose(LIGHT, "mace_windu");
        debate.choose(LIGHT, "yield");
        assertNotNull(debate.option(DARK, "case"));
        assertNull(debate.option(DARK, "thunder"));
    }

    @Test
    public void theDarkSideHasItsOwnFriends() {
        Debate debate = withCard(DARK, Tactic.NUTE_GUNRAY, d -> d.next(LIGHT, 4));
        debate.choose(DARK, "nute_gunray");
        debate.choose(DARK, "yield");
        debate.choose(LIGHT, "thunder");
        assertEquals(4 + 3, debate.table.getRancor());

        debate = withCard(DARK, Tactic.DARTH_SIDIOUS, d -> d.table.setRancor(7));
        debate.choose(DARK, "darth_sidious");
        assertEquals(3, debate.side(DARK).getVotes());

        debate = withCard(DARK, Tactic.ON_THE_PAYROLL, d -> d.joins(LIGHT, Politician.SEI_TARIA));
        debate.choose(DARK, "on_the_payroll");
        assertEquals(3, debate.side(DARK).getVotes());
        assertTrue(debate.delegate(LIGHT, Politician.SEI_TARIA).isShamed());

        for (int destiny : new int[]{4, 3}) {
            debate = withCard(DARK, Tactic.KEDER_THE_BLACK, d -> {
                d.joins(LIGHT, Politician.SEI_TARIA);
                d.next(DARK, destiny);
            });
            debate.choose(DARK, "keder_the_black");
            assertEquals("politics 3 against " + destiny, destiny > 3, debate.delegate(LIGHT, Politician.SEI_TARIA) == null);
        }
    }

    @Test
    public void senseCancelsAnInterrupt() {
        for (Tactic tactic : List.of(Tactic.SENSE_LIGHT, Tactic.SENSE_DARK))
            for (int destiny : new int[]{4, 5}) {
                String seat = tactic == Tactic.SENSE_LIGHT ? LIGHT : DARK, other = other(seat);
                Tactic interrupt = seat.equals(LIGHT) ? Tactic.CONTROL_DARK : Tactic.CONTROL_LIGHT;
                Debate debate = firstMotion("amidala", "orn", other, d -> {
                    d.toHand(seat, tactic.getBlueprintId());
                    d.toHand(other, interrupt.getBlueprintId());
                    d.table.setRancor(5);
                    d.next(seat, destiny);
                });
                debate.choose(other, action(interrupt));
                debate.choose(seat, "sense");
                assertEquals(tactic.name() + " " + destiny, destiny > SenateTable.SENSE ? 3 : 5, debate.table.getRancor());
            }
    }

    // ---- what is shown

    @Test
    public void handsAndTheRightComebackAreHidden() {
        Debate debate = firstMotion("amidala", "orn", LIGHT, d -> d.toHand(DARK, Tactic.DROP.getBlueprintId()));
        debate.choose(LIGHT, "accuse");
        Map<String, Object> mine = SenateTableView.build(debate.game, debate.table, null, DARK, debate.feedback.getAwaitingDecision(DARK));
        for (Object option : (List<?>) ((Map<?, ?>) mine.get("decision")).get("options"))
            assertFalse("the page does not know which comeback fits", ((Map<?, ?>) option).containsKey("value"));
        List<?> sides = (List<?>) mine.get("sides");
        assertEquals("your side comes first", DARK, ((Map<?, ?>) sides.get(0)).get("seat"));
        assertNotNull(((Map<?, ?>) sides.get(0)).get("hand"));
        assertFalse(((Map<?, ?>) sides.get(1)).containsKey("hand"));
        Map<String, Object> watched = SenateTableView.build(debate.game, debate.table, null, "somebody", null);
        assertEquals("spectator", watched.get("role"));
        assertNull(watched.get("decision"));
        for (Object side : (List<?>) watched.get("sides"))
            assertFalse(((Map<?, ?>) side).containsKey("hand"));
        for (Object event : (List<?>) watched.get("events"))
            if ("draw".equals(((Map<?, ?>) event).get("type")))
                assertFalse(((Map<?, ?>) event).containsKey("cards"));
    }
}
