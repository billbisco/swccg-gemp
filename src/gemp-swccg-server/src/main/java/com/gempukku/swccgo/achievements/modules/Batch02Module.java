package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleDestinyDrawsCompleteForPlayerResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.ExcludedFromBattleResult;
import com.gempukku.swccgo.logic.timing.results.ForceDrainCompletedResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch b02 (characters-and-factions): Naboo (Queen, handmaidens, Royal Naboo Security), Jawas, Tusken Raiders and
 * banthas, moisture farmers. swccg-guild/work#1679.
 * <p>
 * Board rows (3 Royal Naboo Security on Naboo, 3 Jawas on table, ...) are checked only when a card is deployed or a
 * move completes, and only for the owners of the cards involved. Every row is earned at most once per player per game.
 */
public final class Batch02Module implements AchievementListener {
    static final String THIS_IS_MY_DECOY = "this-is-my-decoy";
    static final String QUEENS_DECOY = "the-queens-decoy";
    static final String WE_ARE_BRAVE = "we-are-brave-your-highness";
    static final String WEAPON_TRAINING = "weapon-training";
    static final String UTINNI = "utinni";
    static final String SCAVENGERS = "scavengers";
    static final String JAWA_SIESTA = "jawa-siesta";
    static final String HERO_OF_THE_DUNE_SEA = "hero-of-the-dune-sea";
    static final String UTINNI_UTINNI = "utinni-utinni";
    static final String SAND_PEOPLE = "sand-people";
    static final String SINGLE_FILE = "single-file";
    static final String BANTHA_RIDER = "bantha-rider";
    static final String KNOCKED_AWAY = "knocked-away";
    static final String SCAVENGED = "scavenged";
    static final String SOUTH_RIDGE = "those-units-on-the-south-ridge";
    static final String POWER_CONVERTERS = "power-converters";
    static final String ONE_MORE_SEASON = "only-one-more-season";
    static final String VAPOR = "vapor";

    private static final Set<String> BOARD_ROWS = Set.of(THIS_IS_MY_DECOY, WE_ARE_BRAVE, SCAVENGERS, JAWA_SIESTA,
            SINGLE_FILE, POWER_CONVERTERS, VAPOR);
    /** Cards whose game text lets Utinni! cancel a Force drain (3 or more Jawas on table). */
    private static final Set<String> UTINNI_DRAIN_GRANTERS = Set.of("Herat", "Aved Luun");
    /** Sources of the 'riding a bantha' battle destiny: RR'uruurrr himself, or URoRRuR'R'R's Bantha ridden by him. */
    private static final Set<String> BANTHA_DESTINY_SOURCES = Set.of("RR'uruurrr", "URoRRuR'R'R's Bantha");
    private static final String SABE = "Sabe";
    private static final String CAPTAIN_PANAKA = "Captain Panaka";
    private static final String HARVEST = "Harvest";
    private static final String MOISTURE_FARMER = "Moisture Farmer";

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();
    /** Players whose Sabé just placed herself out of play; their next deploy tells whether Amidala came. */
    private final Set<String> _sabeOutOfPlay = new HashSet<String>();

