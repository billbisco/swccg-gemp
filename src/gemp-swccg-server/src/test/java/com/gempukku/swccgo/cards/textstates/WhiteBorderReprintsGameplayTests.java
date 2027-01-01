package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeCanceledModifier;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Played tests of the white-border reprints whose text plays differently from every black-border state of the card
 * (docs/legacy-versions.md, "White-border reprints"), and of three printed Dagobah texts (4_6o, 4_112o, 4_146o). Each
 * difference is played with the reprint and with the current or printed card.
 */
public class WhiteBorderReprintsGameplayTests extends TextStateTestBase {

    /** Both players pass until the phase, also through required choices and triggers (not through an activate phase). */
    private static void advance(VirtualTableScenario scn, Phase phase) {
        for (int i = 0; i < 40; ++i) {
            settle(scn);
            if (scn.GetCurrentPhase() == phase)
                return;
            pass(scn);
        }
        throw new AssertionError("Did not reach " + phase);
    }

    // ---------------------------------------------------------------- It Can Wait / I'd Just As Soon Kiss A Wookiee

    /** One side plays the Interrupt against the other side's cards; the twins are tested alike. */
    private static class Redeploy {
        final VirtualTableScenario scn;
        final boolean darkInterrupt;

        Redeploy(String interruptId, Map<String, String> opponentsCards) {
            darkInterrupt = interruptId.contains("127");
            var interrupt = Map.of("interrupt", interruptId);
            scn = darkInterrupt ? ground(opponentsCards, interrupt) : ground(interrupt, opponentsCards);
            scn.StartGame();
            scn.LSActivateForceCheat(6);
            scn.DSActivateForceCheat(6);
        }

        PhysicalCardImpl card(String name) {
            return darkInterrupt ? scn.GetLSCard(name) : scn.GetDSCard(name);
        }

        PhysicalCardImpl site() {
            return darkInterrupt ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        }

        PhysicalCardImpl otherSite() {
            return darkInterrupt ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        }

        PhysicalCardImpl interrupt() {
            return darkInterrupt ? scn.GetDSCard("interrupt") : scn.GetLSCard("interrupt");
        }

        void skipToOpponentsDeployPhase() {
            if (darkInterrupt)
                scn.SkipToLSTurn(Phase.DEPLOY);
            else if (scn.GetDSTurnCount() == 1 && scn.GetCurrentPhase() != Phase.DEPLOY && !scn.GetCurrentPlayer().equals(scn.LS))
                scn.SkipToPhase(Phase.DEPLOY);
            else
                scn.SkipToDSTurn(Phase.DEPLOY);
        }

        boolean mayDeploy(PhysicalCardImpl card) {
            return darkInterrupt ? scn.LSDeployAvailable(card) : scn.DSDeployAvailable(card);
        }

        void deploy(PhysicalCardImpl card) {
            if (darkInterrupt) scn.LSDeployCard(card);
            else scn.DSDeployCard(card);
        }

        boolean choiceAvailable(PhysicalCardImpl card) {
            return darkInterrupt ? scn.LSHasCardChoiceAvailable(card) : scn.DSHasCardChoiceAvailable(card);
        }

        void choose(PhysicalCardImpl card) {
            if (darkInterrupt) scn.LSChooseCard(card);
            else scn.DSChooseCard(card);
        }

        int force() {
            return darkInterrupt ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        }

        /** The opponent deploys the card (to the target, if there is one). Returns whether the Interrupt may be played. */
        boolean mayRespondTo(String name, PhysicalCardImpl target) {
            var card = card(name);
            scn.MoveCardsToHand(interrupt(), card);
            skipToOpponentsDeployPhase();
            deploy(card);
            if (target != null)
                choose(target);
            return passResponsesUntil(scn, () -> darkInterrupt ? darkMay(scn, interrupt(), "Return") : lightMay(scn, interrupt(), "Return"));
        }

        void returnToHand(String name) {
            if (darkInterrupt) scn.DSPlayCard(interrupt(), "Return");
            else scn.LSPlayCard(interrupt(), "Return");
            scn.PassAllResponses();
            assertInHand(card(name));
        }

        /** Nobody does anything for the rest of the deploy phase. */
        void endDeployPhase() {
            scn.PassDeployActions();
            settle(scn);
        }
    }

    private static final String[] TWINS_OLDER = {"3_44o", "3_127o", "53_44", "53_127"};
    private static final String[] TWINS = {"3_44", "3_127", "3_44o", "3_127o", "53_44", "53_127"};

    private static boolean current(String id) {
        return id.equals("3_44") || id.equals("3_127");
    }

    private static boolean revised(String id) {
        return id.startsWith("53_");
    }

