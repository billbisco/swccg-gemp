package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.IonizationType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.ClientTable;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.framework.WholeGame;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.SuspendsCardModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static com.gempukku.swccgo.framework.VirtualTableScenario.LS;
import static org.junit.jupiter.api.Assertions.*;

/**
 * After an undo the game is the one in which the step was never taken: everything it holds in memory, what the inspector
 * says about every card to every player, and what each player's page has on the table. It also goes on as that game does.
 */
public class UndoInBattleTests {
    /** One game, with the pages of both players and of somebody watching, each played from the first event on. */
    private static final class Table {
        final VirtualTableScenario scn;
        final CardInfoRecordingAccess infos;
        final Map<String, GameCommunicationChannel> channels = new LinkedHashMap<>();
        final Map<String, ClientTable> pages = new LinkedHashMap<>();

        Table() throws Exception {
            scn = new VirtualTableScenario(
                    new HashMap<>() {{
                        put("luke", "1_19");
                        put("chewie", "1_4");
                        put("blaster", "1_152");
                        put("failed", "3_53"); // You Have Failed Me For The Last Time: its leader is lost at the end of the battle
                        put("ready", "1_64"); // Sai'torr Kal Fas: that warrior is power +1
                    }},
                    new HashMap<>() {{
                        put("vader", "1_168");
                        put("saber", "1_324");
                        put("trooper", "1_180"); // Imperial Pilot
                        put("tarkin", "1_179");
                        put("bubo", "6_138"); // a creature
                    }},
                    20, 20,
                    StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                    StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                    StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("chewie"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            scn.MoveCardsToLSHand(scn.GetLSCard("ready"));
            scn.LSActivateForceCheat(6);
            scn.DSActivateForceCheat(6);
            infos = new CardInfoRecordingAccess((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) scn.game(), List.of(LS, VirtualTableScenario.DS));
            for (String viewer : List.of(LS, VirtualTableScenario.DS, "somebody watching")) {
                channels.put(viewer, infos.channelFor(viewer));
                pages.put(viewer, new ClientTable());
                scn.game().addGameStateListener(viewer, channels.get(viewer));
            }
            scn.SkipToLSTurn(Phase.DEPLOY);
            // The blaster hits; the battle destinies after it
            scn.PrepareLSDestiny(5);
            scn.PrepareLSDestiny(6);
            scn.PrepareDSDestiny(2);
            scn.game().carryOutPendingActionsUntilDecisionNeeded(); // the pages hear of the cards put there
        }

        void deployEffect() {
            scn.LSPlayCard(scn.GetLSCard("ready"), "Deploy on warrior");
            scn.LSChooseCard(scn.GetLSCard("luke"));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("ready")));
            assertEquals(4, scn.GetPower(scn.GetLSCard("luke")));
        }

        void battle() {
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
            scn.PassAllResponses();
            assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        }

        void fire() {
            scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
            scn.LSChooseCard(scn.GetDSCard("trooper"));
            scn.PassAllResponses();
            assertTrue(scn.GetDSCard("trooper").isHit());
            assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        }

