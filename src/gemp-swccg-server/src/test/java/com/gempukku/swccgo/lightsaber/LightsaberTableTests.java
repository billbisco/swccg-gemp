package com.gempukku.swccgo.lightsaber;

import com.gempukku.swccgo.ai.lightsaber.LightsaberAi;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.lightsaber.Attack;
import com.gempukku.swccgo.logic.lightsaber.DuelEvent;
import com.gempukku.swccgo.logic.lightsaber.DuelOption;
import com.gempukku.swccgo.logic.lightsaber.Duelist;
import com.gempukku.swccgo.logic.lightsaber.FightCard;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Lightsaber matches played headless on the real game engine: every pairing to the finish, the rules, what each fight
 * card does, and what each viewer is shown.
 */
public class LightsaberTableTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String LIGHT = "light";
    private static final String DARK = "~dark";

    private interface Player {
        int choose(AwaitingDecision decision, List<DuelOption> options);
    }

    private static class Match {
        final DefaultSwccgGame game;
        final DefaultUserFeedback feedback = new DefaultUserFeedback();
        final LightsaberTable table;
        final Map<String, Player> players = new HashMap<>();
        final Map<String, Integer> chosen = new TreeMap<>();
        int decisions;

        Match(String light, String dark, int target) {
            this(light, dark, target, false);
        }

        /** @param everyCard true to add one of each fight card of its side to a deck, for trying them out */
        Match(String light, String dark, int target, boolean everyCard) {
            Map<String, SwccgDeck> decks = new HashMap<>();
            decks.put(LIGHT, Duelists.get().byId(light).deck(LIGHT));
            decks.put(DARK, Duelists.get().byId(dark).deck(DARK));
            for (FightCard card : everyCard ? FightCard.values() : new FightCard[0])
                decks.get(card.ordinal() <= FightCard.CONTROL_LIGHT.ordinal() ? LIGHT : DARK).addCard(card.getBlueprintId());
            game = new DefaultSwccgGame(FORMATS.getFormat("open"), decks, feedback, LIBRARY, new HashMap<>(Map.of(LIGHT, 0, DARK, 0)), false);
            feedback.setGame(game);
            table = new LightsaberTable(duelist(LIGHT, light, false), duelist(DARK, dark, true), target, 9, null);
            game.setLightsaberTable(table);
            ai(LIGHT);
            ai(DARK);
        }

        private static Duelist duelist(String seat, String id, boolean ai) {
            Duelists.Entry d = Duelists.get().byId(id);
            return new Duelist(seat, id, d.getName(), d.getCharacter(), d.getLightsaber(), ai)
                    .numbers(d.getPower(), d.getAbility(), d.getDefense()).bonuses(d.getCombatBonus(), d.getDuelBonus(), d.getStrikeBonus());
        }

        Match ai(String seat) {
            LightsaberAi ai = new LightsaberAi();
            ai.setGame(game);
            players.put(seat, (decision, options) -> Integer.parseInt(ai.decide(seat, decision, game.getGameState())));
            return this;
        }

        Match random(String seat, long seed) {
            Random random = new Random(seed);
            players.put(seat, (decision, options) -> random.nextInt(options.size()));
            return this;
        }

        Match seed(long seed) {
            game.getGameState().setRandomSeed(seed);
            return this;
        }

        Match start() {
            game.startGame();
            return this;
        }

        void answer(String seat, int index) {
            AwaitingDecision decision = feedback.getAwaitingDecision(seat);
            chosen.merge(duelist(seat).getId() + " " + table.getOptions(seat).get(index).action(), 1, Integer::sum);
            feedback.participantDecided(seat);
            try {
                decision.decisionMade(String.valueOf(index));
            } catch (DecisionResultInvalidException e) {
                throw new AssertionError(e);
            }
        }

        Match playOut() {
            while (game.getWinner() == null) {
                assertFalse("Nobody is asked anything but the match is not over", feedback.getUsersPendingDecision().isEmpty());
                for (String seat : new ArrayList<>(feedback.getUsersPendingDecision())) {
                    List<DuelOption> options = table.getOptions(seat);
                    assertNotNull(options);
                    assertEquals(options.size(), feedback.getAwaitingDecision(seat).getDecisionParameters().get("results").length);
                    answer(seat, players.get(seat).choose(feedback.getAwaitingDecision(seat), options));
                    assertTrue("The match seems stuck", ++decisions < 3000);
                }
                game.carryOutPendingActionsUntilDecisionNeeded();
            }
            return this;
        }

        Duelist duelist(String seat) {
            return table.getDuelist(seat);
        }

        int force(String seat) {
            return game.getGameState().getForcePile(seat).size();
        }

        void force(String seat, int amount) {
            while (force(seat) < amount)
                move(game.getGameState().getReserveDeck(seat).get(0), Zone.FORCE_PILE);
            while (force(seat) > amount)
                move(game.getGameState().getForcePile(seat).get(0), Zone.RESERVE_DECK);
        }

        int cards(String seat) {
            return game.getGameState().getHand(seat).size() + force(seat) + game.getGameState().getReserveDeckSize(seat)
                    + game.getGameState().getUsedPile(seat).size() + game.getGameState().getLostPile(seat).size() + duelist(seat).getCombatCards().size();
        }

        /** Gives a duelist exactly these cards in hand. */
        void hand(String seat, FightCard... cards) {
            for (PhysicalCard card : new ArrayList<>(game.getGameState().getHand(seat)))
                move(card, Zone.USED_PILE);
            for (FightCard fightCard : cards)
                move(find(seat, fightCard), Zone.HAND);
        }

        /** A combat card with this destiny. */
        void combatCard(String seat, float destiny) {
            PhysicalCard card = withDestiny(seat, destiny, List.of());
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().stackCard(card, duelist(seat).getCharacter(), true, false, false);
            duelist(seat).addCombatCard(card);
        }

        void noCombatCards(String seat) {
            for (PhysicalCard card : duelist(seat).getCombatCards()) {
                duelist(seat).removeCombatCard(card);
                move(card, Zone.USED_PILE);
            }
        }

        /** Stacks the Reserve Deck: a card with each of these destinies, the first one on top. */
        void next(String seat, float... destinies) {
            List<PhysicalCard> found = new ArrayList<>();
            for (float destiny : destinies)
                found.add(withDestiny(seat, destiny, found));
            Collections.reverse(found);
            for (PhysicalCard card : found)
                move(card, Zone.RESERVE_DECK);
        }

        private PhysicalCard withDestiny(String seat, float destiny, List<PhysicalCard> not) {
            for (List<PhysicalCard> pile : List.of(game.getGameState().getReserveDeck(seat), game.getGameState().getUsedPile(seat)))
                for (PhysicalCard card : pile)
                    if (!not.contains(card) && card.getBlueprint().getDestiny() == destiny)
                        return card;
            throw new AssertionError(seat + " has no destiny " + destiny);
        }

        private PhysicalCard find(String seat, FightCard fightCard) {
            for (List<PhysicalCard> pile : List.of(game.getGameState().getReserveDeck(seat), game.getGameState().getUsedPile(seat), game.getGameState().getLostPile(seat), game.getGameState().getForcePile(seat)))
                for (PhysicalCard card : pile)
                    if (card.getBlueprintId(true).equals(fightCard.getBlueprintId()))
                        return card;
            throw new AssertionError(seat + " has no " + fightCard);
        }

        private void move(PhysicalCard card, Zone zone) {
            if (card.getZone() != null)
                game.getGameState().removeCardsFromZone(List.of(card));
            if (zone == Zone.HAND)
                game.getGameState().addCardToZone(card, zone, card.getOwner());
            else
                game.getGameState().addCardToTopOfZone(card, zone, card.getOwner());
        }

        boolean can(String seat, Object action) {
            return index(seat, action) >= 0;
        }

        private int index(String seat, Object action) {
            List<DuelOption> options = table.getOptions(seat);
            for (int i = 0; options != null && i < options.size(); i++)
                if (options.get(i).action().equalsIgnoreCase(action.toString()))
                    return i;
            return -1;
        }

        Match choose(String seat, Object action) {
            int index = index(seat, action);
            assertTrue(seat + " cannot " + action + ": " + table.getOptions(seat), index >= 0);
            answer(seat, index);
            game.carryOutPendingActionsUntilDecisionNeeded();
            return this;
        }

        /** Goes on, without combat cards, until this seat may attack in a fresh exchange. */
        Match untilAttack(String seat) {
            for (int i = 0; i < 400; i++) {
                if ("attack".equals(table.getAsk(seat))) {
                    noCombatCards(LIGHT);
                    noCombatCards(DARK);
                    return this;
                }
                for (String asked : new ArrayList<>(feedback.getUsersPendingDecision())) {
                    List<DuelOption> options = table.getOptions(asked);
                    // a canceled duel or a miss moves the attack on
                    answer(asked, "attack".equals(table.getAsk(asked)) || "activate".equals(table.getAsk(asked)) ? 0 : options.size() - 1);
                }
                game.carryOutPendingActionsUntilDecisionNeeded();
                assertNull("the match ended first", game.getWinner());
            }
            throw new AssertionError(seat + " never attacks");
        }

        DuelEvent last(String type) {
            DuelEvent last = null;
            for (DuelEvent event : table.getEvents())
                if (event.getType().equals(type))
                    last = event;
            return last;
        }

        DuelEvent first(String type) {
            return table.getEvents().stream().filter(e -> e.getType().equals(type)).findFirst().orElse(null);
        }

        Float total(String seat) {
            return duelist(seat).getTotal();
        }
    }

    /** A match in which this seat attacks next, both without cards in hand; it has the Force for the attack and no more. */
    private static Match attacking(String light, String dark, String attacker) {
        for (long seed = 1; seed < 60; seed++) {
            Match match = new Match(light, dark, 3, true).seed(seed).start();
            // only a match whose first attack is this seat's: no attack is used up and no ability
            if (match.last("initiative").getSeat().equals(attacker)) {
                match.untilAttack(attacker);
                match.hand(LIGHT);
                match.hand(DARK);
                match.force(LIGHT, attacker.equals(LIGHT) ? 1 : 0);
                match.force(DARK, attacker.equals(DARK) ? 1 : 0);
                return match;
            }
        }
        throw new AssertionError();
    }

    private static List<String> ids(String side) {
        List<String> ids = new ArrayList<>();
        for (Duelists.Entry duelist : Duelists.get().all())
            if (duelist.getSide().equals(side))
                ids.add(duelist.getId());
        return ids;
    }

    @Test
    public void everyPairingFightsToTheFinish() {
        Set<String> actions = new TreeSet<>();
        for (String light : ids("LIGHT"))
            for (String dark : ids("DARK"))
                for (int i = 0; i < 8; i++) {
                    Match match = new Match(light, dark, i % 2 == 0 ? 3 : 2).seed(i * 31L + light.hashCode());
                    if (i > 1)
                        match.random(LIGHT, i).random(DARK, i + 100);
                    match.start();
                    int lightCards = match.cards(LIGHT), darkCards = match.cards(DARK);
                    match.playOut();
                    // a thrown lightsaber comes into its owner's piles
                    assertEquals(lightCards, match.cards(LIGHT));
                    assertEquals(darkCards + (match.duelist(DARK).isLightsaberThrown() ? 1 : 0), match.cards(DARK));
                    assertEquals(match.table.getTarget(), match.duelist(match.game.getWinner()).getRounds());
                    assertEquals(match.game.getWinner(), match.table.getWinner());
                    match.chosen.keySet().forEach(a -> actions.add(a.substring(a.indexOf(' ') + 1)));
                }
        for (FightCard card : FightCard.values()) {
            String action = card.name().toLowerCase(Locale.ROOT);
            if (card.getWhen() != FightCard.When.CANCEL)
                assertTrue(action + " was never played: " + actions, actions.contains(action));
        }
        assertTrue(actions.containsAll(List.of("throw", "again", "redraw", "fetch", "sense", "cancel", "useBoth", "place", "press", "stack", "scheme", "activate0", "activate3")));
    }

    // ---- the three attacks

    @Test
    public void aStrikeHitsWithMoreThanTheDefenseValue() {
        Match match = attacking("luke", "maul", LIGHT);
        match.next(LIGHT, 3, 3);
        match.choose(LIGHT, "strike");
        assertNotNull("6 is not more than 6", match.first("miss"));
        assertEquals(0, match.duelist(LIGHT).getRounds());

        match = attacking("luke", "maul", LIGHT);
        match.next(LIGHT, 3, 4);
        match.choose(LIGHT, "strike");
        assertEquals(1, match.duelist(LIGHT).getRounds());
        assertEquals("the loser of the round attacks next", DARK, match.last("exchange").getSeat());
        assertEquals(2, match.table.getRound());
    }

    @Test
    public void lightsaberCombatGoesToTheHigherTotal() {
        Match match = attacking("luke", "maul", LIGHT);
        match.next(LIGHT, 4, 3);
        match.next(DARK, 3, 3);
        match.choose(LIGHT, "combat");
        // Maul's lightsaber adds 1: a tie
        assertNotNull(match.last("tie"));
        assertEquals(0, match.duelist(LIGHT).getRounds() + match.duelist(DARK).getRounds());
        assertEquals(DARK, match.last("exchange").getSeat());
    }

    @Test
    public void aDuelAddsPowerOrAbilityAndCostsForce() {
        Match match = attacking("ben", "emperor", LIGHT);
        match.next(LIGHT, 2, 2);
        match.next(DARK, 2, 2);
        match.choose(LIGHT, "duel");
        // Ben: ability 6, 2 for the challenge and 2 more in a duel; the Emperor: ability 7
        assertEquals(1, match.duelist(LIGHT).getRounds());
        assertEquals(3f, match.last("score").getExtra().get("value"));
        assertEquals("a duel uses 1 Force", 0, match.force(LIGHT));
    }

    @Test
    public void nobodyMakesTheSameAttackTwiceRunning() {
        Match match = attacking("luke", "vader", LIGHT);
        match.next(LIGHT, 1, 1);
        match.choose(LIGHT, "strike").untilAttack(LIGHT);
        if (match.table.getRound() == 1)
            assertFalse(match.can(LIGHT, "strike"));
        assertTrue(match.can(LIGHT, "combat"));
    }

    @Test
    public void combatCardsAreUsedInsteadOfDrawing() {
        Match match = attacking("luke", "maul", LIGHT);
        match.combatCard(LIGHT, 5);
        match.next(LIGHT, 2);
        match.next(DARK, 1, 1);
        match.choose(LIGHT, "combat");
        assertEquals("draws", match.table.getAsk(LIGHT));
        match.choose(LIGHT, "use");
        assertEquals(1, match.duelist(LIGHT).getRounds());
        assertTrue(match.duelist(LIGHT).getCombatCards().isEmpty());
        assertEquals("combat", match.table.getEvents().stream().filter(e -> e.getType().equals("draw") && LIGHT.equals(e.getSeat())).findFirst().get().getCards().get(0).source());
    }

    // ---- cards that answer an attack

    private void cancels(FightCard card, String light, String dark, String attacker, String attack) {
        Match match = attacking(light, dark, attacker);
        String defender = attacker.equals(LIGHT) ? DARK : LIGHT;
        match.hand(defender, card);
        match.force(defender, 3);
        int force = 3;
        match.choose(attacker, attack).choose(defender, card);
        assertNotNull(card + " cancels", match.last("canceledAttack"));
        assertEquals(defender, match.last("exchange").getSeat());
        assertEquals(force - card.getForce(), match.force(defender));
    }

    @Test
    public void attacksAreCanceled() {
        cancels(FightCard.BLASTER_DEFLECTION, "ben", "vader", DARK, "strike");
        cancels(FightCard.A_JEDIS_CONCENTRATION, "ben", "vader", DARK, "strike");
        cancels(FightCard.JEDI_ESCAPE, "ben", "vader", DARK, "duel");
        cancels(FightCard.CLASH_OF_SABERS, "luke", "vader", DARK, "combat");
        cancels(FightCard.FORCE_FIELD, "luke", "vader", LIGHT, "strike");
        cancels(FightCard.LIGHTSABER_PARRY, "luke", "vader", LIGHT, "strike");
        cancels(FightCard.DARK_RAGE, "luke", "maul", LIGHT, "duel");
        cancels(FightCard.YOU_ARE_BEATEN, "luke", "vader", LIGHT, "combat");
    }

    @Test
    public void someAnswersCanBePaidFor() {
        Match match = attacking("luke", "vader", LIGHT);
        match.hand(DARK, FightCard.LIGHTSABER_PARRY);
        match.force(LIGHT, 5);
        match.choose(LIGHT, "duel").choose(DARK, FightCard.LIGHTSABER_PARRY);
        int lost = match.game.getGameState().getLostPile(LIGHT).size();
        match.choose(LIGHT, "pay");
        assertEquals(lost + 4, match.game.getGameState().getLostPile(LIGHT).size());
        assertNull(match.last("canceledAttack"));

        match = attacking("luke", "emperor", LIGHT);
        match.hand(DARK, FightCard.PROJECTIVE_TELEPATHY);
        match.force(LIGHT, 1);
        match.choose(LIGHT, "strike").choose(DARK, FightCard.PROJECTIVE_TELEPATHY);
        assertNotNull("too little Force to go on", match.last("canceledAttack"));
    }

    @Test
    public void dodgeMakesEachStrikeDestinyLess() {
        Match match = attacking("luke", "maul", DARK);
        match.hand(LIGHT, FightCard.DODGE);
        match.duelist(DARK).setPerkUsed(true);
        match.next(DARK, 5, 5);
        match.choose(DARK, "strike").choose(LIGHT, FightCard.DODGE);
        assertEquals(4f, match.first("miss").getExtra().get("value"));
    }

    @Test
    public void clingingToTheEdgeDrawsThreeAndKeepsTwo() {
        Match match = attacking("luke", "maul", DARK);
        match.hand(LIGHT, FightCard.CLINGING_TO_THE_EDGE);
        match.combatCard(DARK, 4);
        match.next(LIGHT, 1, 5, 4);
        match.next(DARK, 1, 2);
        match.choose(DARK, "combat").choose(LIGHT, FightCard.CLINGING_TO_THE_EDGE).choose(DARK, "draw");
        assertEquals(LIGHT, match.last("score").getSeat());
        assertEquals("9 to 4 with Maul's 1", 5f, match.last("score").getExtra().get("value"));
    }

    @Test
    public void forcePushTakesAHighCombatCard() {
        Match match = attacking("luke", "maul", DARK);
        match.hand(DARK, FightCard.FORCE_PUSH);
        match.combatCard(LIGHT, 5);
        match = attacking("luke", "maul", LIGHT);
        match.hand(DARK, FightCard.FORCE_PUSH);
        match.combatCard(LIGHT, 5);
        match.choose(LIGHT, "combat").choose(DARK, FightCard.FORCE_PUSH);
        assertTrue(match.duelist(LIGHT).getCombatCards().isEmpty());
        assertEquals(true, match.last("blocked").getExtra().get("success"));
    }

    // ---- cards for whoever is behind

    /** Attacks, and the one who is behind plays this card; what the total then is. */
    private Match clash(String light, String dark, String attacker, String attack, float[] lights, float[] darks, String behind, FightCard... cards) {
        Match match = attacking(light, dark, attacker);
        match.duelist(LIGHT).setPerkUsed(true);
        match.duelist(DARK).setPerkUsed(true);
        match.hand(behind, cards);
        for (FightCard card : cards)
            match.force(behind, match.force(behind) + card.getForce());
        if (lights != null)
            match.next(LIGHT, lights);
        if (darks != null)
            match.next(DARK, darks);
        match.choose(attacker, attack);
        assertEquals("clash", match.table.getAsk(behind));
        return match;
    }

    private static float[] d(float... destinies) {
        return destinies;
    }

    @Test
    public void addingToATotal() {
        // Luke adds 8, Vader 7
        assertEquals(LIGHT, clash("luke", "vader", LIGHT, "duel", d(1, 1, 5), d(3, 3), LIGHT, FightCard.COURAGE_OF_A_SKYWALKER)
                .choose(LIGHT, FightCard.COURAGE_OF_A_SKYWALKER).last("score").getSeat());
        assertEquals(DARK, clash("luke", "vader", DARK, "duel", d(3, 3), d(1, 1, 6), DARK, FightCard.FOCUSED_ATTACK)
                .choose(DARK, FightCard.FOCUSED_ATTACK).last("score").getSeat());
        assertEquals(LIGHT, clash("luke", "vader", LIGHT, "combat", d(1, 1, 5), d(3, 3), LIGHT, FightCard.THE_FORCE_IS_STRONG_WITH_THIS_ONE)
                .choose(LIGHT, FightCard.THE_FORCE_IS_STRONG_WITH_THIS_ONE).last("score").getSeat());
        assertEquals(DARK, clash("luke", "vader", LIGHT, "combat", d(3, 3), d(1, 1, 5), DARK, FightCard.I_HAVE_YOU_NOW)
                .choose(DARK, FightCard.I_HAVE_YOU_NOW).last("score").getSeat());
        assertEquals(DARK, clash("luke", "vader", LIGHT, "combat", d(3, 3), d(1, 1, 5), DARK, FightCard.RELEASE_YOUR_ANGER)
                .choose(DARK, FightCard.RELEASE_YOUR_ANGER).last("score").getSeat());
        // 8 + 6 against 7 + 2 + 4: one more is a tie
        Match match = clash("luke", "maul", DARK, "duel", d(3, 3), d(2, 2), DARK, FightCard.THE_EBB_OF_BATTLE);
        match.choose(DARK, FightCard.THE_EBB_OF_BATTLE);
        assertNotNull(match.last("tie"));
    }

    @Test
    public void aJedisFocusAddsTheTopOfTheLostPile() {
        Match match = attacking("luke", "vader", LIGHT);
        match.hand(LIGHT, FightCard.A_JEDIS_FOCUS);
        match.next(LIGHT, 5);
        match.move(match.game.getGameState().getReserveDeck(LIGHT).get(0), Zone.LOST_PILE);
        match.next(LIGHT, 1, 1);
        match.next(DARK, 3, 3);
        match.choose(LIGHT, "duel").choose(LIGHT, FightCard.A_JEDIS_FOCUS);
        assertEquals(5f, match.last("bonus").getExtra().get("value"));
        assertEquals(LIGHT, match.last("score").getSeat());
    }

    @Test
    public void addingToAStrike() {
        assertEquals(LIGHT, clash("luke", "maul", LIGHT, "strike", d(3, 3), null, LIGHT, FightCard.DONT_TREAD_ON_ME)
                .choose(LIGHT, FightCard.DONT_TREAD_ON_ME).last("score").getSeat());
        for (FightCard card : List.of(FightCard.SURFACE_DEFENSE, FightCard.VADERS_ANGER))
            assertEquals(card + "", DARK, clash("luke", "vader", DARK, "strike", null, d(2, 3), DARK, card).choose(DARK, card).last("score").getSeat());
        assertEquals(DARK, clash("luke", "vader", DARK, "strike", null, d(2, 1), DARK, FightCard.DARK_STRIKE).choose(DARK, FightCard.DARK_STRIKE).last("score").getSeat());
        Match match = clash("luke", "emperor", DARK, "strike", null, d(2, 2), DARK, FightCard.FORCE_LIGHTNING);
        match.choose(DARK, FightCard.FORCE_LIGHTNING);
        assertEquals("defense 7 less 4", DARK, match.last("score").getSeat());
    }

    @Test
    public void swingAndAMissTakesFromTheStrike() {
        Match match = clash("luke", "vader", DARK, "strike", d(5), d(4, 3), LIGHT, FightCard.SWING_AND_A_MISS);
        match.choose(LIGHT, FightCard.SWING_AND_A_MISS);
        assertEquals("9 less 5", 4f, match.first("miss").getExtra().get("value"));
    }

    @Test
    public void cancelingADestiny() {
        assertEquals(LIGHT, clash("luke", "vader", LIGHT, "combat", d(2, 2), d(1, 5), LIGHT, FightCard.GLANCING_BLOW)
                .choose(LIGHT, FightCard.GLANCING_BLOW).last("score").getSeat());
        assertEquals(DARK, clash("luke", "vader", LIGHT, "combat", d(1, 5), d(2, 2), DARK, FightCard.END_THIS_DESTRUCTIVE_CONFLICT)
                .choose(DARK, FightCard.END_THIS_DESTRUCTIVE_CONFLICT).last("score").getSeat());
        assertEquals(LIGHT, clash("ben", "vader", LIGHT, "duel", d(1, 1, 6), d(3, 3), LIGHT, FightCard.A_JEDIS_PATIENCE)
                .choose(LIGHT, FightCard.A_JEDIS_PATIENCE).last("score").getSeat());
        assertEquals("ability 6 for a 1", LIGHT, clash("luke", "vader", LIGHT, "combat", d(1, 1), d(3, 3), LIGHT, FightCard.SMOKE_SCREEN)
                .choose(LIGHT, FightCard.SMOKE_SCREEN).last("score").getSeat());
    }

    @Test
    public void aCombatCardIsCanceledAndDestinyDrawnInstead() {
        for (boolean light : new boolean[]{true, false}) {
            String mine = light ? LIGHT : DARK, theirs = light ? DARK : LIGHT;
            Match match = attacking("luke", "vader", mine);
            FightCard card = light ? FightCard.STRIKE_BLOCKED : FightCard.BLOW_PARRIED;
            match.hand(mine, card);
            match.combatCard(theirs, 5);
            match.next(mine, 2, 2);
            match.next(theirs, 1, 2);
            match.choose(mine, "combat").choose(theirs, "use").choose(mine, card);
            assertEquals(mine, match.last("score").getSeat());
            assertEquals("4 to 1 + 2 - 1", 2f, match.last("score").getExtra().get("value"));
        }
    }

    @Test
    public void gettingAwayFromALostClash() {
        for (FightCard card : List.of(FightCard.A_JEDIS_RESILIENCE, FightCard.HOUJIX, FightCard.GHHHK)) {
            boolean light = card != FightCard.GHHHK;
            Match match = clash("ben", "emperor", LIGHT, "duel", light ? d(1, 1) : d(4, 4), light ? d(4, 4) : d(1, 1), light ? LIGHT : DARK, card);
            match.choose(light ? LIGHT : DARK, card);
            assertNotNull(match.last("saved"));
            assertEquals(0, match.duelist(LIGHT).getRounds() + match.duelist(DARK).getRounds());
        }
    }

    // ---- cards against cards

    @Test
    public void senseCancelsWithADestinyBelowAbility() {
        for (float destiny : new float[]{2, 6}) {
            Match match = attacking("luke", "vader", LIGHT);
            match.hand(LIGHT, FightCard.SENSE_LIGHT);
            match.hand(DARK, FightCard.FORCE_FIELD);
            match.choose(LIGHT, "strike").choose(DARK, FightCard.FORCE_FIELD);
            assertEquals("cancel", match.table.getAsk(LIGHT));
            match.next(LIGHT, destiny, 1, 1);
            match.choose(LIGHT, "sense");
            assertEquals(destiny < 6, match.last("canceledAttack") == null);
            assertEquals(destiny < 6, match.last("cancel") != null);
        }
    }

    @Test
    public void controlCancelsSense() {
        Match match = attacking("luke", "emperor", LIGHT);
        match.hand(LIGHT, FightCard.SENSE_LIGHT);
        match.hand(DARK, FightCard.FORCE_FIELD, FightCard.CONTROL_DARK);
        match.choose(LIGHT, "strike").choose(DARK, FightCard.FORCE_FIELD).choose(LIGHT, "sense").choose(DARK, "cancel");
        assertNull("no destiny is drawn", match.last("sense"));
        assertNotNull("Force Field works", match.last("canceledAttack"));
    }

    @Test
    public void cardsCancelTheCardsTheyName() {
        Match match = clash("luke", "vader", DARK, "strike", null, d(2, 2), DARK, FightCard.DARK_STRIKE);
        match.hand(LIGHT, FightCard.STRIKE_BLOCKED);
        match.choose(DARK, FightCard.DARK_STRIKE).choose(LIGHT, "cancel");
        assertNotNull(match.first("miss"));
        assertEquals(6f, match.first("miss").getExtra().get("value"));
        assertTrue(FightCard.BLOW_PARRIED.cancels(FightCard.GLANCING_BLOW));
        assertTrue(FightCard.SWING_AND_A_MISS.cancels(FightCard.END_THIS_DESTRUCTIVE_CONFLICT));
        assertFalse(FightCard.SENSE_LIGHT.cancels(FightCard.DARK_STRIKE));
    }

    // ---- what only one duelist can do

    @Test
    public void specialAbilities() {
        Match match = attacking("quigon", "vader", LIGHT);
        match.next(LIGHT, 1, 2, 6);
        match.next(DARK, 3, 3);
        match.choose(LIGHT, "duel").choose(LIGHT, "redraw");
        assertEquals("7 + 2 + 2 + 6 to 7 + 6", LIGHT, match.last("score").getSeat());

        match = attacking("luke", "maul", DARK);
        match.next(DARK, 1, 1, 5, 4);
        match.choose(DARK, "strike").choose(DARK, "again");
        assertEquals(DARK, match.last("score").getSeat());

        match = attacking("luke", "vader", DARK);
        match.next(DARK, 3, 3);
        match.next(LIGHT, 3, 3);
        match.choose(DARK, "throw");
        assertEquals("7 + 2 + 8 to 8 + 6", DARK, match.last("score").getSeat());
        assertNull(match.duelist(DARK).getLightsaber());
        assertEquals(6, match.duelist(DARK).getDefense());
        assertFalse(match.duelist(DARK).canStrike());
        assertTrue("only once", match.duelist(DARK).isPerkUsed());

        match = attacking("luke", "emperor", DARK);
        if (match.can(DARK, "fetch")) {
            match.choose(DARK, "fetch");
            assertTrue(match.game.getGameState().getHand(DARK).stream().anyMatch(c -> c.getBlueprintId(true).equals("9_136")));
            assertEquals("attack", match.table.getAsk(DARK));
        }
        match = new Match("luke", "mara", 3).seed(5).start();
        assertEquals("5 to start, 1 for the round and 1 for the exchange", 7, match.game.getGameState().getHand(DARK).size());
        assertEquals(5, match.game.getGameState().getHand(LIGHT).size());
    }

    @Test
    public void lukeFightsHarderWhenBehind() {
        Match match = attacking("luke", "vader", LIGHT);
        match.duelist(DARK).winRound();
        match.next(LIGHT, 3, 3);
        match.next(DARK, 3, 3);
        match.choose(LIGHT, "combat");
        assertEquals(LIGHT, match.last("score").getSeat());
        assertEquals(1f, match.last("score").getExtra().get("value"));
    }

    @Test
    public void benComesBackAndMaceStrikesBackHarder() {
        Match match = attacking("ben", "vader", DARK);
        match.next(DARK, 5, 5);
        match.choose(DARK, "strike");
        assertEquals(2, match.force(LIGHT));
        assertEquals("1 for the round, 2 for Ben, 1 for the exchange", 4, match.game.getGameState().getHand(LIGHT).size());

        match = attacking("mace", "vader", DARK);
        match.next(DARK, 1, 1);
        match.next(LIGHT, 4, 3);
        match.choose(DARK, "strike");
        assertEquals("7 and 2 are more than 8", LIGHT, match.last("score").getSeat());
    }

    @Test
    public void sidiousReplacesACombatCardHeSees() {
        for (long seed = 1; seed < 30; seed++) {
            Match match = new Match("luke", "sidious", 3).seed(seed).start();
            match.choose(LIGHT, "place").choose(DARK, "pass").choose(LIGHT, "pass");
            assertEquals("scheme", match.table.getAsk(DARK));
            PhysicalCard placed = match.duelist(LIGHT).getCombatCards().get(0);
            PhysicalCard top = match.game.getGameState().getReserveDeck(LIGHT).get(0);
            match.choose(DARK, "scheme");
            assertEquals(List.of(top), match.duelist(LIGHT).getCombatCards());
            assertSame(placed, match.game.getGameState().getUsedPile(LIGHT).get(0));
        }
    }

    @Test
    public void yodaKnowsHisNextDestiny() {
        Match match = new Match("yoda", "vader", 3).seed(4).start();
        match.untilAttack(match.last("initiative").getSeat());
        assertTrue(match.duelist(LIGHT).isKnown(match.game.getGameState().getReserveDeck(LIGHT).get(0), false));
        assertFalse(match.duelist(LIGHT).isKnown(match.game.getGameState().getReserveDeck(LIGHT).get(0), true));
    }

    // ---- pressing, striking back

    @Test
    public void whoeverIsBehindMayPressOnce() {
        Match match = attacking("luke", "vader", LIGHT);
        match.force(LIGHT, 5);
        match.force(DARK, 5);
        match.next(LIGHT, 1, 1, 6, 1);
        match.next(DARK, 3, 3, 4, 1);
        match.choose(LIGHT, "combat");
        assertEquals("clash", match.table.getAsk(LIGHT));
        match.choose(LIGHT, "press");
        assertEquals(3, match.force(LIGHT));
        assertEquals("8 to 6: now Vader is behind", "clash", match.table.getAsk(DARK));
        match.choose(DARK, "press");
        // 10 to 8, and Luke has pressed already
        assertEquals(DARK, match.last("score").getSeat());
        assertEquals(2f, match.last("score").getExtra().get("value"));
    }

    @Test
    public void pressingAgainstAStrikeIsAParry() {
        Match match = attacking("luke", "vader", DARK);
        match.force(LIGHT, 2);
        match.next(DARK, 4, 4);
        match.next(LIGHT, 5);
        match.choose(DARK, "strike").choose(LIGHT, "press");
        assertEquals("4 + 4 + 2 - 5", 5f, match.first("miss").getExtra().get("value"));
    }

    @Test
    public void aMissedStrikeIsAnsweredByOneStrikeBack() {
        Match match = attacking("luke", "vader", LIGHT);
        match.next(LIGHT, 1, 1);
        match.next(DARK, 1, 1);
        match.choose(LIGHT, "strike");
        assertEquals(2, match.table.getEvents().stream().filter(e -> e.getType().equals("miss")).count());
        assertEquals("the other one attacks next", DARK, match.last("exchange").getSeat());

        match = attacking("luke", "vader", LIGHT);
        match.next(LIGHT, 1, 1);
        match.next(DARK, 3, 3);
        match.choose(LIGHT, "strike");
        assertEquals(DARK, match.last("score").getSeat());
    }

    // ---- keeping track of the cards

    /** A match at the question how much Force to activate. */
    private static Match activating(String light, String dark) {
        Match match = new Match(light, dark, 3).seed(11).start();
        for (int i = 0; i < 4 && !"activate".equals(match.table.getAsk(LIGHT)); i++)
            for (String seat : List.of(LIGHT, DARK))
                if (match.can(seat, "pass"))
                    match.choose(seat, "pass");
        assertEquals("activate", match.table.getAsk(LIGHT));
        return match;
    }

    @Test
    public void eachSeesTheTopOfTheOwnReserveDeckAtTheStart() {
        Match match = new Match("luke", "vader", 3).seed(2).start();
        DuelEvent look = match.first("look");
        assertEquals(8, look.getCards().size());
        assertTrue(look.isOnlyForSeat());
        // one went into hand for the first exchange
        List<PhysicalCard> reserve = match.game.getGameState().getReserveDeck(LIGHT);
        for (int i = 0; i < 7; i++) {
            assertTrue(match.duelist(LIGHT).isKnown(reserve.get(i), false));
            assertFalse(match.duelist(LIGHT).isKnown(reserve.get(i), true));
            assertEquals(look.getCards().get(i + 1).blueprintId(), reserve.get(i).getBlueprintId(true));
        }
        assertFalse(match.duelist(LIGHT).isKnown(reserve.get(7), false));
    }

    @Test
    public void activatingForceDecidesWhichDestiniesComeNext() {
        Match match = activating("luke", "vader");
        List<PhysicalCard> before = new ArrayList<>(match.game.getGameState().getReserveDeck(LIGHT));
        int force = match.force(LIGHT);
        match.choose(LIGHT, "activate2");
        assertEquals(before.subList(2, before.size()), match.game.getGameState().getReserveDeck(LIGHT));
        assertEquals(force + 2, match.force(LIGHT));
    }

    @Test
    public void trafficControlReturnsAnyCardsToTheUsedPile() {
        Match match = activating("luke", "vader");
        assertEquals("1_66", match.duelist(LIGHT).getTerminal().getBlueprintId(true));
        assertEquals("1_228", match.duelist(DARK).getTerminal().getBlueprintId(true));
        List<PhysicalCard> hand = new ArrayList<>(match.game.getGameState().getHand(LIGHT));
        match.choose(DARK, "activate0").choose(LIGHT, "stack").choose(LIGHT, "stack");
        assertEquals("activate", match.table.getAsk(LIGHT));
        assertEquals(hand.size() - 2, match.game.getGameState().getHand(LIGHT).size());
        assertSame("the last one on top", hand.get(1), match.game.getGameState().getUsedPile(LIGHT).get(0));
        assertTrue(match.duelist(LIGHT).isKnown(hand.get(0), false));
        assertFalse("nobody else saw it", match.duelist(LIGHT).isKnown(hand.get(0), true));
    }

    @Test
    public void theUsedPileGoesUnderTheReserveDeckInOrder() {
        Match match = attacking("luke", "vader", LIGHT);
        match.next(LIGHT, 1, 1);
        match.next(DARK, 5, 5);
        List<PhysicalCard> reserve = new ArrayList<>(match.game.getGameState().getReserveDeck(LIGHT));
        List<PhysicalCard> used = new ArrayList<>(match.game.getGameState().getUsedPile(LIGHT));
        match.choose(LIGHT, "combat");
        // the two destinies went on the Used Pile, then all of it under the Reserve Deck; then the hand was drawn from the top
        List<PhysicalCard> now = match.game.getGameState().getReserveDeck(LIGHT);
        List<PhysicalCard> expected = new ArrayList<>(reserve.subList(2, reserve.size()));
        expected.add(reserve.get(1));
        expected.add(reserve.get(0));
        expected.addAll(used);
        assertEquals(expected.subList(expected.size() - now.size(), expected.size()), now);
        assertTrue("everybody saw them", match.duelist(LIGHT).isKnown(reserve.get(0), true));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void theTrackerShowsOnlyWhatWasSeen() {
        Match match = attacking("luke", "vader", LIGHT);
        for (String viewer : List.of(LIGHT, DARK, "somebody")) {
            Map<String, Object> view = LightsaberTableView.build(match.game, match.table, null, viewer, match.feedback.getAwaitingDecision(viewer));
            for (Map<String, Object> shown : (List<Map<String, Object>>) view.get("duelists")) {
                String seat = (String) shown.get("seat");
                Map<String, Object> deck = (Map<String, Object>) shown.get("deck");
                List<PhysicalCard> reserve = match.game.getGameState().getReserveDeck(seat);
                List<Object> pile = (List<Object>) deck.get("reserve");
                assertEquals(reserve.size(), pile.size());
                for (int i = 0; i < pile.size(); i++)
                    assertEquals(match.duelist(seat).isKnown(reserve.get(i), !seat.equals(viewer)), pile.get(i) != null);
                assertEquals("the missing numbers are for the owner", seat.equals(viewer), deck.containsKey("unseen"));
            }
        }
    }

    // ---- what is shown

    @Test
    @SuppressWarnings("unchecked")
    public void handsAndCombatCardsAreHidden() {
        Match match = new Match("luke", "vader", 3).seed(3).start();
        assertEquals("combatCard", match.table.getAsk(LIGHT));
        match.choose(LIGHT, "place");
        for (String viewer : List.of(LIGHT, DARK, "somebody")) {
            Map<String, Object> view = LightsaberTableView.build(match.game, match.table, null, viewer, match.feedback.getAwaitingDecision(viewer));
            assertEquals(viewer.equals("somebody") ? "spectator" : "duelist", view.get("role"));
            for (Map<String, Object> duelist : (List<Map<String, Object>>) view.get("duelists")) {
                assertEquals(duelist.get("seat").equals(viewer), duelist.containsKey("hand"));
                assertEquals(duelist.get("seat").equals(viewer), duelist.containsKey("myCombatCards"));
            }
            for (Map<String, Object> event : (List<Map<String, Object>>) view.get("events"))
                if ("combatCard".equals(event.get("type")))
                    assertEquals(LIGHT.equals(viewer), event.containsKey("cards"));
            if (viewer.equals("somebody"))
                assertNull(view.get("decision"));
        }
    }

    @Test
    public void everyFightCardIsARealCardWithADestiny() {
        for (FightCard card : FightCard.values()) {
            assertNotNull(card.name(), LIBRARY.getSwccgoCardBlueprint(card.getBlueprintId()).getDestiny());
            String title = LIBRARY.getSwccgoCardBlueprint(card.getBlueprintId()).getTitle().replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT);
            assertTrue(card + " is " + title, title.equals(card.name().replaceAll("_(LIGHT|DARK)$", "").replace("_", "")));
        }
    }

    /** No duelist is hopeless or unbeatable. More matches for tuning the decks and for odds.json: LIGHTSABER_MATCHES=400 */
    @Test
    public void theDuelistsAreEvenlyMatched() {
        String more = System.getenv("LIGHTSABER_MATCHES");
        int matches = more != null ? Integer.parseInt(more) : 40;
        StringBuilder report = new StringBuilder("\n");
        Map<String, Double> sum = new TreeMap<>();
        Map<Integer, Map<String, Map<String, Double>>> odds = new TreeMap<>();
        for (int target : new int[]{3, 2}) {
            int exchanges = 0, rounds = 0, decisions = 0, count = 0, ties = 0, canceled = 0;
            Map<String, Integer> chosen = new TreeMap<>(), won = new TreeMap<>();
            for (String light : ids("LIGHT")) {
                report.append(String.format("%-8s to %d:", light, target));
                for (String dark : ids("DARK")) {
                    int wins = 0;
                    for (int i = 0; i < matches; i++) {
                        Match match = new Match(light, dark, target).seed(7919L * i + 31 * light.hashCode() + dark.hashCode()).start().playOut();
                        if (LIGHT.equals(match.game.getWinner()))
                            wins++;
                        exchanges += match.table.getExchange();
                        rounds += match.table.getRound();
                        decisions += match.decisions;
                        count++;
                        match.chosen.forEach((action, times) -> chosen.merge(action, times, Integer::sum));
                        for (DuelEvent event : match.table.getEvents())
                            switch (event.getType()) {
                                case "score": won.merge(event.getExtra().get("kind") + "", 1, Integer::sum); break;
                                case "tie": ties++; break;
                                case "canceledAttack": canceled++; break;
                                default: break;
                            }
                    }
                    double rate = Math.round(1000.0 * wins / matches) / 10.0;
                    report.append(String.format(" %s %5.1f", dark, rate));
                    odds.computeIfAbsent(target, t -> new TreeMap<>()).computeIfAbsent(light, y -> new TreeMap<>()).put(dark, rate);
                    odds.get(target).computeIfAbsent(dark, y -> new TreeMap<>()).put(light, Math.round(1000 - 10 * rate) / 10.0);
                    sum.merge(light + target, rate / 5, Double::sum);
                    sum.merge(dark + target, (100 - rate) / 5, Double::sum);
                }
                report.append('\n');
            }
            report.append(String.format("rounds %.1f, exchanges %.1f, decisions a duelist %.1f, ties %.2f, canceled %.2f, rounds won %s%n%s%n",
                    (double) rounds / count, (double) exchanges / count, decisions / 2.0 / count, (double) ties / count, (double) canceled / count, won, chosen));
        }
        report.append(sum);
        System.out.println(report);
        System.out.println("odds.json " + com.alibaba.fastjson.JSON.toJSONString(odds));
        for (Map.Entry<String, Double> entry : sum.entrySet())
            assertTrue(report.toString(), entry.getValue() > 30 && entry.getValue() < 70);
    }
}
