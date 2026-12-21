package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch b06 (characters-and-factions): droids, troopers and army units, Jedi, Sith and officers. swccg-guild/work#1683.
 * <p>
 * Board rows (4 battle droids, 6 troopers, the Emperor with 2 Royal Guards, ...) are checked only when a card is
 * deployed or a move completes, and only for the owners of the cards involved. Battle rows read the participants when
 * the battle ends. Every row is earned at most once per player per game.
 */
public final class Batch06Module implements AchievementListener {
    static final String SPARE_PARTS = "spare-parts";
    static final String MADE_TO_SUFFER = "we-seem-to-be-made-to-suffer";
    static final String HUMAN_CYBORG = "human-cyborg-relations";
    static final String DROID_BOUNTY_HUNTERS = "droid-bounty-hunters";
    static final String ROGER_ROGER = "roger-roger";
    static final String DESTROYERS = "destroyers";
    static final String NEW_ACQUISITIONS = "new-acquisitions";
    static final String INTO_THE_TRENCHES = "into-the-trenches";
    static final String BLIZZARD_FORCE = "blizzard-force";
    static final String AT_YOUR_POST = "why-arent-you-at-your-post";
    static final String MOVE_ALONG = "move-along";
    static final String WING_GUARD = "wing-guard";
    static final String ROYAL_GUARD = "emperors-royal-guard";
    static final String SCOUT_PATROL = "scout-patrol";
    static final String ENTIRE_LEGION = "an-entire-legion";
    static final String COMMANDO_TRAINING = "commando-training";
    static final String NEGOTIATIONS = "the-negotiations-were-short";
    static final String ALWAYS_TWO = "always-two-there-are";
    static final String BICKERING = "this-bickering-is-pointless";
    static final String TRADE_FEDERATION = "trade-federation";
    static final String WIPE_THEM_OUT = "wipe-them-out-all-of-them";

    private static final Set<String> BOARD_ROWS = Set.of(SPARE_PARTS, ROGER_ROGER, ROYAL_GUARD, ENTIRE_LEGION,
            COMMANDO_TRAINING, BICKERING, TRADE_FEDERATION);
    private static final String EV_9D9 = "EV-9D9";
    private static final Filter DESERT_SITE = Filters.and(Filters.site, Filters.desert);
    private static final Filter COMMANDO_TRAINING_CARD = Filters.title(Title.Commando_Training);
    /** Darth Sidious or Emperor: the SIDIOUS persona without the Senator Palpatine cards. */
    private static final Filter SIDIOUS_OR_EMPEROR = Filters.and(Filters.Sidious,
            Filters.or(Filters.titleContains("Sidious"), Filters.titleContains("Emperor")));
    private static final Filter ARMED_NON_UNIQUE_REBEL = Filters.and(Filters.non_unique, Filters.Rebel,
            Filters.armedWith(Filters.and(Filters.non_unique, Filters.blaster)));

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();

