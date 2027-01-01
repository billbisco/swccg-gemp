package com.gempukku.swccgo.game.asking;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayingCardEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToLoseForceResult;
import com.gempukku.swccgo.logic.timing.results.ForceLossInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.gempukku.swccgo.logic.timing.EffectResult.Type.*;

/**
 * Whether a player is asked about optional actions, or a pass given in advance counts ({@link AskingSettings},
 * docs/passing.md). When it is not clear whether something concerns the player, it does.
 */
public final class AskingRule {
    /** How much what happens concerns a player. */
    private enum Concern {
        /** Nothing happened that this answers: the options are there at every such moment. */
        STANDING,
        /** Something between others. */
        OTHERS,
        /** An opponent came to a place where the player has cards. */
        NEAR_ME,
        ABOUT_ME,
        /** Anything in a battle, duel or the like that the player is in. */
        MY_FIGHT,
        /** The player is attacked, drained or made to lose Force, or it happens to a card of theirs. */
        DONE_TO_ME
    }

    private static final String OPTIONAL = " - Optional responses";

    /** Things that happen to a card. */
    private static final Set<EffectResult.Type> DONE_TO_CARD = EnumSet.of(ABOUT_TO_BE_CANCELED_ON_TABLE, ABOUT_TO_BE_LOST_FROM_TABLE,
            ABOUT_TO_BE_FORFEITED_TO_FROM_TABLE, ABOUT_TO_BE_PLACED_OUT_OF_PLAY_FROM_TABLE, ABOUT_TO_BE_RETURNED_TO_HAND_FROM_TABLE,
            ABOUT_TO_BE_PLACE_IN_CARD_PILE_FROM_TABLE, ABOUT_TO_BE_STACK_CARD_FROM_TABLE, ABOUT_TO_REMOVE_JUST_LOST_CARD_FROM_LOST_PILE,
            ABOUT_TO_BE_PLACED_OUT_OF_PLAY_FROM_OFF_TABLE, ABOUT_TO_CROSS_OVER, CROSSED_OVER_CHARACTER, CONVERT_CHARACTER, CONVERT_LOCATION,
            RETURNED_TO_HAND_FROM_TABLE, PUT_IN_RESERVE_DECK_FROM_TABLE, PUT_IN_FORCE_PILE_FROM_TABLE, PUT_IN_USED_PILE_FROM_TABLE,
            LOST_FROM_TABLE, PLACED_OUT_OF_PLAY_FROM_TABLE, STACKED_FROM_TABLE, CANCELED_ON_TABLE, PLACED_OUT_OF_PLAY_FROM_OFF_TABLE,
            LOST_FROM_OFF_TABLE, FORCE_LOST, FORFEITED_TO_LOST_PILE_FROM_TABLE, FORFEITED_TO_USED_PILE_FROM_TABLE, FORFEITED_TO_LOST_PILE_FROM_OFF_TABLE,
            FORFEITED_TO_USED_PILE_FROM_OFF_TABLE, ABOUT_TO_MODIFY_POWER, ATTRIBUTE_RESET_OR_MODIFIED, FORFEIT_REDUCED_TO_ZERO, ABOUT_TO_BE_HIT, HIT,
            DISARMED, IONIZED, ABOUT_TO_BE_EXCLUDED_FROM_BATTLE, EXCLUDED_FROM_BATTLE, FIRED_WEAPON, ABOUT_TO_BE_STOLEN, STOLEN, ATTACK_TARGET_SELECTED,
            COVER_BROKEN, ABOUT_TO_GO_MISSING, GONE_MISSING, ABOUT_TO_BE_CAPTURED, FROZEN, CAPTURED, CAPTURED_STARSHIP, DEFEATED, EATEN, BULLSEYED,
            PARASITE_ATTACHED, BLOWN_AWAY_RELOCATE_STEP, BLOWN_AWAY_CALCULATE_FORCE_LOSS_STEP, BLOWN_AWAY_LAST_STEP, COLLAPSED_SITE,
            FOR_EACH_CRASHED, CHARACTER_ENSLAVED, PODRACER_DAMAGED, TRAMPLE_DESTINY_SUCCESSFUL);

