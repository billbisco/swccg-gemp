package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromReserveDeckEffect;
import org.junit.Test;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Virtual Sets 10, 11, 12 and 16: each older text is played where it differs from the current card. */
public class Sets1110To1116PlayedTests extends PlayedTextStateTestBase {
    // ---- 1110_3o Gold Leader In Gold 1

    @Test
    public void GoldLeaderPrintedCostsTwoAndMakesOpponentUseForceForEachBattleDestiny() {
        for (int force : List.of(2, 0)) {
            var scn = game(cards("gold", "1110_3o", "tatooine", "1_127"), cards("star", "1_301", "vader", VADER));
            var gold = scn.GetLSCard("gold");
            var tatooine = scn.GetLSCard("tatooine");
            scn.StartGame();
            assertEquals(2, gold.getBlueprint().getDeployCost(), 0);
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, gold, scn.GetDSCard("star"));
            scn.BoardAsPilot(scn.GetDSCard("star"), scn.GetDSCard("vader"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(3);
            scn.LSInitiateBattle(tatooine);
            scn.DrainDSForcePileTo(0);
            scn.EnsureDSForcePile(force);
            scn.PrepareDSDestiny(3);
            for (int i = 0; i < 40 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
                if (scn.DSDecisionAvailable("use 1 Force to draw")) scn.DSChooseYes();
                else step(scn);
            }
            assertEquals(force > 0, scn.GetDSTotalDestiny() > 0);
            assertEquals(Math.max(0, force - 1), scn.GetDSForcePileCount());
        }
    }

    @Test
    public void GoldLeaderPrintedCancelsAReactForOneForceInsteadOfForbiddingIt() {
        for (String id : List.of("1110_3o", "1110_3")) {
            var scn = game(cards("gold", id, "tatooine", "1_127"), cards("slave", "5_177", "boba", "5_91", "tie", "1_304"));
            var tatooine = scn.GetLSCard("tatooine");
            var slave = scn.GetDSCard("slave");
            var gold = scn.GetLSCard("gold");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, gold, scn.GetDSCard("tie"));
            scn.MoveCardsToDSHand(slave, scn.GetDSCard("boba"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(3);
            scn.EnsureDSForcePile(12);
            scn.LSUseCardAction(tatooine, "Initiate battle");
            boolean reacts = offeredBefore(scn, DS, slave, null, () -> scn.GetCurrentPhase() == Phase.MOVE);
            assertEquals(id, id.endsWith("o"), reacts);
            if (!reacts) continue;
            int force = scn.GetLSForcePileCount();
            scn.DSUseCardAction(slave);
            chooseUntil(scn, DS, () -> offered(scn, LS, gold, "cancel 'react'"), scn.GetDSCard("boba"), tatooine);
            use(scn, LS, gold, "cancel 'react'");
            stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.MOVE || scn.GetCurrentDecision().getText().contains("egment"));
            assertEquals(force - 1, scn.GetLSForcePileCount());
            assertNotAtLocation(tatooine, slave);
        }
    }

    // ---- 1110_7o Shocking Information

    @Test
    public void ShockingInformationAndRevelationPrintedAnswerAnyDrawExceptWithAStartingEffect() {
        for (String id : List.of("1110_7o", "1110_7", "1110_11o", "1110_11"))
            for (String source : List.of("character", "effect", "starting")) {
                boolean light = id.startsWith("1110_7");
                String player = light ? LS : DS;
                String opponent = light ? DS : LS;
                var scn = light ? game(cards("shocking", id), cards("character", TROOPER, "effect", "1_211", "starting", "13_69"))
                        : game(cards("character", REBEL_TROOPER, "effect", "1_62", "starting", "13_5"), cards("shocking", id));
                var shocking = light ? scn.GetLSCard("shocking") : scn.GetDSCard("shocking");
                var card = light ? scn.GetDSCard(source) : scn.GetLSCard(source);
                IntSupplier hand = () -> light ? scn.GetDSHandCount() : scn.GetLSHandCount();
                BooleanSupplier over = () -> light ? scn.AwaitingLSControlPhaseActions() : scn.AwaitingDSControlPhaseActions();
                scn.StartGame();
                scn.MoveCardsToHand(shocking);
                for (int i = 1; i <= 4; i++) scn.MoveCardsToHand(light ? scn.GetDSFiller(i) : scn.GetLSFiller(i));
                if (source.equals("character")) scn.MoveCardsToLocation(dark(scn), card);
                else scn.MoveCardsToSideOfTable(opponent, card);
                toTurn(scn, opponent, Phase.CONTROL);
                scn.EnsureForcePile(player, 2);
                var action = new TopLevelGameTextAction(card, opponent, card.getCardId());
                action.appendEffect(new DrawCardIntoHandFromReserveDeckEffect(action, opponent));
                scn.carryOutEffectInPhaseActionByPlayer(opponent, action);
                boolean offered = offeredBefore(scn, player, shocking, null, over);
                assertEquals(id + source, source.equals("character") || source.equals("effect") && id.endsWith("o"), offered);
                if (!offered || !source.equals("effect")) continue;
                int before = hand.getAsInt();
                if (light) scn.LSPlayCard(shocking);
                else scn.DSPlayCard(shocking);
                for (int i = 0; i < 20 && !over.getAsBoolean(); i++) {
                    var choices = scn.GetAwaitingDecision(opponent) == null ? null : scn.GetADParamAsList(opponent, "cardId");
                    if (choices != null && scn.GetADParamAsList(opponent, "actionId") == null)
                        scn.PlayerDecided(opponent, String.join(",", choices.subList(0, light ? scn.DSGetChoiceMin() : scn.LSGetChoiceMin())));
                    else step(scn);
                }
                assertEquals(id, before - 2, hand.getAsInt());
            }
    }

    // ---- 1111_6o Han's Toolkit

    @Test
    public void HansToolkitPrintedAlsoSuspendsPresenceOfTheForce() {
        for (String id : List.of("1111_6o", "1111_6")) {
            var scn = game(cards("toolkit", id, "han", HAN, "falcon", "1_143"), cards("presence", "1_227", "power", "9_123", "tatooine", "1_289"));
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.AttachCardsTo(dark(scn), scn.GetDSCard("presence"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("power"));
            scn.MoveCardsToLocation(tatooine, scn.GetLSCard("falcon"));
            scn.AttachCardsTo(scn.GetLSCard("falcon"), scn.GetLSCard("toolkit"));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertFalse(scn.GetDSCard("presence").isSuspended());
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(id, id.endsWith("o"), scn.GetDSCard("presence").isSuspended());
            assertFalse(scn.GetDSCard("power").isSuspended());
        }
    }

    // ---- 1111_8o, 1111_8o1 Let's Keep A Little Optimism Here; 1111_27o, 1111_27o1 Luke? Luuuuke!

    @Test
    public void OptimismAndItsTwinOlderTextsStopForceDrainsWhereTheStrongestCharacterIs() {
        for (String id : List.of("1111_8o", "1111_8o1", "1111_27o", "1111_27o1")) {
            boolean light = id.startsWith("1111_8");
            String you = light ? LS : DS;
            String opponent = light ? DS : LS;
            // printed power 6 and 1 for Dark Side, 5 and 1 for Light Side
            var scn = game(cards("effect", light ? id : "1_28", "host", LUKE, "strong", "1_21", "weak", REBEL_TROOPER), cards("effect", light ? TROOPER : id, "host", "1_178", "strong", VADER, "weak", TROOPER, "farm", "1_292"));
            Function<String, PhysicalCardImpl> yours = name -> light ? scn.GetLSCard(name) : scn.GetDSCard(name);
            Function<String, PhysicalCardImpl> theirs = name -> light ? scn.GetDSCard(name) : scn.GetLSCard(name);
            var effect = yours.apply("effect");
            var farm = scn.GetDSCard("farm");
            scn.StartGame();
            scn.MoveLocationToTable(farm);
            scn.MoveCardsToLocation(light(scn), yours.apply("host"));
            scn.MoveCardsToLocation(dark(scn), theirs.apply("strong"));
            scn.MoveCardsToLocation(farm, theirs.apply("weak"));
            scn.MoveCardsToHand(effect);
            ready(scn, you, Phase.DEPLOY, 6);
            if (light) scn.LSDeployCard(effect);
            else scn.DSDeployCard(effect);
            for (int i = 0; i < 20 && !effect.getZone().isInPlay(); i++) {
                assertFalse(id, mayChoose(scn, you, theirs.apply("weak")));
                if (mayChoose(scn, you, yours.apply("host"))) chooseUntil(scn, you, () -> !mayChoose(scn, you, yours.apply("host")), yours.apply("host"));
                else if (mayChoose(scn, you, theirs.apply("strong"))) chooseUntil(scn, you, () -> !mayChoose(scn, you, theirs.apply("strong")), theirs.apply("strong"));
                else step(scn);
            }
            assertTrue(id, scn.IsAttachedTo(yours.apply("host"), effect));
            assertEquals(id, !id.endsWith("1"), query(scn).isImmuneToCardTitle(scn.gameState(), effect, Title.Alter));
            toTurn(scn, opponent, Phase.CONTROL);
            assertFalse(id, light ? scn.DSForceDrainAvailable(dark(scn)) : scn.LSForceDrainAvailable(dark(scn)));
            assertTrue(id, light ? scn.DSForceDrainAvailable(farm) : scn.LSForceDrainAvailable(farm));
            // canceled when the target reaches it
            scn.MoveCardsToLocation(light(scn), theirs.apply("strong"));
            scn.SkipToPhase(Phase.MOVE);
            assertFalse(id, effect.getZone().isInPlay());
        }
    }

    @Test
    public void OptimismErrataNeedATargetAtASiteThePrintedTextsDoNot() {
        for (String id : List.of("1111_8o", "1111_8o1", "1111_27o", "1111_27o1")) {
            boolean light = id.startsWith("1111_8");
            // the opponent's only character pilots a starship
            var scn = game(cards("effect", light ? id : "1_28", "host", LUKE, "strong", "2_23", "ship", "1_147", "tatooine", "1_127"), cards("effect", light ? TROOPER : id, "host", "1_178", "strong", "1_180", "ship", "1_299"));
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            var ship = light ? scn.GetDSCard("ship") : scn.GetLSCard("ship");
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), ship);
            scn.BoardAsPilot(ship, light ? scn.GetDSCard("strong") : scn.GetLSCard("strong"));
            scn.MoveCardsToLocation(light(scn), light ? scn.GetLSCard("host") : scn.GetDSCard("host"));
            var effect = light ? scn.GetLSCard("effect") : scn.GetDSCard("effect");
            scn.MoveCardsToHand(effect);
            ready(scn, light ? LS : DS, Phase.DEPLOY, 6);
            assertEquals(id, !id.endsWith("1"), light ? scn.LSDeployAvailable(effect) : scn.DSDeployAvailable(effect));
        }
    }