    private static Map<String, String> trooper(String id) {
        return Map.of("trooper", id.contains("127") ? "1_28" : "1_194");
    }

    @Test
    public void ItCanWaitAndItsTwinOlderTextsMakeOpponentDeployTheCardAtTheEndOfTheDeployPhase() {
        for (String id : TWINS) {
            var game = new Redeploy(id, trooper(id));
            var trooper = game.card("trooper");
            assertTrue(id, game.mayRespondTo("trooper", game.site()));
            game.returnToHand("trooper");
            game.skipToOpponentsDeployPhase();
            int force = game.force();
            game.endDeployPhase();
            if (current(id)) {
                assertInHand(trooper);
            }
            else {
                assertAtLocation(game.site(), trooper);
                assertEquals(id, force, game.force());
            }
        }
    }

    @Test
    public void ItCanWaitAndItsTwinOlderTextsLetTheCardDeployFreeToTheSameLocationOnly() {
        for (String id : TWINS_OLDER) {
            var game = new Redeploy(id, trooper(id));
            var trooper = game.card("trooper");
            assertTrue(id, game.mayRespondTo("trooper", game.site()));
            game.returnToHand("trooper");
            game.skipToOpponentsDeployPhase();
            int force = game.force();
            assertTrue(id, game.mayDeploy(trooper));
            game.deploy(trooper);
            assertTrue(id, game.choiceAvailable(game.site()));
            assertFalse(id, game.choiceAvailable(game.otherSite()));
            game.choose(game.site());
            game.scn.PassAllResponses();
            assertAtLocation(game.site(), trooper);
            assertEquals(id, force, game.force());
        }
    }

    @Test
    public void ItCanWaitAndItsTwinOlderTextsAllowAnotherLocationIfTheSameOneIsNotPossible() {
        for (String id : TWINS_OLDER) {
            // The trooper deployed to a system site that has left the table by opponent's next turn
            var game = new Redeploy(id, id.contains("127") ? Map.of("trooper", "1_28", "site", "1_128") : Map.of("trooper", "1_194", "site", "1_290"));
            var trooper = game.card("trooper");
            var site = game.card("site");
            game.scn.MoveLocationToTable(site);
            assertTrue(id, game.mayRespondTo("trooper", site));
            game.returnToHand("trooper");
            game.scn.RemoveCardZone(site);
            game.scn.MoveOutOfPlay(site);
            game.skipToOpponentsDeployPhase();
            int force = game.force();
            assertTrue(id, game.mayDeploy(trooper));
            game.deploy(trooper);
            assertTrue(id, game.choiceAvailable(game.site()));
            game.choose(game.site());
            game.scn.PassAllResponses();
            assertAtLocation(game.site(), trooper);
            // Not "to same location", so not for free
            assertEquals(id, force - 1, game.force());
        }
    }

    @Test
    public void ItCanWaitAndItsTwinOlderTextsReturnAnEffect() {
        for (String id : TWINS) {
            // Traffic Control; Astromech Shortage
            var game = new Redeploy(id, Map.of("effect", id.contains("127") ? "1_61" : "2_116"));
            assertEquals(id, !current(id), game.mayRespondTo("effect", null));
            if (!current(id)) {
                game.returnToHand("effect");
                game.skipToOpponentsDeployPhase();
                int force = game.force();
                game.endDeployPhase();
                assertTrue(id, game.card("effect").getZone() != Zone.HAND);
                assertEquals(id, force, game.force());
            }
        }
    }

    @Test
    public void ItCanWaitAndItsTwinRevisedNeedTheSameTarget() {
        for (String id : TWINS_OLDER) {
            // A blaster deployed on the first of two warriors at the same site
            var game = new Redeploy(id, id.contains("127")
                    ? Map.of("first", "1_19", "second", "1_17", "blaster", "1_152")
                    : Map.of("first", "1_178", "second", "1_168", "blaster", "1_317"));
            var first = game.card("first");
            var second = game.card("second");
            var blaster = game.card("blaster");
            game.scn.MoveCardsToLocation(game.site(), first, second);
            assertTrue(id, game.mayRespondTo("blaster", first));
            game.returnToHand("blaster");
            game.skipToOpponentsDeployPhase();
            int force = game.force();
            game.deploy(blaster);
            assertTrue(id, game.choiceAvailable(first));
            assertEquals(id, !revised(id), game.choiceAvailable(second));
            game.choose(first);
            game.scn.PassAllResponses();
            assertTrue(id, game.scn.IsAttachedTo(first, blaster));
            assertEquals(id, force, game.force());
        }
    }

    // ---------------------------------------------------------------- Commanders

