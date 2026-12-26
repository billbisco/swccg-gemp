package com.gempukku.swccgo.lightsaber;

import com.gempukku.swccgo.ai.lightsaber.LightsaberAi;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.lightsaber.Attack;
import com.gempukku.swccgo.logic.lightsaber.DuelEvent;
import com.gempukku.swccgo.logic.lightsaber.DuelOption;
import com.gempukku.swccgo.logic.lightsaber.DuelShownCard;
import com.gempukku.swccgo.logic.lightsaber.Duelist;
import com.gempukku.swccgo.logic.lightsaber.EffectKind;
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
            if (everyCard) {
                for (FightCard card : FightCard.values())
                    decks.get(side(card)).addCard(card.getBlueprintId());
                // and enough of every destiny number to line up
                for (String card : "1_11 1_17 1_21 1_10 1_13 1_15 1_1 1_12 1_14 1_103 1_105 1_106 1_102 1_110 1_115 1_112 1_46 1_58".split(" "))
                    decks.get(LIGHT).addCard(card);
                for (String card : "1_164 1_171 1_178 1_163 1_165 1_166 1_170 1_172 1_180 1_176 1_177 1_193 1_209 1_210 1_214 1_241 1_245 1_252".split(" "))
                    decks.get(DARK).addCard(card);
            }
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
            DuelOption option = table.getOptions(seat).get(index);
            // a READY card by its name, as the others
            chosen.merge(duelist(seat).getId() + " " + (option.action().equals("ready") ? FightCard.forBlueprint(option.card().blueprintId()).name().toLowerCase(Locale.ROOT) : option.action()), 1, Integer::sum);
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

    private static String side(FightCard card) {
        return LIBRARY.getSwccgoCardBlueprint(card.getBlueprintId()).getSide() == Side.LIGHT ? LIGHT : DARK;
    }

    private static String other(String seat) {
        return seat.equals(LIGHT) ? DARK : LIGHT;
    }

    private static boolean isInterrupt(FightCard card) {
        return LIBRARY.getSwccgoCardBlueprint(card.getBlueprintId()).getCardCategory() == CardCategory.INTERRUPT;
    }

    /** What the card does of this kind in this fight, or null. */
    private static FightCard.Effect effect(FightCard card, EffectKind kind, Attack attack) {
        return card.getEffects(attack).stream().filter(e -> e.kind() == kind).findFirst().orElse(null);
    }

    /** The cards that do this, on either side. */
    private static List<FightCard> cards(EffectKind kind) {
        List<FightCard> cards = new ArrayList<>();
        for (FightCard card : FightCard.values())
            if (card.has(kind))
                cards.add(card);
        return cards;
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
        Set<String> inDecks = new HashSet<>();
        for (Duelists.Entry duelist : Duelists.get().all())
            inDecks.addAll(duelist.getCards());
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
            if (card.getWhen() != FightCard.When.CANCEL && inDecks.contains(card.getBlueprintId()))
                assertTrue(action + " was never played: " + actions, actions.contains(action));
        }
        assertTrue(actions.containsAll(List.of("throw", "again", "redraw", "fetch", "sense", "cancel", "useBoth", "place", "press", "stack", "scheme", "activate0", "activate3")));
    }

    /** Hands full of cards, played at random: an exchange always ends, and every view can be made at any time. */
    @Test
    @SuppressWarnings("unchecked")
    public void anythingCanBePlayedAtAnyTime() {
        for (int seed = 1; seed <= 60; seed++) {
            List<String> lights = ids("LIGHT"), darks = ids("DARK");
            Match match = new Match(lights.get(seed % lights.size()), darks.get(seed / 5 % darks.size()), 3, true).seed(seed).random(LIGHT, seed).random(DARK, seed + 500);
            for (String seat : List.of(LIGHT, DARK)) {
                Player player = match.players.get(seat);
                match.players.put(seat, (decision, options) -> {
                    for (String viewer : List.of(LIGHT, DARK, "somebody")) {
                        Map<String, Object> view = LightsaberTableView.build(match.game, match.table, null, viewer, match.feedback.getAwaitingDecision(viewer));
                        for (Map<String, Object> event : (List<Map<String, Object>>) view.get("events"))
                            if (event.containsKey("cards") && Set.of("look", "stacked", "combatCard", "arranged", "onTop", "peek", "tookCard", "scheme").contains(event.get("type")))
                                assertEquals(viewer, event.get("seat"));
                    }
                    return player.choose(decision, options);
                });
            }
            match.start();
            int lightCards = match.cards(LIGHT);
            match.playOut();
            assertEquals("no card is lost on the way", lightCards, match.cards(LIGHT));
        }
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

    /** This card's owner is attacked and plays it. */
    private Match answered(FightCard card, Attack attack, float[] theirs, float[] mine) {
        String defender = side(card), attacker = other(defender);
        Match match = attacking("luke", "vader", attacker);
        match.hand(defender, card);
        match.force(defender, card.getForce());
        match.next(attacker, theirs);
        match.next(defender, mine);
        match.choose(attacker, attack.getId()).choose(defender, card);
        assertEquals(card + " is paid for", 0, match.force(defender));
        return match;
    }

    @Test
    public void attacksAreCanceled() {
        for (FightCard card : cards(EffectKind.CANCEL))
            for (FightCard.Effect effect : card.getEffects())
                for (Attack attack : effect.kind() == EffectKind.CANCEL ? effect.attacks() : Set.<Attack>of()) {
                    Match match = answered(card, attack, d(5, 5), d(1, 1));
                    assertEquals(card + "", attack.getId(), match.last("canceledAttack").getExtra().get("kind"));
                    assertEquals("the other one attacks next", side(card), match.last("exchange").getSeat());
                }
    }

    @Test
    public void someAnswersCanBePaidFor() {
        for (FightCard card : cards(EffectKind.PAY))
            for (Attack attack : Attack.values())
                for (boolean enough : new boolean[]{true, false}) {
                    FightCard.Effect effect = effect(card, EffectKind.PAY, attack);
                    if (effect == null)
                        continue;
                    int price = effect.number(), attacking = attack == Attack.COMBAT ? 0 : LightsaberTable.ATTACK_PRICE;
                    String attacker = other(side(card));
                    Match match = attacking("luke", "vader", attacker);
                    match.hand(side(card), card);
                    match.force(side(card), card.getForce());
                    match.force(attacker, attacking + price - (enough ? 0 : 1));
                    match.choose(attacker, attack.getId()).choose(side(card), card);
                    if (enough) {
                        match.choose(attacker, "pay");
                        assertEquals(price, match.first("paid").getExtra().get("amount"));
                        assertNull(match.last("canceledAttack"));
                    } else
                        assertNotNull(card + ": too little Force to go on", match.last("canceledAttack"));
                }
    }

    @Test
    public void eachDestinyOfTheAttackerIsLess() {
        for (FightCard card : cards(EffectKind.LESS))
            for (Attack attack : Attack.values())
                if (effect(card, EffectKind.LESS, attack) != null) {
                    Match match = answered(card, attack, d(5, 1), d(3, 3));
                    int less = effect(card, EffectKind.LESS, attack).number();
                    int more = attack == Attack.STRIKE && side(card).equals(LIGHT) ? 1 : 0;
                    List<DuelShownCard> drawn = match.first("draw").getCards();
                    assertEquals(card + " " + attack, 5f - less + more, drawn.get(0).value(), 0);
                    assertEquals("never below 0", Math.max(0f, 1f - less + more), drawn.get(1).value(), 0);
                }
    }

    @Test
    public void theBestTwoOfThreeDestiniesAreUsed() {
        for (FightCard card : cards(EffectKind.BEST_OF_3))
            for (Attack attack : Attack.values()) {
                if (effect(card, EffectKind.BEST_OF_3, attack) == null)
                    continue;
                Match match = answered(card, attack, d(1, 2), d(1, 5, 4));
                DuelEvent drawn = match.table.getEvents().stream().filter(e -> e.getType().equals("draw") && side(card).equals(e.getSeat())).findFirst().get();
                assertEquals(List.of("left", "deck", "deck"), drawn.getCards().stream().map(DuelShownCard::source).toList());
                assertEquals(9f, drawn.getExtra().get("value"));
                assertEquals(side(card), match.last("score").getSeat());
            }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void theLowerTotalWins() {
        for (FightCard card : cards(EffectKind.LOWER_WINS)) {
            String defender = side(card), attacker = other(defender);
            Match match = answered(card, Attack.COMBAT, d(5, 5), d(1, 2));
            assertEquals("3 to 10", defender, match.last("score").getSeat());
            assertEquals(7f, match.last("score").getExtra().get("value"));
            assertFalse("only this attack", match.table.isLowerWins());

            // whoever has the higher total may draw a destiny, which is subtracted, and can't play cards that add
            for (int destiny : new int[]{4, 2}) {
                match = attacking("luke", "vader", attacker);
                List<FightCard> hand = new ArrayList<>();
                for (FightCard each : cards(EffectKind.ADD))
                    if (side(each).equals(attacker))
                        hand.add(each);
                match.hand(attacker, hand.toArray(new FightCard[0]));
                match.hand(defender, card);
                match.force(defender, card.getForce());
                match.force(attacker, 5);
                match.next(attacker, 5, 3, destiny);
                match.next(defender, 3, 3);
                match.choose(attacker, "combat").choose(defender, card);
                assertEquals("clash", match.table.getAsk(attacker));
                assertTrue(match.table.isLowerWins());
                assertEquals(defender, match.table.getLeader().getSeat());
                Map<String, Object> view = LightsaberTableView.build(match.game, match.table, null, attacker, match.feedback.getAwaitingDecision(attacker));
                assertEquals(true, ((Map<String, Object>) view.get("attack")).get("lowerWins"));
                assertEquals(List.of("press", "yield"), match.table.getOptions(attacker).stream().map(DuelOption::action).toList());
                match.choose(attacker, "press");
                if (destiny == 4)
                    assertEquals(-4f, match.last("bonus").getExtra().get("value"));
                else
                    assertEquals("a feint takes the own 5", 5f, match.last("removed").getExtra().get("value"));
                assertEquals("4 or 3 to 6", attacker, match.last("score").getSeat());
            }
        }
    }

    // ---- cards for whoever is behind

    private static float[] d(float... destinies) {
        return destinies;
    }

    /** This card's owner is behind and asked: with a 1 and a 3 to 4 and 5, and a 5 next. The attacker unless the card says otherwise. */
    private static Match behind(FightCard card, Attack attack, boolean attacking) {
        String mine = side(card), theirs = other(mine);
        Match match = attacking("luke", "vader", attacking ? mine : theirs);
        match.hand(mine, card);
        match.force(mine, (attacking ? 1 : 0) + card.getForce());
        match.next(mine, attacking || attack != Attack.STRIKE ? d(1, 3, 5) : d(5));
        match.next(theirs, attacking && attack == Attack.STRIKE ? d(1, 1) : d(4, 5, 1));
        match.choose(attacking ? mine : theirs, attack.getId());
        assertEquals(card + " " + attack, "clash", match.table.getAsk(mine));
        return match;
    }

    private void whenBehind(EffectKind kind, java.util.function.Consumer<DuelEvent[]> check, String... events) {
        for (FightCard card : cards(kind))
            for (Attack attack : Attack.values())
                for (boolean attacking : new boolean[]{true, false}) {
                    boolean onlyAttacker = List.of(EffectKind.ADD, EffectKind.ADD_DESTINY, EffectKind.ABILITY, EffectKind.REDRAW, EffectKind.NEED).contains(kind);
                    boolean onlyDefender = List.of(EffectKind.CANCEL_HIGHEST, EffectKind.SUBTRACT, EffectKind.SUBTRACT_DESTINY, EffectKind.AWAY).contains(kind);
                    if (effect(card, kind, attack) == null || card.getWhen() == FightCard.When.BEHIND_ATTACKING && !attacking || card.getWhen() == FightCard.When.BEHIND_DEFENDING && attacking)
                        continue;
                    // a missed strike without anything to do is simply over
                    if (attack == Attack.STRIKE && (attacking ? onlyDefender : onlyAttacker))
                        continue;
                    Match match = behind(card, attack, attacking);
                    int before = match.table.getEvents().size();
                    match.choose(side(card), card);
                    List<DuelEvent> after = match.table.getEvents().subList(before, match.table.getEvents().size());
                    assertEquals("play", after.get(0).getType());
                    DuelEvent[] found = new DuelEvent[events.length + 1];
                    found[0] = after.get(0);
                    for (int i = 0; i < events.length; i++) {
                        assertEquals(card + " " + attack, events[i], after.get(i + 1).getType());
                        found[i + 1] = after.get(i + 1);
                    }
                    check.accept(found);
                    boolean lost = match.game.getGameState().getLostPile(side(card)).stream().anyMatch(c -> c.getBlueprintId(true).equals(card.getBlueprintId()));
                    assertEquals(card + " goes to the right pile", card.isLostWhenPlayed(), lost);
                }
    }

    /** The number of what the card just played does. */
    private static int number(DuelEvent[] events, EffectKind kind) {
        return FightCard.forBlueprint(events[0].getCard().blueprintId()).getEffects().stream().filter(e -> e.kind() == kind).findFirst().get().number();
    }

    @Test
    public void addingToATotal() {
        whenBehind(EffectKind.ADD, e -> {
            assertEquals(e[0].getSeat(), e[1].getSeat());
            assertEquals((float) number(e, EffectKind.ADD), e[1].getExtra().get("value"));
        }, "bonus");
        whenBehind(EffectKind.ADD_DESTINY, e -> {
            assertEquals(e[0].getSeat(), e[1].getSeat());
            assertEquals(5f, e[1].getCard().printed(), 0);
        }, "added");
    }

    @Test
    public void cancelingADestiny() {
        whenBehind(EffectKind.CANCEL_HIGHEST, e -> {
            assertNotEquals(e[0].getSeat(), e[1].getSeat());
            assertEquals(5f, e[1].getCard().printed(), 0);
        }, "removed");
        whenBehind(EffectKind.REDRAW, e -> {
            assertEquals(e[0].getSeat(), e[1].getSeat());
            assertEquals(1f, e[1].getCard().printed(), 0);
            assertEquals(5f, e[2].getCard().printed(), 0);
        }, "removed", "added");
        whenBehind(EffectKind.ABILITY, e -> {
            assertEquals(1f, e[1].getCard().printed(), 0);
            assertEquals("ability 6 for both", 6f, e[2].getExtra().get("value"));
        }, "removed", "bonus");
    }

    @Test
    public void againstAStrikeAndForOne() {
        whenBehind(EffectKind.SUBTRACT_DESTINY, e -> {
            assertNotEquals(e[0].getSeat(), e[1].getSeat());
            assertEquals(-5f, e[1].getExtra().get("value"));
        }, "bonus");
        whenBehind(EffectKind.SUBTRACT, e -> {
            assertNotEquals(e[0].getSeat(), e[1].getSeat());
            assertEquals(-(float) number(e, EffectKind.SUBTRACT), e[1].getExtra().get("value"));
        }, "bonus");
        whenBehind(EffectKind.NEED, e -> assertEquals("Luke's 7", 7 - number(e, EffectKind.NEED), e[1].getExtra().get("need")), "bonus");
    }

    @Test
    public void gettingAwayFromALostClash() {
        whenBehind(EffectKind.AWAY, e -> assertEquals(e[0].getSeat(), e[1].getSeat()), "saved");
        for (FightCard card : cards(EffectKind.AWAY)) {
            Match match = behind(card, effect(card, EffectKind.AWAY, Attack.COMBAT) != null ? Attack.COMBAT : Attack.DUEL, true).choose(side(card), card);
            assertEquals(0, match.duelist(LIGHT).getRounds() + match.duelist(DARK).getRounds());
            assertNull(match.last("score"));
        }
    }

    @Test
    public void aCombatCardIsCanceledAndDestinyDrawnInstead() {
        for (FightCard card : cards(EffectKind.CANCEL_COMBAT_CARD)) {
            String mine = side(card), theirs = other(mine);
            Match match = attacking("luke", "vader", mine);
            match.hand(mine, card);
            match.force(mine, 1 + card.getForce());
            match.combatCard(theirs, 5);
            match.next(mine, 2, 3);
            match.next(theirs, 1, 2);
            match.choose(mine, "combat").choose(theirs, "use").choose(mine, card);
            assertEquals(mine, match.last("score").getSeat());
            assertEquals("5 to 1 + 2", 2f + effect(card, EffectKind.CANCEL_COMBAT_CARD, Attack.COMBAT).number(), match.last("score").getExtra().get("value"));
        }
    }

    // ---- cards against cards

    /** Dark has this card, and Light a Sense, and it is played against Light's attack. */
    private static Match sensing(String light, FightCard... darks) {
        return sensing(light, Attack.STRIKE, darks);
    }

    private static Match sensing(String light, Attack attack, FightCard... darks) {
        Match match = attacking(light, "vader", LIGHT);
        match.hand(LIGHT, FightCard.SENSE_LIGHT);
        match.hand(DARK, darks);
        match.force(DARK, darks[0].getForce());
        return match.choose(LIGHT, attack.getId()).choose(DARK, darks[0]);
    }

    private static FightCard interruptThatCancelsAStrike() {
        for (FightCard card : cards(EffectKind.CANCEL))
            if (side(card).equals(DARK) && effect(card, EffectKind.CANCEL, Attack.STRIKE) != null && isInterrupt(card) && !card.isImmuneToSense())
                return card;
        throw new AssertionError();
    }

    @Test
    public void senseCancelsWithADestinyOfThreeOrLessWhoeverPlaysIt() {
        FightCard card = interruptThatCancelsAStrike();
        for (String light : List.of("luke", "yoda"))
            for (float destiny : new float[]{2, 3, 4, 6}) {
                Match match = sensing(light, card);
                assertEquals("cancel", match.table.getAsk(LIGHT));
                match.next(LIGHT, destiny, 1, 1);
                match.choose(LIGHT, "sense");
                assertEquals(3, match.last("sense").getExtra().get("need"));
                assertEquals(destiny <= 3, match.last("sense").getExtra().get("success"));
                assertEquals(destiny <= 3, match.last("canceledAttack") == null);
                assertEquals(destiny <= 3, match.last("cancel") != null);
            }
    }

    @Test
    public void senseIsOnlyForInterrupts() {
        int tried = 0;
        for (FightCard card : cards(EffectKind.CANCEL))
            for (Attack attack : Attack.values())
                if (side(card).equals(DARK) && !isInterrupt(card) && effect(card, EffectKind.CANCEL, attack) != null) {
                    Match match = sensing("luke", attack, card);
                    assertNull(card + "", match.first("sense"));
                    assertNotNull(card + "", match.last("canceledAttack"));
                    tried++;
                }
        assertTrue("there is such a card", tried > 0);
    }

    @Test
    public void controlCancelsSense() {
        Match match = sensing("luke", interruptThatCancelsAStrike(), FightCard.CONTROL_DARK);
        match.choose(LIGHT, "sense").choose(DARK, "cancel");
        assertNull("no destiny is drawn", match.last("sense"));
        assertNotNull("the card works", match.last("canceledAttack"));
    }

    @Test
    public void everyCardThatIsNamedExists() {
        for (FightCard card : FightCard.values())
            for (String title : card.getCanceledTitles()) {
                boolean found = false;
                for (FightCard other : FightCard.values())
                    if (other.isCalled(title)) {
                        found = true;
                        assertTrue(card.cancels(other));
                        assertEquals(title, LIBRARY.getSwccgoCardBlueprint(other.getBlueprintId()).getTitle());
                    }
                assertTrue(card + " names " + title, found);
            }
        assertFalse(FightCard.SENSE_LIGHT.cancels(FightCard.CONTROL_DARK));
    }

    @Test
    public void aCardCanBeCanceledByOneThatNamesIt() {
        for (FightCard card : FightCard.values())
            for (FightCard named : FightCard.values()) {
                if (!card.cancels(named) || named.isSense() || side(card).equals(side(named)))
                    continue;
                Match match;
                String canceler = side(card), player = side(named);
                Attack attack = named.isFor(Attack.COMBAT) ? Attack.COMBAT : named.isFor(Attack.DUEL) ? Attack.DUEL : Attack.STRIKE;
                if (named.getWhen() == FightCard.When.ANSWER) {
                    match = attacking("luke", "vader", canceler);
                    match.hand(canceler, card);
                    match.hand(player, named);
                    match.force(player, named.getForce());
                    match.choose(canceler, attack.getId());
                } else if (named.getWhen().isBehind()) {
                    match = behind(named, attack, named.getWhen() != FightCard.When.BEHIND_DEFENDING);
                    match.hand(canceler, card);
                } else
                    continue;
                match.choose(player, named);
                assertEquals(card + " against " + named, "cancel", match.table.getAsk(canceler));
                match.choose(canceler, "cancel");
                assertEquals(named.getBlueprintId(), match.last("cancel").getCard().blueprintId());
                assertNull(match.last("answer"));
            }
    }

    // ---- READY cards

    /** Both are asked how much Force to activate, with these cards in hand. */
    private static Match readying(FightCard[] lights, FightCard... darks) {
        Match match = new Match("luke", "vader", 3, true).seed(11).start();
        assertEquals("combatCard", match.table.getAsk(LIGHT));
        match.hand(LIGHT, lights);
        match.hand(DARK, darks);
        match.force(LIGHT, 3);
        match.force(DARK, 3);
        for (int i = 0; i < 4 && !"activate".equals(match.table.getAsk(LIGHT)); i++)
            for (String seat : List.of(LIGHT, DARK))
                if (match.can(seat, "pass"))
                    match.choose(seat, "pass");
        assertEquals("activate", match.table.getAsk(LIGHT));
        return match;
    }

    private interface ReadyTest {
        void run(FightCard card, Match match, String seat, String other, int number);
    }

    /** Plays each READY card that does this, the other one having activated nothing. */
    private void readyCards(EffectKind kind, ReadyTest before, ReadyTest after) {
        for (FightCard card : cards(kind)) {
            String seat = side(card), other = other(seat);
            Match match = seat.equals(LIGHT) ? readying(new FightCard[]{card}) : readying(new FightCard[0], card);
            int number = card.getEffects().stream().filter(e -> e.kind() == kind).findFirst().get().number();
            match.choose(other, "activate0");
            if (before != null)
                before.run(card, match, seat, other, number);
            match.choose(seat, "ready");
            after.run(card, match, seat, other, number);
        }
    }

    private static List<PhysicalCard> reserve(Match match, String seat) {
        return new ArrayList<>(match.game.getGameState().getReserveDeck(seat));
    }

    @Test
    public void arrangingTheReserveDeck() {
        List<PhysicalCard> were = new ArrayList<>();
        readyCards(EffectKind.ARRANGE, (card, match, seat, other, n) -> {
            were.clear();
            were.addAll(reserve(match, seat));
            // everybody has seen them go by: after this nobody else knows which of them is on top
            were.subList(0, n + 1).forEach(match.duelist(seat)::shows);
        }, (card, match, seat, other, n) -> {
            assertEquals("pick", match.table.getAsk(seat));
            assertEquals(n, match.table.getOptions(seat).size());
            answer(match, seat, 2);
            List<PhysicalCard> expected = new ArrayList<>(were);
            expected.add(0, expected.remove(2));
            assertEquals(expected, reserve(match, seat));
            for (int i = 0; i < n; i++) {
                assertTrue(match.table.isKnownTo(seat, match.duelist(seat), expected.get(i)));
                assertFalse(match.table.isKnownTo(other, match.duelist(seat), expected.get(i)));
                assertFalse(match.table.isKnownTo("somebody", match.duelist(seat), expected.get(i)));
            }
            assertTrue("the next one did not move", match.table.isKnownTo(other, match.duelist(seat), expected.get(n)));
            onlyTheirOwn(match, "arranged", seat, n);
            assertEquals("activate", match.table.getAsk(seat));
            assertFalse("one before an exchange", match.can(seat, "ready"));
        });
    }

    private static void answer(Match match, String seat, int index) {
        match.answer(seat, index);
        match.game.carryOutPendingActionsUntilDecisionNeeded();
    }

    /** The cards of this event are in its duelist's view and in nobody else's. */
    @SuppressWarnings("unchecked")
    private static void onlyTheirOwn(Match match, String type, String seat, int count) {
        for (String viewer : List.of(LIGHT, DARK, "somebody")) {
            Map<String, Object> view = LightsaberTableView.build(match.game, match.table, null, viewer, match.feedback.getAwaitingDecision(viewer));
            Map<String, Object> event = ((List<Map<String, Object>>) view.get("events")).stream().filter(e -> e.get("type").equals(type)).findFirst().get();
            assertEquals(viewer.equals(seat), event.containsKey("cards"));
            assertNull(event.get("card"));
            if (!viewer.equals(seat))
                assertEquals(count, event.get("count"));
        }
    }

    @Test
    public void aCardFromHandGoesOnTop() {
        for (FightCard card : cards(EffectKind.ON_TOP)) {
            String seat = side(card);
            FightCard sense = seat.equals(LIGHT) ? FightCard.SENSE_LIGHT : FightCard.SENSE_DARK;
            Match alone = seat.equals(LIGHT) ? readying(new FightCard[]{card}) : readying(new FightCard[0], card);
            assertFalse("no other card in hand", alone.can(seat, "ready"));
            Match match = seat.equals(LIGHT) ? readying(new FightCard[]{card, sense}) : readying(new FightCard[0], card, sense);
            match.choose(other(seat), "activate0").choose(seat, "ready").choose(seat, "top");
            PhysicalCard top = reserve(match, seat).get(0);
            assertEquals(sense.getBlueprintId(), top.getBlueprintId(true));
            assertTrue(match.table.isKnownTo(seat, match.duelist(seat), top));
            assertFalse(match.table.isKnownTo(other(seat), match.duelist(seat), top));
            onlyTheirOwn(match, "onTop", seat, 1);
        }
    }

    @Test
    public void theTopCardsGoUnder() {
        List<PhysicalCard> were = new ArrayList<>();
        readyCards(EffectKind.UNDER, (card, match, seat, other, n) -> {
            were.clear();
            were.addAll(reserve(match, seat));
        }, (card, match, seat, other, n) -> {
            assertEquals(were.subList(n, were.size()), reserve(match, seat));
            assertSame("the last one on top", were.get(n - 1), match.game.getGameState().getUsedPile(seat).get(0));
            assertFalse(match.table.isKnownTo(other, match.duelist(seat), were.get(0)));
        });
    }

    @Test
    public void drawingAndActivatingMore() {
        int[] before = new int[2];
        for (EffectKind kind : List.of(EffectKind.DRAW, EffectKind.ACTIVATE))
            readyCards(kind, (card, match, seat, other, n) -> {
                before[0] = match.game.getGameState().getHand(seat).size();
                before[1] = match.force(seat);
            }, (card, match, seat, other, n) -> {
                if (kind == EffectKind.DRAW)
                    assertEquals(card + "", before[0] - 1 + n, match.game.getGameState().getHand(seat).size());
                else
                    assertEquals(card + "", before[1] - card.getForce() + n, match.force(seat));
                assertEquals("activate", match.table.getAsk(seat));
            });
    }

    @Test
    public void rattlingTheirReserveDeck() {
        List<PhysicalCard> were = new ArrayList<>();
        readyCards(EffectKind.RATTLE, (card, match, seat, other, n) -> {
            were.clear();
            were.addAll(reserve(match, other));
        }, (card, match, seat, other, n) -> {
            assertEquals(were.subList(1, were.size()), reserve(match, other));
            assertSame(were.get(0), match.game.getGameState().getUsedPile(other).get(0));
            assertTrue("face up", match.table.isKnownTo(seat, match.duelist(other), were.get(0)));
        });
    }

    @Test
    public void lookingAtTheirReserveDeck() {
        readyCards(EffectKind.PEEK, null, (card, match, seat, other, n) -> {
            PhysicalCard top = reserve(match, other).get(0);
            assertTrue(match.table.isKnownTo(seat, match.duelist(other), top));
            assertFalse(match.table.isKnownTo("somebody", match.duelist(other), top));
            assertFalse(match.table.isKnownTo(seat, match.duelist(other), reserve(match, other).get(n)));
            onlyTheirOwn(match, "peek", seat, n);
            match.duelist(other).sees(top);
            assertFalse("once it is in a hand nobody else can tell", match.table.isKnownTo(seat, match.duelist(other), top));
        });
    }

    @Test
    public void aReadyInterruptCanBeSensed() {
        for (FightCard card : FightCard.values())
            if (card.getWhen() == FightCard.When.READY && side(card).equals(LIGHT) && !card.has(EffectKind.ON_TOP)) {
                Match match = readying(new FightCard[]{card}, FightCard.SENSE_DARK);
                match.choose(DARK, "activate0").choose(LIGHT, "ready");
                if (!isInterrupt(card)) {
                    assertNotEquals(card + "", "cancel", match.table.getAsk(DARK));
                    continue;
                }
                match.next(DARK, 3);
                match.choose(DARK, "sense");
                assertNotNull(card + "", match.last("cancel"));
                assertEquals("activate", match.table.getAsk(LIGHT));
                assertFalse("it still was the one before this exchange", match.can(LIGHT, "ready"));
            }
    }

    // ---- feints

    @Test
    public void aLowDestinyIsAFeintThatCancelsTheirHighest() {
        Match match = attacking("luke", "vader", LIGHT);
        match.force(LIGHT, 2);
        match.next(LIGHT, 1, 3, 2);
        match.next(DARK, 3, 5);
        match.choose(LIGHT, "combat").choose(LIGHT, "press");
        DuelEvent feint = match.last("feint");
        assertEquals(LIGHT, feint.getSeat());
        assertEquals(2f, feint.getCard().printed(), 0);
        assertEquals(5f, feint.getExtra().get("value"));
        assertEquals(DARK, match.last("removed").getSeat());
        assertNull("it does not count itself", match.last("added"));
        assertEquals("4 to 3", LIGHT, match.last("score").getSeat());
        assertEquals(1f, match.last("score").getExtra().get("value"));
    }

    @Test
    public void aFeintInAStrikeOpensTheirDefense() {
        Match match = attacking("luke", "maul", LIGHT);
        match.force(LIGHT, 3);
        match.next(LIGHT, 1, 2, 1);
        match.choose(LIGHT, "strike").choose(LIGHT, "press");
        assertEquals(2, match.last("feint").getExtra().get("need"));
        assertEquals(4f, match.last("feint").getExtra().get("value"));
        assertEquals("3 against defense 6 less 4", LIGHT, match.last("score").getSeat());
        assertEquals("the next one has its defense back", 6, match.duelist(DARK).getDefense());
    }

    @Test
    public void aFeintAgainstAStrikeCancelsItsHighestDestiny() {
        Match match = attacking("luke", "vader", DARK);
        match.force(LIGHT, 2);
        match.next(DARK, 5, 3);
        match.next(LIGHT, 2, 1, 1);
        match.choose(DARK, "strike").choose(LIGHT, "press");
        assertEquals("Vader's 5 counted 6", 6f, match.last("feint").getExtra().get("value"));
        assertEquals(4f, match.first("miss").getExtra().get("value"));
    }

    @Test
    public void aLowDestinyCountsWhenThatDoesMore() {
        Match match = attacking("luke", "maul", LIGHT);
        match.force(LIGHT, 2);
        match.next(LIGHT, 1, 1, 2);
        match.next(DARK, 1, 1);
        match.choose(LIGHT, "combat").choose(LIGHT, "press");
        assertNull(match.last("feint"));
        assertEquals("4 to 3", LIGHT, match.last("score").getSeat());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void whoKnowsTheNextCardIsToldWhatItWouldDo() {
        for (float destiny : new float[]{2, 4}) {
            Match match = attacking("luke", "vader", LIGHT);
            match.force(LIGHT, 2);
            match.next(LIGHT, 1, 1, destiny);
            match.next(DARK, 3, 5);
            PhysicalCard next = reserve(match, LIGHT).get(2);
            match.duelist(LIGHT).sees(next);
            match.choose(LIGHT, "combat");
            for (String viewer : List.of(LIGHT, DARK)) {
                Map<String, Object> view = LightsaberTableView.build(match.game, match.table, null, viewer, match.feedback.getAwaitingDecision(viewer));
                for (Map<String, Object> shown : (List<Map<String, Object>>) view.get("duelists"))
                    assertEquals(viewer.equals(LIGHT) && shown.get("seat").equals(LIGHT) ? Map.of("feint", destiny == 2, "value", destiny == 2 ? 5f : 4f) : null, shown.get("pressOutcome"));
            }
        }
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
            String title = LIBRARY.getSwccgoCardBlueprint(card.getBlueprintId()).getTitle();
            assertTrue(card + " is " + title, card.isCalled(title));
            assertFalse(card + " says nothing", card.getText().isEmpty());
        }
    }

    // ---- the computer's duelist

    /** Behind in lightsaber combat, 4 to 8, with Force for 1 more destiny and knowing what it is. */
    private static String computerDraws(float next) {
        Match match = attacking("luke", "vader", LIGHT);
        match.force(LIGHT, 2);
        match.next(LIGHT, 1, 3, next);
        match.next(DARK, 3, 5);
        for (PhysicalCard card : match.game.getGameState().getReserveDeck(LIGHT))
            match.duelist(LIGHT).sees(card);
        match.choose(LIGHT, "combat");
        assertEquals("clash", match.table.getAsk(LIGHT));
        LightsaberAi ai = new LightsaberAi(100);
        ai.setGame(match.game);
        return match.table.getOptions(LIGHT).get(Integer.parseInt(ai.decide(LIGHT, match.feedback.getAwaitingDecision(LIGHT), match.game.getGameState()))).action();
    }

    @Test
    public void theComputerKnowsWhatAFeintIsWorth() {
        assertEquals("a 2 cancels the 5", "press", computerDraws(2));
        assertEquals("a 3 is not enough", "yield", computerDraws(3));
        assertEquals("a 5 is", "press", computerDraws(5));
    }

    /** Whatever card the other one holds or has on top of the Reserve Deck: unless it was shown, it changes nothing. */
    @Test
    public void theComputerDoesNotLookAtHiddenCards() {
        int[] compared = new int[1];
        for (String light : ids("LIGHT"))
            for (String dark : ids("DARK")) {
                Match match = new Match(light, dark, 3).seed(light.hashCode() + dark.hashCode());
                for (String seat : List.of(LIGHT, DARK)) {
                    String other = seat.equals(LIGHT) ? DARK : LIGHT;
                    LightsaberAi ai = new LightsaberAi(100);
                    ai.setGame(match.game);
                    match.players.put(seat, (decision, options) -> {
                        String chosen = ai.decide(seat, decision, match.game.getGameState());
                        List<PhysicalCard> hand = match.game.getGameState().getHand(other), reserve = match.game.getGameState().getReserveDeck(other);
                        if (!hand.isEmpty() && !reserve.isEmpty()) {
                            PhysicalCard held = hand.get(0), top = reserve.get(0);
                            if (!match.table.isKnownTo(seat, match.duelist(other), held) && !match.table.isKnownTo(seat, match.duelist(other), top)) {
                                match.move(held, Zone.RESERVE_DECK);
                                match.move(top, Zone.HAND);
                                assertEquals(match.table.getAsk(seat), chosen, ai.decide(seat, decision, match.game.getGameState()));
                                match.move(held, Zone.HAND);
                                match.move(top, Zone.RESERVE_DECK);
                                compared[0]++;
                            }
                        }
                        return Integer.parseInt(chosen);
                    });
                }
                match.start().playOut();
            }
        assertTrue("compared " + compared[0], compared[0] > 200);
    }

    /**
     * No duelist is hopeless or unbeatable, each of the three attacks wins its share of the rounds, and each is canceled
     * now and then. More matches for tuning the decks and for odds.json: LIGHTSABER_MATCHES=400
     */
    @Test
    public void theDuelistsAreEvenlyMatched() {
        String more = System.getenv("LIGHTSABER_MATCHES");
        int matches = more != null ? Integer.parseInt(more) : 40;
        StringBuilder report = new StringBuilder("\n");
        Map<String, Double> sum = new TreeMap<>();
        Map<Integer, Map<String, Map<String, Double>>> odds = new TreeMap<>();
        for (int target : new int[]{3, 2}) {
            int exchanges = 0, rounds = 0, decisions = 0, count = 0, ties = 0, canceled = 0;
            Map<String, Integer> chosen = new TreeMap<>(), won = new TreeMap<>(), made = new TreeMap<>(), stopped = new TreeMap<>();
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
                                case "attack": made.merge(event.getExtra().get("kind") + "", 1, Integer::sum); break;
                                case "canceledAttack": canceled++; stopped.merge(event.getExtra().get("kind") + "", 1, Integer::sum); break;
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
            report.append(String.format("rounds %.1f, exchanges %.1f, decisions a duelist %.1f, ties %.2f, canceled %.2f, rounds won %s, attacks %s, canceled %s%n%s%n",
                    (double) rounds / count, (double) exchanges / count, decisions / 2.0 / count, (double) ties / count, (double) canceled / count, won, made, stopped, chosen));
            for (Attack attack : Attack.values()) {
                double share = 100.0 * won.getOrDefault(attack.getId(), 0) / rounds, off = 100.0 * stopped.getOrDefault(attack.getId(), 0) / made.getOrDefault(attack.getId(), 1);
                assertTrue(attack + " wins " + share + " % of the rounds" + report, share > 22 && share < 45);
                assertTrue(attack + " is canceled " + off + " % of the time" + report, off > 7 && off < 23);
            }
        }
        report.append(sum);
        System.out.println(report);
        System.out.println("odds.json " + com.alibaba.fastjson.JSON.toJSONString(odds));
        for (Map.Entry<String, Double> entry : sum.entrySet())
            assertTrue(report.toString(), entry.getValue() > 38 && entry.getValue() < 62);
    }
}
