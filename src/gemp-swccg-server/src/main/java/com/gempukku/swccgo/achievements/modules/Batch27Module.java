package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierCollectorImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleDestinyDrawsCompleteForBothPlayersResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.DestinyAddedToTotalPowerOrAttritionResult;
import com.gempukku.swccgo.logic.timing.results.DisarmedResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.MovedUsingLandspeedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PurchaseResult;
import com.gempukku.swccgo.logic.timing.results.RelocatedBetweenLocationsResult;
import com.gempukku.swccgo.logic.timing.results.ResetOrModifyCardAttributeResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Batch 27 (swccg-guild/work#1716): rows for the one-card species Bill named, and Powerless (an opponent's total
 * power at a location reduced to 0), from achievement-tests/proposals/pass3-species.md (added 19 Dec 2026). Rows are
 * in catalog-b27.json. Every row is earned at most once per player per game.
 */
public final class Batch27Module implements AchievementListener {
    static final String PLO_KOON = "exceptional-sensory-skills";
    static final String MAS_AMEDDA = "order-in-the-senate";
    static final String WIOSLEA = "bought-lukes-landspeeder";
    static final String REEGESK = "willing-to-steal-anything";
    static final String GRAGRA = "street-corner-market";
    static final String FREON = "two-is-enough";
    static final String BRAINIAC = "hes-the-brains-sweetheart";
    static final String TZIZVVT = "wings-of-jandoon";
    static final String GHOEL = "often-tries-to-lick-passersby";
    static final String SIC_SIX = "avoided-by-pilots";
    static final String MELAS = "curiosity-in-other-aliens";
    static final String WOLF_PACK = "wolf-pack";
    static final String KICKBACK = "kickback";
    static final String MAKURTH = "terrifying-scream";
    static final String POWERLESS = "powerless";

    private static final Set<String> FORFEIT_CUTTERS = Set.of("Sic-Six", "Lobel");

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Brainiacs seen deployed or in a battle (their power is checked after each round of responses). */
    private final List<PhysicalCard> _brainiacs = new ArrayList<>();
    /** Melas cards seen deployed (checked again whenever a card deploys or moves). */
    private final List<PhysicalCard> _melas = new ArrayList<>();
    /** True from a battle's start until its result is determined: Powerless checks the battle location then. */
    private boolean _battlePowerWatch;

