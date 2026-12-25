package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.modifiers.ResetAbilityModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.onTable;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sentences of Virtual cards that the game did not play, or played otherwise than printed. */
public class VirtualSentencesFoundMissingTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    /** Is "Subtract 1" of Domain Of Evil offered when Dark Side draws battle destiny, or a weapon destiny? */
    private boolean jediTestMayModify(String effect, boolean weapon) {
        var scn = scenario("L:son=4_1", "L:domain=4_76", "D:vader=1_168", "D:saber=1_324", "D:effect=" + effect);
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("son"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("son"), scn.GetLSCard("domain"));
        scn.GetLSCard("domain").setJediTestStatus(JediTestStatus.COMPLETED);
        if (weapon) scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        boolean[] seen = new boolean[1];
        if (weapon) {
            stepUntil(scn, () -> offered(scn, DS, scn.GetDSCard("saber"), "Fire"));
            scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
            stepUntil(scn, () -> selectable(scn, DS, scn.GetLSCard("son")));
            scn.DSChooseCard(scn.GetLSCard("son"));
        }
        stepUntil(scn, () -> {
            seen[0] |= offered(scn, LS, scn.GetLSCard("domain"), "Subtract 1 from destiny");
            return seen[0] || !scn.IsActiveBattle();
        });
        return seen[0];
    }

    @Test
    public void BeginLandingYourTroopsAndDarkForcesKeepsJediTestsFromModifyingBattleAndWeaponDestiny() {
        for (boolean weapon : new boolean[]{false, true}) {
            assertTrue(jediTestMayModify("1_211", weapon));
            assertFalse(jediTestMayModify("1291_9", weapon));
            assertFalse(jediTestMayModify("2291_9", weapon));
        }
    }

    @Test
    public void AurraSingPaysToFireHerWeaponAtAJediInHerMovePhase() {
        var scn = scenario("L:jedi=1_21", "D:aurra=1112_24", "D:rifle=1_317");
        var aurra = scn.GetDSCard("aurra");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra, scn.GetLSCard("jedi"));
        scn.AttachCardsTo(aurra, scn.GetDSCard("rifle"));
        toPhase(scn, DS, Phase.MOVE, 5);
        scn.DSUseCardAction(aurra, "Fire weapon at a Jedi");
        stepUntil(scn, () -> scn.GetDSForcePileCount() < 5 || scn.AwaitingLSMovePhaseActions());
        assertTrue(scn.GetDSForcePileCount() < 5);
        // not offered without the Force to fire
        var poor = scenario("L:jedi=1_21", "D:aurra=1112_24", "D:rifle=1_317");
        poor.StartGame();
        poor.MoveCardsToLocation(poor.GetDSStartingLocation(), poor.GetDSCard("aurra"), poor.GetLSCard("jedi"));
        poor.AttachCardsTo(poor.GetDSCard("aurra"), poor.GetDSCard("rifle"));
        toPhase(poor, DS, Phase.MOVE, 0);
        assertFalse(offered(poor, DS, poor.GetDSCard("aurra"), "Fire weapon at a Jedi"));
    }

    @Test
    public void InsteadOfFiringTakesTheTargetsOfThatWeapon() {
        // A blaster may target a vehicle, a lightsaber may not
        for (boolean dark : new boolean[]{false, true}) {
            for (boolean blaster : new boolean[]{true, false}) {
                String us = dark ? "D:" : "L:", them = dark ? "L:" : "D:";
                var scn = scenario(us + "card=" + (dark ? "1282_4" : "1282_23"), us + "warrior=" + (dark ? "1_168" : "9_24"),
                        us + "weapon=" + (dark ? (blaster ? "1_317" : "1_324") : (blaster ? "1_152" : "9_90")),
                        them + "vehicle=" + (dark ? "3_69" : "8_171"), them + "trooper=" + (dark ? "1_28" : "1_194"));
                String player = dark ? DS : LS;
                var site = dark ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
                var card = dark ? scn.GetDSCard("card") : scn.GetLSCard("card");
                var warrior = dark ? scn.GetDSCard("warrior") : scn.GetLSCard("warrior");
                var weapon = dark ? scn.GetDSCard("weapon") : scn.GetLSCard("weapon");
                var vehicle = dark ? scn.GetLSCard("vehicle") : scn.GetDSCard("vehicle");
                var trooper = dark ? scn.GetLSCard("trooper") : scn.GetDSCard("trooper");
                scn.StartGame();
                scn.MoveCardsToLocation(site, warrior, vehicle, trooper);
                scn.AttachCardsTo(warrior, weapon);
                if (dark) scn.MoveCardsToDSHand(card); else scn.MoveCardsToLSHand(card);
                toPhase(scn, player, Phase.BATTLE, 6);
                if (dark) scn.DSInitiateBattle(site); else scn.LSInitiateBattle(site);
                stepUntil(scn, () -> offered(scn, player, card, "immunity"));
                if (dark) scn.DSPlayCard(card, "immunity"); else scn.LSPlayCard(card, "immunity");
                if (selectable(scn, player, weapon) && dark) scn.DSChooseCard(weapon);
                else if (selectable(scn, player, weapon)) scn.LSChooseCard(weapon);
                assertTrue(selectable(scn, player, trooper));
                assertEquals(blaster, selectable(scn, player, vehicle));
            }
        }
    }

    @Test
    public void AStepBackwardWorksAtYourSiteWithThreeDots() {
        for (String id : new String[]{"8_74", "1_128"}) { // Endor: Great Forest (•••), Tatooine: Cantina (•)
            var scn = scenario("L:card=1282_23", "L:luke=9_24", "L:saber=9_90", "L:site=" + id, "D:trooper=1_194");
            var site = scn.GetLSCard("site");
            scn.StartGame();
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            toPhase(scn, LS, Phase.BATTLE, 6);
            scn.LSInitiateBattle(site);
            stepUntil(scn, () -> offered(scn, LS, scn.GetLSCard("card"), "immunity") || !scn.IsActiveBattle());
            assertTrue(id, scn.IsActiveBattle());
        }
    }

    /** A lightsaber makes the forfeit of its target 0: Vader's for the Dark Side scan, Luke's for the Light Side ones. */
    @Test
    public void ScansDoNotAnswerAReducedForfeit() {
        for (String id : new String[]{"1113_16", "1113_10", "1220_151"}) {
            boolean dark = id.equals("1113_16");
            var scn = scenario("L:luke=9_24", "L:saber=9_90", "D:vader=1_168", "D:sabre=1_324", (dark ? "D:" : "L:") + "scan=" + id);
            var site = scn.GetDSStartingLocation();
            var scan = dark ? scn.GetDSCard("scan") : scn.GetLSCard("scan");
            var target = dark ? scn.GetDSCard("vader") : scn.GetLSCard("luke");
            String firing = dark ? LS : DS;
            var weapon = dark ? scn.GetLSCard("saber") : scn.GetDSCard("sabre");
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            // power is already below the printed power, but was not "just reduced"
            scn.ApplyAdHocModifier(new PowerModifier(target, Filters.sameCardId(target), -1));
            scn.AttachCardsTo(dark ? scn.GetLSCard("luke") : scn.GetDSCard("vader"), weapon);
            if (dark) scn.MoveCardsToDSHand(scan); else scn.MoveCardsToLSHand(scan);
            toPhase(scn, firing, Phase.BATTLE, 6);
            if (dark) scn.LSInitiateBattle(site); else scn.DSInitiateBattle(site);
            stepUntil(scn, () -> offered(scn, firing, weapon, "Fire"));
            if (dark) scn.PrepareLSDestiny(7); else scn.PrepareDSDestiny(7);
            if (dark) scn.LSUseCardAction(weapon, "Fire"); else scn.DSUseCardAction(weapon, "Fire");
            stepUntil(scn, () -> selectable(scn, firing, target));
            if (dark) scn.LSChooseCard(target); else scn.DSChooseCard(target);
            boolean[] seen = new boolean[1];
            stepUntil(scn, () -> {
                seen[0] |= offered(scn, dark ? DS : LS, scan, "printed");
                return seen[0] || scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions();
            });
            assertEquals(id, 0, scn.GetForfeit(target));
            assertFalse(id, seen[0]);
        }
    }

    @Test
    public void WattoTreatsFreeOnYoureASlaveAsTwoForce() {
        for (String id : new String[]{"1116_67", "11_65"}) {
            var scn = scenario("L:x=1_28", "D:watto=" + id);
            scn.StartGame();
            var slave = onTable(scn, DS, "12_180");
            scn.gameState().flipCard(scn.game(), slave, true);
            assertEquals("You're A Slave?", slave.getTitle());
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("watto"));
            assertEquals(id, id.equals("1116_67"), Filters.hasGameTextModification(
                    ModifyGameTextType.LEGACY__MOS_ESPA_V__YOURE_A_SLAVE_FREE_IS_2_FORCE).accepts(scn.game(), slave));
        }
    }

    @Test
    public void DaughterOfSkywalkerMayBeTargetedByMindWhatYouHaveLearnedInsteadOfLuke() {
        var scn = scenario("L:daughter=1261_63", "D:x=1_194");
        var daughter = scn.GetLSCard("daughter");
        scn.StartGame();
        var objective = onTable(scn, LS, "7_138");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), daughter);
        toPhase(scn, LS, Phase.CONTROL, 2);
        scn.LSUseCardAction(daughter, "Mind What You Have Learned");
        scn.PassAllResponses();
        var targetsLeia = Filters.hasGameTextModification(
                ModifyGameTextType.MIND_WHAT_YOU_HAVE_LEARNED_SAVE_YOU_IT_CAN__TARGETS_LEIA_INSTEAD_OF_LUKE);
        assertTrue(targetsLeia.accepts(scn.game(), objective));
        scn.MoveCardsToTopOfLSLostPile(daughter);
        assertTrue(targetsLeia.accepts(scn.game(), objective));
    }

    @Test
    public void SecretPlansCancelsTheRetrievalOfYoda() {
        for (String id : new String[]{"1105_25", "1105_25o"}) {
            for (boolean plans : new boolean[]{false, true}) {
                var scn = scenario("L:yoda=" + id, "L:luke=4_1", "L:test=4_77", "L:hut=4_89", "L:l1=1_28", "L:l2=1_28", "L:l3=1_28",
                        "D:plans=7_240");
                var yoda = scn.GetLSCard("yoda");
                var luke = scn.GetLSCard("luke");
                var test = scn.GetLSCard("test");
                var hut = scn.GetLSCard("hut");
                scn.StartGame();
                if (plans) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("plans"));
                scn.MoveLocationToTable(hut);
                scn.MoveCardsToLocation(hut, yoda, luke);
                scn.AttachCardsTo(hut, test);
                test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
                test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
                scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("l1"), scn.GetLSCard("l2"), scn.GetLSCard("l3"));
                scn.SkipToLSTurn(Phase.ACTIVATE);
                scn.LSActivateMaxForceAndPass();
                scn.ApplyAdHocModifier(new ResetAbilityModifier(luke, Filters.sameCardId(luke), 10));
                scn.PrepareLSDestiny(7);
                boolean[] retrieves = new boolean[1];
                stepUntil(scn, () -> {
                    if (offered(scn, LS, "Attempt")) {
                        scn.LSChooseAction("Attempt");
                    } else if (offered(scn, LS, "Retrieve 3 Force")) {
                        retrieves[0] = true;
                        scn.DrainLSForcePileTo(0);
                        scn.LSChooseAction("Retrieve 3 Force");
                    }
                    return scn.AwaitingLSControlPhaseActions();
                });
                assertEquals(id, JediTestStatus.COMPLETED, test.getJediTestStatus());
                assertTrue(id, retrieves[0]);
                assertEquals(id + plans, plans ? 3 : 0,
                        scn.GetLSLostPile().stream().filter(card -> card.getBlueprintId(true).equals("1_28")).count());
            }
        }
    }

    @Test
    public void DismantleOnSightKeepsAfterHerFromTakingACardOutsideTheDeployPhase() {
        for (String[] ids : new String[][]{{"1114_18"}, {"1200_16"}}) {
            for (boolean dismantle : new boolean[]{false, true}) {
                var scn = scenario("L:dismantle=1111_4", "D:shield=" + ids[0], "D:x=1_194");
                scn.StartGame();
                if (dismantle) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("dismantle"));
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
                toPhase(scn, DS, Phase.CONTROL, 2);
                assertEquals(ids[0], !dismantle, offered(scn, DS, scn.GetDSCard("shield"), "Astromech Shortage"));
                toPhase(scn, DS, Phase.DEPLOY, 2);
                assertTrue(ids[0], offered(scn, DS, scn.GetDSCard("shield"), "Astromech Shortage"));
            }
        }
    }
}
