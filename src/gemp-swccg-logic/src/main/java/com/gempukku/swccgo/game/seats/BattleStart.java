package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Consumer;

/**
 * How a battle with more than two players at the table starts (docs/multiplayer-battles.md): the attacker chooses whom to
 * battle, then the others at the location choose whether to join. The names of the parameters of the two questions are an
 * agreement with the game page (docs/multiplayer.md).
 */
public final class BattleStart {
    private BattleStart() {
    }

    /**
     * Asks the attacker whom to battle: one, some or all of the opponents. A team is battled as a whole, and nothing is
     * asked when there is only one choice.
     * @param opponents those who can be battled there
     * @param chosen gets the defenders, or nobody if the attacker changed their mind
     */
    static void chooseDefenders(SwccgGame game, String attacker, PhysicalCard location, Collection<String> opponents, Consumer<List<String>> chosen) {
        choose(game, attacker, location, getChoices(getGroups(game, attacker, location, opponents)), true, chosen);
    }

    /**
     * A card starts an ordinary battle: asks whom it is against, without a way back. When the card is about one opponent
     * already, it is that player with their team.
     * @param chosen gets the defenders; it is not called when only what the card does makes the battle possible
     */
    public static void askWhom(SwccgGame game, String attacker, PhysicalCard location, Consumer<List<String>> chosen) {
        if (game.getActionsEnvironment().getActionsInProgress().stream()
                .anyMatch(action -> attacker.equals(action.getPerformingPlayer()) && action.getChosenOpponent() != null)) {
            chosen.accept(getSides(game, attacker, location, null).getDefenders());
            return;
        }
        List<String> opponents = game.getGameState().getOpponents(attacker);
        opponents.removeIf(opponent -> !couldBattle(game, attacker, opponent, location));
        if (!opponents.isEmpty())
            choose(game, attacker, location, getChoices(getGroups(game, attacker, location, opponents)), false, chosen);
    }

    private static void choose(SwccgGame game, String attacker, PhysicalCard location, List<List<String>> choices, boolean mayCancel, Consumer<List<String>> chosen) {
        if (choices.size() == 1) {
            chosen.accept(choices.get(0));
            return;
        }
        if (mayCancel)
            choices.add(Collections.<String>emptyList());
        String[] results = choices.stream().map(players -> players.isEmpty() ? "Cancel" : names(players)).toArray(String[]::new);
        String[] players = choices.stream().map(choice -> String.join(",", choice)).toArray(String[]::new);
        game.getUserFeedback().sendAwaitingDecision(attacker,
                new BattleQuestion("Battle at " + GameUtils.getCardLink(location) + ": whom?", results, "battle", location, "players", players) {
                    @Override
                    protected void validDecisionMade(int index, String result) {
                        chosen.accept(choices.get(index));
                    }
                });
    }

    /** The opponents by team; a team of which one can be battled comes with everybody who has somebody there. */
    private static List<List<String>> getGroups(SwccgGame game, String attacker, PhysicalCard location, Collection<String> opponents) {
        SeatPlan plan = game.getGameState().getSeatsInPlay().getPlan();
        LinkedHashMap<Integer, List<String>> teams = new LinkedHashMap<>();
        for (String opponent : opponents)
            teams.computeIfAbsent(plan.getSeat(opponent).getTeam(), team -> new ArrayList<>()).add(opponent);
        for (String opponent : game.getGameState().getOpponents(attacker)) {
            List<String> team = teams.get(plan.getSeat(opponent).getTeam());
            if (team != null && !team.contains(opponent) && couldBattle(game, attacker, opponent, location))
                team.add(opponent);
        }
        return new ArrayList<>(teams.values());
    }

    /** Every choice of at least one group: single ones first, all of them last. */
    private static List<List<String>> getChoices(List<List<String>> groups) {
        List<List<String>> choices = new ArrayList<>();
        for (int size = 1; size <= groups.size(); size++) {
            for (int choice = 1; choice < 1 << groups.size(); choice++) {
                if (Integer.bitCount(choice) != size)
                    continue;
                List<String> players = new ArrayList<>();
                for (int group = 0; group < groups.size(); group++) {
                    if ((choice & 1 << group) != 0)
                        players.addAll(groups.get(group));
                }
                choices.add(players);
            }
        }
        return choices;
    }