    // ---- 1111_15o Strikeforce

    @Test
    public void StrikeforceAndItsTwinPrintedStackAlsoYourOwnInterruptAndRetrieveAStarshipIntoHand() {
        for (String id : List.of("1111_15o", "1111_15", "1111_30o", "1111_30")) {
            boolean old = id.endsWith("o");
            boolean light = id.startsWith("1111_15");
            String player = light ? LS : DS;
            var scn = game(light ? cards("effect", id, "interrupt", "5_33", "ship", "1_146") : cards(), light ? cards() : cards("effect", id, "interrupt", "5_155", "ship", "1_302"));
            Function<String, PhysicalCardImpl> card = name -> light ? scn.GetLSCard(name) : scn.GetDSCard(name);
            BooleanSupplier over = () -> light ? scn.AwaitingDSControlPhaseActions() : scn.AwaitingLSControlPhaseActions();
            var effect = card.apply("effect");
            var interrupt = card.apply("interrupt");
            var ship = card.apply("ship");
            scn.StartGame();
            scn.MoveCardsToSideOfTable(player, effect);
            scn.MoveCardsToHand(interrupt);
            toTurn(scn, player, Phase.CONTROL);
            if (light) scn.LSPlayCard(interrupt);
            else scn.DSPlayCard(interrupt);
            boolean offered = offeredBefore(scn, player, effect, "'Grab'", over);
            assertEquals(id, old, offered);
            if (!old) continue;
            use(scn, player, effect, "'Grab'");
            stepUntil(scn, over);
            assertTrue(scn.IsStackedOn(effect, interrupt));
            scn.PlayerPass(light ? DS : LS);
            scn.MoveCardsToTopOfLostPile(player, ship);
            use(scn, player, effect, "Place in Lost Pile");
            chooseUntil(scn, player, () -> ship.getZone() == Zone.HAND, ship);
            stepUntil(scn, over);
            assertTrue(effect.getZone() == Zone.LOST_PILE || effect.getZone() == Zone.TOP_OF_LOST_PILE);
            assertTrue(inUsedPile(interrupt));
        }
    }