    public Batch06Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            if (played.isDeployed() && boardCard(game, played.getPlayedCard()))
                checkBoard(game, played.getPlayedCard().getOwner());
        }
        else if (result instanceof MovedResult moved) {
            if (moved.isMoveComplete() && moved.getMovedCards() != null) {
                Set<String> owners = new LinkedHashSet<String>();
                for (PhysicalCard card : moved.getMovedCards()) {
                    if (boardCard(game, card))
                        owners.add(card.getOwner());
                }
                for (String owner : owners)
                    checkBoard(game, owner);
            }
        }
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        else if (result instanceof LostForceResult lost)
            onLostForce(game, lost);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        // Darth Sidious: "may use 1 Force to add one battle destiny in a battle your Neimoidian is in" (the card checks the Neimoidian).
        if ("sidious-destiny".equals(factId) && playerId != null && card != null && playerId.equals(card.getOwner()))
            give(playerId, WIPE_THEM_OUT, card.getTitle());
    }

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        BattleState state = ended.getBattleState();
        if (state == null || state.isCanceled())
            return;
        PhysicalCard location = state.getBattleLocation();
        // Rows for either player, win or lose: Destroyers! and Always Two There Are.
        for (String player : new String[]{game.getDarkPlayer(), game.getLightPlayer()}) {
            Collection<PhysicalCard> cards = participants(state, player);
            if (cards == null)
                continue;
            int destroyers = 0;
            boolean maul = false;
            boolean sidious = false;
            for (PhysicalCard card : cards) {
                if (card == null)
                    continue;
                if (Filters.destroyer_droid.accepts(game, card))
                    destroyers++;
                maul |= Filters.Maul.accepts(game, card);
                sidious |= SIDIOUS_OR_EMPEROR.accepts(game, card);
            }
            if (destroyers >= 3)
                give(player, DESTROYERS, null);
            if (maul && sidious)
                give(player, ALWAYS_TWO, null);
        }

        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        Collection<PhysicalCard> cards = participants(state, winner);
        if (cards == null)
            return;
        int droids = 0;
        int others = 0;
        int echoBase = 0;
        int snow = 0;
        int deathStar = 0;
        int cloudCity = 0;
        int sandtroopers = 0;
        int withAbility = 0;
        boolean allAbilityFromScouts = true;
        boolean r2 = false, c3po = false, lom = false, ig88 = false, quiGon = false, obiWan = false;
        for (PhysicalCard card : cards) {
            if (card == null || !Filters.character.accepts(game, card))
                continue;
            if (Filters.droid.accepts(game, card))
                droids++;
            else
                others++;
            if (Filters.Echo_Base_trooper.accepts(game, card))
                echoBase++;
            if (Filters.snowtrooper.accepts(game, card))
                snow++;
            if (Filters.Death_Star_trooper.accepts(game, card))
                deathStar++;
            if (Filters.Cloud_City_trooper.accepts(game, card))
                cloudCity++;
            if (Filters.sandtrooper.accepts(game, card) && winner.equals(card.getOwner()))
                sandtroopers++;
            if (game.getModifiersQuerying().getAbility(game.getGameState(), card) > 0) {
                withAbility++;
                allAbilityFromScouts &= Filters.scout.accepts(game, card);
            }
            r2 |= Filters.R2D2.accepts(game, card);
            c3po |= Filters.C3PO.accepts(game, card);
            lom |= Filters._4_LOM.accepts(game, card);
            ig88 |= Filters.IG88.accepts(game, card);
            quiGon |= Filters.QuiGon.accepts(game, card);
            obiWan |= Filters.ObiWan.accepts(game, card);
        }
        if (r2 && c3po)
            give(winner, MADE_TO_SUFFER, null);
        if (droids >= 2 && others >= 2)
            give(winner, HUMAN_CYBORG, null);
        if (lom && ig88)
            give(winner, DROID_BOUNTY_HUNTERS, null);
        if (quiGon && obiWan)
            give(winner, NEGOTIATIONS, null);
        if (withAbility > 0 && allAbilityFromScouts)
            give(winner, SCOUT_PATROL, null);
        if (location != null) {
            if (echoBase >= 3 && Filters.Hoth_location.accepts(game, location))
                give(winner, INTO_THE_TRENCHES, location.getTitle());
            if (snow >= 3 && Filters.Hoth_location.accepts(game, location))
                give(winner, BLIZZARD_FORCE, location.getTitle());
            if (deathStar >= 3 && Filters.Death_Star_location.accepts(game, location))
                give(winner, AT_YOUR_POST, location.getTitle());
            if (cloudCity >= 3 && Filters.Cloud_City_location.accepts(game, location))
                give(winner, WING_GUARD, location.getTitle());
            if (sandtroopers >= 3 && (Filters.Tatooine_location.accepts(game, location)
                    || DESERT_SITE.accepts(game, location)))
                give(winner, MOVE_ALONG, location.getTitle());
        }
    }

    /** The cards a player had in the battle when its result was determined (or at its end if that was never set). */
    private static Collection<PhysicalCard> participants(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        return cards;
    }

    /** New Acquisitions: Force lost to a drain at the Droid Workshop, Droid Junkheap or Incinerator, where the drainer's EV-9D9 is. */
    private void onLostForce(SwccgGame game, LostForceResult lost) {
        if (!lost.isFromForceDrain() || lost.getAmountOfForceLost() < 3 || game.getGameState() == null)
            return;
        ForceDrainState drain = game.getGameState().getForceDrainState();
        if (drain == null || drain.getLocation() == null || drain.getPlayerId() == null
                || _given.contains(drain.getPlayerId() + "#" + NEW_ACQUISITIONS))
            return;
        PhysicalCard location = drain.getLocation();
        if (!Filters.or(Filters.Droid_Workshop, Filters.Droid_Junkheap, Filters.Incinerator).accepts(game, location))
            return;
        if (Filters.countActive(game, null, Filters.and(Filters.your(drain.getPlayerId()), Filters.title(EV_9D9), Filters.at(location))) >= 1)
            give(drain.getPlayerId(), NEW_ACQUISITIONS, location.getTitle());
    }

    /** Board rows for one player, after one of their cards deployed or moved. */
    private void checkBoard(SwccgGame game, String player) {
        if (player == null || game.getGameState() == null || game.getModifiersQuerying() == null || allGiven(player))
            return;
        Set<ModelType> droidModels = new HashSet<ModelType>();
        int battleDroids = 0;
        int troopers = 0;
        int armedRebels = 0;
        int neimoidians = 0;
        Map<PhysicalCard, Integer> royalGuardsAt = new HashMap<PhysicalCard, Integer>();
        Set<PhysicalCard> emperorAt = new HashSet<PhysicalCard>();
        Map<PhysicalCard, Integer> officersAt = new HashMap<PhysicalCard, Integer>();
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character))) {
            if (Filters.droid.accepts(game, card) && card.getBlueprint().getModelTypes() != null)
                droidModels.addAll(card.getBlueprint().getModelTypes());
            if (Filters.battle_droid.accepts(game, card))
                battleDroids++;
            if (Filters.trooper.accepts(game, card))
                troopers++;
            if (Filters.Neimoidian.accepts(game, card))
                neimoidians++;
            if (ARMED_NON_UNIQUE_REBEL.accepts(game, card))
                armedRebels++;
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
            if (location == null || !Filters.site.accepts(game, location))
                continue;
            if (Filters.Royal_Guard.accepts(game, card))
                royalGuardsAt.merge(location, 1, Integer::sum);
            if (Filters.Emperor.accepts(game, card))
                emperorAt.add(location);
            // Tarkin, Motti and Tagge are three different personas: one bit each.
            int officer = Filters.Tarkin.accepts(game, card) ? 1 : (Filters.Motti.accepts(game, card) ? 2 : (Filters.Tagge.accepts(game, card) ? 4 : 0));
            if (officer != 0)
                officersAt.merge(location, officer, (a, b) -> a | b);
        }
        if (droidModels.size() >= 4)
            give(player, SPARE_PARTS, null);
        if (battleDroids >= 4)
            give(player, ROGER_ROGER, null);
        if (troopers >= 6)
            give(player, ENTIRE_LEGION, null);
        if (neimoidians >= 3)
            give(player, TRADE_FEDERATION, null);
        if (armedRebels >= 3 && Filters.countActive(game, null, Filters.and(Filters.your(player), COMMANDO_TRAINING_CARD)) >= 1)
            give(player, COMMANDO_TRAINING, null);
        for (PhysicalCard site : emperorAt) {
            if (royalGuardsAt.getOrDefault(site, 0) >= 2)
                give(player, ROYAL_GUARD, site.getTitle());
        }
        for (Map.Entry<PhysicalCard, Integer> entry : officersAt.entrySet()) {
            if (entry.getValue() == 7)
                give(player, BICKERING, entry.getKey().getTitle());
        }
    }

    /** Characters, weapons (a blaster arming a Rebel) and Commando Training change the board rows. */
    private static boolean boardCard(SwccgGame game, PhysicalCard card) {
        return card != null && card.getOwner() != null
                && (Filters.character.accepts(game, card) || Filters.weapon.accepts(game, card) || COMMANDO_TRAINING_CARD.accepts(game, card)
                || Filters.vehicle.accepts(game, card) || Filters.starship.accepts(game, card));
    }

    private boolean allGiven(String player) {
        for (String id : BOARD_ROWS) {
            if (!_given.contains(player + "#" + id))
                return false;
        }
        return true;
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