    /**
     * The sides of a battle that a card starts by itself: the player it is against, with their whole team, or whoever has
     * the cards that take part.
     * @param participants the cards that take part, or null for all that are there
     */
    public static BattleSides getSides(SwccgGame game, String attacker, PhysicalCard location, Collection<PhysicalCard> participants) {
        String opponent = game.getOpponent(attacker);
        if (participants == null)
            return new BattleSides(attacker, getGroups(game, attacker, location, Collections.singletonList(opponent)).get(0));
        List<String> defenders = game.getGameState().getOpponents(attacker);
        defenders.removeIf(each -> participants.stream().noneMatch(card -> card.getOwner().equals(each)));
        return new BattleSides(attacker, defenders.isEmpty() ? Collections.singletonList(opponent) : defenders);
    }

    /** Who may still join, in turn order from the attacker. The attacker's partners stay out, unless the table chose otherwise. */
    public static List<String> getMayJoin(SwccgGame game, BattleSides sides, PhysicalCard location) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        List<String> players = seats.getPlan().getPlayers();
        Collections.rotate(players, -players.indexOf(sides.getAttacker()));
        players.removeIf(player -> !seats.isIn(player) || sides.isIn(player)
                || !seats.areOpponents(sides.getAttacker(), player) && !seats.isPartnersMayJoinAttack()
                || !couldBattle(game, sides.getAttacker(), player, location));
        return players;
    }

    public static void askToJoin(SwccgGame game, BattleSides sides, PhysicalCard location, String playerId) {
        String attackers = names(sides.getAttackers()), defenders = names(sides.getDefenders());
        // A partner of the attacker cannot help the other side
        boolean partner = !game.getGameState().getSeatsInPlay().areOpponents(sides.getAttacker(), playerId);
        String[] results = partner ? new String[]{"Stay out", "Help " + attackers} : new String[]{"Stay out", "Help " + attackers, "Help " + defenders};
        BattleQuestion question = new BattleQuestion(attackers + (sides.getAttackers().size() == 1 ? " attacks " : " attack ") + defenders + " at " + GameUtils.getCardLink(location) + ": join?",
                results, "join", location, "side", partner ? new String[]{"", "attackers"} : new String[]{"", "attackers", "defenders"}) {
            @Override
            protected void validDecisionMade(int index, String result) {
                if (index == 0) {
                    sides.stayOut(playerId);
                    game.getGameState().sendMessage(playerId + " stays out of the battle");
                    return;
                }
                sides.join(playerId, index == 1);
                game.getGameState().sendMessage(playerId + " joins the battle to help " + (index == 1 ? attackers : defenders));
            }
        };
        question.add("asButtons", "true");
        question.add("attackers", String.join(",", sides.getAttackers()));
        question.add("defenders", String.join(",", sides.getDefenders()));
        game.getUserFeedback().sendAwaitingDecision(playerId, question);
    }

    /** Whether the player has a character, starship or vehicle there that could be in a battle this attacker starts. */
    private static boolean couldBattle(SwccgGame game, String attacker, String playerId, PhysicalCard location) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        // A partner does not face the attacker: could they be in a battle of their own there?
        String initiator = seats.areOpponents(attacker, playerId) ? attacker : playerId;
        String against = initiator.equals(attacker) ? playerId : seats.getOpponent(game.getGameState(), playerId);
        return seats.facing(initiator, against, () ->
                Filters.canSpot(game, null, Filters.and(Filters.owner(playerId), Filters.or(Filters.character, Filters.starship, Filters.vehicle),
                        Filters.canParticipateInBattleAt(location, initiator))));
    }

    /** "p2", "p2 and p3", "p2, p3 and p4" */
    public static String names(List<String> players) {
        int last = players.size() - 1;
        return last == 0 ? players.get(0) : String.join(", ", players.subList(0, last)) + " and " + players.get(last);
    }

    private abstract static class BattleQuestion extends MultipleChoiceAwaitingDecision {
        private BattleQuestion(String text, String[] results, String choose, PhysicalCard location, String perResult, String[] values) {
            super(text, results);
            setParam("choose", choose);
            setParam("locationIndex", String.valueOf(location.getLocationZoneIndex()));
            setParam(perResult, values);
        }

        private void add(String name, String value) {
            setParam(name, value);
        }
    }
}
