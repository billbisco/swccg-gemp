package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/** A bot among several opponents and teammates (docs/multiplayer-bots.md, #25). */
public class MultiSeatAiTests {
    private final Map<String, Integer> _lifeForce = new HashMap<>();
    private final Map<String, Float> _power = new HashMap<>();
    private final List<String> _players = Arrays.asList("me", "Ann", "Ben", "Cal");
    private List<String> _teammates = Collections.emptyList();
    private final Map<String, PhysicalCard> _cards = new HashMap<>();
    private final Map<String, List<String>> _partnersOf = new HashMap<>();
    private final Map<String, Float> _loss = new HashMap<>();
    private final Map<String, Float> _destiny = new HashMap<>();
    private int _threat, _hand = 5;
    private String _botAnswer = "0";
    private AwaitingDecision _botWasAsked;

    private MultiSeatAi bot() {
        GameState state = mock(GameState.class, RETURNS_DEEP_STUBS);
        SwccgAiController inner = new SwccgAiController() {
            @Override
            public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
                _botWasAsked = decision;
                return _botAnswer;
            }
        };
        MultiSeatAi bot = new MultiSeatAi(inner, new WeakestFirst());
        bot.setTable(new GameTable(null) {
            @Override
            List<String> getPlayers() { return _players; }
            @Override
            List<String> getTeammates(String player) { return player.equals("me") ? _teammates : _partnersOf.getOrDefault(player, Collections.emptyList()); }
            @Override
            PhysicalCard locationAt(int index) { return _cards.get(String.valueOf(index)); }
            @Override
            List<String> getOpponents(String player) {
                List<String> opponents = new ArrayList<>(_players);
                opponents.remove(player);
                opponents.removeAll(_teammates);
                return opponents;
            }
            @Override
            public float getPower(String player, PhysicalCard location) {
                return _power.getOrDefault(player + "@" + (location == null ? "all" : location.getTitle()), 0f);
            }
            @Override
            public int getLifeForce(String player) { return _lifeForce.getOrDefault(player, 30); }
            @Override
            public float getLossPerPoint(String player) { return _loss.getOrDefault(player, 2f); }
            @Override
            public float getAverageDestiny(String player) { return _destiny.getOrDefault(player, 3f); }
            @Override
            int getThreat(String player) { return _threat; }
            @Override
            boolean isEndless(String player) {
                return false;
            }

            @Override
            int getHandSize(String player) { return _hand; }
            @Override
            PhysicalCard locationOf(PhysicalCard card) { return card; }
            @Override
            PhysicalCard findCard(String cardId) { return _cards.get(cardId); }
        });
        _state = state;
        return bot;
    }

    private GameState _state;

    private void card(String id, String owner, Zone zone) {
        PhysicalCard card = mock(PhysicalCard.class);
        when(card.getOwner()).thenReturn(owner);
        when(card.getZone()).thenReturn(zone);
        when(card.getTitle()).thenReturn(id);
        _cards.put(id, card);
    }

    private static AwaitingDecision decision(AwaitingDecisionType type, String text, Object... params) {
        AwaitingDecision decision = mock(AwaitingDecision.class);
        when(decision.getDecisionType()).thenReturn(type);
        when(decision.getText()).thenReturn(text);
        Map<String, String[]> map = new HashMap<>();
        for (int i = 0; i < params.length; i += 2)
            map.put((String) params[i], params[i + 1] instanceof String[] ? (String[]) params[i + 1] : new String[]{(String) params[i + 1]});
        when(decision.getDecisionParameters()).thenReturn(map);
        return decision;
    }

    private static AwaitingDecision who(String text, String... players) {
        return decision(AwaitingDecisionType.MULTIPLE_CHOICE, text, "results", players);
    }

    @Test
    public void drainsTheOpponentWithTheLeastLifeForceAndSpreadsTies() {
        //test1: a Force drain goes to the opponent with the least Life Force; between equals the bots take turns
        _lifeForce.put("Ben", 12);
        MultiSeatAi bot = bot();
        assertEquals("1", bot.decide("me", who("Choose opponent to Force drain", "Ann", "Ben", "Cal"), _state));
        _lifeForce.put("Ben", 30);
        assertEquals("the one drained least often so far, first in turn order", "0", bot.decide("me", who("Choose opponent to Force drain", "Ann", "Ben", "Cal"), _state));
        assertEquals("2", bot.decide("me", who("Choose opponent to Force drain", "Ann", "Ben", "Cal"), _state));
    }

    @Test
    public void battlesTheWeakestThatCanBeBeaten() {
        //test2: the weakest opponent at the location of the battle just started, whatever their Life Force
        card("10", "me", Zone.LOCATIONS);
        _power.put("me@10", 9f);
        _power.put("Ann@10", 8f);
        _power.put("Ben@10", 5f);
        _lifeForce.put("Ann", 3);
        MultiSeatAi bot = bot();
        assertEquals("0", bot.decide("me", decision(AwaitingDecisionType.CARD_ACTION_CHOICE, "Choose Battle action or Pass",
                "actionId", new String[]{"0"}, "cardId", new String[]{"10"}, "actionText", new String[]{"Initiate battle"}, "noPass", "false"), _state));
        assertEquals("1", bot.decide("me", who("Choose opponent to battle", "Ann", "Ben"), _state));
    }

    @Test
    public void leavesBattlesThatCannotBeWon() {
        //test3: a battle where every opponent is far stronger is not offered to the bot; with nothing else left it passes
        card("10", "me", Zone.LOCATIONS);
        card("20", "me", Zone.LOCATIONS);
        _power.put("me@10", 2f);
        _power.put("Ann@10", 12f);
        _power.put("me@20", 6f);
        _power.put("Ben@20", 5f);
        MultiSeatAi bot = bot();
        assertEquals("1", bot.decide("me", decision(AwaitingDecisionType.CARD_ACTION_CHOICE, "Choose Battle action or Pass",
                "actionId", new String[]{"0", "1"}, "cardId", new String[]{"10", "20"},
                "actionText", new String[]{"Initiate battle", "Initiate battle"}, "noPass", "false"), _state));
        assertArrayEquals("the bot saw one battle", new String[]{"20"}, _botWasAsked.getDecisionParameters().get("cardId"));
        assertEquals("", bot.decide("me", decision(AwaitingDecisionType.CARD_ACTION_CHOICE, "Choose Battle action or Pass",
                "actionId", new String[]{"0"}, "cardId", new String[]{"10"}, "actionText", new String[]{"Initiate battle"}, "noPass", "false"), _state));
    }

    @Test
    public void neverHarmsATeammateWhenThereIsAChoice() {
        //test4: a teammate is not chosen as an opponent, and their cards are not offered as targets, unless nothing else is left
        _teammates = Collections.singletonList("Ben");
        _lifeForce.put("Ben", 1);
        MultiSeatAi bot = bot();
        assertNotEquals("1", bot.decide("me", who("Choose player to lose 3 Force", "Ann", "Ben", "Cal"), _state));
        card("1", "Ben", Zone.AT_LOCATION);
        card("2", "Ann", Zone.AT_LOCATION);
        _botAnswer = "2";
        assertEquals("2", bot.decide("me", decision(AwaitingDecisionType.CARD_SELECTION, "Choose character",
                "cardId", new String[]{"1", "2"}, "min", "1", "max", "1"), _state));
        assertArrayEquals(new String[]{"2"}, _botWasAsked.getDecisionParameters().get("cardId"));
        AwaitingDecision both = decision(AwaitingDecisionType.CARD_SELECTION, "Choose two characters",
                "cardId", new String[]{"1", "2"}, "min", "2", "max", "2");
        bot.decide("me", both, _state);
        assertSame("both are needed, so nothing is left out", both, _botWasAsked);
    }

    @Test
    public void leavesEveryOtherQuestionToTheBot() {
        //test5: yes or no, choices that are not players, and a lone choice go to the bot untouched
        MultiSeatAi bot = bot();
        AwaitingDecision yesNo = who("Do you want to do it?", "Yes", "No");
        _botAnswer = "1";
        assertEquals("1", bot.decide("me", yesNo, _state));
        assertSame(yesNo, _botWasAsked);
        AwaitingDecision number = decision(AwaitingDecisionType.INTEGER, "How much?", "min", "0", "max", "3");
        bot.decide("me", number, _state);
        assertSame(number, _botWasAsked);
    }

    @Test
    public void findsPlayersInChoices() {
        //test6: "~OzzelBot 2" is not taken for "~OzzelBot"
        List<String> players = Arrays.asList("~OzzelBot", "~OzzelBot 2", "Bill");
        assertEquals("~OzzelBot 2", MultiSeatAi.playerIn("~OzzelBot 2", players));
        assertEquals("~OzzelBot", MultiSeatAi.playerIn("~OzzelBot (Dark)", players));
        assertNull(MultiSeatAi.playerIn("Billy", players));
    }

    @Test
    public void safeAnswersPassFirst() {
        //test7: passing, then every plain choice
        assertEquals(Arrays.asList("1", "0"), SafeAnswers.of(who("Sure?", "Yes", "No")));
        assertEquals("a pass that is asked twice", "0", SafeAnswers.of(who("You have not activated Force. Do you want to Pass?", "Yes", "No")).get(0));
        assertEquals(Arrays.asList("", "1,2", "2,3", "3,1"), SafeAnswers.of(decision(AwaitingDecisionType.CARD_SELECTION, "Choose",
                "cardId", new String[]{"1", "2", "3"}, "min", "2", "max", "2")));
        assertEquals("", SafeAnswers.of(decision(AwaitingDecisionType.CARD_ACTION_CHOICE, "x", "actionText", new String[]{"Deploy"})).get(0));
    }

    @Test
    public void looksAtEveryOpponentBeforeItGoesSomewhere() {
        //test8: a character is not deployed or moved to a place where any opponent, or all together, are too strong
        PhysicalCard hero = mock(PhysicalCard.class, RETURNS_DEEP_STUBS);
        when(hero.getBlueprint().hasPowerAttribute()).thenReturn(true);
        when(hero.getBlueprint().getPower()).thenReturn(4f);
        _cards.put("5", hero);
        for (String site : new String[]{"10", "20", "30"})
            card(site, "me", Zone.LOCATIONS);
        _power.put("Cal@10", 9f);   // the bot itself may be looking at Ann, who has nothing there
        _power.put("Ann@20", 6f);
        _power.put("Ben@20", 6f);
        _power.put("Ann@30", 6f);
        MultiSeatAi bot = bot();
        AwaitingDecision action = decision(AwaitingDecisionType.CARD_ACTION_CHOICE, "Choose Deploy action or Pass",
                "actionId", new String[]{"0"}, "cardId", new String[]{"5"}, "actionText", new String[]{"Deploy"}, "noPass", "false");
        bot.decide("me", action, _state);
        AwaitingDecision where = decision(AwaitingDecisionType.CARD_SELECTION, "Choose where to deploy Hero",
                "cardId", new String[]{"10", "20", "30"}, "min", "1", "max", "1");
        _botAnswer = "30";
        assertEquals("30", bot.decide("me", where, _state));
        assertArrayEquals(new String[]{"30"}, _botWasAsked.getDecisionParameters().get("cardId"));
        AwaitingDecision onlyBad = decision(AwaitingDecisionType.CARD_SELECTION, "Choose where to deploy Hero",
                "cardId", new String[]{"10", "20"}, "min", "1", "max", "1");
        bot.decide("me", onlyBad, _state);
        assertSame("nothing better is left, so the bot decides", onlyBad, _botWasAsked);
    }

    private static AwaitingDecision whom(String... players) {
        return decision(AwaitingDecisionType.MULTIPLE_CHOICE, "Battle at 10: whom?", "results", players.clone(), "choose", "battle", "locationIndex", "10", "players", players);
    }

    private static AwaitingDecision join(String attackers, String defenders) {
        return decision(AwaitingDecisionType.MULTIPLE_CHOICE, attackers + " attacks " + defenders + " at 10: join?", "results", new String[]{"Stay out", "Help " + attackers, "Help " + defenders},
                "choose", "join", "locationIndex", "10", "side", new String[]{"", "attackers", "defenders"}, "attackers", attackers, "defenders", defenders);
    }

    @Test
    public void choosesWhomToBattle() {
        //test9: everybody when far stronger, else the choice with the best odds, nobody when all are too strong; then not here again this turn
        card("10", "me", Zone.LOCATIONS);
        _power.put("me@10", 12f);
        _power.put("Ann@10", 3f);
        _power.put("Ben@10", 4f);
        MultiSeatAi bot = bot();
        assertEquals("both together are no match", "2", bot.decide("me", whom("Ann", "Ben", "Ann,Ben", ""), _state));
        _power.put("Ben@10", 9f);
        assertEquals("the easy one", "0", bot.decide("me", whom("Ann", "Ben", "Ann,Ben", ""), _state));
        _power.put("Ann@10", 11f);
        assertEquals("the better odds", "1", bot.decide("me", whom("Ann", "Ben", "Ann,Ben", ""), _state));
        AwaitingDecision action = decision(AwaitingDecisionType.CARD_ACTION_CHOICE, "Choose Battle action or Pass",
                "actionId", new String[]{"0"}, "cardId", new String[]{"10"}, "actionText", new String[]{"Initiate battle"}, "noPass", "false");
        assertEquals("0", bot.decide("me", action, _state));
        _power.put("me@10", 2f);
        assertEquals("nobody: cancel", "3", bot.decide("me", whom("Ann", "Ben", "Ann,Ben", ""), _state));
        _power.put("me@10", 12f);
        assertEquals("no second look in the same turn", "", bot.decide("me", action, _state));
    }

    @Test
    public void countsAWholeTeamAsOneEnemy() {
        //test10: two partners are battled together, so both count
        card("10", "me", Zone.LOCATIONS);
        _partnersOf.put("Ann", Collections.singletonList("Cal"));
        _partnersOf.put("Cal", Collections.singletonList("Ann"));
        _teammates = Collections.singletonList("Ben");
        _power.put("me@10", 6f);
        _power.put("Ann@10", 6f);
        AwaitingDecision action = decision(AwaitingDecisionType.CARD_ACTION_CHOICE, "Choose Battle action or Pass",
                "actionId", new String[]{"0"}, "cardId", new String[]{"10"}, "actionText", new String[]{"Initiate battle"}, "noPass", "false");
        assertEquals("0", bot().decide("me", action, _state));
        _power.put("Cal@10", 6f);
        assertEquals("", bot().decide("me", action, _state));
    }

    @Test
    public void joinsAgainstTheStrongerRivalWhenThatWins() {
        //test11: helps the side that wins with it against the rival with more Life Force; stays out when weak or nearly out
        card("10", "me", Zone.LOCATIONS);
        _power.put("me@10", 5f);
        _power.put("Ann@10", 6f);
        _power.put("Ben@10", 7f);
        _lifeForce.put("Ann", 20);
        _lifeForce.put("Ben", 40);
        assertEquals("Ben is the stronger rival", "1", bot().decide("me", join("Ann", "Ben"), _state));
        _lifeForce.put("Ann", 50);
        assertEquals("2", bot().decide("me", join("Ann", "Ben"), _state));
        _power.put("Ann@10", 11f);
        assertEquals("even together it would be lost", "0", bot().decide("me", join("Ann", "Ben"), _state));
        _power.put("Ann@10", 6f);
        _power.put("me@10", 2f);
        assertEquals("too weak to matter", "0", bot().decide("me", join("Ann", "Ben"), _state));
        _power.put("me@10", 5f);
        _lifeForce.put("me", 4);
        assertEquals("nearly out", "0", bot().decide("me", join("Ann", "Ben"), _state));
    }

    private static AwaitingDecision pay(String passTo) {
        return decision(AwaitingDecisionType.CARD_SELECTION, "Choose a card from battle to forfeit", "choose", "pay", "passTo", passTo,
                "min", passTo.isEmpty() ? "1" : "0", "max", "1", "cardId", new String[]{"10", "11"});
    }

    @Test
    public void passesThePaymentOnlyWhenItCostsATeammateLess() {
        //test12: passes when a partner's cheapest loss is smaller; equal or dearer: pays, also when the bot itself would choose nothing
        _teammates = Arrays.asList("Ann", "Ben");
        MultiSeatAi bot = bot();
        _loss.put("Ben", 1f);
        assertEquals("", bot.decide("me", pay("Ben"), _state));
        assertEquals("the second one is cheaper", "", bot.decide("me", pay("Ann,Ben"), _state));
        _loss.put("Ben", 2f);
        _botAnswer = "11";
        assertEquals("11", bot.decide("me", pay("Ben"), _state));
        assertEquals("1", _botWasAsked.getDecisionParameters().get("min")[0]);
        _botAnswer = "";
        assertEquals("10", bot.decide("me", pay("Ben"), _state));
        _loss.put("Ben", 1f);
        _botAnswer = "11";
        assertEquals("nobody to pass to", "11", bot.decide("me", pay(""), _state));
        _teammates = Collections.emptyList();
        _loss.put("Ben", 9f);
        assertEquals("a rival who helps in this battle: always", "", bot.decide("me", pay("Ben"), _state));
    }

    private static AwaitingDecision destiny(String passTo) {
        return decision(AwaitingDecisionType.MULTIPLE_CHOICE, "Do you want to draw 1 battle destiny?", "choose", "destiny", "passTo", passTo,
                "results", new String[]{"Yes", "No"});
    }

    @Test
    public void leavesBattleDestinyToTheBetterDeck() {
        //test13: draws unless a bot asked later has the better deck; before a person or nobody it always draws
        MultiSeatAi bot = bot();
        assertEquals("equal decks", "0", bot.decide("me", destiny("~YodaBot"), _state));
        _destiny.put("~YodaBot", 4f);
        assertEquals("1", bot.decide("me", destiny("~YodaBot"), _state));
        assertEquals("0", bot.decide("me", destiny(""), _state));
        _destiny.put("Ann", 5f);
        assertEquals("0", bot.decide("me", destiny("Ann"), _state));
    }

    @Test
    public void choosesWhoLosesAPodrace() {
        //test14: the winner of a Podrace picks the one with the least Life Force among the last
        _lifeForce.put("Cal", 9);
        assertEquals("1", bot().decide("me", who("You won the Podrace. Choose which player loses it", "Ann", "Cal"), _state));
    }

    @Test
    public void takesTheForceForAJawaFromAnOpponent() {
        //test15: "Choose whose Force is used too": an opponent, a partner only when nobody else can pay
        _teammates = Collections.singletonList("Ann");
        assertEquals("1", bot().decide("me", who("Choose whose Force is used too", "Ann", "Ben"), _state));
        assertEquals("0", bot().decide("me", who("Choose whose Force is used too", "Ann"), _state));
    }

    @Test
    public void keepsLifeForceForWhatTheOpponentsCanDo() {
        //test16: draws while two rounds of threats and 4 more stay; stops at 12 cards; with 2 cards in hand one round is enough
        AwaitingDecision draw = decision(AwaitingDecisionType.CARD_ACTION_CHOICE, "Choose Draw action or Pass",
                "actionId", new String[]{"0"}, "cardId", new String[]{"10"}, "actionText", new String[]{"Draw card into hand from Force Pile"}, "noPass", "false");
        card("10", "me", Zone.LOCATIONS);
        _threat = 5;
        _lifeForce.put("me", 15);
        assertEquals("0", bot().decide("me", draw, _state));
        _lifeForce.put("me", 14);
        assertEquals("", bot().decide("me", draw, _state));
        _hand = 2;
        assertEquals("0", bot().decide("me", draw, _state));
        _lifeForce.put("me", 9);
        assertEquals("", bot().decide("me", draw, _state));
        _lifeForce.put("me", 40);
        _hand = 12;
        assertEquals("", bot().decide("me", draw, _state));
    }
}