        void attack() {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToDSHand(scn.GetDSCard("saber"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("bubo"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSUseCardAction(site, "Initiate attack");
            for (int i = 0; i < 10 && !scn.LSDecisionAvailable("Choose weapons segment action"); i++)
                scn.PlayerPass(scn.GetDecidingPlayer());
            assertTrue(scn.LSDecisionAvailable("Choose weapons segment action"));
        }

        /** Both pass, the battle destinies are drawn, everything is paid for, and the next question is one of the phase. */
        void finishBattle() {
            for (int i = 0; i < 120 && (scn.gameState().getBattleState() != null || scn.gameState().getAttackState() != null); i++) {
                String player = scn.GetDecidingPlayer();
                var decision = scn.GetAwaitingDecision(player);
                var parameters = decision.getDecisionParameters();
                String answer = "";
                if (parameters.containsKey("results"))
                    answer = "0"; // draws destiny
                else if (parameters.containsKey("min") && !parameters.get("min")[0].equals("0"))
                    answer = String.join(",", List.of(parameters.get("cardId")).subList(0, Integer.parseInt(parameters.get("min")[0])));
                else if (parameters.containsKey("noPass") && parameters.get("noPass")[0].equals("true"))
                    answer = "0";
                scn.PlayerDecided(player, answer);
            }
            assertNull(scn.gameState().getBattleState());
            assertNull(scn.gameState().getAttackState());
            scn.PassAllResponses();
        }

        /** The way the players do it: one asks, chooses the step from the list, and the other agrees. */
        void undo(String step) {
            String asks = scn.GetDecidingPlayer(), agrees = asks.equals(LS) ? VirtualTableScenario.DS : LS;
            scn.PlayerDecided(asks, "revert");
            String[] steps = scn.GetAwaitingDecision(asks).getDecisionParameters().get("results");
            int chosen = -1;
            for (int i = 0; i < steps.length; i++)
                if (steps[i].contains(step))
                    chosen = i;
            assertTrue(chosen >= 0, step + " is not one of " + List.of(steps));
            scn.PlayerDecided(asks, String.valueOf(chosen));
            scn.ChooseOption(agrees, "Yes");
            scn.ResetGameState();
        }

        /** Everything that can be compared, by what it is about. */
        TreeMap<String, String> everything() {
            TreeMap<String, String> all = new TreeMap<>();
            WholeGame.of(scn.game()).forEach((path, value) -> all.put("memory " + path, value));
            for (String viewer : channels.keySet()) {
                for (PhysicalCard card : scn.gameState().getAllPermanentCards())
                    all.put("details for " + viewer + " " + card.getPermanentCardId(), infos.live(viewer, card.getCardId()));
                ClientTable page = pages.get(viewer);
                page.play(channels.get(viewer).consumeGameEvents());
                if (viewer.equals("somebody watching") || scn.GetAwaitingDecision(viewer) == null)
                    page.answered();
                page.lines().forEach((what, value) -> all.put("page of " + viewer + " " + what, value));
            }
            // The one thing an undo leaves behind: the line that tells of it
            all.keySet().removeIf(what -> what.startsWith("memory _gameState._lastMessages["));
            all.remove("memory _gameState._lastMessages");
            return all;
        }
    }

    private static void same(String when, TreeMap<String, String> expected, TreeMap<String, String> actual) {
        assertTrue(expected.size() > 2000, "compared: " + expected.size());
        List<String> differences = WholeGame.differences(expected, actual);
        if (!differences.isEmpty())
            fail(when + ": " + differences.size() + " differences\n" + String.join("\n", differences.subList(0, Math.min(Integer.getInteger("differences", 60), differences.size()))));
    }

    @Test
    public void twoGamesWithTheSameStepsAreTheSame() throws Exception {
        //test1: the comparison itself: nothing in it depends on the run
        Table one = new Table(), two = new Table();
        same("at the start", one.everything(), two.everything());
        for (Table table : List.of(one, two)) {
            table.deployEffect();
            table.battle();
            table.fire();
        }
        TreeMap<String, String> fired = one.everything();
        same("after firing", fired, two.everything());
        //test2: and it sees a step
        two.scn.PlayerPass(two.scn.GetDecidingPlayer());
        assertFalse(WholeGame.differences(fired, two.everything()).isEmpty());
    }

    @Test
    public void undoAfterAWeaponWasFired() throws Exception {
        //test3: the blaster hit the trooper; undone, the battle goes on as if it had not been fired
        Table never = new Table(), undone = new Table();
        never.deployEffect();
        never.battle();
        undone.deployEffect();
        undone.battle();
        undone.fire();
        undone.undo("(weapons segment): Fire");
        same("after the undo", never.everything(), undone.everything());
        never.finishBattle();
        undone.finishBattle();
        same("after the battle", never.everything(), undone.everything());
    }

    @Test
    public void undoAfterTheDestinyDraws() throws Exception {
        //test4: the battle is over, destinies were drawn and cards forfeited; undone, it is in its weapons segment again
        Table never = new Table(), undone = new Table();
        never.battle();
        undone.battle();
        undone.finishBattle();
        undone.undo("Light Side Player (weapons segment): Pass");
        assertNotNull(undone.scn.gameState().getBattleState());
        same("after the undo", never.everything(), undone.everything());
        //test5: and it can take another course: now the blaster is fired
        for (Table table : List.of(never, undone)) {
            table.fire();
            table.finishBattle();
        }
        same("after the battle", never.everything(), undone.everything());
    }

    @Test
    public void undoOfAnEffectDuringTheBattleAfterIt() throws Exception {
        //test6: in the battle, back to before the Effect was deployed: no battle, no modifier, the Effect in hand
        Table never = new Table(), undone = new Table();
        undone.deployEffect();
        undone.battle();
        undone.fire();
        undone.undo("Light Side Player: Deploy");
        assertNull(undone.scn.gameState().getBattleState());
        assertEquals(3, undone.scn.GetPower(undone.scn.GetLSCard("luke")));
        same("after the undo", never.everything(), undone.everything());
        //test7: the same battle without the Effect
        for (Table table : List.of(never, undone)) {
            table.battle();
            table.fire();
            table.finishBattle();
        }
        same("after the battle", never.everything(), undone.everything());
    }

    @Test
    public void undoTwice() throws Exception {
        //test8: undo, take the step again, undo it again
        Table never = new Table(), undone = new Table();
        never.battle();
        undone.battle();
        for (int i = 0; i < 2; i++) {
            undone.fire();
            undone.undo("(weapons segment): Fire");
        }
        same("after the second undo", never.everything(), undone.everything());
    }

    @Test
    public void undoOfAPhaseActionAsksTheSamePlayerAgain() throws Exception {
        //test9: the action is over and the other player was asked; undone, it is the first one's turn again
        Table never = new Table(), undone = new Table();
        undone.deployEffect();
        assertEquals(VirtualTableScenario.DS, undone.scn.GetDecidingPlayer());
        undone.undo("Light Side Player: Deploy");
        assertEquals(LS, undone.scn.GetDecidingPlayer());
        same("after the undo", never.everything(), undone.everything());
        //test10: a pass too
        undone.scn.PlayerPass(LS);
        undone.undo("Light Side Player: Pass");
        assertEquals(LS, undone.scn.GetDecidingPlayer());
        same("after the undo of the pass", never.everything(), undone.everything());
    }

    @Test
    public void undoDuringAnAttackOnACreature() throws Exception {
        //test11: the pages get the attack again, and the player who passed is asked again
        Table never = new Table(), undone = new Table();
        for (Table table : List.of(never, undone))
            table.attack();
        undone.scn.PlayerPass(LS);
        undone.undo("Light Side Player (weapons segment): Pass");
        assertNotNull(undone.scn.gameState().getAttackState());
        assertEquals(LS, undone.scn.GetDecidingPlayer());
        assertTrue(undone.everything().get("page of " + LS + " fight").startsWith("SA at "));
        same("after the undo", never.everything(), undone.everything());
        //test12: and it ends in the same way
        never.finishBattle();
        undone.finishBattle();
        same("after the attack", never.everything(), undone.everything());
    }

    @Test
    public void whatRulesTellIsHeardAfterAnUndo() throws Exception {
        //test13: rules that cancel game text or suspend a card tell the game of today, not the one that was undone
        for (boolean undo : new boolean[]{false, true}) {
            Table table = new Table();
            if (undo) {
                table.deployEffect();
                table.undo("Light Side Player: Deploy");
            }
            var luke = table.scn.GetLSCard("luke");
            var vader = table.scn.GetDSCard("vader");
            var environment = table.scn.game().getModifiersEnvironment();
            environment.addUntilEndOfTurnModifier(new CancelsGameTextModifier(luke, Filters.sameCardId(luke)));
            environment.addUntilEndOfTurnModifier(new SuspendsCardModifier(vader, Filters.sameCardId(vader)));
            java.util.Set<EffectResult.Type> heard = java.util.EnumSet.noneOf(EffectResult.Type.class);
            table.scn.game().getActionsEnvironment().addUntilEndOfTurnActionProxy(new AbstractActionProxy() {
                @Override
                public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                    heard.add(effectResult.getType());
                    return null;
                }
            });
            for (int i = 0; i < 10 && !heard.contains(EffectResult.Type.SUSPEND_CARD); i++) {
                String player = table.scn.GetDecidingPlayer();
                // Two rules at once: the player says which is first
                boolean order = table.scn.GetAwaitingDecision(player).getDecisionType() == AwaitingDecisionType.ACTION_CHOICE;
                table.scn.PlayerDecided(player, order ? "0" : "");
            }
            assertTrue(luke.isGameTextCanceled());
            assertTrue(vader.isSuspended());
            assertTrue(heard.contains(EffectResult.Type.CANCELED_GAME_TEXT) && heard.contains(EffectResult.Type.SUSPEND_CARD), "undo " + undo + ": " + heard);
        }
    }

    @Test
    public void aTurnedLocationStaysTurned() throws Exception {
        //test14: how a card lies is part of the table
        Table table = new Table();
        table.scn.GetDSStartingLocation().setRotated(true);
        table.deployEffect();
        table.undo("Light Side Player: Deploy");
        assertTrue(table.scn.GetDSStartingLocation().isRotated());
    }

    @Test
    public void whatLastsUntilTheEndOfTheBattleMeansTheCardOnTable() throws Exception {
        //test15: played before the undone step, so it still counts; it holds the card that was targeted
        for (boolean undo : new boolean[]{false, true}) {
            Table table = new Table();
            var scn = table.scn;
            var tarkin = scn.GetDSCard("tarkin");
            var failed = scn.GetLSCard("failed");
            scn.MoveCardsToLSHand(failed);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            scn.LSPlayCard(failed);
            scn.LSChooseCard(tarkin);
            scn.PassAllResponses();
            assertTrue(scn.AwaitingDSWeaponsSegmentActions());
            if (undo) {
                scn.PlayerPass(VirtualTableScenario.DS);
                table.undo("Dark Side Player (weapons segment): Pass");
                assertSame(tarkin, scn.GetDSCard("tarkin"), "an undo keeps the cards there are");
            }
            scn.SkipToDamageSegment(false);
            scn.PassAllResponses();
            assertTrue(scn.gameState().getLostPile(VirtualTableScenario.DS).contains(scn.GetDSCard("tarkin")), "undo " + undo);
        }
    }

    @Test
    public void whatHappenedToACardIsUndone() throws Exception {
        //test16: ionized after the step
        Table table = new Table();
        table.deployEffect();
        table.scn.GetDSCard("trooper").setIonization(java.util.Set.of(IonizationType.values()[0]));
        table.undo("Light Side Player: Deploy");
        assertTrue(table.scn.GetDSCard("trooper").getIonization().isEmpty());
        table.scn.GetDSCard("trooper").addIonization(IonizationType.values()[0]);
        table.deployEffect();
        table.scn.GetDSCard("trooper").resetIonization();
        table.undo("Light Side Player: Deploy");
        assertEquals(1, table.scn.GetDSCard("trooper").getIonization().size());
    }
}