    /** Steps of a turn: whatever may be done then is a standing option. */
    private static final Set<EffectResult.Type> STEPS = EnumSet.of(START_OF_TURN, START_OF_PHASE, END_OF_PHASE, END_OF_TURN);

    /** What goes on all the time, and steps of fights the player is not in: about the one who does it only. */
    private static final Set<EffectResult.Type> ORDINARY = EnumSet.of(FORCE_ACTIVATED, FORCE_USED, ABOUT_TO_DRAW_CARD_FROM_FORCE_PILE, DRAW_CARD,
            ABOUT_TO_DRAW_DESTINY_CARD, COST_TO_DRAW_DESTINY_CARD, DESTINY_DRAWN, COMPLETE_DESTINY_DRAW, DRAWING_DESTINY_COMPLETE,
            FORCE_RETRIEVAL_INITIATED, FORCE_RETRIEVAL_ABOUT_TO_RETRIEVE, RETRIEVED_FORCE, FORCE_RETRIEVAL_COMPLETED, RECIRCULATED, SHUFFLE_CARD_PILE,
            VERIFY_CARD_PILE, REMOVE_FROM_CARD_PILE, REORDER_CARD_PILE, STACKED_FROM_CARD_PILE, STACKED_FROM_HAND, LEGACY__SEARCH_NOT_FOUND,
            LEGACY__REPEATED_RESERVE_DECK_SEARCH, BEFORE_BATTLE_DESTINY_DRAWS, BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER,
            BATTLE_DESTINY_DRAWS_COMPLETE_FOR_BOTH_PLAYERS, BATTLE_RESULT_DETERMINED, INITIAL_ATTRITION_CALCULATED, BATTLE_INITIATED,
            BATTLE_WEAPONS_SEGMENT_COMPLETED, BATTLE_ENDING, BATTLE_ENDED, BATTLE_CANCELED, ATTACK_INITIATED, ATTACK_ENDED, ATTACK_CANCELED,
            DUEL_INITIATED, DUEL_ADD_MODIFY_DUEL_DESTINIES_STEP, DUEL_RESULT_DETERMINED, DUEL_ENDING, DUEL_CANCELED, LIGHTSABER_COMBAT_INITIATED,
            LIGHTSABER_COMBAT_ADD_MODIFY_LIGHTSABER_COMBAT_DESTINIES_STEP, LIGHTSABER_COMBAT_RESULT_DETERMINED, LIGHTSABER_COMBAT_ENDED,
            LIGHTSABER_COMBAT_CANCELED, SABACC_TOTAL_CALCULATED, SABACC_WINNER_DETERMINED, DESTINY_ADDED_TO_TOTAL_POWER_OR_ATTRITION);

    private static final Set<CardCategory> LIES_AT_A_PLACE = EnumSet.of(CardCategory.CHARACTER, CardCategory.CREATURE, CardCategory.DEVICE,
            CardCategory.LOCATION, CardCategory.STARSHIP, CardCategory.VEHICLE, CardCategory.WEAPON);

    /**
     * @param asked whether the player is asked
     * @param standing for each action whether it could be used at every such moment
     * @param whenPassed to be done when the player is asked and passes
     */
    public record Decision(boolean asked, boolean[] standing, Runnable whenPassed) {
    }

    private final SwccgGame _game;
    private final GameState _state;
    private final String _player;
    private final AskingSettings _settings;
    private final boolean _ownTurn;

    private AskingRule(SwccgGame game, String player, AskingSettings settings) {
        _game = game;
        _state = game.getGameState();
        _player = player;
        _settings = settings;
        _ownTurn = player.equals(_state.getCurrentPlayerId());
    }

    /**
     * Decides about one question, and notes in the settings that the player was asked or what was passed.
     * @param what the text of the question
     * @param again whether the player had this question already and has not answered it
     */
    public static Decision decide(SwccgGame game, String player, AskingSettings settings, Happening happening, String what, List<Action> actions, boolean again) {
        return new AskingRule(game, player, settings).decide(happening, what, actions, again);
    }

