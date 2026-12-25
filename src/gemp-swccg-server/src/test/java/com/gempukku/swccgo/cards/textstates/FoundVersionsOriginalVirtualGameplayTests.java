package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.FoundVersionsGameplayTests.offered;
import static com.gempukku.swccgo.cards.textstates.FoundVersionsGameplayTests.passUntilOffered;
import static com.gempukku.swccgo.cards.textstates.FoundVersionsGameplayTests.power;
import static com.gempukku.swccgo.cards.textstates.FoundVersionsGameplayTests.scenario;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Played tests of the older Original Virtual slips in FoundVersionsTable, each against the bare (2006) slip. */
public class FoundVersionsOriginalVirtualGameplayTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    private static ModifiersQuerying query(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying();
    }

    private static float forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return query(scn).getForfeit(scn.gameState(), card);
    }

    private static float deployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        return query(scn).getDeployCost(scn.gameState(), card, card, target, false, null, false, 0, null, true);
    }

    private static float immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return query(scn).getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private static boolean first(String id) {
        return id.endsWith("o");
    }

    // ---- Characters

    @Test
    public void TanusSpijekFirstSlipDeploysFreeToOpponentsNonBattlegroundAndCostsTwoElsewhere() {
        for (String id : new String[]{"1108_18", "1108_18o"}) {
            var scn = scenario(Map.of("tanus", id), Map.of("throne", "9_147"));
            var tanus = scn.GetLSCard("tanus");
            var throne = scn.GetDSCard("throne");
            scn.StartGame();
            scn.MoveLocationToTable(throne);
            scn.MoveCardsToLSHand(tanus);
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, first(id) ? 2 : 3, deployCost(scn, tanus, scn.GetLSStartingLocation()), 0);
            assertEquals(id, first(id) ? 0 : 3, deployCost(scn, tanus, throne), 0);
        }
    }

    @Test
    public void PrinceXizorFirstSlipCountsBlackSunAgentsForHisImmunity() {
        for (String id : new String[]{"1107_18", "1107_18o"}) {
            var scn = scenario(Map.of(), Map.of("xizor", id, "guri", "10_41", "labria", "1_184"));
            var xizor = scn.GetDSCard("xizor");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, xizor);
            assertEquals(id, first(id) ? 2 : 4, immunity(scn, xizor), 0);
            scn.MoveCardsToLocation(site, scn.GetDSCard("guri"));
            assertEquals(id, 4, immunity(scn, xizor), 0);
            scn.MoveCardsToLocation(site, scn.GetDSCard("labria")); // an information broker
            assertEquals(id, first(id) ? 6 : 4, immunity(scn, xizor), 0);
        }
    }

    @Test
    public void GuriFirstSlipAddsABattleDestinyOnlyInBattleWithXizor() {
        for (String id : new String[]{"1107_16", "1107_16o"}) {
            var scn = scenario(Map.of("luke", "1_19"), Map.of("guri", id, "xizor", "1107_18"));
            var guri = scn.GetDSCard("guri");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            assertEquals(id, first(id) ? 3 : 4, guri.getBlueprint().getDeployCost(), 0);
            scn.MoveCardsToLocation(site, guri, scn.GetDSCard("xizor"), scn.GetLSCard("luke"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSActivateForceCheat(3);
            scn.DSInitiateBattle(site);
            int withXizor = query(scn).getNumBattleDestinyDraws(scn.gameState(), DS, false, false);
            assertEquals(id, first(id) ? 1 : 0, withXizor);
        }
    }

    @Test
    public void UrorrurrrFirstSlipHelpsHimselfWithoutAnotherTuskenRaider() {
        for (String id : new String[]{"1108_46", "1108_46o"}) {
            var scn = scenario(Map.of(), Map.of("leader", id));
            var leader = scn.GetDSCard("leader");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leader);
            assertEquals(id, first(id) ? 9 : 4, forfeit(scn, leader), 0);
            scn.MoveCardsToDSHand(scn.GetDSFiller(1));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(id, first(id), offered(scn, leader, "Force Pile"));
        }
    }

    @Test
    public void PadmeFirstSlipMakesLukeDestinyPlusTwoAndTakesHimForFreeTwice() {
        for (String id : new String[]{"1111_13", "1111_13o"}) {
            var scn = scenario(Map.of("padme", id, "luke", "1_19", "leia", "1_17"), Map.of());
            var padme = scn.GetLSCard("padme");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), padme);
            float printed = luke.getBlueprint().getDestiny();
            assertEquals(id, printed + (first(id) ? 2 : 0), query(scn).getDestiny(scn.gameState(), luke), 0);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, first(id), offered(scn, padme, "Take"));
            if (first(id)) {
                scn.MoveCardsToTopOfReserveDeck(LS, scn.GetLSCard("leia"));
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(padme, "Take");
                scn.LSChooseCard(scn.GetLSCard("leia"));
                scn.PassAllResponses();
                assertInZone(Zone.HAND, scn.GetLSCard("leia"));
                assertEquals(force, scn.GetLSForcePileCount());
            }
        }
    }

    @Test
    public void HanSoloFirstSlipTakesTheFirstWeaponsActionForAWholeTurnOfOpponent() {
        for (String id : new String[]{"1110_4", "1110_4o"}) {
            var scn = scenario(Map.of("han", id), Map.of());
            var han = scn.GetLSCard("han");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertFalse(id, offered(scn, han, "weapons segment"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.LSActivateForceCheat(2);
            scn.DSPass();
            assertEquals(id, first(id), offered(scn, han, "weapons segment"));
            if (first(id)) {
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(han, "weapons segment");
                scn.PassAllResponses();
                assertEquals(force - 1, scn.GetLSForcePileCount());
            }
        }
    }

    @Test
    public void ChiefChirpaFirstSlipIsSafeOnlyWithAnotherEwok() {
        for (String id : new String[]{"1109_3", "1109_3o"}) {
            var scn = scenario(Map.of("chirpa", id, "wicket", "8_32"), Map.of("vader", "1_168"));
            var chirpa = scn.GetLSCard("chirpa");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, chirpa, scn.GetDSCard("vader"));
            assertEquals(id, first(id), com.gempukku.swccgo.filters.Filters.canBeTargetedBy(scn.GetDSCard("vader")).accepts(scn.game(), chirpa));
            scn.MoveCardsToLocation(site, scn.GetLSCard("wicket"));
            assertFalse(id, com.gempukku.swccgo.filters.Filters.canBeTargetedBy(scn.GetDSCard("vader")).accepts(scn.game(), chirpa));
        }
    }

    @Test
    public void JabbaTheHuttFirstSlipDoublesEveryOtherAlienForTwoLostForce() {
        for (String id : new String[]{"1108_37", "1108_37o"}) {
            var scn = scenario(Map.of("luke", "1_19"), Map.of("jabba", id, "ephant", "6_101", "labria", "1_184"));
            var jabba = scn.GetDSCard("jabba");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, jabba, scn.GetDSCard("ephant"), scn.GetDSCard("labria"), scn.GetLSCard("luke"));
            if (first(id)) assertEquals(4, immunity(scn, jabba), 0);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSActivateForceCheat(5);
            scn.DSInitiateBattle(site);
            scn.PassBattleStartResponses();
            if (!first(id))
                continue;
            float before = power(scn, scn.GetDSCard("ephant")) + power(scn, scn.GetDSCard("labria"));
            int lost = scn.GetDSLostPileCount();
            assertTrue(offered(scn, jabba, "Double power of all"));
            scn.DSUseCardAction(jabba, "Double power of all");
            for (int i = 0; i < 12 && scn.GetDSLostPileCount() < lost + 2; ++i) {
                if (scn.AwaitingDSForceLossPayment()) scn.DSPayForceLossFromReserveDeck();
                else if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
                else scn.DSPass();
            }
            scn.PassAllResponsesUntil("weapons segment");
            assertEquals(lost + 2, scn.GetDSLostPileCount());
            assertEquals(2 * before, power(scn, scn.GetDSCard("ephant")) + power(scn, scn.GetDSCard("labria")), 0);
        }
    }

    // ---- Effects: where and when they deploy

    /** id, a card that must be on table, and whether the bare card / the first slip may deploy without it */
    @Test
    public void EffectsOfTheFirstSlipsDeployWithoutTheirObjective() {
        for (String id : new String[]{"1108_24", "1108_24o"}) {
            var scn = scenario(Map.of("effect", id), Map.of());
            scn.StartGame();
            scn.MoveCardsToLSHand(scn.GetLSCard("effect"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, first(id), scn.LSDeployAvailable(scn.GetLSCard("effect")));
        }
        for (String id : new String[]{"1110_10", "1110_10o"}) {
            var scn = scenario(Map.of(), Map.of("effect", id));
            scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("effect"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            assertEquals(id, first(id), scn.DSDeployAvailable(scn.GetDSCard("effect")));
        }
    }

    @Test
    public void EffectsOfSetNineDeployFreeAtFirst() {
        for (String[] row : new String[][]{{"1109_5", "1_17"}, {"1109_11", "1_11"}, {"1109_20", "2_3"}}) {
            for (String id : new String[]{row[0], row[0] + "o"}) {
                var scn = scenario(Map.of("effect", id, "host", row[1]), Map.of());
                var effect = scn.GetLSCard("effect");
                var host = scn.GetLSCard("host");
                scn.StartGame();
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), host);
                scn.MoveCardsToLSHand(effect);
                scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(4));
                scn.SkipToLSTurn(Phase.CONTROL);
                scn.DrainLSForcePileTo(0);
                scn.SkipToPhase(Phase.DEPLOY);
                assertEquals(id, first(id), scn.LSDeployAvailable(effect));
                if (!first(id))
                    continue;
                int hand = scn.GetLSHandCount(), force = scn.GetLSForcePileCount(), lost = scn.GetLSLostPileCount();
                scn.LSDeployCard(effect);
                scn.LSChooseCard(host);
                if (id.equals("1109_20o")) assertTrue(passUntilOffered(scn, effect, "Activate")); else scn.PassAllResponses();
                if (id.equals("1109_20o")) {
                    scn.LSUseCardAction(effect, "Activate");
                    scn.PassAllResponses();
                    assertEquals(force + 2, scn.GetLSForcePileCount());
                }
                else if (id.equals("1109_11o"))
                    assertEquals(hand - 1 + 2, scn.GetLSHandCount());
                else
                    assertEquals(lost - 2, scn.GetLSLostPileCount());
                assertTrue(id, scn.IsAttachedTo(host, effect));
            }
        }
    }

    @Test
    public void YerkaMigFirstSlipDeploysOnTheAudienceChamber() {
        for (String id : new String[]{"1108_25", "1108_25o"}) {
            var scn = scenario(Map.of("effect", id, "chamber", "6_81"), Map.of());
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("chamber"));
            scn.MoveCardsToLSHand(scn.GetLSCard("effect"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, first(id), scn.LSDeployAvailable(scn.GetLSCard("effect")));
        }
    }

    @Test
    public void WipeThemOutFirstSlipNeedsAThroneRoomAndStopsYourPermanentWeapons() {
        for (String id : new String[]{"1109_50", "1109_50o"}) {
            var scn = scenario(Map.of(), Map.of("effect", id, "throne", "9_147"));
            var effect = scn.GetDSCard("effect");
            scn.StartGame();
            scn.MoveCardsToDSHand(effect);
            scn.SkipToDSTurn(Phase.DEPLOY);
            assertEquals(id, !first(id), scn.DSDeployAvailable(effect));
            scn.MoveLocationToTable(scn.GetDSCard("throne"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.SkipToDSTurn(Phase.DEPLOY);
            assertTrue(id, scn.DSDeployAvailable(effect));
        }
    }

    // ---- Effects: what they do

    @Test
    public void DenOfThievesFirstSlipHelpsSmugglersAndPlottersAddForce() {
        for (String id : new String[]{"1108_31", "1108_31o"}) {
            var scn = scenario(Map.of(), Map.of("effect", id, "ponda", "1_190"));
            var ponda = scn.GetDSCard("ponda");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ponda);
            float before = forfeit(scn, ponda);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
            assertEquals(id, before + (first(id) ? 1 : 0), forfeit(scn, ponda), 0);
        }
    }

    @Test
    public void EstablishControlFirstSlipMakesAliensForfeitMinusThree() {
        for (String id : new String[]{"1111_20", "1111_20o"}) {
            var scn = scenario(Map.of("talz", "1_31"), Map.of("effect", id));
            var talz = scn.GetLSCard("talz");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), talz);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
            assertEquals(id, first(id) ? 1 : 4, forfeit(scn, talz), 0);
        }
    }

    @Test
    public void EmperorsPowerFirstSlipChargesOpponentForEachOfTheirCharacters() {
        for (String id : new String[]{"1111_18", "1111_18o"}) {
            var scn = scenario(Map.of("luke", "1_19", "talz", "1_31"), Map.of("effect", id, "system", "12_165", "emperor", "9_109", "trooper", "1_194"));
            var effect = scn.GetDSCard("effect");
            var site = scn.GetLSStartingLocation();
            var system = scn.GetDSCard("system");
            var emperor = scn.GetDSCard("emperor");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("talz"), scn.GetDSCard("trooper"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
            scn.MoveCardsToDSHand(effect);
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.DSDeployCard(effect);
            scn.DSChooseCard(first(id) ? system : emperor);
            scn.PassAllResponses();
            assertTrue(id, scn.IsAttachedTo(first(id) ? system : emperor, effect));
            assertEquals(id, first(id) ? 3 : 1, query(scn).getInitiateBattleCost(scn.gameState(), site, LS, false), 0);
            assertEquals(id, 1, query(scn).getInitiateBattleCost(scn.gameState(), site, DS, false), 0);
        }
    }

    @Test
    public void LetsKeepALittleOptimismHereFirstSlipStopsForceDrainsAtTheStrongestCharacter() {
        for (String id : new String[]{"1111_8", "1111_8o"}) {
            var scn = scenario(Map.of("effect", id, "luke", "1_19", "other", "1_133"), Map.of("vader", "1_168", "tarkin", "1_179"));
            var effect = scn.GetLSCard("effect");
            var vader = scn.GetDSCard("vader");
            var luke = scn.GetLSCard("luke");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("other"));
            scn.MoveCardsToLocation(site, luke);
            scn.MoveCardsToLocation(scn.GetLSCard("other"), vader, scn.GetDSCard("tarkin"));
            scn.MoveCardsToLSHand(effect);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSActivateForceCheat(4);
            scn.LSDeployCard(effect);
            for (int i = 0; i < 6 && effect.getZone() != Zone.ATTACHED; ++i) {
                if (scn.LSHasCardChoiceAvailable(luke)) scn.LSChooseCard(luke);
                else if (scn.LSHasCardChoiceAvailable(vader)) {
                    assertFalse(id, scn.LSHasCardChoiceAvailable(scn.GetDSCard("tarkin")));
                    scn.LSChooseCard(vader);
                }
                else scn.PassAllResponses();
            }
            assertTrue(id, scn.IsAttachedTo(luke, effect));
            assertEquals(id, first(id), query(scn).isProhibitedFromForceDrainingAtLocation(scn.gameState(), scn.GetLSCard("other"), DS));
        }
    }

    @Test
    public void EntrenchmentFirstSlipReplacesAForceDrainWithTheLightSideIcons() {
        var scn = scenario(Map.of("effect", "1109_8o", "luke", "1_19", "site", "1_133", "system", "1_126", "xwing", "1_146"), Map.of("vader", "1_168", "chamber", "6_162"));
        var effect = scn.GetLSCard("effect");
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(effect);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, effect);
        scn.SkipToDSTurn(Phase.CONTROL);
        int light = (int) query(scn).getForceIconCount(scn.gameState(), effect, chamber, Icon.LIGHT_FORCE);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(chamber);
        assertTrue(passUntilOffered(scn, effect, null));
        scn.LSUseCardAction(effect);
        for (int i = 0; i < 12 && scn.IsActiveForceDrain(); ++i) {
            if (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
            else if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
            else scn.DSPass();
        }
        assertEquals(life - light, scn.GetLSLifeForceRemaining());
    }

    // ---- Combat Readiness, Careful Planning: also Used Interrupts

    @Test
    public void CarefulPlanningAndCombatReadinessGoOnTopOfReserveDeckAsUsedInterrupts() {
        for (String id : new String[]{"1108_5", "1108_5o", "1108_5o1", "1108_30", "1108_30o", "1108_30o1"}) {
            boolean light = id.startsWith("1108_5"), used = id.contains("o");
            var scn = light ? scenario(Map.of("card", id), Map.of()) : scenario(Map.of(), Map.of("card", id));
            var card = light ? scn.GetLSCard("card") : scn.GetDSCard("card");
            scn.StartGame();
            if (light) scn.MoveCardsToLSHand(card); else scn.MoveCardsToDSHand(card);
            if (light) scn.SkipToLSTurn(Phase.DEPLOY); else scn.SkipToDSTurn(Phase.DEPLOY);
            assertEquals(id, used, light ? scn.LSCardPlayAvailable(card) : scn.DSCardPlayAvailable(card));
            if (!used)
                continue;
            if (light) scn.LSPlayCard(card); else scn.DSPlayCard(card);
            scn.PassAllResponses();
            assertEquals(id, card.getCardId(), (light ? scn.GetTopOfLSReserveDeck() : scn.GetTopOfDSReserveDeck()).getCardId());
        }
    }

    // ---- Starships and vehicles

    @Test
    public void TantiveIvFirstSlipCostsTheDarkSideIconsAtTheSystem() {
        var scn = scenario(Map.of("tantive", "1107_9o", "kessel", "1_126"), Map.of("coruscant", "12_165"));
        var tantive = scn.GetLSCard("tantive");
        scn.StartGame();
        scn.MoveCardsToLSHand(tantive);
        for (PhysicalCardImpl system : new PhysicalCardImpl[]{scn.GetLSCard("kessel"), scn.GetDSCard("coruscant")}) {
            scn.MoveLocationToTable(system);
            assertEquals(query(scn).getForceIconCount(scn.gameState(), tantive, system, Icon.DARK_FORCE), deployCost(scn, tantive, system), 0);
        }
    }

    @Test
    public void ChewiesAtStFirstSlipLetsChewieDeployFreeAboard() {
        for (String id : new String[]{"1109_2", "1109_2o"}) {
            var scn = scenario(Map.of("atst", id, "chewie", "2_3", "biggs", "1_3"), Map.of());
            var atst = scn.GetLSCard("atst");
            var chewie = scn.GetLSCard("chewie");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), atst);
            scn.MoveCardsToLSHand(chewie);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.DrainLSForcePileTo(0);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, first(id), scn.LSDeployAvailable(chewie));
            scn.BoardAsPilot(atst, scn.GetLSCard("biggs"));
            assertEquals(id, first(id) ? 0 : 4, immunity(scn, atst), 0);
            scn.BoardAsPilot(atst, chewie);
            assertEquals(id, 4, immunity(scn, atst), 0);
        }
    }

    // ---- Objectives: started from the deck, so that their starting cards deploy too

    /** Plays the objective and chooses its starting cards wherever a choice comes up. */
    static StartingSetup objective(boolean light, String id, String... cards) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                HashMap<String, String> all = new HashMap<>(Map.of("objective", id));
                for (String card : cards)
                    all.put("start-" + card, card);
                return all;
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 12; ++i) {
                    boolean chosen = false;
                    for (String card : cards) {
                        var start = light ? scn.GetLSCard("start-" + card) : scn.GetDSCard("start-" + card);
                        if (!chosen && (light ? scn.LSHasCardChoiceAvailable(start) : scn.DSHasCardChoiceAvailable(start))) {
                            if (light) scn.LSChooseCard(start); else scn.DSChooseCard(start);
                            chosen = true;
                        }
                    }
                    if (chosen)
                        continue;
                    if (light && scn.LSDecisionAvailable("capacity slot"))
                        scn.LSChoose("Pilot");
                    else if (light ? scn.LSDecisionAvailable("On which side") : scn.DSDecisionAvailable("On which side")) {
                        if (light) scn.LSDecided(0); else scn.DSDecided(0);
                    }
                    else if (light && scn.LSDecisionAvailable("Deploy ")) scn.LSChooseNo();
                    else if (!light && scn.DSAnyDecisionsAvailable() && !scn.DSDecisionAvailable("Activate")) scn.DSPass();
                    else if (!light && scn.LSDecisionAvailable("Verify")) scn.LSPass();
                }
            }
        };
    }

    static VirtualTableScenario withObjective(boolean light, StartingSetup objective, Map<String, String> yours) {
        return new VirtualTableScenario(new HashMap<>(light ? yours : Map.of()), new HashMap<>(light ? Map.of() : yours), 20, 20,
                light ? objective : StartingSetup.DefaultLSGroundLocation, light ? StartingSetup.DefaultDSGroundLocation : objective,
                StartingSetup.DeclineLSStartingInterrupt, StartingSetup.DeclineDSStartingInterrupt,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    private static boolean onTable(VirtualTableScenario scn, PhysicalCardImpl card) {
        return card.getZone().isInPlay();
    }

    @Test
    public void ImperialEntanglementsBansAdmiralsOrdersOnlySince2021() {
        for (String id : new String[]{"201_39", "201_39o", "201_39o1", "201_39o2", "201_39o3"}) {
            var scn = withObjective(false, objective(false, id, "12_175", "1_301", "1_293"), Map.of("orders", "9_92"));
            var orders = scn.GetDSCard("orders");
            scn.StartGame();
            assertEquals(id, scn.GetDSCard("objective").getBlueprintId(false));
            for (String start : new String[]{"12_175", "1_301", "1_293"})
                assertTrue(id + " " + start, onTable(scn, scn.GetDSCard("start-" + start)));
            scn.MoveCardsToDSHand(orders);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(1, scn.gameState().getPlayersLatestTurnNumber(DS));
            assertEquals(id, !id.equals("201_39") && !id.equals("201_39o2"), scn.DSDeployAvailable(orders));
            scn.SkipToDSTurn(Phase.DEPLOY);
            assertEquals(id, !id.equals("201_39"), scn.DSDeployAvailable(orders));
        }
    }

    @Test
    public void ImperialOccupationFirstSlipMakesAtAtsCheaperOnHothOnly() {
        for (String id : new String[]{"1104_40", "1104_40o"}) {
            var scn = withObjective(false, objective(false, id, "3_143", "3_148", "222_9"), Map.of("atat", "3_154", "site", "1_293"));
            var atat = scn.GetDSCard("atat");
            var site = scn.GetDSCard("site");
            scn.StartGame();
            for (String start : new String[]{"3_143", "3_148", "222_9"})
                assertTrue(id + " " + start, onTable(scn, scn.GetDSCard("start-" + start)));
            scn.MoveLocationToTable(site);
            scn.MoveCardsToDSHand(atat);
            assertEquals(scn.DescribeDecision(LS), Phase.ACTIVATE, scn.GetCurrentPhase());
            scn.SkipToPhase(Phase.CONTROL);
            scn.DrainDSForcePileTo(0);
            scn.DSActivateForceCheat(5); // printed deploy cost 6
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(5, scn.GetDSForcePileCount());
            assertTrue(id, scn.DSDeployAvailable(atat));
            scn.DSDeployCard(atat);
            assertTrue(id, scn.DSHasCardChoiceAvailable(scn.GetDSCard("start-3_148")));
            assertEquals(id, !first(id), scn.DSHasCardChoiceAvailable(site));
        }
    }

    @Test
    public void ImperialOccupationFirstSlipTakesTargetTheMainGeneratorIntoHand() {
        var scn = withObjective(false, objective(false, "1104_40o", "3_143", "3_148", "222_9"), Map.of("target", "3_115"));
        var target = scn.GetDSCard("target");
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(target);
        scn.DSUseCardAction(scn.GetDSCard("objective"), "into hand");
        scn.PassAllResponses();
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(scn.GetDSHand().contains(target));
    }

    @Test
    public void LocalUprisingFirstSlipStartsEchoCommandCenterAndKeepsT47BattleFormationAUsualInterrupt() {
        for (String id : new String[]{"1104_11", "1104_11o"}) {
            var scn = withObjective(true, objective(true, id, "3_55", "3_57", "3_61", "3_62"), Map.of("formation", "7_107"));
            var formation = scn.GetLSCard("formation");
            scn.StartGame();
            assertTrue(id, onTable(scn, scn.GetLSCard("start-3_55")));
            assertTrue(id, onTable(scn, scn.GetLSCard("start-3_61")));
            assertEquals(id, first(id), onTable(scn, scn.GetLSCard("start-3_57")));
            assertEquals("T-47 Battle Formation", formation.getTitle());
            assertEquals(id, first(id), query(scn).getModifiersAffectingCard(scn.gameState(), com.gempukku.swccgo.logic.modifiers.ModifierType.MODIFY_CARD_SUBTYPE, formation).isEmpty());
        }
    }
}