    // ---- 1112_38o Mara Jade With Lightsaber

    @Test
    public void MaraJadePrintedDeploysForSix() {
        for (String id : List.of("1112_38o", "1112_38")) {
            var scn = game(cards(), cards("mara", id));
            scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("mara"));
            ready(scn, DS, Phase.DEPLOY, 8);
            assertEquals(id, id.endsWith("o") ? 6 : 5, pays(scn, DS, scn.GetDSCard("mara"), light(scn)));
        }
    }

    // ---- 1116_36o Sergeant Doallyn, 1116_58o Myn Kyneugh

    @Test
    public void DoallynAndMynKyneughPrintedDeployTheirWeaponFromUnderTheStartingEffect() {
        for (String id : List.of("1116_36o", "1116_36", "1116_58o", "1116_58")) {
            boolean light = id.startsWith("1116_36");
            boolean old = id.endsWith("o");
            String player = light ? LS : DS;
            var scn = game(light ? cards("guard", id, "weapon", "6_90", "starting", "13_5", "shield", "13_1") : cards(), light ? cards() : cards("guard", id, "weapon", "9_179", "starting", "13_69", "shield", "13_81"));
            Function<String, PhysicalCardImpl> card = name -> light ? scn.GetLSCard(name) : scn.GetDSCard(name);
            var guard = card.apply("guard");
            var weapon = card.apply("weapon");
            scn.StartGame();
            assertEquals(id, !old, guard.getBlueprint().getMatchingWeaponFilter().accepts(scn.game(), weapon));
            scn.MoveCardsToSideOfTable(player, card.apply("starting"));
            scn.StackCardsFaceDownOn(card.apply("starting"), weapon, card.apply("shield"));
            scn.MoveCardsToHand(guard);
            ready(scn, player, Phase.DEPLOY, 6);
            if (light) scn.LSDeployCard(guard);
            else scn.DSDeployCard(guard);
            choose(scn, player, light(scn));
            for (int i = 0; i < 10 && !offered(scn, player, guard, "Defensive Shield"); i++) scn.PlayerPass(scn.GetDecidingPlayer());
            assertTrue(id, offered(scn, player, guard, "Defensive Shield"));
            assertEquals(id, old, offered(scn, player, guard, "from under Starting Effect"));
            if (!old) continue;
            use(scn, player, guard, "from under Starting Effect");
            chooseUntil(scn, player, () -> scn.IsAttachedTo(guard, weapon), weapon, guard);
            // "and/or": the shield, too
            useWhenOffered(scn, player, guard, "Defensive Shield");
            chooseUntil(scn, player, () -> card.apply("shield").getZone().isInPlay(), card.apply("shield"));
            assertTrue(scn.IsAttachedTo(guard, weapon));
        }
    }

    // ---- "[Immune to Alter]" on older texts whose current text is not

    @Test
    public void OlderTextsPrintedImmuneToAlterAre() {
        var library = new SwccgCardBlueprintLibrary();
        for (String id : List.of("1106_50o", "1108_22o", "1108_31o", "1109_8o", "1111_8o", "1111_27o"))
            assertTrue(id, library.getSwccgoCardBlueprint(id).isImmuneToCardTitle(Title.Alter));
    }
}
