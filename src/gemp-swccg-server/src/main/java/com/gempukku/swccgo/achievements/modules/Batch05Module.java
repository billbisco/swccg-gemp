package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgBuiltInCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.ExcludedFromBattleResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Batch b05 (characters-and-factions): little-loved species (Snivvians, Ithorians, Kitonaks, Corellians, Wookiees,
 * Bothans), many groups (rainbow decks) and excluding characters from battle. swccg-guild/work#1682.
 * <p>
 * Board rows are checked only when one of the player's characters is deployed (or Momaw Nadon or a Bothan finishes a
 * move), and only for that card's owner. Every row is earned at most once per player per game.
 * <p>
 * Changed by Bill 21 Dec 2026: Over Six Million Forms Of Communication and Scum And Villainy count species only, on
 * table: the player's aliens of 6 (and 8) or more different species. Wretched Hive (batch b04) is the first step, 4.
 */
public final class Batch05Module implements AchievementListener {
    static final String SNAGGLETOOTH = "snaggletooth";
    static final String TORTURED_ARTIST = "tortured-artist";
    static final String CANTINA_REGULAR = "cantina-regular";
    static final String HAMMERHEAD = "hammerhead";
    static final String HERD_SHIP = "herd-ship";
    static final String KITONAK_CHORUS = "kitonak-chorus";
    static final String CORELLIAN_BROTHERHOOD = "corellian-brotherhood";
    static final String FUZZBALL = "laugh-it-up-fuzzball";
    static final String BOWCASTER = "bowcaster";
    static final String BOTHAN_SPYNET = "bothan-spynet";
    static final String MANY_BOTHANS_DIED = "many-bothans-died";
    static final String BOTHAWUI = "bothawui";
    static final String SIX_MILLION_FORMS = "over-six-million-forms-of-communication";
    static final String SCUM_AND_VILLAINY = "scum-and-villainy";
    static final String ALLIANCE_OF_MANY_WORLDS = "alliance-of-many-worlds";
    static final String IMPERIAL_PURITY = "imperial-purity";
    static final String GO_ABOUT_YOUR_BUSINESS = "you-can-go-about-your-business";
    static final String GO_ABOUT_HIS_BUSINESS = "he-can-go-about-his-business";

    private static final Set<String> BOARD_ROWS = Set.of(SNAGGLETOOTH, HAMMERHEAD, HERD_SHIP, KITONAK_CHORUS,
            CORELLIAN_BROTHERHOOD, FUZZBALL, BOTHAN_SPYNET, BOTHAWUI, SIX_MILLION_FORMS, SCUM_AND_VILLAINY);
    /** The profession groups of the many-groups rows (Scout covers biker scouts too). */
    private static final Keyword[] PROFESSIONS = {Keyword.SPY, Keyword.GAMBLER, Keyword.THIEF, Keyword.INFORMATION_BROKER,
            Keyword.TAX_COLLECTOR, Keyword.SMUGGLER, Keyword.BOUNTY_HUNTER, Keyword.MERCENARY, Keyword.ASSASSIN, Keyword.MUSICIAN};
    private static final Filter[] PROFESSION_FILTERS = new Filter[PROFESSIONS.length];
    static {
        for (int i = 0; i < PROFESSIONS.length; i++)
            PROFESSION_FILTERS[i] = Filters.or(PROFESSIONS[i]);
    }
    private static final Filter BOWCASTER_WEAPON = Filters.or(Keyword.BOWCASTER);
    private static final Filter SCOUT = Filters.or(Keyword.SCOUT, Keyword.BIKER_SCOUT);
    /** The moisture farmers: Moisture Farmer, Owen Lars, Beru Lars and Ardon "Vapor" Crell. */
    private static final Filter MOISTURE_FARMER = Filters.or(Filters.title("Moisture Farmer"), Filters.Owen, Filters.Beru, Filters.Ardon_Crell);
    private static final Filter BOTHAWUI_OPERATIVE = Filters.title("Bothawui Operative");
    private static final String DEATH_STAR_PLANS = "Death Star Plans";
    private static final String EMPIRES_NEW_ORDER = "Empire's New Order";

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();
    /** Players whose Zutton reduced the opponent's total battle destiny in the current battle. */
    private final Set<String> _zuttonThisBattle = new HashSet<String>();