    /**
     * Both players have a Trooper and a leader of the Commander's kind at his site, and a Trooper elsewhere, as at a table
     * with two players of one side.
     */
    private static void checkCommander(String id, boolean dark, String trooper, String leader, boolean opponentsToo) {
        var cards = Map.of("commander", id, "second", id, "trooper", trooper, "away", trooper, "leader", leader,
                "othersTrooper", trooper, "othersAway", trooper, "othersLeader", leader);
        var scn = dark ? ground(Map.of(), cards) : ground(cards, Map.of());
        Function<String, PhysicalCardImpl> card = name -> dark ? scn.GetDSCard(name) : scn.GetLSCard(name);
        scn.StartGame();
        for (String name : List.of("othersTrooper", "othersAway", "othersLeader"))
            card.apply(name).setOwner(dark ? scn.LS : scn.DS);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, card.apply("trooper"), card.apply("leader"), card.apply("othersTrooper"), card.apply("othersLeader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), card.apply("away"), card.apply("othersAway"));
        int printed = card.apply("trooper").getBlueprint().getForfeit().intValue();
        assertEquals(id, printed, scn.GetForfeit(card.apply("trooper")));
        assertEquals(id, printed, scn.GetForfeit(card.apply("othersTrooper")));

        scn.MoveCardsToLocation(site, card.apply("commander"));
        assertEquals(id + ": your own", printed + 1, scn.GetForfeit(card.apply("trooper")));
        assertEquals(id + ": the opponent's", opponentsToo ? printed + 1 : printed, scn.GetForfeit(card.apply("othersTrooper")));
        for (String name : List.of("leader", "othersLeader", "commander"))
            assertEquals(id + ": " + name, card.apply(name).getBlueprint().getForfeit().intValue(), scn.GetForfeit(card.apply(name)));
        for (String name : List.of("away", "othersAway"))
            assertEquals(id + ": at another site", printed, scn.GetForfeit(card.apply(name)));

        // Two cards of the same name are not cumulative
        scn.MoveCardsToLocation(site, card.apply("second"));
        assertEquals(id + ": two Commanders", printed + 1, scn.GetForfeit(card.apply("trooper")));
        assertEquals(id + ": two Commanders", opponentsToo ? printed + 1 : printed, scn.GetForfeit(card.apply("othersTrooper")));
        assertEquals(id + ": the other Commander is a leader", 2, scn.GetForfeit(card.apply("commander")));
    }

    @Test
    public void RebelCommanderAddsToTheOpponentsRebelsExceptOnTheRevisedCard() {
        checkCommander("2_17", false, "1_28", "1_17", true);
        checkCommander("52_17", false, "1_28", "1_17", false);
    }

    @Test
    public void ImperialCommanderAddsToTheOpponentsImperialsExceptOnTheRevisedCard() {
        checkCommander("2_91", true, "1_194", "1_164", true);
        checkCommander("52_91", true, "1_194", "1_164", false);
    }

    @Test
    public void RebelCommanderLetsBothanSpiesDeployFreeOnBothCards() {
        for (String id : new String[]{"2_17", "52_17"}) {
            var scn = ground(Map.of("commander", id, "spy", "7_5"), Map.of());
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("commander"));
            scn.MoveCardsToLSHand(scn.GetLSCard("spy"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("spy"), scn.GetDSStartingLocation());
            assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("spy"));
            assertEquals(id, force, scn.GetLSForcePileCount());
        }
    }

    // ---------------------------------------------------------------- Seekers