    /**
     * Tells the settings of a player where the game is. For all players with every question, whoever is asked: "pass for
     * this phase" may be pressed at any time.
     */
    public static AskingSettings.Moment tellNow(GameState state, String player, AskingSettings settings) {
        String current = state.getCurrentPlayerId();
        AskingSettings.Moment now = new AskingSettings.Moment(current, state.getCurrentPhase(),
                current == null ? 0 : state.getPlayersLatestTurnNumber(current), state.getPlayersLatestTurnNumber(player));
        settings.setNow(now);
        return now;
    }

    private Decision decide(Happening happening, String what, List<Action> actions, boolean again) {
        AskingSettings.Moment now = tellNow(_state, _player, _settings);

        boolean start = _state.getCurrentPhase() == Phase.PLAY_STARTING_CARDS;
        boolean everyTime = _settings.isAskedEveryTime();
        Concern concern = start ? Concern.DONE_TO_ME : actions.isEmpty() || everyTime || isStandingMoment(happening) ? Concern.STANDING : concern(happening);
        boolean[] standing = new boolean[actions.size()];
        for (int i = 0; i < standing.length; i++)
            standing[i] = !start && isStandingMoment(happening) && actions.get(i).getAskHint() == null && (!_ownTurn || isDefensiveShield(actions.get(i)));

        Set<String> isNew = happening.kind() == Happening.Kind.PHASE && _settings.getPreset() != AskingSettings.Preset.EVERY_TIME
                ? _settings.noteOptions(now.phase() + (_ownTurn ? " own" : ""), getCards(), cancelOptions(actions)) : Set.of();
        if (actions.isEmpty())
            return new Decision(true, standing, null);

        boolean asked = everyTime || again || isAsked(happening, concern, standing, actions, isNew, now);
        if (asked) {
            _settings.asked(!start && concern == Concern.DONE_TO_ME);
        } else {
            List<AskingSettings.Option> could = new ArrayList<>();
            for (Action action : actions) {
                PhysicalCard card = card(action);
                could.add(new AskingSettings.Option(card.getBlueprintId(true), card.getCardId(), card.getTitle(), action.getText()));
            }
            _settings.passed(describe(happening, what), could);
        }
        // Not when they are asked: who uses one of several cards is asked about the others
        return new Decision(asked, standing, () -> {
            for (Action action : actions)
                // In the own turn "once per turn" is asked as well; that says nothing about the turns of others after it
                if (!_ownTurn && isOnce(action.getAskHint()))
                    _settings.noteDeclined(key(action), window(action, now));
        });
    }

    private boolean isStandingMoment(Happening happening) {
        return switch (happening.kind()) {
            case PHASE -> true;
            case FIGHT -> !isFighting();
            case AFTER -> !isFighting() && happening.after().stream().allMatch(result -> STEPS.contains(result.getType()));
            default -> false;
        };
    }

    private boolean isAsked(Happening happening, Concern concern, boolean[] standing, List<Action> actions, Set<String> isNew, AskingSettings.Moment now) {
        if (concern == Concern.DONE_TO_ME || _settings.isNext())
            return true;
        List<Action> wanted = new ArrayList<>();
        boolean onlyStanding = true;
        for (int i = 0; i < standing.length; i++) {
            AskingSettings.Mark mark = _settings.getMark(card(actions.get(i)).getBlueprintId(true));
            if (mark == AskingSettings.Mark.ALWAYS)
                return true;
            if (mark == null) {
                wanted.add(actions.get(i));
                onlyStanding &= standing[i];
            }
        }
        if (wanted.isEmpty())
            return false;
        if (concern == Concern.MY_FIGHT)
            return true;
        if (_settings.getUntil() != AskingSettings.Until.NONE)
            return false;
        AskingSettings.Preset preset = _settings.getPreset();
        if (preset == AskingSettings.Preset.EVERY_TIME)
            return true;
        if (_ownTurn)
            return preset == AskingSettings.Preset.CONCERNS_ME || !onlyStanding;
        boolean quick = preset == AskingSettings.Preset.QUICK;
        boolean teammates = _settings.isTeammatesPassed() && isTeammate(getDoer(happening));
        boolean concerned = !teammates && (concern == Concern.ABOUT_ME || concern == Concern.NEAR_ME && !quick);
        for (Action action : wanted) {
            AskHint hint = action.getAskHint();
            concerned |= !teammates && !quick && (hint == AskHint.GAIN || isNew.contains(key(action)))
                    || isOnce(hint) && !(quick && isEachTurn(hint)) && !_settings.wasDeclined(key(action), window(action, now));
        }
        return concerned && (!quick || _settings.isFirstInPhase());
    }

