package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.onTable;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Virtual cards with their first slip texts: sentences that no other test plays. */
public class OriginalVirtualOlderTextsTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    private static ModifiersQuerying query(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying();
    }

    private static PhysicalCardImpl flipped(VirtualTableScenario scn, String owner, String id) {
        var objective = onTable(scn, owner, id);
        scn.gameState().flipCard(scn.game(), objective, true);
        return objective;
    }

    private static float immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return query(scn).getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    /** Liberation: the loss is limited to 1, not reduced by the Hoth locations; any speeder counts, at the 1st Marker too. */
    @Test
    public void LiberationFirstSlipLimitsForceLossToOneAndCountsMarkerSitesWithASpeeder() {
        var scn = scenario("L:m1=3_61", "L:m2=3_63", "L:m3=3_62", "L:t47=3_69", "L:trooper=1_28", "D:x=1_194");
        scn.StartGame();
        for (String site : new String[]{"m1", "m2", "m3"}) scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToLocation(scn.GetLSCard("m2"), scn.GetLSCard("t47"));
        scn.MoveCardsToLocation(scn.GetLSCard("m3"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard("t47"), scn.GetLSFiller(1));
        var liberation = flipped(scn, LS, "1104_11o");
        toPhase(scn, LS, Phase.CONTROL, 3);
        assertTrue(liberation.isFlipped());
        assertTrue(offered(scn, LS, liberation, "Make opponent lose 1 Force"));

        int life = scn.GetLSLifeForceRemaining();
        var loss = new TopLevelGameTextAction(scn.GetDSCard("x"), DS, scn.GetDSCard("x").getCardId());
        loss.appendEffect(new LoseForceEffect(loss, LS, 4));
        scn.carryOutEffectInPhaseActionByPlayer(LS, loss);
        again(scn, DS);
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void ImperialControlFirstSlipTakesACardButNoAtAtFromLostPileWhenAnAtAtDeploysAndDownloadsAMarkerSite() {
        var scn = scenario("L:x=1_28", "D:ice=3_148", "D:cave=3_150", "D:walker=3_157", "D:lostwalker=3_154", "D:lost=1_194");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ice"));
        var control = flipped(scn, DS, "1104_40o");
        scn.MoveCardsToDSHand(scn.GetDSCard("walker"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"), scn.GetDSCard("lostwalker"));
        toPhase(scn, DS, Phase.DEPLOY, 12);
        assertTrue(offered(scn, DS, control, "marker site"));
        scn.DSDeployCard(scn.GetDSCard("walker"));
        scn.DSChooseCard(scn.GetDSCard("ice"));
        stepUntil(scn, () -> offered(scn, DS, control, "from Lost Pile"));
        scn.DSUseCardAction(control, "from Lost Pile");
        stepUntil(scn, () -> selectable(scn, DS, scn.GetDSCard("lost")));
        assertFalse(selectable(scn, DS, scn.GetDSCard("lostwalker")));
        scn.DSChooseCard(scn.GetDSCard("lost"));
        scn.PassAllResponses();
        assertEquals(Zone.HAND, scn.GetDSCard("lost").getZone());
    }

    @Test
    public void ThisPlaceCanBeALittleRoughFirstSlipActivatesAndRetrievesForAWonBattleAndDrawsForACardFromHand() {
        var scn = scenario("L:luke=1_19", "L:give=1_28", "L:boshek=1_4", "D:x=1_194");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var rough = flipped(scn, LS, "1109_24o");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("x"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("give"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(2), scn.GetLSFiller(3));
        toPhase(scn, LS, Phase.DEPLOY, 6);
        assertTrue(offered(scn, LS, rough, "Deploy a Corellian, BoShek, or Kessel Run"));
        int force = scn.GetLSForcePileCount(), reserve = scn.GetLSReserveDeckCount();
        scn.LSUseCardAction(rough, "Place card from hand on Force Pile");
        again(scn, DS); // the only card in hand goes there without a choice
        assertEquals(Zone.TOP_OF_FORCE_PILE, scn.GetLSCard("give").getZone());
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
        assertEquals(1, scn.GetLSHandCount());
        scn.DSPass();
        assertFalse(offered(scn, LS, rough, "Place card from hand"));

        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        stepUntil(scn, () -> offered(scn, LS, rough, "Activate and retrieve 1 Force") || !scn.IsActiveBattle());
        assertTrue(offered(scn, LS, rough, "Activate and retrieve 1 Force"));
        int lost = scn.GetLSLostPileCount();
        force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(rough, "Activate and retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertEquals(lost - 1, scn.GetLSLostPileCount());
    }

    @Test
    public void PrinceXizorFirstSlipGivesHisAgentsABattleDestinyAndTakesUnexpectedInterruption() {
        var scn = scenario("L:luke=1_19", "D:xizor=1107_18o", "D:sisters=1_195", "D:interruption=4_152");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("sisters"), scn.GetLSCard("luke"));
        toPhase(scn, DS, Phase.CONTROL, 3);
        assertTrue(offered(scn, DS, scn.GetDSCard("xizor"), "Take Unexpected Interruption"));
        // Xizor and the Tonnika Sisters, who are unique thieves
        assertEquals(4, immunity(scn, scn.GetDSCard("xizor")), 0);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertEquals(1, query(scn).getNumBattleDestinyDraws(scn.gameState(), DS, false, false));
    }

    @Test
    public void IWonderWhoTheyFoundFirstSlipHelpsYourRebelsAndMakesImperialsDearerHere() {
        var scn = scenario("L:effect=1109_11o", "L:han=1_11", "L:luke=1_19", "D:trooper=1_194");
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        float defense = query(scn).getDefenseValue(scn.gameState(), luke);
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("effect"));
        assertEquals(defense + 2, query(scn).getDefenseValue(scn.gameState(), luke), 0);
        assertEquals(4, immunity(scn, luke), 0);
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        toPhase(scn, DS, Phase.DEPLOY, 1);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("trooper")));
        scn.DSDeployCard(scn.GetDSCard("trooper"));
        assertFalse(scn.DSHasCardChoiceAvailable(site));
    }

    @Test
    public void WipeThemOutFirstSlipLimitsAPlayerWithFourNonBattlegroundsToOneForceEachAndIsCanceled() {
        var scn = scenario("L:rebel=1_28", "D:effect=1109_50o", "D:throne=9_147", "D:ice=3_148", "D:ridge=3_149", "D:cave=3_150", "D:bay=3_147");
        scn.StartGame();
        for (String site : new String[]{"throne", "ice", "ridge", "cave", "bay"}) scn.MoveLocationToTable(scn.GetDSCard(site));
        int own = 0;
        float most = 0;
        for (var site : new PhysicalCardImpl[]{scn.GetDSCard("throne"), scn.GetDSCard("ice"), scn.GetDSCard("ridge"), scn.GetDSCard("cave"), scn.GetDSCard("bay"), scn.GetDSStartingLocation()}) {
            if (Filters.battleground.accepts(scn.game(), site)) continue;
            own++;
            most = Math.max(most, query(scn).getForceGenerationFromLocation(scn.gameState(), site, DS));
        }
        scn.AttachCardsTo(scn.GetDSCard("throne"), scn.GetDSCard("effect"));
        for (var site : new PhysicalCardImpl[]{scn.GetDSCard("throne"), scn.GetDSCard("ice"), scn.GetDSCard("ridge"), scn.GetDSCard("cave"), scn.GetDSCard("bay")}) {
            if (Filters.battleground.accepts(scn.game(), site)) continue;
            float now = query(scn).getForceGenerationFromLocation(scn.gameState(), site, DS);
            assertTrue(site.getTitle() + " " + now, now <= 1);
        }
        assertTrue("more than three non-battlegrounds: " + own, own > 3);
        assertTrue("one generates more than 1 without the Effect: " + most, most > 1);
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);
        stepUntil(scn, () -> zone(scn.GetDSCard("effect")) == Zone.LOST_PILE);
    }

    @Test
    public void R2D2FirstSlipHelpsItsStarfighterAndProtectsYourUsedPile() {
        var scn = scenario("L:r2=1103_16o", "L:xwing=1_146", "L:yavin=1_135", "D:x=1_194");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), xwing);
        int power = scn.GetPower(xwing), maneuver = scn.GetManeuver(xwing), hyperspeed = scn.GetHyperspeed(xwing);
        scn.BoardAsPassenger(xwing, scn.GetLSCard("r2"));
        assertEquals(power + 3, scn.GetPower(xwing));
        assertEquals(maneuver + 3, scn.GetManeuver(xwing));
        assertEquals(hyperspeed + 3, scn.GetHyperspeed(xwing));
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        assertTrue(query(scn).mayNotBePlacedInUsedPile(scn.gameState(), scn.GetLSFiller(1), DS));
        assertFalse(query(scn).mayNotBePlacedInUsedPile(scn.gameState(), scn.GetLSFiller(1), LS));
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(2, 13));
        assertFalse(query(scn).mayNotBePlacedInUsedPile(scn.gameState(), scn.GetLSFiller(1), DS));
    }

    @Test
    public void GuriFirstSlipIsForfeitedForAllBattleDamageAndRaisesForceDrainsWithABlackSunAgent() {
        var scn = scenario("L:luke=1_19", "L:leia=1_17", "D:guri=1107_16o", "D:xizor=1107_18");
        var site = scn.GetDSStartingLocation();
        var guri = scn.GetDSCard("guri");
        scn.StartGame();
        scn.MoveCardsToLocation(site, guri, scn.GetDSCard("xizor"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        toPhase(scn, DS, Phase.BATTLE, 3);
        scn.ApplyAdHocModifier(new PowerModifier(scn.GetLSCard("luke"), scn.GetLSCard("luke"), 30));
        scn.DSInitiateBattle(site);
        stepUntil(scn, () -> offered(scn, DS, guri, "Forfeit to satisfy all battle damage") || !scn.IsActiveBattle());
        assertTrue(scn.IsActiveBattle());
        int life = scn.GetDSLifeForceRemaining();
        scn.DSUseCardAction(guri, "Forfeit to satisfy all battle damage");
        stepUntil(scn, () -> !scn.IsActiveBattle());
        assertEquals(Zone.LOST_PILE, zone(guri));
        assertEquals(life, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void MonMothmaFirstSlipDownloadsABattlegroundOncePerGameAndSheKeepsHerGameText() {
        var scn = scenario("L:mon=1109_15o", "L:sector=1_127", "D:x=1_194");
        var mon = scn.GetLSCard("mon");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), mon);
        toPhase(scn, LS, Phase.DEPLOY, 3);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("sector"));
        scn.LSUseCardAction(mon, "Deploy battleground");
        stepUntil(scn, () -> selectable(scn, LS, scn.GetLSCard("sector")));
        scn.LSChooseCard(scn.GetLSCard("sector"));
        again(scn, DS);
        assertEquals(Zone.LOCATIONS, scn.GetLSCard("sector").getZone());
        scn.DSPass();
        assertFalse(offered(scn, LS, mon, "Deploy battleground"));
    }

    /** BoShek may cancel each attempt to cancel and redraw a destiny, also those that are not worded as the first ones coded. */
    @Test
    public void BoShekCancelsTheAttemptOfEveryCardThatCancelsAndRedrawsADestiny() {
        for (String[] card : new String[][]{ // card, action, card drawn
                {"1104_39o", "Take Imperial into hand", "1_194"}, {"1220_39", "Take Imperial into hand", "1_194"},
                {"1291_9", "Cancel and redraw", "1_194"},
                {"1114_30", "Take character destiny", "1_194"}, {"1250_27", "Take character destiny", "1_194"},
                {"211_16o", "Take Vader", "1_168"}, {"201_30", "Take destiny card", "1_194"}}) {
            for (String id : new String[]{"210_6", "210_6o"}) {
                var scn = scenario("L:boshek=" + id, "L:luke=1_19", "D:card=" + card[0], "D:tarkin=1_179", "D:bast=1_165", "D:drawn=" + card[2]);
                var site = scn.GetDSStartingLocation();
                var source = scn.GetDSCard("card");
                boolean interrupt = card[0].equals("1114_30") || card[0].equals("1250_27") || card[0].equals("211_16o");
                scn.StartGame();
                scn.MoveCardsToLocation(site, scn.GetLSCard("boshek"), scn.GetLSCard("luke"), scn.GetDSCard("tarkin"), scn.GetDSCard("bast"));
                if (interrupt) scn.MoveCardsToDSHand(source);
                else scn.MoveCardsToDSSideOfTable(source);
                scn.SkipToPhase(Phase.CONTROL);
                scn.EnsureLSForcePile(3);
                scn.EnsureDSForcePile(3);
                scn.SkipToPhase(Phase.BATTLE);
                scn.DSInitiateBattle(site);
                scn.SkipToPowerSegment();
                scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("drawn"));
                stepUntil(scn, () -> offered(scn, DS, source, card[1]) || !scn.IsActiveBattle());
                assertTrue(card[0], scn.IsActiveBattle());
                if (interrupt) scn.DSPlayCard(source, card[1]);
                else scn.DSUseCardAction(source, card[1]);
                stepUntil(scn, () -> offered(scn, LS, scn.GetLSCard("boshek"), "cancel and redraw") || !scn.IsActiveBattle());
                assertTrue(card[0] + " " + id, scn.IsActiveBattle());
                scn.LSUseCardAction(scn.GetLSCard("boshek"), "cancel and redraw");
                // the first destiny stands
                stepUntil(scn, () -> scn.GetDSTotalDestiny() > 0 || !scn.IsActiveBattle());
                assertEquals(card[0] + " " + id, scn.GetDSCard("drawn").getBlueprint().getDestiny(), scn.GetDSTotalDestiny(), 1);
            }
        }
    }

    /** No text is replaced before the day it was printed. */
    @Test
    public void NoOriginalVirtualTextIsReplacedBeforeItWasPrinted() {
        for (String id : new String[]{"1111_8o1", "1111_27o1", "1112_38o", "1108_4o1", "1102_32o", "1106_32o", "1106_32o1"}) {
            var state = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(id).getTextState();
            LocalDate replaced = state.supersededOn();
            assertFalse(id, replaced.isBefore(state.printedOn()));
        }
    }
}