    public Batch02Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            onPlayed(game, played);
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
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof ExcludedFromBattleResult excluded)
            onExcluded(game, excluded);
        else if (result instanceof LostForceResult lostForce)
            onLostForce(lostForce);
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(retrieved);
        else if (result instanceof ForceDrainCompletedResult drain)
            onDrainCompleted(game, drain);
        else if (result instanceof BattleDestinyDrawsCompleteForPlayerResult draws)
            onBattleDestinyDrawn(game, draws.getPerformingPlayerId());
        else if (result instanceof PlacedCardOutOfPlayFromTableResult outOfPlay)
            onPlacedOutOfPlay(outOfPlay);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null || factId == null)
            return;
        if ("drain-canceled-by".equals(factId)) {
            // Herat or Aved Luun let the canceling player's Utinni! cancel the drain (3 or more Jawas on table).
            if (UTINNI_DRAIN_GRANTERS.contains(card.getTitle()) && playerId.equals(card.getOwner())
                    && Filters.countActive(game, null, Filters.and(Filters.your(playerId), Filters.Jawa, Filters.character)) >= 3)
                give(playerId, UTINNI_UTINNI, card.getTitle());
        }
        else if ("jawa-weapon-steal".equals(factId)) {
            // Jawa Ion Gun just stole this droid (now the player's card) from an opponent.
            if (playerId.equals(card.getOwner()) && Filters.character.accepts(game, card))
                give(playerId, HERO_OF_THE_DUNE_SEA, card.getTitle());
        }
        else if ("knocked-away".equals(factId)) {
            if (!playerId.equals(card.getOwner()) && Filters.character.accepts(game, card))
                give(playerId, KNOCKED_AWAY, card.getTitle());
        }
        else if (factId.startsWith("scavenged|")) {
            if (count(factId) >= 2)
                give(playerId, SCAVENGED, null);
        }
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null || !played.isDeployed())
            return;
        String owner = card.getOwner();
        if (_sabeOutOfPlay.remove(owner) && Filters.Amidala.accepts(game, card)
                && (played.getPlayedCardFrom() == Zone.RESERVE_DECK || played.getPlayedCardFrom() == Zone.LOST_PILE))
            give(owner, QUEENS_DECOY, card.getTitle());
        if (boardCard(game, card))
            checkBoard(game, owner);
    }

    /** Sabé's own action places her out of play to deploy Amidala to her site. */
    private void onPlacedOutOfPlay(PlacedCardOutOfPlayFromTableResult outOfPlay) {
        PhysicalCard card = outOfPlay.getCard();
        if (card != null && card.getOwner() != null && SABE.equals(card.getTitle()) && outOfPlay.getCauseCard() == card)
            _sabeOutOfPlay.add(card.getOwner());
    }

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        BattleState state = ended.getBattleState();
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards == null)
            return;
        int characters = 0;
        boolean allJawas = true;
        boolean allTuskens = true;
        for (PhysicalCard card : cards) {
            // Banthas, sandcrawlers and other vehicles are not characters, so they never break the check.
            if (card == null || !Filters.character.accepts(game, card))
                continue;
            characters++;
            allJawas &= Filters.Jawa.accepts(game, card);
            allTuskens &= Filters.Tusken_Raider.accepts(game, card);
        }
        if (characters == 0)
            return;
        if (allJawas)
            give(winner, UTINNI, null);
        if (allTuskens)
            give(winner, SAND_PEOPLE, null);
    }

    /** A Jawa weapon (Jawa Blaster) hits an opponent's character. */
    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard weapon = hit.getHitByCard();
        PhysicalCard target = hit.getCardHit();
        if (weapon == null || target == null || weapon.getOwner() == null || weapon.getOwner().equals(target.getOwner()))
            return;
        if (Filters.Jawa_weapon.accepts(game, weapon) && Filters.character.accepts(game, target))
            give(weapon.getOwner(), HERO_OF_THE_DUNE_SEA, target.getTitle());
    }

    /** Jawa Ion Gun excludes an opponent's non-droid character from a battle. */
    private void onExcluded(SwccgGame game, ExcludedFromBattleResult excluded) {
        Collection<PhysicalCard> cards = excluded.getCardsExcluded();
        if (cards == null)
            return;
        for (PhysicalCard card : cards) {
            PhysicalCard weapon = card == null ? null : excluded.getExcludedByCard(card);
            if (weapon == null || weapon.getOwner() == null || weapon.getOwner().equals(card.getOwner())
                    || !Filters.Jawa_weapon.accepts(game, weapon))
                continue;
            if (Filters.character.accepts(game, card))
                give(weapon.getOwner(), HERO_OF_THE_DUNE_SEA, card.getTitle());
        }
    }

    /** Captain Panaka's 'once per turn' Force loss, after he 'hits' a character with a blaster. */
    private void onLostForce(LostForceResult lostForce) {
        PhysicalCard source = lostForce.getSourceCard();
        String loser = lostForce.getPerformingPlayerId();
        if (source == null || loser == null || source.getOwner() == null || loser.equals(source.getOwner()))
            return;
        if (CAPTAIN_PANAKA.equals(source.getTitle()) && lostForce.getAmountOfForceLost() >= 2)
            give(source.getOwner(), WEAPON_TRAINING, null);
    }

    private void onRetrieved(RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        String player = retrieved.getPerformingPlayerId();
        if (source != null && player != null && player.equals(source.getOwner()) && HARVEST.equals(source.getTitle())
                && retrieved.getAmountOfForceRetrieved() >= 4)
            give(player, ONE_MORE_SEASON, null);
    }

    /** A Force drain at any exterior site (a Farm too) where the drainer has a Vaporator and a Hydroponics Station. */
    private void onDrainCompleted(SwccgGame game, ForceDrainCompletedResult drain) {
        PhysicalCard site = drain.getLocation();
        String player = drain.getPerformingPlayerId();
        if (site == null || player == null || !Filters.exterior_site.accepts(game, site))
            return;
        Filter yoursHere = Filters.and(Filters.your(player), Filters.attachedTo(site));
        if (Filters.countActive(game, null, Filters.and(yoursHere, Filters.Vaporator)) >= 1
                && Filters.countActive(game, null, Filters.and(yoursHere, Filters.Hydroponics_Station)) >= 1)
            give(player, SOUTH_RIDGE, site.getTitle());
    }

    /**
     * A player's battle destiny draws are done: earned when RR'uruurrr (riding a bantha) or URoRRuR'R'R's Bantha
     * (ridden by URoRRuR'R'R) added a battle destiny the player then drew.
     */
    private void onBattleDestinyDrawn(SwccgGame game, String player) {
        if (player == null || _given.contains(player + "#" + BANTHA_RIDER) || game.getGameState() == null)
            return;
        BattleState state = game.getGameState().getBattleState();
        if (state == null || state.getBattleLocation() == null)
            return;
        int added = 0;
        for (Modifier modifier : game.getModifiersQuerying().getModifiersAffectingCard(game.getGameState(), ModifierType.NUM_BATTLE_DESTINY_DRAWS, state.getBattleLocation())) {
            PhysicalCard source = modifier.getSource(game.getGameState());
            if (source != null && player.equals(source.getOwner()) && modifier.isForPlayer(player)
                    && BANTHA_DESTINY_SOURCES.contains(source.getTitle()))
                added += (int) modifier.getValue(game.getGameState(), game.getModifiersQuerying(), state.getBattleLocation());
        }
        if (added <= 0)
            return;
        // The added draw was drawn: more battle destiny drawn than the player would have had without it.
        int entitled = game.getModifiersQuerying().getNumBattleDestinyDraws(game.getGameState(), player, false, false);
        if (state.getNumBattleDestinyDrawn(player) > entitled - added)
            give(player, BANTHA_RIDER, null);
    }

    /** Board rows for one player, after one of their cards deployed or moved. */
    private void checkBoard(SwccgGame game, String player) {
        if (player == null || game.getGameState() == null || game.getModifiersQuerying() == null || allGiven(player))
            return;
        Map<PhysicalCard, Integer> handmaidensAt = new HashMap<PhysicalCard, Integer>();
        Map<PhysicalCard, Integer> tuskensPresentAt = new HashMap<PhysicalCard, Integer>();
        Set<PhysicalCard> amidalaAt = new HashSet<PhysicalCard>();
        int securityOnNaboo = 0;
        int jawas = 0;
        int moistureFarmers = 0;
        boolean ardonAtAudienceChamber = false;
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character))) {
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
            PhysicalCard site = location != null && Filters.site.accepts(game, location) ? location : null;
            boolean amidala = Filters.Amidala.accepts(game, card);
            if (site != null && amidala)
                amidalaAt.add(site);
            // Amidala herself (Padmé Naberrie is a handmaiden too) does not count as one of the 2 handmaidens.
            if (site != null && !amidala && Filters.handmaiden.accepts(game, card))
                handmaidensAt.merge(site, 1, Integer::sum);
            if (location != null && Filters.Royal_Naboo_Security.accepts(game, card) && Filters.Naboo_location.accepts(game, location))
                securityOnNaboo++;
            if (Filters.Jawa.accepts(game, card))
                jawas++;
            if (site != null && Filters.non_unique.accepts(game, card) && Filters.Tusken_Raider.accepts(game, card)
                    && Filters.presentAt(Filters.sameCardId(site)).accepts(game, card))
                tuskensPresentAt.merge(site, 1, Integer::sum);
            if (MOISTURE_FARMER.equals(card.getTitle()))
                moistureFarmers++;
            if (site != null && Filters.Ardon_Crell.accepts(game, card) && Filters.Audience_Chamber.accepts(game, site))
                ardonAtAudienceChamber = true;
        }
        for (Map.Entry<PhysicalCard, Integer> entry : handmaidensAt.entrySet()) {
            if (entry.getValue() >= 2 && amidalaAt.contains(entry.getKey()))
                give(player, THIS_IS_MY_DECOY, entry.getKey().getTitle());
        }
        if (securityOnNaboo >= 3)
            give(player, WE_ARE_BRAVE, null);
        if (jawas >= 3)
            give(player, SCAVENGERS, null);
        if (!_given.contains(player + "#" + JAWA_SIESTA) && doubledJawaEffect(game, player))
            give(player, JAWA_SIESTA, null);
        for (Map.Entry<PhysicalCard, Integer> entry : tuskensPresentAt.entrySet()) {
            if (entry.getValue() >= 4)
                give(player, SINGLE_FILE, entry.getKey().getTitle());
        }
        if (moistureFarmers >= 3)
            give(player, POWER_CONVERTERS, null);
        if (ardonAtAudienceChamber && moistureFarmers >= 2)
            give(player, VAPOR, null);
    }

    /** Your Jawa Siesta doubled by your Kalit, or your Jawa Pack doubled by your Wittin. */
    private static boolean doubledJawaEffect(SwccgGame game, String player) {
        for (PhysicalCard effect : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.or(Filters.Jawa_Siesta, Filters.Jawa_Pack)))) {
            if (game.getModifiersQuerying().hasGameTextModification(game.getGameState(), effect, ModifyGameTextType.JAWA_SIESTA__DOUBLED_BY_KALIT)
                    || game.getModifiersQuerying().hasGameTextModification(game.getGameState(), effect, ModifyGameTextType.JAWA_PACK__DOUBLED_BY_WITTIN))
                return true;
        }
        return false;
    }

    /** Characters change the board rows; so do Jawa Siesta and Jawa Pack (Jawa Siesta row). */
    private static boolean boardCard(SwccgGame game, PhysicalCard card) {
        return card != null && card.getOwner() != null
                && (Filters.character.accepts(game, card) || Filters.vehicle.accepts(game, card)
                || Filters.Jawa_Siesta.accepts(game, card) || Filters.Jawa_Pack.accepts(game, card));
    }

    private static int count(String factId) {
        try {
            return Integer.parseInt(factId.substring(factId.indexOf('|') + 1));
        } catch (NumberFormatException e) {
            return 0;
        }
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
