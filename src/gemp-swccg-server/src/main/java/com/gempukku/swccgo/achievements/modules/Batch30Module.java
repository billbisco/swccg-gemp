package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.DuelResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.ForceDrainCompletedResult;
import com.gempukku.swccgo.logic.timing.results.LightsaberCombatResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PodraceFinishedResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch 30 (swccg-guild/work#1719): the location rows of achievement-tests/proposals/pass3-locations-and-combos.md,
 * sections A2 Tatooine; Dagobah, Hoth and the war rooms; Cloud City, Jabba's Palace and Coruscant; Naboo, Yavin 4 and
 * the Death Star. Rows are in catalog-b30.json. Every row is earned at most once per player per game.
 */
public final class Batch30Module implements AchievementListener {
    static final String IN_GREATER_NUMBERS = "in-greater-numbers";
    static final String CALLING_YOUR_BLUFF = "calling-your-bluff";
    static final String JUNDLAND = "the-jundland-wastes-are-not-to-be-traveled-lightly";
    static final String CANYON_AMBUSH = "canyon-ambush";
    static final String REPUBLIC_CREDITS = "republic-credits-are-no-good-out-here";
    static final String HIS_FATHER = "he-has-too-much-of-his-father-in-him";
    static final String BEGGARS_CANYON = "beggars-canyon-run";
    static final String CRAZY_OLD_WIZARD = "crazy-old-wizard";
    static final String LAST_MINUTE = "last-minute-adjustments";
    static final String HELP_YOU = "help-you-i-can-yes";
    static final String ECHO_COMMAND = "echo-command";
    static final String BEHIND_ENEMY_LINES = "behind-enemy-lines";
    static final String HOUSE_RULES = "house-rules";
    static final String WHY_ARE_THEY = "why-are-they-doing-this";
    static final String PIECES_OF_THREEPIO = "pieces-of-threepio";
    static final String KIND_OF_SCUM = "this-bounty-hunter-is-my-kind-of-scum";
    static final String FEEDING_TIME = "feeding-time";
    static final String SENATE_FLOOR = "senate-floor-fight";
    static final String CORUSCANT_COMMAND = "coruscant-command";
    static final String LASER_GATES = "behind-the-laser-gates";
    static final String INCREDIBLE_SMELL = "what-an-incredible-smell-youve-discovered";

    private static final String HUTT_CANYON = "Tatooine: Hutt Canyon";
    private static final String CASINO = "Cloud City: Casino";
    private static final String INTERROGATION_ROOM = "Cloud City: Interrogation Room";
    private static final String WAR_ROOM = "War Room";
    /** The location game text that sets a total ability needed to draw battle destiny there. */
    private static final ModifierType[] ABILITY_TO_DRAW = {ModifierType.ABILITY_REQUIRED_FOR_BATTLE_DESTINY_MODIFIER,
            ModifierType.ABILITY_HARD_REQUIREMENT_FOR_BATTLE_DESTINY, ModifierType.ABILITY_MORE_THAN_HARD_REQUIREMENT_FOR_BATTLE_DESTINY};

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Force retrievals with Tatooine: Marketplace this game, per player. */
    private final Map<String, Integer> _marketplace = new HashMap<>();
    /** Players who exchanged a race destiny with Tatooine: Podracer Bay this game. */
    private final Set<String> _podracerBay = new HashSet<>();
    /** Players a war room or Endor: Bunker added a battle destiny for in the current battle there. */
    private final Set<String> _warRoomDestiny = new HashSet<>();

    public Batch30Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof ForceDrainCompletedResult drain)
            onDrain(game, drain);
        else if (result instanceof LostForceResult lost)
            onLostForce(game, lost);
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(retrieved);
        else if (result instanceof PlayCardResult played)
            onArrived(game, played.getPlayedCard());
        else if (result instanceof MovedResult moved)
            onMoved(game, moved.getMovedCards());
        else if (result instanceof BattleInitiatedResult)
            _warRoomDestiny.clear();
        else if (result instanceof BattleResultDeterminedResult battle)
            onBattleWon(game, battle.getWinner(), battle.getLocation());
        else if (result instanceof DuelResultDeterminedResult duel)
            onCombatWon(game, duel.getWinner(), duel.getWinningCharacter());
        else if (result instanceof LightsaberCombatResultDeterminedResult combat)
            onCombatWon(game, combat.getWinner(), combat.getWinningCharacter());
        else if (result instanceof PodraceFinishedResult)
            onPodraceFinished(game);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (factId == null || playerId == null)
            return;
        switch (factId) {
            case "old-ben-revived" -> give(playerId, CRAZY_OLD_WIZARD, card == null ? null : card.getTitle());
            case "yodas-hut-attrition" -> give(playerId, HELP_YOU, null);
            case "podracer-bay-exchange" -> _podracerBay.add(playerId);
            case "battle-destiny-added" -> onBattleDestinyAdded(game, playerId, card);
            default -> {
            }
        }
    }

    /** Force drains completed at Bluffs, Beggar's Canyon, the Interrogation Room and the Trash Compactor. */
    private void onDrain(SwccgGame game, ForceDrainCompletedResult drain) {
        PhysicalCard location = drain.getLocation();
        String drainer = drain.getPerformingPlayerId();
        if (location == null || drainer == null || location.getTitle() == null)
            return;
        GameState gameState = game.getGameState();
        boolean dark = drainer.equals(game.getDarkPlayer());
        switch (location.getTitle()) {
            case Title.Bluffs -> {
                if (dark) {
                    int bluffCards = 0;
                    for (PhysicalCard stacked : gameState.getStackedCards(location)) {
                        if (stacked.isBluffCard())
                            bluffCards++;
                    }
                    if (bluffCards >= 3)
                        give(drainer, IN_GREATER_NUMBERS, String.valueOf(bluffCards));
                }
            }
            case Title.Beggars_Canyon -> {
                if (!dark && controlsWith(game, drainer, location, Filters.T_16))
                    give(drainer, BEGGARS_CANYON, null);
            }
            case INTERROGATION_ROOM -> {
                if (dark && !Filters.filterActive(game, null, SpotOverride.INCLUDE_CAPTIVE,
                        Filters.and(Filters.captive, Filters.present(location))).isEmpty())
                    give(drainer, WHY_ARE_THEY, null);
            }
            case Title.Trash_Compactor -> {
                if (!dark)
                    give(drainer, INCREDIBLE_SMELL, null);
            }
            default -> {
            }
        }
    }

    /** Calling Your Bluff: a flipped bluff card that can't (or won't) deploy costs its owner 2 Force, source Bluffs. */
    private void onLostForce(SwccgGame game, LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || victim == null || lost.isFromForceDrain() || lost.isBattleDamage()
                || !Title.Bluffs.equals(source.getTitle()) || !victim.equals(game.getDarkPlayer()))
            return;
        give(game.getOpponent(victim), CALLING_YOUR_BLUFF, null);
    }

    /** Retrievals by a location's own game text. One result per card retrieved; amount 1 starts a retrieval. */
    private void onRetrieved(RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        String player = retrieved.getPerformingPlayerId();
        if (source == null || player == null || source.getTitle() == null)
            return;
        switch (source.getTitle()) {
            case Title.Marketplace -> {
                if (retrieved.getAmountOfForceRetrieved() == 1) {
                    int times = _marketplace.merge(player, 1, Integer::sum);
                    if (times >= 3)
                        give(player, REPUBLIC_CREDITS, String.valueOf(times));
                }
            }
            case CASINO -> give(player, HOUSE_RULES, null);
            case Title.Incinerator -> give(player, PIECES_OF_THREEPIO, retrieved.getMostRecentCardRetrieved() == null ? null : retrieved.getMostRecentCardRetrieved().getTitle());
            case Title.Dungeon -> give(player, KIND_OF_SCUM, null);
            case Title.Rancor_Pit -> give(player, FEEDING_TIME, null);
            default -> {
            }
        }
    }

    private void onMoved(SwccgGame game, Collection<PhysicalCard> moved) {
        if (moved == null)
            return;
        for (PhysicalCard card : moved)
            onArrived(game, card);
    }

    /** A card just deployed or moved: board checks at Hutt Canyon, Lars' Moisture Farm and Echo Command Center only. */
    private void onArrived(SwccgGame game, PhysicalCard card) {
        if (card == null || card.getOwner() == null || !card.getZone().isInPlay())
            return;
        PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        if (location == null || location.getTitle() == null)
            return;
        String player = card.getOwner();
        boolean light = player.equals(game.getLightPlayer());
        switch (location.getTitle()) {
            case HUTT_CANYON -> {
                if (Filters.occupies(player).accepts(game, location)
                        && hasHere(game, player, location, light ? Filters.Jawa : Filters.Tusken_Raider))
                    give(player, CANYON_AMBUSH, null);
            }
            case Title.Lars_Moisture_Farm -> {
                if (light && hasHere(game, player, location, Filters.Luke) && hasHere(game, player, location, Filters.Owen)
                        && hasHere(game, player, location, Filters.Beru))
                    give(player, HIS_FATHER, null);
            }
            case Title.Echo_Command_Center -> {
                if (light && controlsWith(game, player, location, Filters.leader))
                    give(player, ECHO_COMMAND, null);
            }
            default -> {
            }
        }
    }

    /** Behind Enemy Lines: the battle destiny a war room or Endor: Bunker adds when you initiate a battle there. */
    private void onBattleDestinyAdded(SwccgGame game, String player, PhysicalCard source) {
        if (source == null || source.getTitle() == null || !Filters.location.accepts(game, source)
                || !(source.getTitle().contains(WAR_ROOM) || Title.Bunker.equals(source.getTitle())))
            return;
        BattleState battle = game.getGameState().getBattleState();
        if (battle != null && battle.getBattleLocation() == source)
            _warRoomDestiny.add(player);
    }

    private void onBattleWon(SwccgGame game, String winner, PhysicalCard location) {
        if (winner == null || location == null)
            return;
        if (hasOwnAbilityToDrawRule(game, location))
            give(winner, JUNDLAND, location.getTitle());
        if (Filters.Galactic_Senate.accepts(game, location))
            give(winner, SENATE_FLOOR, null);
        BattleState battle = game.getGameState().getBattleState();
        if (_warRoomDestiny.contains(winner) && battle != null && winner.equals(battle.getPlayerInitiatedBattle()))
            give(winner, BEHIND_ENEMY_LINES, location.getTitle());
        if (winner.equals(game.getDarkPlayer()) && Filters.battleground.accepts(game, location)
                && Filters.canSpot(game, null, Filters.and(Filters.owner(winner), Filters.general,
                Filters.at(Filters.title(Title.Imperial_City)))))
            give(winner, CORUSCANT_COMMAND, null);
    }

    /** The battle location's own game text sets the total ability needed to draw battle destiny there. */
    private static boolean hasOwnAbilityToDrawRule(SwccgGame game, PhysicalCard location) {
        GameState gameState = game.getGameState();
        for (ModifierType type : ABILITY_TO_DRAW) {
            for (Modifier modifier : game.getModifiersQuerying().getModifiersAffectingCard(gameState, type, location)) {
                if (modifier.getSource(gameState) == location)
                    return true;
            }
        }
        return false;
    }

    /** Behind The Laser Gates: the winning Jedi or Dark Jedi stands at a Theed Palace Generator site. */
    private void onCombatWon(SwccgGame game, String winner, PhysicalCard character) {
        if (winner == null || character == null || !Filters.or(Filters.Jedi, Filters.Dark_Jedi).accepts(game, character))
            return;
        PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), character);
        if (location != null && (Title.Theed_Palace_Generator.equals(location.getTitle())
                || Title.Theed_Palace_Generator_Core.equals(location.getTitle())))
            give(winner, LASER_GATES, location.getTitle());
    }

    private void onPodraceFinished(SwccgGame game) {
        String winner = game.getGameState().getPodraceWinner();
        if (winner != null && _podracerBay.contains(winner))
            give(winner, LAST_MINUTE, null);
    }

    private static boolean hasHere(SwccgGame game, String player, PhysicalCard location, Filter filter) {
        return Filters.canSpot(game, null, Filters.and(filter, Filters.owner(player), Filters.at(location)));
    }

    /** The same test as the cards' ControlsWithCondition: the player controls the location with such a card there. */
    private static boolean controlsWith(SwccgGame game, String player, PhysicalCard location, Filter filter) {
        return Filters.controls(player).accepts(game, location)
                && hasHere(game, player, location, Filters.and(filter, Filters.not(Filters.undercover_spy)));
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
