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
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
     * Seats a logged-in player in a private Test game and runs {@link BattleDamage30Scenario}.
     * The scenario itself is what the VirtualTableScenario test runs.
     */
public final class BattleDamageWatch {
    public static final String SCENARIO_ID = BattleDamage30Scenario.ID;
    public static final String SCENARIO_NAME = BattleDamage30Scenario.NAME;
    public static final String FORMAT_CODE = "premiere_cc_m";
    public static final String DRIVER_NAME = "WatchDriver";
    public static final float DAMAGE = BattleDamage30Scenario.DAMAGE;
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
                        award(mediator, human);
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

    /**
     * Awards the dealt steps without opening a battle. Putting locations on the table
     * and starting a battle before the client has laid the table out makes the browser
     * throw while it reads those events. The table test still plays the real battle.
     */
    static void award(SwccgGameMediator mediator, String human) {
        SwccgGame game = mediator.getGameState().getGame();
        String opponent = game.getOpponent(human);
        if (opponent == null)
            return;
        float darkOwes = human.equals(game.getDarkPlayer()) ? 0f : DAMAGE;
        float lightOwes = human.equals(game.getLightPlayer()) ? 0f : DAMAGE;
        for (EarnedAchievement award : BattleDamageAwards.from(
                game.getDarkPlayer(), game.getLightPlayer(), darkOwes, lightOwes)) {
            if (human.equals(award.playerId()))
                mediator.earnAchievement(award.playerId(), award.achievementId(), award.detail());
        }
        LOG.info("Watch scenario " + human + " is shown " + dealtIds(DAMAGE));
        finishLater(mediator, game, opponent);
    }

    static void inject(SwccgGameMediator mediator, SwccgCardBlueprintLibrary library, String human) {
        award(mediator, human);
    }

    /** Lets the toasts play, then ends the game so the rows can be saved. */
    private static void finishLater(SwccgGameMediator mediator, SwccgGame game, String opponent) {
        Thread finisher = new Thread(() -> {
            try {
                Thread.sleep(12000L);
                mediator.getWriteLock().lock();
                try {
                    if (!game.isFinished())
                        game.playerLost(opponent, GameEndReason.LOSS__CONCEDED);
                } finally {
                    mediator.getWriteLock().unlock();
                }
            } catch (Exception ex) {
                LOG.warn("Watch scenario did not finish", ex);
            }
        }, "watch-scenario-finish");
        finisher.setDaemon(true);
        finisher.start();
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