    public Batch05Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            PhysicalCard card = played.getPlayedCard();
            if (played.isDeployed() && character(game, card))
                checkBoard(game, card.getOwner());
        }
        else if (result instanceof MovedResult moved) {
            if (moved.isMoveComplete() && moved.getMovedCards() != null) {
                Set<String> owners = new LinkedHashSet<String>();
                for (PhysicalCard card : moved.getMovedCards()) {
                    if (character(game, card) && (Filters.Momaw_Nadon.accepts(game, card) || Filters.Bothan.accepts(game, card)))
                        owners.add(card.getOwner());
                }
                // A move changes no count, only where Momaw Nadon is (Herd Ship) or where Bothans are (Bothawui).
                for (String owner : owners) {
                    if (!_given.contains(owner + "#" + HERD_SHIP) || !_given.contains(owner + "#" + BOTHAWUI))
                        checkBoard(game, owner);
                }
            }
        }
        else if (result instanceof BattleInitiatedResult)
            _zuttonThisBattle.clear();
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof ExcludedFromBattleResult excluded)
            onExcluded(game, excluded);
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(game, retrieved);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null || factId == null)
            return;
        switch (factId) {
            case "zutton":
                // Zutton reduced the opponent's total battle destiny; the battle's winner is known later.
                if (playerId.equals(card.getOwner()))
                    _zuttonThisBattle.add(playerId);
                break;
            case "rachalt":
                // Rachalt Hyst made the just-drawn destiny card lost: it must be an opponent's Interrupt.
                if (!playerId.equals(card.getOwner()) && Filters.Interrupt.accepts(game, card))
                    give(playerId, CANTINA_REGULAR, card.getTitle());
                break;
            case "taken-out-of-battle":
                // Made to move away or be lost, or stopped from battling (the exclusions come as ExcludedFromBattleResult).
                takenOut(game, playerId, card);
                break;
            default:
                break;
        }
    }

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        BattleState state = ended.getBattleState();
        Set<String> zutton = new HashSet<String>(_zuttonThisBattle);
        _zuttonThisBattle.clear();
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        // Zutton's -1 only reduces a total the opponent actually drew (GEMP offers it even when they draw none).
        if (zutton.contains(winner) && state.getNumBattleDestinyDrawn(game.getOpponent(winner)) > 0)
            give(winner, TORTURED_ARTIST, null);
        if (_given.contains(winner + "#" + ALLIANCE_OF_MANY_WORLDS))
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards == null)
            return;
        List<PhysicalCard> characters = new ArrayList<PhysicalCard>();
        for (PhysicalCard card : cards) {
            if (character(game, card) && winner.equals(card.getOwner()))
                characters.add(card);
        }
        if (characters.size() >= 4 && groupsWithMembers(game, characters, 4, 1))
            give(winner, ALLIANCE_OF_MANY_WORLDS, null);
    }

    /** A Bowcaster (any card with the Bowcaster keyword, or Chewie's permanent Chewbacca's Bowcaster) hits an opponent's character. */
    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard target = hit.getCardHit();
        if (target == null || !Filters.character.accepts(game, target))
            return;
        PhysicalCard weapon = hit.getHitByCard();
        SwccgBuiltInCardBlueprint permanent = hit.getHitByPermanentWeapon();
        boolean bowcaster;
        String shooter;
        if (permanent != null) {
            bowcaster = permanent.hasKeyword(Keyword.BOWCASTER);
            PhysicalCard firing = hit.getCardFiringWeapon() != null ? hit.getCardFiringWeapon() : weapon;
            shooter = firing == null ? null : firing.getOwner();
        }
        else {
            bowcaster = weapon != null && BOWCASTER_WEAPON.accepts(game, weapon);
            shooter = weapon == null ? null : weapon.getOwner();
        }
        if (bowcaster && shooter != null && !shooter.equals(target.getOwner()))
            give(shooter, BOWCASTER, target.getTitle());
    }

    /** Every opponent's character a card excluded from the battle. */
    private void onExcluded(SwccgGame game, ExcludedFromBattleResult excluded) {
        Collection<PhysicalCard> cards = excluded.getCardsExcluded();
        if (cards == null)
            return;
        for (PhysicalCard card : cards)
            takenOut(game, excluded.getPerformingPlayerId(), card);
    }

    /** {@code player} excluded {@code card}, stopped it from battling or made it move away (or be lost). */
    private void takenOut(SwccgGame game, String player, PhysicalCard card) {
        if (player == null || card == null || card.getOwner() == null || player.equals(card.getOwner())
                || !Filters.character.accepts(game, card))
            return;
        give(player, GO_ABOUT_YOUR_BUSINESS, card.getTitle());
        give(card.getOwner(), GO_ABOUT_HIS_BUSINESS, card.getTitle());
    }

    private void onRetrieved(SwccgGame game, RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        String player = retrieved.getPerformingPlayerId();
        if (source == null || player == null || !player.equals(source.getOwner()) || retrieved.getAmountOfForceRetrieved() <= 0)
            return;
        if (EMPIRES_NEW_ORDER.equals(source.getTitle()))
            give(player, IMPERIAL_PURITY, null);
        else if (DEATH_STAR_PLANS.equals(source.getTitle())) {
            PhysicalCard target = source.getTargetedCard(game.getGameState(), TargetId.UTINNI_EFFECT_TARGET_1);
            if (target != null && player.equals(target.getOwner()) && Filters.Bothan.accepts(game, target))
                give(player, MANY_BOTHANS_DIED, target.getTitle());
        }
    }

    /** Board rows for one player, after one of their characters deployed or moved. */
    private void checkBoard(SwccgGame game, String player) {
        if (player == null || game.getGameState() == null || game.getModifiersQuerying() == null || allGiven(player))
            return;
        List<PhysicalCard> characters = new ArrayList<PhysicalCard>(
                Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character)));
        int snivvians = 0, ithorians = 0, kitonaks = 0, corellians = 0, wookiees = 0, bothans = 0, bothansAtBothawui = 0;
        boolean momawAtAudienceChamber = false, bothawuiOperative = false;
        for (PhysicalCard card : characters) {
            if (Filters.Snivvian.accepts(game, card))
                snivvians++;
            if (Filters.species(Species.ITHORIAN).accepts(game, card))
                ithorians++;
            if (Filters.Kitonak.accepts(game, card))
                kitonaks++;
            if (Filters.Corellian.accepts(game, card))
                corellians++;
            if (Filters.Wookiee.accepts(game, card))
                wookiees++;
            if (Filters.Bothan.accepts(game, card)) {
                bothans++;
                PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
                if (location != null && Filters.Bothawui_site.accepts(game, location))
                    bothansAtBothawui++;
            }
            if (BOTHAWUI_OPERATIVE.accepts(game, card))
                bothawuiOperative = true;
            if (Filters.Momaw_Nadon.accepts(game, card)) {
                PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
                if (location != null && Filters.Audience_Chamber.accepts(game, location))
                    momawAtAudienceChamber = true;
            }
        }
        if (snivvians >= 3)
            give(player, SNAGGLETOOTH, null);
        if (ithorians >= 3)
            give(player, HAMMERHEAD, null);
        // Momaw Nadon is an Ithorian himself: 2 or more other Ithorians means 3 or more in all.
        if (momawAtAudienceChamber && ithorians >= 3)
            give(player, HERD_SHIP, null);
        if (kitonaks >= 3)
            give(player, KITONAK_CHORUS, null);
        if (corellians >= 3)
            give(player, CORELLIAN_BROTHERHOOD, null);
        if (wookiees >= 3)
            give(player, FUZZBALL, null);
        if (bothans >= 3)
            give(player, BOTHAN_SPYNET, null);
        // Your Bothawui Operative anywhere on table (it is a Gran, not a Bothan), and 2 Bothans at sites of Bothawui.
        if (bothawuiOperative && bothansAtBothawui >= 2)
            give(player, BOTHAWUI, String.valueOf(bothansAtBothawui));
        if (!_given.contains(player + "#" + SCUM_AND_VILLAINY) && characters.size() >= 6) {
            int species = alienSpecies(game, characters);
            if (species >= 6)
                give(player, SIX_MILLION_FORMS, String.valueOf(species));
            if (species >= 8)
                give(player, SCUM_AND_VILLAINY, String.valueOf(species));
        }
    }

    /** Distinct species (the species line) among these characters that are aliens. */
    private static int alienSpecies(SwccgGame game, List<PhysicalCard> characters) {
        Set<Species> species = new HashSet<Species>();
        for (PhysicalCard card : characters) {
            if (card.getBlueprint().hasSpeciesAttribute() && card.getBlueprint().getSpecies() != null
                    && Filters.alien.accepts(game, card))
                species.add(card.getBlueprint().getSpecies());
        }
        return species.size();
    }

    /**
     * True when {@code groups} different groups can each be given {@code perGroup} of these characters, every
     * character going to one group at most. A group is a species (from the species line), a profession keyword,
     * scouts, or the moisture farmers.
     */
    static boolean groupsWithMembers(SwccgGame game, List<PhysicalCard> characters, int groups, int perGroup) {
        Map<String, List<Integer>> members = new HashMap<String, List<Integer>>();
        for (int i = 0; i < characters.size(); i++) {
            for (String group : groupsOf(game, characters.get(i)))
                members.computeIfAbsent(group, k -> new ArrayList<Integer>()).add(i);
        }
        List<List<Integer>> candidates = new ArrayList<List<Integer>>();
        for (List<Integer> list : members.values()) {
            if (list.size() >= perGroup)
                candidates.add(list);
        }
        if (candidates.size() < groups)
            return false;
        return chooseGroups(candidates, 0, groups, perGroup, new ArrayList<List<Integer>>(), characters.size());
    }

    /** Tries every choice of {@code needed} more groups from {@code candidates[from..]}; true if one can be filled. */
    private static boolean chooseGroups(List<List<Integer>> candidates, int from, int needed, int perGroup,
                                        List<List<Integer>> chosen, int numCharacters) {
        if (needed == 0)
            return fillable(chosen, perGroup, numCharacters);
        for (int i = from; i <= candidates.size() - needed; i++) {
            chosen.add(candidates.get(i));
            if (chooseGroups(candidates, i + 1, needed - 1, perGroup, chosen, numCharacters))
                return true;
            chosen.remove(chosen.size() - 1);
        }
        return false;
    }

    /** Bipartite matching: each chosen group gets {@code perGroup} slots; every slot must get its own character. */
    private static boolean fillable(List<List<Integer>> chosen, int perGroup, int numCharacters) {
        int[] slotOfCharacter = new int[numCharacters];
        java.util.Arrays.fill(slotOfCharacter, -1);
        int slots = chosen.size() * perGroup;
        for (int slot = 0; slot < slots; slot++) {
            if (!augment(chosen, perGroup, slot, slotOfCharacter, new boolean[numCharacters]))
                return false;
        }
        return true;
    }

    private static boolean augment(List<List<Integer>> chosen, int perGroup, int slot, int[] slotOfCharacter, boolean[] seen) {
        for (int character : chosen.get(slot / perGroup)) {
            if (seen[character])
                continue;
            seen[character] = true;
            if (slotOfCharacter[character] < 0 || augment(chosen, perGroup, slotOfCharacter[character], slotOfCharacter, seen)) {
                slotOfCharacter[character] = slot;
                return true;
            }
        }
        return false;
    }

    /** The groups a character could count for. */
    private static List<String> groupsOf(SwccgGame game, PhysicalCard card) {
        List<String> groups = new ArrayList<String>(3);
        if (card.getBlueprint().hasSpeciesAttribute() && card.getBlueprint().getSpecies() != null)
            groups.add("species:" + card.getBlueprint().getSpecies().name());
        for (int i = 0; i < PROFESSIONS.length; i++) {
            if (PROFESSION_FILTERS[i].accepts(game, card))
                groups.add("keyword:" + PROFESSIONS[i].name());
        }
        if (SCOUT.accepts(game, card))
            groups.add("scout");
        if (MOISTURE_FARMER.accepts(game, card))
            groups.add("moisture-farmer");
        return groups;
    }

    private static boolean character(SwccgGame game, PhysicalCard card) {
        return card != null && card.getOwner() != null && Filters.character.accepts(game, card);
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