    private Concern concern(Happening happening) {
        boolean fighting = isFighting();
        switch (happening.kind()) {
            case FIGHT:
                return Concern.MY_FIGHT;
            case ATTACK_RUN:
                return _player.equals(_game.getDarkPlayer()) || _player.equals(_game.getLightPlayer()) ? Concern.MY_FIGHT : Concern.STANDING;
            case BEFORE:
                return most(before(happening.before()), fighting ? Concern.MY_FIGHT : Concern.STANDING);
            default:
                Concern concern = fighting ? Concern.MY_FIGHT : Concern.STANDING;
                for (EffectResult result : happening.after())
                    concern = most(concern, after(result));
                return concern;
        }
    }

    private Concern before(Effect effect) {
        Action action = effect.getAction();
        Action targeting = effect instanceof RespondableEffect respondable ? respondable.getTargetingAction()
                : effect instanceof RespondablePlayingCardEffect playing ? playing.getTargetingAction() : action;
        String doer = getDoer(Happening.before(effect));
        PhysicalCard played = effect instanceof RespondablePlayingCardEffect playing ? playing.getCard() : null;
        boolean deploying = played != null && played.getBlueprint().isCardTypeDeployed();

        boolean targets = false;
        for (Action one : targeting == null || targeting == action ? List.of(action) : List.of(action, targeting)) {
            if (_player.equals(one.getChosenOpponent()) && !_player.equals(doer))
                return Concern.DONE_TO_ME;
            for (var group : one.getAllPrimaryTargetCards().values()) {
                for (PhysicalCard target : group.keySet()) {
                    targets = true;
                    if (_player.equals(target.getOwner()) && !(deploying && target.getBlueprint().getCardCategory() == CardCategory.LOCATION))
                        return Concern.DONE_TO_ME;
                }
            }
        }
        if (_player.equals(doer))
            return Concern.ABOUT_ME;
        String opponent = action.getChosenOpponent() != null ? action.getChosenOpponent() : targeting == null ? null : targeting.getChosenOpponent();
        Effect.Type type = effect.getType();
        if (type == null)
            return Concern.ABOUT_ME;
        switch (type) {
            case BEFORE_USE_FORCE, BEFORE_LOSE_FORCE_AS_COST, BEFORE_DRAW_CARD_FROM_FORCE_PILE, BEFORE_DRAW_DESTINY, BEFORE_RETRIEVING_FORCE:
                return Concern.OTHERS;
            case BEFORE_LOOKING_AT_OPPONENTS_HAND, BEFORE_RANDOMLY_PLACING_CARDS_FROM_OPPONENTS_HAND_ON_USED_PILE:
                return opponent == null ? Concern.DONE_TO_ME : Concern.OTHERS;
            default:
        }
        if (opponent != null)
            return Concern.OTHERS;
        if (played != null && LIES_AT_A_PLACE.contains(played.getBlueprint().getCardCategory()))
            return Concern.OTHERS;
        if (deploying)
            return Concern.ABOUT_ME;
        if (action.getAskHint() == AskHint.EVERYBODY || targeting != null && targeting.getAskHint() == AskHint.EVERYBODY)
            return Concern.ABOUT_ME;
        PhysicalCard source = played != null ? played : action.getActionSource();
        if (source == null)
            return Concern.ABOUT_ME;
        boolean onlyOpponent = _state.getSeatsInPlay() == null;
        return targets && !onlyOpponent || !mentionsOthers(source.getBlueprint()) ? Concern.OTHERS : Concern.ABOUT_ME;
    }

