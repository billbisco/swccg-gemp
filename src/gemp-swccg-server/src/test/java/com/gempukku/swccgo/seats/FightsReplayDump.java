package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.ai.HeadlessReplayWriter;
import com.gempukku.swccgo.common.DestinyType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.DuelState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.LightsaberCombatState;
import com.gempukku.swccgo.logic.actions.InitiateAttackNonCreatureAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.DuelDirections;
import com.gempukku.swccgo.logic.effects.DuelEffect;
import com.gempukku.swccgo.logic.effects.LightsaberCombatDirections;
import com.gempukku.swccgo.logic.effects.LightsaberCombatEffect;
import com.gempukku.swccgo.logic.evaluators.ConstantEvaluator;
import com.gempukku.swccgo.logic.evaluators.Evaluator;
import com.gempukku.swccgo.logic.timing.Action;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * Real attacks, duels, lightsaber combats and sabacc hands as replay files for the game page, which bots rarely get to
 * (swccg-guild/work#1458, #25): each for two players, and all but the attack once more between two of three.
 * Not a test: run main.
 * <pre>FightsReplayDump outDir</pre>
 */
public final class FightsReplayDump {
    private static final List<String> TWO = Arrays.asList(VirtualTableScenario.LS, VirtualTableScenario.DS);

    private FightsReplayDump() {
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        attack(out);
        duel(out);
        lightsaberCombat(out);
        sabacc(out);
        threePlayers(out);
    }

    private static VirtualTableScenario table(Map<String, String> light, Map<String, String> dark) {
        VirtualTableScenario scn = new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    /** Passes until this player may act in this phase of their own turn. */
    private static void passTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 400; i++) {
            String deciding = TWO.stream().filter(who -> scn.userFeedback().getAwaitingDecision(who) != null).findFirst().orElseThrow();
            AwaitingDecision decision = scn.userFeedback().getAwaitingDecision(deciding);
            if (deciding.equals(player) && player.equals(scn.gameState().getCurrentPlayerId()) && scn.gameState().getCurrentPhase() == phase
                    && decision.getText().startsWith("Choose " + phase.getHumanReadable() + " action"))
                return;
            scn.PlayerDecided(deciding, ForcedAnswers.answers(decision).get(0));
        }
        throw new IllegalStateException("No " + phase + " of " + player);
    }

    private static void attack(Path out) throws Exception {
        VirtualTableScenario scn = table(Map.of("luke", "1_19", "saber", "3_71"), Map.of("wampa", "3_93", "cave", "3_150"));
        PhysicalCardImpl luke = scn.GetLSCard("luke"), wampa = scn.GetDSCard("wampa");
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveCardsToLocation(scn.GetDSCard("cave"), luke, wampa);
        scn.AttachCardsTo(luke, scn.GetLSCard("saber"));
        passTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        play(out, "attack", scn, VirtualTableScenario.DS, new InitiateAttackNonCreatureAction(wampa), state -> state.getAttackState() != null);
    }

    private static void duel(Path out) throws Exception {
        VirtualTableScenario scn = table(Map.of("luke", "1_19", "han", "1_11"), Map.of("vader", "1_168", "trooper", "1_194"));
        PhysicalCardImpl site = scn.GetDSStartingLocation(), luke = scn.GetLSCard("luke"), vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, luke, scn.GetLSCard("han"), vader, scn.GetDSCard("trooper"));
        passTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        play(out, "duel", scn, VirtualTableScenario.DS, duelAction(site, VirtualTableScenario.DS, vader, luke), state -> state.getDuelState() != null);
    }

    private static void lightsaberCombat(Path out) throws Exception {
        VirtualTableScenario scn = table(Map.of("obi", "1_21"), Map.of("vader", "1_168"));
        PhysicalCardImpl site = scn.GetDSStartingLocation(), obi = scn.GetLSCard("obi"), vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, obi, vader);
        passTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        play(out, "lightsaber", scn, VirtualTableScenario.DS, combatAction(site, VirtualTableScenario.DS, vader, obi), state -> state.getLightsaberCombatState() != null);
    }

    /** Dune Sea Sabacc, played from hand. */
    private static void sabacc(Path out) throws Exception {
        VirtualTableScenario scn = table(Map.of("rkik", "6_36", "sabacc", "6_65"), Map.of("aqualish", "1_194"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rkik"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sabacc"));
        HeadlessReplayWriter writer = SeatsReplayDump.record(scn.game(), TWO);
        passTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("sabacc"));
        scn.LSChooseCard(scn.GetLSCard("rkik"));
        finish("sabacc", scn.game(), player -> scn.userFeedback().getAwaitingDecision(player), TWO, scn::PlayerDecided, state -> state.getSabaccState() != null);
        SeatsReplayDump.save(writer, out, "sabacc");
    }

    private static void play(Path out, String name, VirtualTableScenario scn, String player, Action action, Predicate<GameState> fighting) throws Exception {
        HeadlessReplayWriter writer = SeatsReplayDump.record(scn.game(), TWO);
        scn.carryOutEffectInPhaseActionByPlayer(player, action);
        finish(name, scn.game(), who -> scn.userFeedback().getAwaitingDecision(who), TWO, scn::PlayerDecided, fighting);
        SeatsReplayDump.save(writer, out, name);
    }

    /** p1 fights p2 and then p3 while the third has a character at the same site. */
    private static void threePlayers(Path out) throws Exception {
        String dark = "1_168,1_194,1_194,1_194,1_288,1_289,1_290,1_267,1_267,1_267,1_267,1_234,1_234,1_234,1_234,2_155,2_155,2_155,1_301,1_301,1_306,1_287,1_227,1_227,1_248|";
        String light = "1_21,1_11,1_19,1_132,1_133,1_134,1_139,1_139,1_71,1_71,1_71,1_109,1_109,1_109,1_109,1_140,1_140,1_140,1_140,1_143,1_157,2_73,2_73,1_38,1_54|";
        SeatsTable table = new SeatsTable(SeatPlan.Mode.FREE_FOR_ALL_3, Arrays.asList(dark, light, light), "open", Side.DARK, Side.LIGHT, Side.LIGHT);
        table.state().setRandomSeed(3);
        List<String> receivers = Arrays.asList("p1", "p2", "p3", "watcher");
        HeadlessReplayWriter writer = SeatsReplayDump.record(table.game, receivers);
        table.game.startGame();
        table.playTo("p1", Phase.DEPLOY);
        PhysicalCard site = table.site();
        PhysicalCard vader = place(table, "p1", "1_168", site), obi = place(table, "p2", "1_21", site), luke = place(table, "p3", "1_19", site);
        place(table, "p1", "1_194", site);
        place(table, "p2", "1_11", site);
        table.playTo("p1", Phase.MOVE);
        act(table, "three-lightsaber", combatAction(site, "p1", vader, obi), state -> state.getLightsaberCombatState() != null);
        table.playTo("p1", Phase.MOVE);
        act(table, "three-duel", duelAction(site, "p1", vader, luke), state -> state.getDuelState() != null);
        SeatsReplayDump.save(writer, out, "three");
    }

    private static PhysicalCard place(SeatsTable table, String player, String blueprintId, PhysicalCard site) {
        for (Zone zone : new Zone[]{Zone.RESERVE_DECK, Zone.HAND, Zone.FORCE_PILE, Zone.USED_PILE}) {
            for (PhysicalCard card : table.state().getCardPile(player, zone)) {
                if (card.getBlueprintId(true).equals(blueprintId)) {
                    table.state().removeCardsFromZone(Collections.singleton(card));
                    table.state().playCardToLocation(card, site, player);
                    return card;
                }
            }
        }
        throw new IllegalStateException(player + " has no " + blueprintId);
    }

    private static void act(SeatsTable table, String name, Action action, Predicate<GameState> fighting) throws Exception {
        String player = action.getPerformingPlayer();
        CardActionSelectionDecision decision = (CardActionSelectionDecision) table.feedback.getAwaitingDecision(player);
        String[] ids = decision.getDecisionParameters().get("actionId");
        decision.addAction(action);
        table.answers(player, String.valueOf(ids == null ? 0 : ids.length));
        finish(name, table.game, table.feedback::getAwaitingDecision, table.plan.getPlayers(), (who, answer) -> {
            try {
                table.answers(who, answer);
            } catch (com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException e) {
                throw new IllegalStateException(e);
            }
        }, fighting);
    }

    /** Answers in the simplest way until the fight has been and is over. */
    private static void finish(String name, SwccgGame game, java.util.function.Function<String, AwaitingDecision> decisions, List<String> players, BiConsumer<String, String> answer, Predicate<GameState> fighting) {
        boolean fought = false;
        for (int i = 0; i < 400; i++) {
            boolean now = fighting.test(game.getGameState());
            fought |= now;
            if (fought && !now) {
                System.out.println(name + ": over after " + i + " decisions");
                return;
            }
            String deciding = players.stream().filter(player -> decisions.apply(player) != null).findFirst().orElseThrow();
            AwaitingDecision decision = decisions.apply(deciding);
            String text = String.valueOf(decision.getText());
            List<String> answers = ForcedAnswers.answers(decision);
            // One more sabacc card than needed shows the hand growing
            answer.accept(deciding, text.contains("another sabacc card") ? (i < 12 ? "0" : "1") : answers.get(0));
        }
        throw new IllegalStateException(name + (fought ? " did not end" : " did not start"));
    }

    private static TopLevelGameTextAction duelAction(PhysicalCard site, String player, PhysicalCard dark, PhysicalCard light) {
        TopLevelGameTextAction action = new TopLevelGameTextAction(site, player, site.getCardId());
        action.setText("Initiate duel");
        action.appendEffect(new DuelEffect(action, dark, light, new DuelDirections() {
            @Override
            public boolean isEpicDuel() {
                return false;
            }

            @Override
            public boolean isCrossOverToDarkSideAttempt() {
                return false;
            }

            @Override
            public Evaluator getBaseDuelTotal(String playerId, DuelState duelState) {
                return new ConstantEvaluator(playerId.equals(player) ? 6 : 4);
            }

            @Override
            public int getBaseNumDuelDestinyDraws(String playerId, DuelState duelState) {
                return 2;
            }

            @Override
            public void performDuelDirections(Action duel, SwccgGame game, DuelState duelState) {
                for (String fighter : new String[]{dark.getOwner(), light.getOwner()})
                    duel.appendEffect(new DrawDestinyEffect(duel, fighter, 2, DestinyType.DUEL_DESTINY) {
                        @Override
                        protected void destinyDraws(SwccgGame game, List<PhysicalCard> cards, List<Float> values, Float total) {
                            if (total != null)
                                duelState.increaseTotalDuelDestinyFromDraws(fighter, total, cards.size());
                        }
                    });
            }

            @Override
            public void performDuelResults(Action duel, SwccgGame game, DuelState duelState) {
            }
        }));
        return action;
    }

    private static TopLevelGameTextAction combatAction(PhysicalCard site, String player, PhysicalCard dark, PhysicalCard light) {
        TopLevelGameTextAction action = new TopLevelGameTextAction(site, player, site.getCardId());
        action.setText("Initiate lightsaber combat");
        action.appendEffect(new LightsaberCombatEffect(action, dark, light, new LightsaberCombatDirections() {
            @Override
            public Evaluator getBaseLightsaberCombatTotal(String playerId, LightsaberCombatState combat) {
                return new ConstantEvaluator(0);
            }

            @Override
            public int getBaseNumLightsaberCombatDestinyDraws(String playerId, LightsaberCombatState combat) {
                return 2;
            }

            @Override
            public void performLightsaberCombatDirections(Action fight, SwccgGame game, LightsaberCombatState combat) {
                for (String fighter : new String[]{dark.getOwner(), light.getOwner()})
                    fight.appendEffect(new DrawDestinyEffect(fight, fighter, 2, DestinyType.LIGHTSABER_COMBAT_DESTINY) {
                        @Override
                        protected void destinyDraws(SwccgGame game, List<PhysicalCard> cards, List<Float> values, Float total) {
                            if (total != null)
                                combat.increaseTotalLightsaberCombatDestinyFromDraws(fighter, total, cards.size());
                        }
                    });
            }

            @Override
            public void performLightsaberCombatResults(Action fight, SwccgGame game, LightsaberCombatState combat) {
            }
        }));
        return action;
    }
}
