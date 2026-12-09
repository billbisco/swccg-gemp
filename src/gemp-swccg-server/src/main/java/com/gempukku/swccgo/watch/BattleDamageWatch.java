package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.achievements.BattleDamageAwards;
import com.gempukku.swccgo.achievements.EarnedAchievement;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SystemQueueAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/** Test-only private game that ends one battle so the dealt-damage awards can fire. */
public final class BattleDamageWatch {
    public static final String SCENARIO_ID = "battle-damage-30";
    public static final String SCENARIO_NAME = "30 battle damage";
    public static final String FORMAT_CODE = "premiere_cc_m";
    public static final String DRIVER_NAME = "WatchDriver";
    public static final float DAMAGE = 30f;
    /** Premiere Tatooine (set 1). */
    private static final String SYSTEM_BLUEPRINT = "1_289";
    /** Premiere Tatooine: Lars' Moisture Farm (set 1). */
    private static final String SITE_BLUEPRINT = "1_132";

    private static final Logger LOG = LogManager.getLogger(BattleDamageWatch.class);

    private BattleDamageWatch() {
    }

    /**
     * Dealt-damage achievement ids for the player who dealt {@code damageDealtToOpponent}.
     * The opponent is the one who owes that damage. Order is the order {@link BattleDamageAwards} returns.
     */
    public static List<String> dealtIds(float damageDealtToOpponent) {
        String dealer = "dealer";
        String opponent = "opponent";
        List<String> ids = new ArrayList<String>();
        for (EarnedAchievement award : BattleDamageAwards.from(dealer, opponent, 0f, damageDealtToOpponent)) {
            if (dealer.equals(award.playerId()))
                ids.add(award.achievementId());
        }
        return ids;
    }

    /** Starts a private game and returns its id. The battle is injected on a daemon thread after a short wait. */
    public static String start(SwccgoServer server, SwccgoFormatLibrary formats, SwccgCardBlueprintLibrary library,
            String human, String checkpoint) {
        SwccgFormat format = formats.getFormat(FORMAT_CODE);
        if (format == null)
            throw new IllegalStateException("Missing format " + FORMAT_CODE);
        SwccgDeck dealerDeck = GuestDecks.deck(PlayNowSide.DARK);
        SwccgDeck opponentDeck = GuestDecks.deck(PlayNowSide.LIGHT);
        SwccgGameParticipant[] participants = new SwccgGameParticipant[] {
                new SwccgGameParticipant(human, dealerDeck),
                new SwccgGameParticipant(DRIVER_NAME, opponentDeck)
        };
        SwccgGameMediator mediator = server.createNewGame(format, null, "Casual", participants,
                false, true, true, false, false, true,
                300, 60, true, false, false, null, true);
        mediator.startGame();
        final String mode = "takeover".equals(checkpoint) ? "takeover" : "watch";
        Thread thread = new Thread(() -> {
            try {
                // 60s. The hall opens the game from the click, but a blocked popup
                // waits on a second click and the game page still has to load.
                for (int i = 0; i < 240 && !mediator.hasLiveClientConnection(human); i++)
                    Thread.sleep(250L);
                if (!mediator.hasLiveClientConnection(human)) {
                    LOG.warn("Watch scenario client did not connect");
                    return;
                }
                mediator.getWriteLock().lock();
                try {
                    if ("takeover".equals(mode))
                        offer(mediator, library, human);
                    else
                        inject(mediator, library, human);
                } finally {
                    mediator.getWriteLock().unlock();
                }
            } catch (Exception ex) {
                LOG.warn("Watch scenario did not deal battle damage", ex);
            }
        }, "watch-scenario");
        thread.setDaemon(true);
        thread.start();
        return mediator.getGameId();
    }

    private static void offer(SwccgGameMediator mediator, SwccgCardBlueprintLibrary library, String human) {
        SwccgGame game = mediator.getGameState().getGame();
        game.getUserFeedback().sendAwaitingDecision(human, new DealDamageDecision(mediator, library, human));
    }

    static void inject(SwccgGameMediator mediator, SwccgCardBlueprintLibrary library, String human) {
        List<String> dealt = dealtIds(DAMAGE);
        if (dealt.isEmpty())
            return;
        SwccgGame game = mediator.getGameState().getGame();
        String opponent = game.getOpponent(human);
        if (opponent == null)
            return;
        PhysicalCard location = locationInPlay(game, library, human);
        GameState state = game.getGameState();
        // beginBattle tells the client to open the battle. endBattle is what closes it.
        // A throw after the battle exists must still close it, or the table stays in battle.
        try {
            state.beginBattle(human, location, false, null, null);
            if (state.getBattleState() != null && !state.getBattleState().isCanceled()) {
                state.getBattleState().setBaseBattleDamage(opponent, DAMAGE);
                state.sendMessage("Battle at " + GameUtils.getCardLink(location) + " ends");
                SystemQueueAction action = new SystemQueueAction();
                action.setPerformingPlayer(human);
                game.getActionsEnvironment().emitEffectResult(
                        new BattleEndedResult(action, location, state.getBattleState()));
            }
            LOG.info("Watch scenario " + human + " deals " + (int) DAMAGE + " (" + dealt + ")");
        } finally {
            state.endBattle();
            // The other seat never answers. Finish now so the human's rows are saved.
            // A cancel has no winner, and the award writer stores nothing then.
            if (!game.isFinished())
                game.playerLost(opponent, GameEndReason.LOSS__CONCEDED);
        }
    }

    private static PhysicalCard locationInPlay(SwccgGame game, SwccgCardBlueprintLibrary library, String owner) {
        GameState state = game.getGameState();
        PhysicalCard system = create(state, library, owner, SYSTEM_BLUEPRINT);
        system.setPartOfSystem(Title.Tatooine);
        putOnTable(game, system);
        PhysicalCard site = create(state, library, owner, SITE_BLUEPRINT);
        site.setPartOfSystem(Title.Tatooine);
        putOnTable(game, site);
        return site;
    }

    private static PhysicalCard create(GameState state, SwccgCardBlueprintLibrary library, String owner, String blueprintId) {
        if (library.getSwccgoCardBlueprint(blueprintId) == null)
            throw new IllegalStateException("Missing blueprint " + blueprintId);
        return state.createPhysicalCard(owner, library, blueprintId);
    }

    private static void putOnTable(SwccgGame game, PhysicalCard card) {
        GameState state = game.getGameState();
        try {
            List<LocationPlacement> places = state.getLocationPlacement(game, card, null, null);
            if (!places.isEmpty()) {
                state.addLocationToTable(game, card, places.get(0));
                return;
            }
        } catch (RuntimeException ex) {
            if (card.getZone() != null)
                throw ex;
        }
        if (card.getZone() == null)
            state.addCardToZone(card, Zone.LOCATIONS, card.getOwner());
    }

    /** The take-over checkpoint. An answer on the normal decision path injects the battle. */
    private static final class DealDamageDecision extends MultipleChoiceAwaitingDecision {
        private final SwccgGameMediator _mediator;
        private final SwccgCardBlueprintLibrary _library;
        private final String _human;

        private DealDamageDecision(SwccgGameMediator mediator, SwccgCardBlueprintLibrary library, String human) {
            super("Deal 30 battle damage?", new String[] {"Deal 30 battle damage"});
            _mediator = mediator;
            _library = library;
            _human = human;
        }

        @Override
        protected void validDecisionMade(int index, String result) {
            inject(_mediator, _library, _human);
        }
    }
}