    @Test
    public void SeekersRevisedMakeACharacterLostOnlyWhenPresent() {
        for (String id : new String[]{"2_80", "2_80o", "52_80"}) {
            // An Imperial Pilot of ability < 3 aboard an AT-ST at the Seeker's site
            var scn = ground(Map.of("seeker", id), Map.of("pilot", "1_180", "atst", "8_171"));
            scn.StartGame();
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("atst"), scn.GetLSCard("seeker"));
            scn.BoardAsPassenger(scn.GetDSCard("atst"), scn.GetDSCard("pilot"));
            advance(scn, Phase.DEPLOY);
            assertEquals(id, id.equals("2_80o"), lost(scn.GetDSCard("pilot")));

            // On foot he is present
            var present = ground(Map.of("seeker", id), Map.of("pilot", "1_180"));
            present.StartGame();
            present.SkipToPhase(Phase.CONTROL);
            present.MoveCardsToLocation(present.GetDSStartingLocation(), present.GetDSCard("pilot"), present.GetLSCard("seeker"));
            advance(present, Phase.DEPLOY);
            assertTrue(id, lost(present.GetDSCard("pilot")));
            assertTrue(id, lost(present.GetLSCard("seeker")));
        }
    }

    @Test
    public void LeiaSeekerRevisedMakesACharacterLostOnlyWhenPresent() {
        for (String id : new String[]{"2_160", "2_160o", "52_160"}) {
            var scn = ground(Map.of("trooper", "1_28", "speeder", "3_69"), Map.of("seeker", id));
            scn.StartGame();
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("speeder"), scn.GetDSCard("seeker"));
            scn.BoardAsPassenger(scn.GetLSCard("speeder"), scn.GetLSCard("trooper"));
            advance(scn, Phase.DEPLOY);
            assertEquals(id, id.equals("2_160o"), lost(scn.GetLSCard("trooper")));
        }
    }

    @Test
    public void SeekersRevisedMoveDuringTheControlPhase() {
        for (String id : new String[]{"2_160", "2_160o", "52_160"}) {
            var scn = ground(Map.of(), Map.of("seeker", id, "cantina", "1_290"));
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("cantina"));
            scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("seeker"));
            scn.EnsureDSForcePile(2);
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, !id.equals("2_160"), scn.DSMoveAvailable(scn.GetDSCard("seeker")));
        }
    }

    // ---------------------------------------------------------------- Moving To Attack Position

    @Test
    public void MovingToAttackPositionRevisedTargetsOnlyYourOwnStarfighter() {
        for (String id : new String[]{"4_57", "4_57o", "54_57"}) {
            for (boolean sector : new boolean[]{false, true}) {
                var scn = ground(Map.of("position", id, "xwing", "1_146", "clouds", "5_85"), Map.of("system", "5_164", "tie", "1_304"));
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("system"));
                scn.MoveLocationToTable(scn.GetLSCard("clouds"));
                var place = sector ? scn.GetLSCard("clouds") : scn.GetDSCard("system");
                scn.MoveCardsToLocation(place, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
                scn.MoveCardsToLSHand(scn.GetLSCard("position"));
                scn.LSActivateForceCheat(2);
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.LSInitiateBattle(place);
                scn.PassAllResponses();
                assertEquals(id, !(sector && id.endsWith("o")), scn.LSCardPlayAvailable(scn.GetLSCard("position")));
                if (sector && id.endsWith("o"))
                    continue;
                scn.LSPlayCard(scn.GetLSCard("position"));
                assertTrue(id, scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
                assertEquals(id, !id.equals("54_57"), scn.LSHasCardChoiceAvailable(scn.GetDSCard("tie")));
            }
        }
    }

    // ---------------------------------------------------------------- We Can Still Outmaneuver Them

    @Test
    public void WeCanStillOutmaneuverThemRevisedWorksAtASectorToo() {
        for (String id : new String[]{"4_69", "54_69"}) {
            for (boolean sector : new boolean[]{false, true}) {
                var scn = ground(Map.of("outmaneuver", id, "xwing", "1_146", "clouds", "5_85"),
                        Map.of("system", "5_164", "destroyer", "1_302", "destroyer2", "2_155"));
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("system"));
                scn.MoveLocationToTable(scn.GetLSCard("clouds"));
                var place = sector ? scn.GetLSCard("clouds") : scn.GetDSCard("system");
                scn.MoveCardsToLocation(place, scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"));
                scn.MoveCardsToLSHand(scn.GetLSCard("outmaneuver"));
                scn.SkipToPhase(Phase.BATTLE);
                scn.EnsureDSForcePile(1);
                scn.DSInitiateBattle(place);
                assertEquals(id, !sector || id.equals("54_69"), passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("outmaneuver"), "Add two battle destiny")));
            }
        }
    }

    // ---------------------------------------------------------------- He Is Not Ready

    @Test
    public void HeIsNotReadyRevisedDeploysOnOpponentsCharacterOnly() {
        for (String id : new String[]{"4_123", "4_123o", "54_123"}) {
            var scn = ground(Map.of("luke", "1_19"), Map.of("ready", id, "vader", "1_168"));
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.MoveCardsToDSHand(scn.GetDSCard("ready"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSPlayCard(scn.GetDSCard("ready"), "Deploy on a character");
            assertTrue(id, scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
            assertEquals(id, !id.equals("54_123"), scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        }
    }

    // ---------------------------------------------------------------- Knowledge And Defense

    @Test
    public void KnowledgeAndDefenseRevisedAlsoMakesNoLocationABattleground() {
        for (String id : new String[]{"4_125", "4_125o", "54_125"}) {
            var scn = ground(Map.of(), Map.of("knowledge", id));
            var knowledge = scn.GetDSCard("knowledge");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSHand(knowledge);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSPlayCard(knowledge);
            scn.PassAllResponses();
            assertTrue(id, knowledge.isInserted());
            assertTrue(id, Filters.battleground.accepts(scn.game(), site));
            // Its place in the Reserve Deck is random: keep it aside, and put it on top on Light Side's turn
            knowledge.setInserted(false);
            scn.MoveCardsToDSHand(knowledge);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToTopOfLSReserveDeck(knowledge);
            knowledge.setInserted(true);
            knowledge.setInsertCardRevealed(false);
            advance(scn, Phase.DEPLOY);
            assertTrue(id, lost(knowledge));
            assertEquals(id, !id.equals("54_125"), Filters.battleground.accepts(scn.game(), site));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertTrue(id, Filters.battleground.accepts(scn.game(), site));
        }
    }

    // ---------------------------------------------------------------- Lost In Space

    /** Luke pilots a Y-wing, or is a passenger of the Millennium Falcon, that Light Side loses in a battle. */
    private static boolean lostInSpace(String id, boolean pilot, boolean sector) {
        var scn = ground(Map.of("luke", "1_19", "ywing", "1_147", "falcon", "1_143", "chewie", "2_3", "field", "4_81"),
                Map.of("space", id, "system", "1_289", "destroyer", "1_302", "destroyer2", "2_155"));
        var luke = scn.GetLSCard("luke");
        var ship = scn.GetLSCard(pilot ? "ywing" : "falcon");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveLocationToTable(scn.GetLSCard("field"));
        var place = sector ? scn.GetLSCard("field") : scn.GetDSCard("system");
        scn.MoveCardsToLocation(place, scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"), ship);
        if (pilot) {
            scn.BoardAsPilot(ship, luke);
        }
        else {
            scn.BoardAsPilot(ship, scn.GetLSFiller(1));
            scn.BoardAsPassenger(ship, luke);
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("space"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetDSCard("space"), new LoseCardFromTableEffect(
                new TopLevelGameTextAction(scn.GetDSCard("destroyer"), 1), ship));
        for (int i = 0; i < 40 && scn.GetCurrentDecision() != null; ++i) {
            if (darkMay(scn, scn.GetDSCard("space"), "Deploy due to lost Luke"))
                return true;
            if (scn.GetCurrentDecision().getText().contains("put on Lost Pile"))
                scn.PlayerDecided(scn.GetDecidingPlayer(), scn.GetADParam(scn.GetDecidingPlayer(), "cardId")[0]);
            else if (scn.GetCurrentDecision().getText().contains("esponse"))
                pass(scn);
            else
                return false;
        }
        return false;
    }

    @Test
    public void LostInSpaceRevisedReturnsAPilotOfTheStarfighterFromASystemOrSector() {
        for (String id : new String[]{"4_127", "4_127o", "54_127"}) {
            assertTrue(id, lostInSpace(id, true, false));
            assertEquals(id, !id.equals("4_127o"), lostInSpace(id, true, true));
            // Aboard as a passenger he is not one of its pilots
            assertEquals(id, !id.equals("54_127"), lostInSpace(id, false, false));
        }
    }

    // ---------------------------------------------------------------- Sudden Impact

    @Test
    public void SuddenImpactRevisedOwnerMayLoseTheEffect() {
        for (String id : new String[]{"4_132", "54_132"}) {
            var scn = ground(Map.of("effect", "1_61"), Map.of("impact", id, "field", "4_155", "system", "1_289", "destroyer", "1_302"));
            var effect = scn.GetLSCard("effect");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("system"));
            scn.MoveLocationToTable(scn.GetDSCard("field"));
            scn.MoveCardsToLocation(scn.GetDSCard("field"), scn.GetDSCard("destroyer"));
            scn.MoveCardsToLSSideOfTable(effect);
            scn.AttachCardsTo(effect, scn.GetDSCard("impact"));
            // An Effect that may not be canceled may still be lost
            scn.ApplyAdHocModifier(new MayNotBeCanceledModifier(scn.GetDSCard("impact"), effect));
            scn.SkipToLSTurn(Phase.DRAW);
            scn.LSPass();
            scn.DSUseCardAction(scn.GetDSCard("impact"));
            passResponsesUntil(scn, () -> scn.LSDecisionAvailable("Choose effect"));
            assertEquals(id, id.equals("54_132"), scn.LSDecisionAvailable("Choose effect"));
            if (id.equals("54_132")) {
                scn.LSChoose("Lose " + GameUtils.getFullName(effect));
                settle(scn);
                assertTrue(lost(effect));
            }
        }
    }

    // ---------------------------------------------------------------- HoloNet Transmission

    @Test
    public void HoloNetTransmissionRevisedTakesTheCardFromReserveDeck() {
        for (String id : new String[]{"4_143", "4_143o", "54_143"}) {
            boolean revised = id.equals("54_143");
            var scn = ground(Map.of(), Map.of("holonet", id, "vader", "1_168"));
            var vader = scn.GetDSCard("vader");
            scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("holonet"));
            scn.SkipToPhase(Phase.CONTROL);
            if (revised)
                scn.MoveCardsToTopOfDSReserveDeck(vader);
            else
                scn.MoveCardsToTopOfDSUsedPile(vader);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSPlayCard(scn.GetDSCard("holonet"), revised ? "from Reserve Deck" : "from Used Pile");
            scn.PassAllResponses();
            scn.DSChooseCard(vader);
            scn.PassAllResponses();
            assertInHand(vader);
        }
    }

    // ---------------------------------------------------------------- Executor: Comm Station

    @Test
    public void ExecutorCommStationRevisedStarshipsMoveAwayFromABattleWithExecutor() {
        for (String id : new String[]{"4_159", "54_159"}) {
            var scn = ground(Map.of("luke", "1_19", "xwing", "1_146"),
                    Map.of("station", id, "executor", "4_167", "system", "1_289", "kessel", "1_288"));
            var system = scn.GetDSCard("system");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveLocationToTable(scn.GetDSCard("kessel"));
            scn.MoveLocationToTable(scn.GetDSCard("station"));
            scn.MoveCardsToLocation(system, scn.GetDSCard("executor"), scn.GetLSCard("xwing"));
            scn.MoveCardsToLocation(scn.GetDSCard("station"), scn.GetLSCard("luke"));
            scn.LSActivateForceCheat(4);
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureDSForcePile(1);
            scn.DSInitiateBattle(system);
            boolean mayMoveAway = passResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("'react'"));
            assertEquals(id, id.equals("54_159"), mayMoveAway);
            if (mayMoveAway) {
                scn.LSChooseAction("'react'");
                for (int i = 0; i < 6 && scn.LSAnyDecisionsAvailable() && !scn.LSDecisionAvailable("esponse"); ++i) {
                    if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing"))) scn.LSChooseCard(scn.GetLSCard("xwing"));
                    else if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("kessel"))) scn.LSChooseCard(scn.GetDSCard("kessel"));
                    else break;
                }
                passResponsesUntil(scn, () -> scn.CardsAtLocation(scn.GetDSCard("kessel"), scn.GetLSCard("xwing")));
                assertAtLocation(scn.GetDSCard("kessel"), scn.GetLSCard("xwing"));
            }
        }
    }

    // ---------------------------------------------------------------- TIE Avenger

    @Test
    public void TieAvengerRevisedDeploysForLessToYourCapitalStarshipsLocation() {
        for (String id : new String[]{"4_172", "54_172"}) {
            for (boolean sector : new boolean[]{false, true}) {
                var scn = ground(Map.of("field", "4_81"), Map.of("avenger", id, "system", "1_289", "destroyer", "1_302", "pilot", "1_180"));
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("system"));
                scn.MoveLocationToTable(scn.GetLSCard("field"));
                var place = sector ? scn.GetLSCard("field") : scn.GetDSCard("system");
                scn.MoveCardsToLocation(place, scn.GetDSCard("destroyer"));
                scn.MoveCardsToDSHand(scn.GetDSCard("avenger"));
                float cost = scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetDSCard("avenger"), scn.GetDSCard("avenger"), place, false, null, false, 0, null, false);
                assertEquals(id, sector && id.equals("4_172") ? 3 : 2, cost, VirtualTableScenario.epsilon);
            }
        }
    }

    // ---------------------------------------------------------------- IG-88's Pulse Cannon

    @Test
    public void IG88sPulseCannonRevisedUsesDefenseValueButTargetsNoCreature() {
        for (String id : new String[]{"4_178", "4_178o", "54_178"}) {
            var scn = ground(Map.of("creature", "4_7", "jungle", "4_86"), Map.of("cannon", id, "ig88", "4_101"));
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("jungle"));
            scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetDSCard("ig88"), scn.GetLSCard("creature"));
            scn.AttachCardsTo(scn.GetDSCard("ig88"), scn.GetDSCard("cannon"));
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSUseCardAction(scn.GetLSCard("jungle"), "attack");
            scn.PassAllResponses();
            assertEquals(id, id.equals("4_178"), scn.DSCardActionAvailable(scn.GetDSCard("cannon")));
        }
    }

    // ---------------------------------------------------------------- Space Slug, Res Luk Ra'auf (printed)

    @Test
    public void ResLukRaaufPrintedCountsOpponentsBountyHunterToo() {
        for (String id : new String[]{"4_146", "4_146o"}) {
            // Dark Side initiates against a Light Side character who is a bounty hunter (by a modifier), defending alone
            var scn = ground(Map.of("hunter", "1_19"), Map.of("luk", id, "vader", "1_168"));
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("hunter"), scn.GetDSCard("vader"));
            scn.ApplyAdHocModifier(new KeywordModifier(scn.GetDSCard("vader"), scn.GetLSCard("hunter"), Keyword.BOUNTY_HUNTER));
            assertTrue(Filters.bounty_hunter.accepts(scn.game(), scn.GetLSCard("hunter")));
            scn.MoveCardsToDSHand(scn.GetDSCard("luk"));
            scn.EnsureDSForcePile(2);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            assertEquals(id, id.endsWith("o"), scn.DSCardPlayAvailable(scn.GetDSCard("luk")));
        }
    }

    @Test
    public void SpaceSlugPrintedOwnerChoosesWhetherTheVictimIsEatenOrRelocated() {
        for (String id : new String[]{"4_112", "4_112o", "4_6", "4_6o"}) {
            boolean light = id.startsWith("4_6");
            var slugCard = Map.of("slug", id);
            // Space Slug attacks its owner's starfighter: Light Side's X-wing or Dark Side's TIE Fighter
            var ls = new HashMap<>(Map.of("one", "4_82", "cave", "4_83", "xwing", "1_146"));
            var ds = new HashMap<>(Map.of("system", "1_289", "tie", "1_304"));
            (light ? ls : ds).putAll(slugCard);
            var scn = ground(ls, ds);
            var slug = light ? scn.GetLSCard("slug") : scn.GetDSCard("slug");
            var victim = light ? scn.GetLSCard("xwing") : scn.GetDSCard("tie");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("system"));
            scn.MoveLocationToTable(scn.GetLSCard("one"));
            scn.MoveLocationToTable(scn.GetLSCard("cave"));
            if (light)
                scn.SkipToLSTurn(Phase.CONTROL);
            else
                scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToLocation(scn.GetLSCard("one"), slug, victim);
            advance(scn, Phase.BATTLE);
            if (light) {
                scn.PrepareLSDestiny(7);
                scn.LSUseCardAction(slug, "attack");
            }
            else {
                scn.PrepareDSDestiny(7);
                scn.DSUseCardAction(slug, "attack");
            }
            boolean asked = false;
            for (int i = 0; i < 40 && scn.GetCurrentDecision() != null && !asked; ++i) {
                asked = scn.GetCurrentDecision().getText().contains("instead of eaten");
                if (!asked)
                    scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertTrue(id, asked);
            String owner = light ? scn.LS : scn.DS;
            assertEquals(id, id.endsWith("o"), scn.GetDecidingPlayer().equals(owner));
        }
    }

    // ---------------------------------------------------------------- Artillery Remote

    /** A Rebel Trooper with the remote; Golan Laser Battery and Atgar Laser Cannon are at the docking bay. */
    private static VirtualTableScenario artillery(String id, boolean warriorAtDockingBay) {
        var scn = ground(Map.of("remote", id, "golan", "3_75", "atgar", "3_72", "talz", "1_31", "cantina", "1_128", "eg4", "4_13", "warrior", "1_28"),
                Map.of("walker", "104_5", "bay", "1_291", "trooper", "1_194"));
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(bay, scn.GetDSCard("trooper"), scn.GetDSCard("walker"), scn.GetLSCard("talz"), scn.GetLSCard("eg4"));
        scn.MoveCardsToLocation(warriorAtDockingBay ? bay : scn.GetLSCard("cantina"), scn.GetLSCard("warrior"));
        scn.AttachCardsTo(scn.GetLSCard("warrior"), scn.GetLSCard("remote"));
        scn.AttachCardsTo(bay, scn.GetLSCard("golan"), scn.GetLSCard("atgar"));
        return scn;
    }

    /** Fires the chosen weapon at the target, by the warrior if he may be chosen, otherwise by nobody. */
    private static void fire(VirtualTableScenario scn, PhysicalCardImpl warrior, PhysicalCardImpl target) {
        if (scn.LSDecisionAvailable("Choose character to fire")) {
            if (scn.LSHasCardChoiceAvailable(warrior)) scn.LSChooseCard(warrior);
            else scn.LSPass();
        }
        assertTrue(scn.LSHasCardChoiceAvailable(target));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void ArtilleryRemotePrintedWeaponFiresByItself() {
        for (String id : new String[]{"3_28", "3_28o"}) {
            for (boolean present : new boolean[]{false, true}) {
                var scn = artillery(id, present);
                var bay = scn.GetDSCard("bay");
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.LSActivateForceCheat(8);
                scn.LSInitiateBattle(bay);
                scn.PassAllResponses();
                scn.PrepareLSDestiny(0);
                scn.LSUseCardAction(scn.GetLSCard("golan"));
                fire(scn, scn.GetLSCard("warrior"), scn.GetDSCard("trooper"));
                scn.DSPass();
                assertTrue(id, scn.AwaitingLSWeaponsSegmentActions());
                // Current text: the warrior with the remote fires, and he has fired his one weapon of this battle
                assertEquals(id, !id.equals("3_28"), scn.LSCardActionAvailable(scn.GetLSCard("atgar")));
                if (!id.equals("3_28")) {
                    int force = scn.GetLSForcePileCount();
                    scn.LSUseCardAction(scn.GetLSCard("atgar"));
                    fire(scn, scn.GetLSCard("warrior"), scn.GetDSCard("walker"));
                    assertTrue(id, scn.GetLSForcePileCount() < force);
                    assertTrue(id, scn.AwaitingDSWeaponsSegmentActions());
                }
            }
        }
    }

    @Test
    public void ArtilleryRemotePrintedWarriorDoesNotFireTheWeaponInTheControlPhase() {
        for (String id : new String[]{"3_28", "3_28o"}) {
            var scn = artillery(id, false);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSActivateForceCheat(4);
            assertTrue(id, scn.LSCardActionAvailable(scn.GetLSCard("remote"), "Fire"));
            scn.PrepareLSDestiny(7);
            scn.LSUseCardAction(scn.GetLSCard("remote"), "Fire");
            scn.LSChooseCard(scn.GetLSCard("golan"));
            assertEquals(id, id.equals("3_28"), scn.LSHasCardChoiceAvailable(scn.GetLSCard("warrior")));
            fire(scn, scn.GetLSCard("warrior"), scn.GetDSCard("trooper"));
            assertTrue(id, lost(scn.GetDSCard("trooper")));
            scn.DSPass();
            assertFalse(id, scn.LSCardActionAvailable(scn.GetLSCard("remote"), "Fire"));
        }
    }

    @Test
    public void ArtilleryRemoteDeploysOnYourOwnWarriorOnly() {
        for (String id : new String[]{"3_28", "3_28o"}) {
            var scn = ground(Map.of("remote", id, "warrior", "1_28"), Map.of("trooper", "1_194"));
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("warrior"), scn.GetDSCard("trooper"));
            scn.MoveCardsToLSHand(scn.GetLSCard("remote"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(scn.GetLSCard("remote"));
            assertTrue(id, scn.LSHasCardChoiceAvailable(scn.GetLSCard("warrior")));
            assertFalse(id, scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
            scn.LSChooseCard(scn.GetLSCard("warrior"));
            scn.PassAllResponses();
            assertTrue(id, scn.IsAttachedTo(scn.GetLSCard("warrior"), scn.GetLSCard("remote")));
        }
    }

    // ---------------------------------------------------------------- Spice Mines Of Kessel

    @Test
    public void SpiceMinesOfKesselRevisedKeepsTheCaptiveWhenTheTrooperIsLost() {
        for (String id : new String[]{"2_125", "2_125o", "52_125"}) {
            // Vader escorts Luke; the targeted trooper is at another site
            var scn = ground(Map.of("luke", "1_19"), Map.of("mines", id, "kessel", "1_288", "vader", "1_168", "trooper", "1_194"));
            var luke = scn.GetLSCard("luke");
            var trooper = scn.GetDSCard("trooper");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("kessel"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), luke);
            scn.CaptureCardWith(scn.GetDSCard("vader"), luke);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
            scn.MoveCardsToDSHand(scn.GetDSCard("mines"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("mines"));
            for (var card : List.of(scn.GetDSCard("kessel"), luke, trooper)) {
                if (scn.DSHasCardChoiceAvailable(card))
                    scn.DSChooseCard(card);
            }
            settle(scn);
            assertEquals(id, trooper, scn.GetDSCard("mines").getTargetedCard(scn.gameState(), TargetId.UTINNI_EFFECT_TARGET_2));
            assertTrue(id, luke.isCaptive());
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSExecuteAdHocEffect(luke, new LoseCardFromTableEffect(
                    new TopLevelGameTextAction(scn.GetDSCard("vader"), 1), trooper));
            // Loses the trooper; Light Side chooses how a released captive is released
            for (int i = 0; i < 20 && !scn.GetCurrentDecision().getText().contains("action or Pass"); ++i) {
                if (scn.GetCurrentDecision().getText().contains("elease") && !scn.GetCurrentDecision().getText().contains("esponse"))
                    scn.PlayerDecided(scn.GetDecidingPlayer(), "0");
                else
                    settle(scn);
            }
            assertTrue(id, lost(trooper));
            assertEquals(id + " " + scn.GetCurrentDecision().getText(), id.equals("52_125"), luke.isCaptive());
        }
    }
}