    private static boolean mentionsOthers(SwccgCardBlueprint card) {
        // only a location has texts for each side, other cards refuse to be asked
        String text = (card.getCardCategory() == CardCategory.LOCATION ? card.getLocationDarkSideGameText() + " " + card.getLocationLightSideGameText()
                : String.valueOf(card.getGameText())).toLowerCase();
        return text.contains("opponent") || text.contains("each player") || text.contains("both players") || text.contains("all players");
    }

    private Concern after(EffectResult result) {
        EffectResult.Type type = result.getType();
        if (STEPS.contains(type))
            return Concern.STANDING;
        String doer = result.getPerformingPlayerId();
        boolean mine = _player.equals(doer);
        switch (type) {
            case FORCE_LOST:
                if (mine)
                    return Concern.DONE_TO_ME;
                break;
            case FORCE_LOSS_INITIATED:
                return _player.equals(((ForceLossInitiatedResult) result).getPlayerToLoseForce()) ? Concern.DONE_TO_ME : mine ? Concern.ABOUT_ME : Concern.OTHERS;
            case ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE, ABOUT_TO_LOSE_OR_FORFEIT_DURING_DAMAGE_SEGMENT:
                return _player.equals(((AboutToLoseForceResult) result).getPlayerToLoseForce()) ? Concern.DONE_TO_ME : mine ? Concern.ABOUT_ME : Concern.OTHERS;
            case FORCE_DRAIN_INITIATED, FORCE_DRAIN_ENHANCED_BY_WEAPON, FORCE_DRAIN_COMPLETED:
                ForceDrainState drain = _state.getForceDrainState();
                if (mine)
                    return Concern.ABOUT_ME;
                String drained = drain != null ? drain.getOpponent() : _state.getSeatsInPlay() == null ? _player : null;
                return drained == null ? Concern.ABOUT_ME : drained.equals(_player) ? Concern.DONE_TO_ME : Concern.OTHERS;
            case BATTLE_INITIATED, ATTACK_INITIATED:
                if (isFighting())
                    return mine ? Concern.MY_FIGHT : Concern.DONE_TO_ME;
                break;
            case PLAY:
                PlayCardResult play = (PlayCardResult) result;
                PhysicalCard card = play.getPlayedCard();
                if (!mine && play.getAttachedTo() != null && _player.equals(play.getAttachedTo().getOwner())
                        && play.getAttachedTo().getBlueprint().getCardCategory() != CardCategory.LOCATION
                        || !mine && play.isDeployed() && _player.equals(card.getZoneOwner()))
                    return Concern.DONE_TO_ME;
                if (play.isDeployed() && play.getAttachedTo() == null && !LIES_AT_A_PLACE.contains(card.getBlueprint().getCardCategory()))
                    return Concern.ABOUT_ME;
                break;
            default:
        }

        CardsInvolved cards = new CardsInvolved(result);
        if (DONE_TO_CARD.contains(type) && cards.hit.stream().anyMatch(this::isMine))
            return Concern.DONE_TO_ME;
        // the thief or the new side owns the card now
        if ((type == STOLEN || type == CROSSED_OVER_CHARACTER) && !mine)
            return Concern.DONE_TO_ME;
        if (mine)
            return Concern.ABOUT_ME;
        if (cards.hit.stream().anyMatch(this::isMine) || cards.causes.stream().anyMatch(this::isMine))
            return Concern.ABOUT_ME;
        if (cards.places.stream().anyMatch(this::isNearMe))
            return Concern.NEAR_ME;
        return cards.isEmpty() && !ORDINARY.contains(type) ? Concern.ABOUT_ME : Concern.OTHERS;
    }

    private boolean isMine(PhysicalCard card) {
        return _player.equals(card.getOwner());
    }

    /** Whether the player has cards at this place. */
    private boolean isNearMe(PhysicalCard place) {
        PhysicalCard location = place.getBlueprint().getCardCategory() == CardCategory.LOCATION ? place
                : _game.getModifiersQuerying().getLocationThatCardIsAt(_state, place);
        return location != null && Filters.canSpot(_game, null, Filters.and(Filters.owner(_player),
                Filters.or(Filters.character, Filters.starship, Filters.vehicle, Filters.creature), Filters.at(location)));
    }

