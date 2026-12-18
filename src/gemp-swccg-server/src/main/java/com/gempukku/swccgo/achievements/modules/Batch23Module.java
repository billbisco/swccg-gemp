package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.BullseyedResult;
import com.gempukku.swccgo.logic.timing.results.CancelBattleResult;
import com.gempukku.swccgo.logic.timing.results.CancelCardOnTableResult;
import com.gempukku.swccgo.logic.timing.results.ConcealedResult;
import com.gempukku.swccgo.logic.timing.results.DefeatedResult;
import com.gempukku.swccgo.logic.timing.results.EatenResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.ParasiteAttachedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardInCardPileFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.RelocatedBetweenLocationsResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;
import com.gempukku.swccgo.logic.timing.results.StackedFromHandResult;
import com.gempukku.swccgo.logic.timing.results.StolenResult;

import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Batch 23 (swccg-guild/work#1700): creatures and devices, from
 * achievement-tests/proposals/strategy-and-card-types.md sections 10 and 11. Rows are in catalog-b23.json.
 * Every row is earned at most once per player per game. Each check starts with an instanceof test on the result
 * type and looks only at the cards that result names (no table scans, except one small count when an anti-droid
 * card is deployed).
 */
public final class Batch23Module implements AchievementListener {
    static final String WOMP_RATS = "i-used-to-bullseye-womp-rats";
    static final String NO_CAVE = "this-is-no-cave";
    static final String CAVE_COLLAPSING = "the-cave-is-collapsing";
    static final String SOMETHING_ALIVE = "theres-something-alive-in-here";
    static final String WAMPA_CAVE = "hanging-in-the-wampa-cave";
    static final String POWER_CABLES = "chewing-on-the-power-cables";
    static final String SPAT_HIM_OUT = "something-spat-him-out";
    static final String TAKE_THAT_ONE = "ill-take-that-one";
    static final String WAIT_OUTSIDE = "your-droids-theyll-have-to-wait-outside";
    static final String NO_QUESTIONS = "they-never-even-asked-me-any-questions";
    static final String FEEL_TERRIBLE = "i-feel-terrible";
    static final String DETENTION_BLOCK = "detention-block-aa-23";
    static final String LOBOTS_IMPLANT = "lobots-implant";
    static final String OFF_OUR_SCOPES = "hes-no-longer-on-our-scopes";
    static final String AWFUL_RISK = "im-taking-an-awful-risk-vader";
    static final String ALL_RIGHT = "nothing-im-all-right";
    static final String NEW_HAND = "new-hand";
    static final String FIRE_IN_THE_HOLD = "fire-in-the-hold";
    static final String BACKSEAT_DRIVER = "backseat-driver";
    static final String I_CAN_SEE_THEM = "i-can-see-them";

    private static final String LUKES_T16 = "Luke's T-16 Skyhopper";
    private static final String SPACE_SLUG = "Space Slug";
    private static final String DIANOGA = "Dianoga";
    private static final String FROZEN_DINNER = "Frozen Dinner";
    private static final String MYNOCK = "Mynock";
    private static final String DRAGONSNAKE = "Dragonsnake";
    private static final String CALLER = "Caller";
    private static final String INTERROGATION_ARRAY = "Interrogation Array";
    private static final String AIIII = "Aiiii! Aaa! Agggggggggg!";
    private static final String PRESCOTT = "Corporal Prescott";
    private static final String TORTURE = "Torture";
    private static final String CYBORG_CONSTRUCT = "Cyborg Construct";
    private static final String HOMING_BEACON = "Homing Beacon";
    private static final String LANDING_CLAW = "Landing Claw";
    private static final String BIONIC_HAND = "Bionic Hand";
    private static final String LUKES_BACKPACK = "Luke's Backpack";
    private static final String FIRE_EXTINGUISHER = "Fire Extinguisher";
    private static final String PROGRAM_TRAP = "Program Trap";
    private static final String LATERAL_DAMAGE = "Lateral Damage";
    private static final String ELECTROBINOCULARS = "Electrobinoculars";
    private static final Set<String> ANTI_DROID = Set.of("Droid Detector", "Wuher", "Restraining Bolt", "Dismantle On Sight");
    private static final Filter ANTI_DROID_CARDS = Filters.or(Filters.title("Droid Detector"), Filters.title("Wuher"),
            Filters.title("Restraining Bolt"), Filters.title("Dismantle On Sight"));

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Starfighters just defeated by a Space Slug -> that slug. Relocation to the Belly follows the defeat. */
    private final Map<PhysicalCard, PhysicalCard> _defeatedBySlug = new IdentityHashMap<>();
    /** Cards 'stored' on a Cyborg Construct (stacked there from hand). */
    private final Set<PhysicalCard> _storedOnConstruct = Collections.newSetFromMap(new IdentityHashMap<>());
    /** Lateral Damage on table -> the starship it targets (read when it deploys). */
    private final Map<PhysicalCard, PhysicalCard> _lateralTargets = new IdentityHashMap<>();
    /** Weapons fired in the current battle from a starship carrying its owner's Targeting Computer -> times fired. */
    private final Map<PhysicalCard, Integer> _computerShots = new IdentityHashMap<>();

    public Batch23Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof EatenResult eaten)
            onEaten(game, eaten);
        else if (result instanceof DefeatedResult defeated)
            onDefeated(game, defeated);
        else if (result instanceof BullseyedResult bullseyed)
            onBullseyed(bullseyed);
        else if (result instanceof ParasiteAttachedResult attached)
            onParasiteAttached(game, attached);
        else if (result instanceof StolenResult stolen)
            onStolen(game, stolen);
        else if (result instanceof LostForceResult lost)
            onLostForce(lost);
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(retrieved);
        else if (result instanceof StackedFromHandResult stacked)
            onStacked(stacked);
        else if (result instanceof ConcealedResult concealed)
            onConcealed(game, concealed);
        else if (result instanceof BattleInitiatedResult)
            _computerShots.clear();
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof CancelCardOnTableResult canceled)
            onCanceled(canceled);
        else if (result instanceof CancelBattleResult canceledBattle)
            onBattleCanceled(canceledBattle);
        else if (result instanceof LostCardFromTableResult lost)
            onLostFromTable(game, lost);
        else if (result instanceof PutCardInCardPileFromOffTableResult put)
            onPutInPile(put);
        else if (result instanceof MovedResult moved)
            onMoved(game, result.getPerformingPlayerId(), moved);
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null)
            return;
        String player = card.getOwner();
        String title = card.getTitle();
        // Hanging In The Wampa Cave: the Hoth Immediate Effect (the Virtual cards of that title are other cards).
        if (FROZEN_DINNER.equals(title) && card.getBlueprint().getCardSubtype() == CardSubtype.IMMEDIATE)
            give(player, WAMPA_CAVE, null);
        // Lobot's Implant: a card that was stored on a Cyborg Construct is played from there.
        Zone from = played.getPlayedCardFrom();
        if (_storedOnConstruct.remove(card) && (from == Zone.STACKED || from == Zone.STACKED_FACE_DOWN))
            give(player, LOBOTS_IMPLANT, title);
        // New Hand: the Bionic Hand deploys while its character is still Disarmed (it re-arms them right after).
        if (BIONIC_HAND.equals(title)) {
            PhysicalCard character = played.getAttachedTo();
            if (character != null && player.equals(character.getOwner()) && Filters.disarmed_character.accepts(game, character))
                give(player, NEW_HAND, character.getTitle());
        }
        // Your Droids, They'll Have To Wait Outside: count only when one of the four titles deploys.
        if (ANTI_DROID.contains(title)) {
            int count = Filters.countActive(game, null, Filters.and(Filters.owner(player), ANTI_DROID_CARDS));
            if (count >= 3)
                give(player, WAIT_OUTSIDE, String.valueOf(count));
        }
        // Fire In The Hold: remember which starship each Lateral Damage targets.
        if (LATERAL_DAMAGE.equals(title)) {
            PhysicalCard target = card.getTargetedCard(game.getGameState(), TargetId.UTINNI_EFFECT_TARGET_1);
            if (target != null)
                _lateralTargets.put(card, target);
        }
        // Backseat Driver: a character deployed aboard the Backpack.
        if (card.getBlueprint().getCardCategory() == CardCategory.CHARACTER)
            checkBackpack(card);
    }

    private void onEaten(SwccgGame game, EatenResult eaten) {
        PhysicalCard eater = eaten.getEatenByCard();
        PhysicalCard victim = eaten.getCardEaten();
        if (eater == null || victim == null)
            return;
        String title = eater.getTitle();
        if (SPACE_SLUG.equals(title) && Filters.starfighter.accepts(game, victim) && !eater.getOwner().equals(victim.getOwner())) {
            _defeatedBySlug.remove(victim);
            give(eater.getOwner(), NO_CAVE, victim.getTitle());
            give(victim.getOwner(), CAVE_COLLAPSING, eater.getTitle());
        }
        if (DIANOGA.equals(title) && Filters.character.accepts(game, victim))
            give(eater.getOwner(), SOMETHING_ALIVE, victim.getTitle());
    }

    private void onDefeated(SwccgGame game, DefeatedResult defeated) {
        PhysicalCard victim = defeated.getCardDefeated();
        if (victim == null || defeated.getDefeatedByCards() == null)
            return;
        for (PhysicalCard by : defeated.getDefeatedByCards()) {
            if (by == null)
                continue;
            if (DRAGONSNAKE.equals(by.getTitle()) && Filters.character.accepts(game, victim))
                give(by.getOwner(), SPAT_HIM_OUT, victim.getTitle());
            if (SPACE_SLUG.equals(by.getTitle()) && Filters.starfighter.accepts(game, victim) && !by.getOwner().equals(victim.getOwner()))
                _defeatedBySlug.put(victim, by);
        }
    }

    private void onBullseyed(BullseyedResult bullseyed) {
        PhysicalCard by = bullseyed.getBullseyedByCard();
        PhysicalCard rat = bullseyed.getCardBullseyed();
        if (by != null && rat != null && LUKES_T16.equals(by.getTitle()))
            give(by.getOwner(), WOMP_RATS, rat.getTitle());
    }

    private void onParasiteAttached(SwccgGame game, ParasiteAttachedResult attached) {
        PhysicalCard parasite = attached.getParasite();
        PhysicalCard host = attached.getHost();
        if (parasite != null && host != null && MYNOCK.equals(parasite.getTitle())
                && Filters.starfighter.accepts(game, host) && !parasite.getOwner().equals(host.getOwner()))
            give(parasite.getOwner(), POWER_CABLES, host.getTitle());
    }

    private void onStolen(SwccgGame game, StolenResult stolen) {
        PhysicalCard droid = stolen.getStolenCard();
        String thief = stolen.getPerformingPlayerId();
        if (droid == null || thief == null || !Filters.droid.accepts(game, droid))
            return;
        // Caller: the droid still carries the Restraining Bolt (Caller returns it to hand after the steal) and the
        // thief has a Caller at the droid's site.
        if (Filters.hasAttached(Filters.Restraining_Bolt).accepts(game, droid)
                && Filters.canSpot(game, null, Filters.and(Filters.owner(thief), Filters.title(CALLER), Filters.atSameSite(droid))))
            give(thief, TAKE_THAT_ONE, droid.getTitle());
    }

    private void onLostForce(LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String loser = lost.getPerformingPlayerId();
        if (source == null || loser == null || loser.equals(source.getOwner()))
            return;
        String title = source.getTitle();
        if (INTERROGATION_ARRAY.equals(title) || AIIII.equals(title)) {
            give(source.getOwner(), NO_QUESTIONS, title);
            give(loser, FEEL_TERRIBLE, title);
        }
    }

    private void onRetrieved(RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        String player = retrieved.getPerformingPlayerId();
        if (source != null && player != null && player.equals(source.getOwner())
                && (PRESCOTT.equals(source.getTitle()) || TORTURE.equals(source.getTitle())))
            give(player, DETENTION_BLOCK, source.getTitle());
    }

    private void onStacked(StackedFromHandResult stacked) {
        PhysicalCard on = stacked.getStackedOn();
        if (on != null && stacked.getCard() != null && CYBORG_CONSTRUCT.equals(on.getTitle()))
            _storedOnConstruct.add(stacked.getCard());
    }

    /**
     * Landing Claw: the starfighter is attached to the capital starship and 'concealed', which makes it inactive, so
     * this looks at the blueprints and the attached cards directly rather than through active-card filters.
     */
    private void onConcealed(SwccgGame game, ConcealedResult concealed) {
        PhysicalCard fighter = concealed.getConcealedCard();
        if (fighter == null)
            return;
        PhysicalCard host = fighter.getAttachedTo();
        if (host == null || fighter.getBlueprint().getCardSubtype() != CardSubtype.STARFIGHTER
                || host.getBlueprint().getCardSubtype() != CardSubtype.CAPITAL || fighter.getOwner().equals(host.getOwner()))
            return;
        for (PhysicalCard attached : game.getGameState().getAttachedCards(fighter)) {
            if (LANDING_CLAW.equals(attached.getTitle())) {
                give(fighter.getOwner(), OFF_OUR_SCOPES, host.getTitle());
                return;
            }
        }
    }

    private void onMoved(SwccgGame game, String player, MovedResult moved) {
        if (moved.getMovedCards() == null)
            return;
        // This Is No Cave: a starfighter just defeated by a Space Slug is relocated (to the Belly).
        if (moved instanceof RelocatedBetweenLocationsResult && !_defeatedBySlug.isEmpty()) {
            for (PhysicalCard card : moved.getMovedCards()) {
                PhysicalCard slug = _defeatedBySlug.remove(card);
                if (slug != null) {
                    give(slug.getOwner(), NO_CAVE, card.getTitle());
                    give(card.getOwner(), CAVE_COLLAPSING, slug.getTitle());
                }
            }
        }
        // Backseat Driver: a character moved aboard the Backpack.
        for (PhysicalCard card : moved.getMovedCards()) {
            if (card != null && card.getBlueprint().getCardCategory() == CardCategory.CHARACTER)
                checkBackpack(card);
        }
        // I'm Taking An Awful Risk, Vader: a starship's completed 'react' to a location with the mover's own Homing Beacon.
        PhysicalCard to = moved.getMovedTo();
        if (player == null || to == null || !moved.isReact() || !moved.isMoveComplete())
            return;
        boolean starship = false;
        for (PhysicalCard card : moved.getMovedCards()) {
            if (card != null && player.equals(card.getOwner()) && Filters.starship.accepts(game, card))
                starship = true;
        }
        if (starship && Filters.canSpot(game, null, Filters.and(Filters.owner(player), Filters.title(HOMING_BEACON), Filters.at(to))))
            give(player, AWFUL_RISK, to.getTitle());
    }

    private void checkBackpack(PhysicalCard character) {
        PhysicalCard carrier = character.getAttachedTo();
        if (carrier != null && LUKES_BACKPACK.equals(carrier.getTitle()) && character.getOwner().equals(carrier.getOwner()))
            give(character.getOwner(), BACKSEAT_DRIVER, character.getTitle());
    }

    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        PhysicalCard weapon = fired.getWeaponCardFired();
        if (weapon == null || !game.getGameState().isDuringBattle())
            return;
        PhysicalCard starship = weapon.getAttachedTo();
        if (starship == null || !Filters.starship.accepts(game, starship)
                || !Filters.hasAttached(Filters.and(Filters.Targeting_Computer, Filters.owner(starship.getOwner()))).accepts(game, starship))
            return;
        int shots = _computerShots.merge(weapon, 1, Integer::sum);
        if (shots >= 2)
            give(starship.getOwner(), ALL_RIGHT, weapon.getTitle());
    }

    private void onCanceled(CancelCardOnTableResult canceled) {
        PhysicalCard card = canceled.getCard();
        if (card == null)
            return;
        _lateralTargets.remove(card);
        PhysicalCard source = canceled.getSourceCard();
        if (source != null && PROGRAM_TRAP.equals(card.getTitle()) && FIRE_EXTINGUISHER.equals(source.getTitle()))
            give(source.getOwner(), FIRE_IN_THE_HOLD, PROGRAM_TRAP);
    }

    private void onBattleCanceled(CancelBattleResult canceled) {
        PhysicalCard by = canceled.canceledBy();
        if (by != null && FIRE_EXTINGUISHER.equals(by.getTitle()))
            give(by.getOwner(), FIRE_IN_THE_HOLD, "battle");
    }

    /**
     * Lateral Damage is lost by the Utinni rule when its target stops being a valid target. With the target still on
     * table and a Fire Extinguisher of the target's owner aboard it, that is the Extinguisher's immunity at work.
     */
    private void onLostFromTable(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard card = lost.getCard();
        if (card == null || _lateralTargets.isEmpty())
            return;
        PhysicalCard target = _lateralTargets.remove(card);
        if (target == null || !Filters.onTable.accepts(game, target))
            return;
        String owner = target.getOwner();
        if (Filters.canSpot(game, null, Filters.and(Filters.owner(owner), Filters.title(FIRE_EXTINGUISHER), Filters.aboard(target))))
            give(owner, FIRE_IN_THE_HOLD, LATERAL_DAMAGE);
    }

    private void onPutInPile(PutCardInCardPileFromOffTableResult put) {
        if (put.getAction() == null || put.getAction().getActionSource() == null)
            return;
        PhysicalCard source = put.getAction().getActionSource();
        String player = put.getPerformingPlayerId();
        if (ELECTROBINOCULARS.equals(source.getTitle()) && player != null && player.equals(source.getOwner()))
            give(player, I_CAN_SEE_THEM, put.getCard() == null ? null : put.getCard().getTitle());
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