    public Batch27Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof LostForceResult lost)
            onLostForce(game, lost);
        else if (result instanceof PurchaseResult purchase)
            give(purchase.getPerformingPlayerId(), WIOSLEA, purchase.getPurchasedCard() == null ? null : purchase.getPurchasedCard().getTitle());
        else if (result instanceof BattleInitiatedResult) {
            _battlePowerWatch = true;
            checkBrainiac(game);
        }
        else if (result instanceof BattleDestinyDrawsCompleteForBothPlayersResult)
            checkBrainiac(game);
        else if (result instanceof BattleResultDeterminedResult) {
            _battlePowerWatch = false;
            checkBrainiac(game);
        }
        else if (result instanceof BattleEndedResult)
            _battlePowerWatch = false;
        else if (result instanceof DestinyAddedToTotalPowerOrAttritionResult added)
            onDestinyAdded(added);
        else if (result instanceof RelocatedBetweenLocationsResult)
            checkMelas(game);
        if (result instanceof MovedResult moved && moved.isMoveComplete())
            onMoved(game, moved);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null)
            return;
        String detail = card == null ? null : card.getTitle();
        switch (factId) {
            case "plo-koon-redraw" -> give(playerId, PLO_KOON, detail);
            case "reegesk-take" -> give(playerId, REEGESK, detail);
            case "gragra" -> {
                if (card != null && !playerId.equals(card.getOwner()))
                    give(playerId, GRAGRA, detail);
            }
            case "ghoel" -> {
                // Only an opponent's character counts.
                if (card != null && !playerId.equals(card.getOwner()))
                    give(playerId, GHOEL, detail);
            }
            case "advosze-kickback" -> give(playerId, KICKBACK, detail);
            case "sale-completed" -> onSale(game, playerId, card);
            default -> {
            }
        }
    }

    @Override
    public void onResponsesFinished(SwccgGame game, Collection<? extends EffectResult> results) {
        if (!_brainiacs.isEmpty())
            checkTrackedBrainiacs(game);
        if (bothHavePowerless(game))
            return;
        GameState gameState = game.getGameState();
        BattleState battleState = gameState.getBattleState();
        if (_battlePowerWatch && battleState != null && battleState.getBattleLocation() != null) {
            // During a battle (until its result is determined): only the battle location.
            checkPowerless(game, battleState.getBattleLocation(), true);
            return;
        }
        if (gameState.isDuringBattle())
            return;
        boolean changed = false;
        for (EffectResult result : results) {
            if (result instanceof PlayCardResult || result instanceof DisarmedResult || result instanceof ResetOrModifyCardAttributeResult
                    || (result instanceof MovedResult moved && moved.isMoveComplete())) {
                changed = true;
                break;
            }
        }
        if (!changed)
            return;
        // Outside battles: every location where a player has a character, vehicle or starship present.
        Set<PhysicalCard> locations = new LinkedHashSet<>();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        for (PhysicalCard card : gameState.getCardsInPlay()) {
            if (isPowerBearing(card)) {
                PhysicalCard location = modifiersQuerying.getLocationThatCardIsPresentAt(gameState, card);
                if (location != null)
                    locations.add(location);
            }
        }
        for (PhysicalCard location : locations) {
            checkPowerless(game, location, false);
            if (bothHavePowerless(game))
                return;
        }
    }

    // ---- Deploys and moves ---------------------------------------------------------------------------------------

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null)
            return;
        if ("Melas".equals(card.getTitle()) && !_melas.contains(card))
            _melas.add(card);
        if ("Brainiac".equals(card.getTitle()) && !_brainiacs.contains(card))
            _brainiacs.add(card);
        if (played.isDeployed() && "Freon Drevan".equals(card.getTitle()))
            onFreonDrevanDeployed(game, card);
        if (played.isDeployed())
            checkForfeitCut(game, card);
        if (!_melas.isEmpty())
            checkMelas(game);
        if (Filters.species(Species.SHISTAVANEN).accepts(game, card) && !has(card.getOwner(), WOLF_PACK)) {
            int count = Filters.countActive(game, null, Filters.and(Filters.owner(card.getOwner()), Filters.character, Filters.species(Species.SHISTAVANEN)));
            if (count >= 3)
                give(card.getOwner(), WOLF_PACK, String.valueOf(count));
        }
    }

    private void onMoved(SwccgGame game, MovedResult moved) {
        if (!_melas.isEmpty())
            checkMelas(game);
        for (PhysicalCard card : moved.getMovedCards())
            checkForfeitCut(game, card);
        // Wings Of Jandoon (Bill 21 Dec 2026: any 'flight'): Tzizvvt finishes a landspeed move in its owner's deploy
        // phase (Tzizvvt may move only then).
        if (moved instanceof MovedUsingLandspeedResult landspeed && game.getGameState().getCurrentPhase() == Phase.DEPLOY) {
            for (PhysicalCard card : landspeed.getMovedCards()) {
                if (Filters.Tzizvvt.accepts(game, card) && card.getOwner() != null
                        && card.getOwner().equals(game.getGameState().getCurrentPlayerId()))
                    give(card.getOwner(), TZIZVVT, landspeed.getMovedTo() == null ? null : landspeed.getMovedTo().getTitle());
            }
        }
    }

    /** Two Is Enough (Bill 21 Dec 2026): the player deploys their Freon Drevan to a site. */
    private void onFreonDrevanDeployed(SwccgGame game, PhysicalCard freon) {
        if (freon.getOwner() == null || has(freon.getOwner(), FREON))
            return;
        PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), freon);
        if (location != null && Filters.site.accepts(game, location))
            give(freon.getOwner(), FREON, location.getTitle());
    }

    /** Melas present at a location with 3 or more of his owner's other aliens. */
    private void checkMelas(SwccgGame game) {
        for (PhysicalCard melas : _melas) {
            String owner = melas.getOwner();
            if (has(owner, MELAS) || !melas.getZone().isInPlay())
                continue;
            if (game.getModifiersQuerying().getLocationThatCardIsPresentAt(game.getGameState(), melas) == null)
                continue;
            int others = Filters.countActive(game, null, Filters.and(Filters.owner(owner), Filters.alien, Filters.other(melas), Filters.present(melas)));
            if (others >= 3)
                give(owner, MELAS, String.valueOf(others));
        }
    }

    // ---- Card abilities --------------------------------------------------------------------------------------------

    /** Mas Amedda's own 2-Force loss, while he is with Valorum. */
    private void onLostForce(SwccgGame game, LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        if (source == null || source.getOwner() == null || !Filters.Mas_Amedda.accepts(game, source))
            return;
        String owner = source.getOwner();
        if (owner.equals(lost.getPerformingPlayerId()) || lost.getAmountOfForceLost() < 2)
            return;
        if (Filters.with(source, Filters.Valorum).accepts(game, source))
            give(owner, MAS_AMEDDA, String.valueOf(lost.getAmountOfForceLost()));
    }

    /** Spaceport Speeders' 'sale' of a card at the same site as the seller's Wioslea. */
    private void onSale(SwccgGame game, String playerId, PhysicalCard sold) {
        if (sold == null || has(playerId, WIOSLEA))
            return;
        GameState gameState = game.getGameState();
        PhysicalCard site = game.getModifiersQuerying().getLocationHere(gameState, sold);
        if (site == null || !Filters.site.accepts(game, site))
            return;
        if (Filters.canSpot(game, null, Filters.and(Filters.Wioslea, Filters.owner(playerId), Filters.at(site))))
            give(playerId, WIOSLEA, sold.getTitle());
    }

    /** Makurth's 'scream': a destiny added to its owner's total power. */
    private void onDestinyAdded(DestinyAddedToTotalPowerOrAttritionResult added) {
        PhysicalCard source = added.getSourceCard();
        if (added.isAddedToTotalPower() && source != null && "Makurth".equals(source.getTitle()) && source.getOwner() != null)
            give(source.getOwner(), MAKURTH, String.valueOf((int) added.getDestiny()));
    }

    /**
     * Avoided By Pilots (Bill 21 Dec 2026: no forfeit needed): a Sic-Six or Lobel's "-2 to forfeit of each opponent's
     * pilot at same site" is lowering an opponent's pilot's forfeit. Checked when a Sic-Six, a Lobel or a pilot
     * character deploys or finishes a move; the pilot's forfeit modifiers must include one from the player's card.
     */
    private void checkForfeitCut(SwccgGame game, PhysicalCard card) {
        if (card == null || card.getOwner() == null || card.getBlueprint().getCardCategory() != CardCategory.CHARACTER)
            return;
        boolean isCutter = FORFEIT_CUTTERS.contains(card.getTitle());
        if (!isCutter && !Filters.pilot.accepts(game, card))
            return;
        if (isCutter) {
            String player = card.getOwner();
            if (has(player, SIC_SIX))
                return;
            for (PhysicalCard pilot : Filters.filterActive(game, null,
                    Filters.and(Filters.owner(game.getOpponent(player)), Filters.pilot, Filters.atSameSite(card)))) {
                if (cutsForfeit(game, card, pilot)) {
                    give(player, SIC_SIX, pilot.getTitle());
                    return;
                }
            }
            return;
        }
        String player = game.getOpponent(card.getOwner());
        if (player == null || has(player, SIC_SIX))
            return;
        PhysicalCard site = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        if (site == null || !Filters.site.accepts(game, site))
            return;
        for (PhysicalCard cutter : Filters.filterActive(game, null, Filters.and(Filters.owner(player), Filters.character, Filters.at(site)))) {
            if (FORFEIT_CUTTERS.contains(cutter.getTitle()) && cutsForfeit(game, cutter, card)) {
                give(player, SIC_SIX, card.getTitle());
                return;
            }
        }
    }

    /** One of the pilot's forfeit modifiers is a reduction from {@code cutter}. */
    private static boolean cutsForfeit(SwccgGame game, PhysicalCard cutter, PhysicalCard pilot) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        ModifierCollectorImpl collector = new ModifierCollectorImpl();
        modifiersQuerying.getForfeit(gameState, pilot, collector);
        for (Modifier modifier : collector.getCurrentModifiers()) {
            PhysicalCard source = modifier.getSource(gameState);
            if (modifier.getModifierType() == ModifierType.FORFEIT_VALUE && source != null
                    && source.getCardId() == cutter.getCardId() && modifier.getForfeitModifier(gameState, modifiersQuerying, pilot) < 0)
                return true;
        }
        return false;
    }

    // ---- Battles ---------------------------------------------------------------------------------------------------

    /** A Brainiac taking part in a battle: tracked from now on, and its power checked. */
    private void checkBrainiac(SwccgGame game) {
        BattleState battleState = game.getGameState().getBattleState();
        if (battleState == null)
            return;
        for (PhysicalCard card : battleState.getAllCardsParticipating()) {
            if ("Brainiac".equals(card.getTitle())) {
                if (!_brainiacs.contains(card))
                    _brainiacs.add(card);
                checkBrainiacPower(game, card);
            }
        }
    }

    /**
     * He's The Brains, Sweetheart (Bill 21 Dec 2026: battle not needed): a tracked Brainiac on table at power 4 or
     * more. Brainiac's power follows hand sizes and icons in play, so it is read after each round of responses.
     */
    private void checkTrackedBrainiacs(SwccgGame game) {
        for (PhysicalCard card : _brainiacs) {
            if (card.getZone() != null && card.getZone().isInPlay())
                checkBrainiacPower(game, card);
        }
    }

    private void checkBrainiacPower(SwccgGame game, PhysicalCard card) {
        if (card.getOwner() == null || has(card.getOwner(), BRAINIAC))
            return;
        float power = game.getModifiersQuerying().getPower(game.getGameState(), card);
        if (power >= 4)
            give(card.getOwner(), BRAINIAC, String.valueOf((int) power));
    }

    // ---- Powerless ---------------------------------------------------------------------------------------------------

    private static boolean isPowerBearing(PhysicalCard card) {
        CardCategory category = card.getBlueprint().getCardCategory();
        return category == CardCategory.CHARACTER || category == CardCategory.VEHICLE || category == CardCategory.STARSHIP;
    }

    private boolean bothHavePowerless(SwccgGame game) {
        return has(game.getDarkPlayer(), POWERLESS) && has(game.getLightPlayer(), POWERLESS);
    }

    /**
     * For each player P without Powerless: the opponent O has a card present at the location (taking part, in a battle)
     * with printed power above 0, O's total power there is 0, and at least one modifier that lowered it comes from P's
     * card.
     */
    private void checkPowerless(SwccgGame game, PhysicalCard location, boolean inBattle) {
        for (String player : List.of(game.getDarkPlayer(), game.getLightPlayer())) {
            if (!has(player, POWERLESS) && isPowerless(game, location, player, game.getOpponent(player), inBattle))
                give(player, POWERLESS, location.getTitle());
        }
    }

    private static boolean isPowerless(SwccgGame game, PhysicalCard location, String player, String opponent, boolean inBattle) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        BattleState battleState = gameState.getBattleState();
        List<PhysicalCard> theirs = new ArrayList<>();
        boolean printedPower = false;
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.owner(opponent), Filters.present(location)))) {
            if (!isPowerBearing(card) || (inBattle && (battleState == null || !battleState.isCardParticipatingInBattle(card))))
                continue;
            theirs.add(card);
            Float printed = card.getBlueprint().hasPowerAttribute() ? card.getBlueprint().getPower() : null;
            if (printed != null && printed > 0)
                printedPower = true;
        }
        if (!printedPower)
            return false;
        if (modifiersQuerying.getTotalPowerAtLocation(gameState, location, opponent, inBattle, false) > 0)
            return false;
        // Which modifiers pulled it down: the player's card must be behind at least one.
        for (PhysicalCard card : theirs) {
            ModifierCollectorImpl collector = new ModifierCollectorImpl();
            modifiersQuerying.getPower(gameState, card, collector);
            for (Modifier modifier : collector.getCurrentModifiers()) {
                ModifierType type = modifier.getModifierType();
                boolean lowers = type == ModifierType.UNMODIFIABLE_POWER
                        || (type == ModifierType.POWER && modifier.getPowerModifier(gameState, modifiersQuerying, card) < 0);
                if (lowers && isOwnedBy(modifier.getSource(gameState), player))
                    return true;
            }
        }
        for (Modifier modifier : modifiersQuerying.getModifiersAffectingCard(gameState, ModifierType.TOTAL_POWER_AT_LOCATION, location)) {
            if (modifier.getTotalPowerModifier(opponent, gameState, modifiersQuerying, location) < 0 && isOwnedBy(modifier.getSource(gameState), player))
                return true;
        }
        return false;
    }

    private static boolean isOwnedBy(PhysicalCard source, String player) {
        return source != null && player.equals(source.getOwner());
    }

    private boolean has(String player, String achievementId) {
        return _given.contains(player + "\0" + achievementId);
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