    private boolean isFighting() {
        if (_state.getSeatsInPlay() != null)
            return _state.getSeatsInPlay().isFighting(_state, _player);
        BattleState battle = _state.getBattleState();
        return battle != null || _state.getAttackState() != null || _state.getDuelState() != null || _state.getLightsaberCombatState() != null
                || _state.getSabaccState() != null;
    }

    private boolean isTeammate(String other) {
        return other != null && !other.equals(_player) && _state.getSeatsInPlay() != null && !_state.areOpponents(_player, other);
    }

    /** Whose action is answered: in a phase the player whose turn it is; null if several or nobody did it. */
    private String getDoer(Happening happening) {
        if (happening.kind() == Happening.Kind.BEFORE) {
            Effect effect = happening.before();
            return effect.getAction() == null ? null : effect.getAction().getPerformingPlayer();
        }
        if (happening.kind() != Happening.Kind.AFTER)
            return _state.getCurrentPlayerId();
        String doer = null;
        for (EffectResult result : happening.after()) {
            String one = STEPS.contains(result.getType()) ? _state.getCurrentPlayerId() : result.getPerformingPlayerId();
            if (one == null || doer != null && !doer.equals(one))
                return null;
            doer = one;
        }
        return doer;
    }

    /** The question as the player's own list of passes shows it: it names who did it, or to whom it happened. */
    private String describe(Happening happening, String what) {
        if (happening.kind() == Happening.Kind.PHASE)
            return _state.getCurrentPlayerId() + ": " + _state.getCurrentPhase().getHumanReadable() + " phase";
        String who = getDoer(happening);
        for (EffectResult result : happening.after()) {
            if (result instanceof ForceLossInitiatedResult loss)
                who = loss.getPlayerToLoseForce();
            else if (result instanceof AboutToLoseForceResult loss)
                who = loss.getPlayerToLoseForce();
        }
        String text = what.endsWith(OPTIONAL) ? what.substring(0, what.length() - OPTIONAL.length()) : what;
        if (who == null || text.contains(who))
            return text;
        return text.startsWith("Just ") || text.startsWith("About to ") || text.startsWith("Drew ")
                ? who + " " + Character.toLowerCase(text.charAt(0)) + text.substring(1) : who + ": " + text;
    }

    private static Concern most(Concern one, Concern other) {
        return one.compareTo(other) >= 0 ? one : other;
    }

    private static PhysicalCard card(Action action) {
        return action.getActionAttachedToCard();
    }

    private static boolean isDefensiveShield(Action action) {
        PhysicalCard source = action.getActionSource();
        return source != null && source.getBlueprint().isCardType(CardType.DEFENSIVE_SHIELD);
    }

    private static String key(Action action) {
        return card(action).getCardId() + "|" + action.getText();
    }

    private static boolean isOnce(AskHint hint) {
        return hint == AskHint.ONCE_A_ROUND || isEachTurn(hint) || hint == AskHint.MOMENT;
    }

    private static boolean isEachTurn(AskHint hint) {
        return hint == AskHint.EACH_TURN || hint == AskHint.EACH_TURN_ANEW;
    }

    private static Object window(Action action, AskingSettings.Moment now) {
        return action.getAskHint() == AskHint.MOMENT || action.getAskHint() == AskHint.EACH_TURN_ANEW ? now.turnOf() + " " + now.turn() : (Object) now.ownTurn();
    }

    /** Actions that cancel a card appear because an opponent put it on table. */
    private static Set<String> cancelOptions(List<Action> actions) {
        Set<String> options = new HashSet<>();
        for (Action action : actions)
            if (action.getText() != null && action.getText().startsWith("Cancel "))
                options.add(key(action));
        return options;
    }

    private Set<Integer> getCards() {
        Set<Integer> cards = new HashSet<>();
        for (PhysicalCard card : _state.getHand(_player))
            cards.add(card.getCardId());
        for (PhysicalCard card : Filters.filterAllOnTable(_game, Filters.owner(_player)))
            cards.add(card.getCardId());
        return cards;
    }
}
