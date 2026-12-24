package com.gempukku.swccgo.cards.set1117.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_1117_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("hunt", "1117_17");
                    put("vader", "108_006"); // Darth Vader With Lightsaber: permanent weapon Vader's Lightsaber
                    put("sniper", "2_139");
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor (not a battleground)
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation, // Tatooine: Marketplace (battleground site)
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HuntDownAndDestroyTheJediStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hunt").getBlueprint();

        assertEquals(Title.Hunt_Down_And_Destroy_The_Jedi, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var hunt = scn.GetDSCard("hunt");
        scn.MoveOutOfPlay(hunt);
        scn.StartGame();
        var card = hunt.getOtherSideBlueprint();

        assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
    }

    /**
     * Puts the objective on Dark Side's side of table (deployment already complete), with Vader, the target and a
     * second Light Side character at the given site, and starts Dark Side's control phase with Sniper in hand.
     */
    private void setupVaderAndTargetAtSite(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl target, boolean backSideUp) {
        var hunt = scn.GetDSCard("hunt");
        var vader = scn.GetDSCard("vader");
        var sniper = scn.GetDSCard("sniper");
        scn.MoveOutOfPlay(hunt);

        scn.StartGame();
        if (site != scn.GetDSStartingLocation()) {
            scn.MoveLocationToTable(site);
        }
        scn.MoveCardsToDSSideOfTable(hunt);
        hunt.setObjectiveDeploymentComplete(true);
        if (backSideUp) {
            scn.gameState().flipCard(scn.game(), hunt, true);
        }
        // A second Light Side character, so the Sniper target is a real choice.
        scn.MoveCardsToLocation(site, vader, target, scn.GetLSFiller(2));
        scn.MoveCardsToDSHand(sniper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(7);
    }

    /**
     * Dark Side plays Sniper and Vader hits the target with Vader's Lightsaber (6 + 7 > defense value), then resolves
     * the objective's trigger to the hit before the rule that loses the hit character.
     */
    private void vaderSnipesTarget(VirtualTableScenario scn, PhysicalCardImpl target) {
        vaderSnipesTarget(scn, target, false);
    }

    /**
     * Dark Side plays Sniper and Vader hits the target with Vader's Lightsaber (6 + 7 > defense value). Dark Side then
     * picks which of the two required responses to the hit resolves first: the objective's trigger, or (ruleFirst) the
     * rule that loses a character hit outside battle.
     */
    private void vaderSnipesTarget(VirtualTableScenario scn, PhysicalCardImpl target, boolean ruleFirst) {
        var vader = scn.GetDSCard("vader");
        var sniper = scn.GetDSCard("sniper");

        scn.DSPlayCard(sniper);
        scn.DSChooseCard(vader);
        scn.LSPass(); // Playing Sniper - Optional responses
        scn.DSPass();
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(target.isHit());
        // Two required responses to the hit: the objective's 'hit character leaves table' trigger and the rule that
        // loses a character hit outside battle (no action text). Dark Side chooses the order.
        var requiredResponses = scn.GetDSAvailableActions();
        assertEquals(2, requiredResponses.size());
        assertTrue(requiredResponses.contains(null));
        int ruleIndex = requiredResponses.indexOf(null);
        scn.DSDecided(ruleFirst ? ruleIndex : 1 - ruleIndex);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, target);
    }

    private void lsLosesForce(VirtualTableScenario scn, int amount, int lifeForceBefore) {
        for (int i = 0; i < amount; ++i) {
            assertTrue(scn.LSDecisionAvailable("Choose Force to lose"));
            scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
            scn.PassAllResponses();
        }
        assertFalse(scn.LSDecisionAvailable("Choose Force to lose"));
        assertEquals(amount, lifeForceBefore - scn.GetLSLifeForceRemaining());
    }

    private void jediHitAtBattlegroundLeavesTable(boolean flipFirst) {
        var scn = GetScenario();
        var hunt = scn.GetDSCard("hunt");
        var obiwan = scn.GetLSCard("obiwan");
        var site = scn.GetDSStartingLocation();
        //test1: with Obi-Wan (unique, ability 6) at a battleground site the objective has not flipped
        //test2: when Obi-Wan leaves table both required responses are offered: Flip and Lose 2 Force
        //test3: in either order, opponent loses 2 Force
        //test4: and the objective flips to Their Fire Has Gone Out Of The Universe

        setupVaderAndTargetAtSite(scn, site, obiwan, false);
        int lifeForceBefore = scn.GetLSLifeForceRemaining();
        assertEquals(Title.Hunt_Down_And_Destroy_The_Jedi, hunt.getBlueprint().getTitle()); //test1

        vaderSnipesTarget(scn, obiwan);

        var leaveTableResponses = scn.GetDSAvailableActions();
        assertEquals(2, leaveTableResponses.size()); //test2
        assertTrue(leaveTableResponses.contains("Flip")); //test2
        assertTrue(leaveTableResponses.contains("Lose 2 Force")); //test2
        scn.DSChooseAction(flipFirst ? "Flip" : "Lose 2 Force");
        scn.PassAllResponses();

        lsLosesForce(scn, 2, lifeForceBefore); //test3
        assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, hunt.getBlueprint().getTitle()); //test4
    }

    @Test
    public void HuntDownAndDestroyTheJediLosesTwoForceWhenHitJediLeavingTableAlsoFlipsItFlipResolvedFirst() {
        jediHitAtBattlegroundLeavesTable(true);
    }

    @Test
    public void HuntDownAndDestroyTheJediLosesTwoForceWhenHitJediLeavingTableAlsoFlipsItLossResolvedFirst() {
        jediHitAtBattlegroundLeavesTable(false);
    }

    @Test
    public void HuntDownAndDestroyTheJediLosesTwoForceWhenHitCharacterLeavesTableWithoutFlipping() {
        var scn = GetScenario();
        var hunt = scn.GetDSCard("hunt");
        var target = scn.GetLSFiller(1);
        var site = scn.GetDSCard("corridor");
        //test1: the hit character leaving a non-battleground site is the only required response (no flip)
        //test2: opponent loses 2 Force
        //test3: the objective stays on its front side

        setupVaderAndTargetAtSite(scn, site, target, false);
        int lifeForceBefore = scn.GetLSLifeForceRemaining();

        vaderSnipesTarget(scn, target);

        assertFalse(scn.GetDSAvailableActions().contains("Flip")); //test1
        lsLosesForce(scn, 2, lifeForceBefore); //test2
        assertEquals(Title.Hunt_Down_And_Destroy_The_Jedi, hunt.getBlueprint().getTitle()); //test3
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseLosesTwoForceWhenHitCharacterLeavesTable() {
        var scn = GetScenario();
        var hunt = scn.GetDSCard("hunt");
        var target = scn.GetLSFiller(1);
        var site = scn.GetDSCard("corridor");
        //test1: the 'for remainder of game' clause still applies with the back side up: opponent loses 2 Force
        //test2: the objective stays on its back side

        setupVaderAndTargetAtSite(scn, site, target, true);
        assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, hunt.getBlueprint().getTitle());
        int lifeForceBefore = scn.GetLSLifeForceRemaining();

        vaderSnipesTarget(scn, target);

        lsLosesForce(scn, 2, lifeForceBefore); //test1
        assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, hunt.getBlueprint().getTitle()); //test2
    }

    @Test
    public void HuntDownAndDestroyTheJediHitCharacterLostByRuleBeforeObjectiveTriggerStillLosesTwoForce() {
        var scn = GetScenario();
        var hunt = scn.GetDSCard("hunt");
        var target = scn.GetLSFiller(1);
        var site = scn.GetDSCard("corridor");
        //test1: Sniper hit outside battle: Dark Side resolves the 'hit character is lost' rule first; the target is lost
        //test2: the objective's trigger still resolves afterwards and opponent loses 2 Force
        //test3: the objective stays on its front side

        setupVaderAndTargetAtSite(scn, site, target, false);
        int lifeForceBefore = scn.GetLSLifeForceRemaining();

        vaderSnipesTarget(scn, target, true); //test1

        lsLosesForce(scn, 2, lifeForceBefore); //test2
        assertEquals(Title.Hunt_Down_And_Destroy_The_Jedi, hunt.getBlueprint().getTitle()); //test3
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseHitCharacterLostByRuleFirstStillLosesTwoForce() {
        var scn = GetScenario();
        var hunt = scn.GetDSCard("hunt");
        var target = scn.GetLSFiller(1);
        var site = scn.GetDSCard("corridor");
        //test1: back side up, rule resolved first: the target is lost and opponent still loses 2 Force

        setupVaderAndTargetAtSite(scn, site, target, true);
        int lifeForceBefore = scn.GetLSLifeForceRemaining();

        vaderSnipesTarget(scn, target, true);

        lsLosesForce(scn, 2, lifeForceBefore); //test1
        assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, hunt.getBlueprint().getTitle());
    }

    @Test
    public void HuntDownAndDestroyTheJediHitJediLostByRuleFirstAtBattlegroundFlipsAndStillLosesTwoForce() {
        var scn = GetScenario();
        var hunt = scn.GetDSCard("hunt");
        var obiwan = scn.GetLSCard("obiwan");
        var site = scn.GetDSStartingLocation();
        //test1: rule resolved first: Obi-Wan is lost, the objective flips
        //test2: and opponent still loses 2 Force (exactly 2, not 4)

        setupVaderAndTargetAtSite(scn, site, obiwan, false);
        int lifeForceBefore = scn.GetLSLifeForceRemaining();

        vaderSnipesTarget(scn, obiwan, true);

        lsLosesForce(scn, 2, lifeForceBefore); //test2
        assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, hunt.getBlueprint().getTitle()); //test1
    }

    @Test
    public void HuntDownAndDestroyTheJediNotOnTableSniperHitOnlyLosesTheCharacter() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var sniper = scn.GetDSCard("sniper");
        var target = scn.GetLSFiller(1);
        var site = scn.GetDSCard("corridor");
        //test1: no Hunt Down And Destroy The Jedi (V) on table: the hit character is lost by rule (only required response)
        //test2: opponent loses no Force

        scn.MoveOutOfPlay(scn.GetDSCard("hunt"));
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, vader, target, scn.GetLSFiller(2));
        scn.MoveCardsToDSHand(sniper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(7);
        int lifeForceBefore = scn.GetLSLifeForceRemaining();

        scn.DSPlayCard(sniper);
        scn.DSChooseCard(vader);
        scn.LSPass();
        scn.DSPass();
        scn.DSChooseCard(target);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, target); //test1
        assertFalse(scn.LSDecisionAvailable("Choose Force to lose")); //test2
        assertEquals(lifeForceBefore, scn.GetLSLifeForceRemaining()); //test2
    }

    @Test
    public void HuntDownAndDestroyTheJediHitInBattleCharacterStaysOnTableAndLosesTwoForceWhenForfeited() {
        var scn = GetScenario();
        var hunt = scn.GetDSCard("hunt");
        var vader = scn.GetDSCard("vader");
        var target = scn.GetLSFiller(1);
        var site = scn.GetDSCard("corridor");
        //test1: hit by Vader's Lightsaber in battle: the target is not lost right away (the outside-battle rule does not apply)
        //test2: no Force lost yet
        //test3: once the hit target leaves table later in the battle (forfeited to battle damage), opponent loses 2 Force

        setupVaderAndTargetAtSite(scn, site, target, false);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(vader, "Fire Vader's Lightsaber");
        scn.DSChooseCard(target);
        scn.PassAllResponses();

        assertTrue(target.isHit());
        assertTrue(target.getZone().isInPlay()); //test1
        int lifeForceBefore = scn.GetLSLifeForceRemaining();
        assertFalse(scn.LSDecisionAvailable("Choose Force to lose")); //test2
        assertEquals(Title.Hunt_Down_And_Destroy_The_Jedi, hunt.getBlueprint().getTitle());

        // Damage segment: Light Side forfeits the hit target to battle damage, so it leaves table.
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, target);
        for (int i = 0; i < 2; ++i) {
            assertTrue(scn.LSDecisionAvailable("Choose Force to lose")); //test3
            assertFalse(scn.LSDecisionAvailable("card from battle to forfeit")); // the objective's loss, not battle damage
            scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
            scn.PassAllResponses();
        }
        assertEquals(2, lifeForceBefore - scn.GetLSLifeForceRemaining()); //test3
        assertTrue(scn.AwaitingLSBattleDamagePayment()); // back to the remaining battle damage
    }

    private VirtualTableScenario forceUnleashedBattle(boolean objectiveBackSideUp) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("crawler", "1_150"); // Sandcrawler (vehicle)
                }},
                new HashMap<>() {{
                    put("hunt", "1117_17");
                    put("effect", "1117_20"); // The Force Unleashed
                    put("vader", "1_168");
                    put("trooper", "1_181");
                    put("parry", "11_83"); // Lightsaber Parry
                }},
                12, 12,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt,
                StartingSetup.DeclineDSStartingInterrupt,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        var hunt = scn.GetDSCard("hunt");
        scn.MoveOutOfPlay(hunt);
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        if (objectiveBackSideUp) {
            scn.MoveCardsToDSSideOfTable(hunt);
            hunt.setObjectiveDeploymentComplete(true);
            scn.gameState().flipCard(scn.game(), hunt, true);
        }
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard("han"), scn.GetLSCard("crawler"));
        scn.MoveCardsToDSHand(scn.GetDSCard("parry"));
        scn.DSActivateForceCheat(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private boolean throwsTheSandcrawlerWithDestiny(boolean objectiveBackSideUp, int destiny) {
        var scn = forceUnleashedBattle(objectiveBackSideUp);
        if (objectiveBackSideUp)
            assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, scn.GetDSCard("hunt").getBlueprint().getTitle());
        var crawler = scn.GetLSCard("crawler");
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("parry"), "USED: Throw a vehicle or starship");
        scn.DSChooseCard(crawler);
        for (int i = 0; i < 100; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().toLowerCase().contains("optional response")) break;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return crawler.isHit();
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseAddsTwoToLightsaberParryDestinyTargetingAVehicle() {
        //test1: The Force Unleashed's 'throw' needs destiny > 2: a destiny of 1 fails without the objective
        //test2: with Their Fire Has Gone Out Of The Universe up, that destiny draw is +2 (1 + 2 = 3 > 2): thrown
        assertFalse(throwsTheSandcrawlerWithDestiny(false, 1)); //test1
        assertTrue(throwsTheSandcrawlerWithDestiny(true, 1)); //test2
    }

    private VirtualTableScenario objectiveGame() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                    put("rebel", "1_28");
                    put("crawler", "1_150"); // Sandcrawler (enclosed vehicle)
                    put("saber", "1_157"); // Obi-Wan's Lightsaber
                    put("assault", "1_113"); // Surprise Assault
                }},
                new HashMap<>() {{
                    put("hunt", "1117_17");
                    put("coruscant", "7_275");
                    put("city", "7_277");
                    put("plans", "1117_11");
                    put("trace", "1117_18");
                    put("galen", "1117_13");
                    put("fighter", "1117_14");
                    put("vader", "1_168");
                    put("maul", "11_54");
                    put("trooper", "1_194");
                    put("site", "12_176"); // Tatooine: Marketplace (battleground site)
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor (not a battleground)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DoNothingSetup,
                StartingSetup.DeclineLSStartingInterrupt,
                StartingSetup.DeclineDSStartingInterrupt,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Starts the game with the objective, which deploys its three required cards (and If The Trace Was Correct if asked). */
    private VirtualTableScenario startedObjective(boolean deployTrace) {
        var scn = objectiveGame();
        scn.StartGame();
        var starting = new String[]{"coruscant", "city", "plans"};
        for (int i = 0; i < 30 && !scn.AwaitingDSActivatePhaseActions(); i++) {
            if (scn.DSDecisionAvailable("Choose If The Trace Was Correct")) {
                if (deployTrace) {
                    scn.DSChooseCard(scn.GetDSCard("trace"));
                } else {
                    scn.DSPass();
                }
            } else if (scn.DSDecisionAvailable("On which side")) {
                scn.DSChoose("Left");
            } else if (scn.DSDecisionAvailable("Choose where to deploy")) {
                scn.DSChooseCard(scn.GetDSCard("city"));
            } else if (scn.DSDecisionAvailable("Choose ")) {
                for (String name : starting) {
                    if (scn.DSDecisionAvailable(name.equals("plans") ? "A Sith's Plans" : name.equals("city") ? "Imperial City" : "Coruscant system")) {
                        scn.DSChooseCard(scn.GetDSCard(name));
                        break;
                    }
                }
            } else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        return scn;
    }

    @Test
    public void HuntDownAndDestroyTheJediDeploysCoruscantImperialCityAndASithsPlans() {
        for (boolean deployTrace : new boolean[]{true, false}) {
            var scn = startedObjective(deployTrace);
            //test1: the required cards
            //test2: If The Trace Was Correct is optional
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("coruscant"), scn.GetDSCard("city")); //test1
            assertEquals(scn.GetDSCard("city"), scn.GetDSCard("plans").getAttachedTo()); //test1
            assertEquals(deployTrace, scn.GetDSCard("trace").getZone().isInPlay()); //test2
        }
    }

    @Test
    public void HuntDownAndDestroyTheJediMayTakeGalensFighterIntoHandWhileFrontSideUp() {
        var scn = startedObjective(false);
        var hunt = scn.GetDSCard("hunt");
        var fighter = scn.GetDSCard("fighter");
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(hunt, "Galen's Fighter"));
        scn.DSUseCardAction(hunt, "Galen's Fighter");
        scn.PassAllResponses();
        scn.DSChooseCard(fighter);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, fighter);
    }

    @Test
    public void HuntDownAndDestroyTheJediPreventsDeployingEpisodeIDarkJediOnBothSides() {
        for (boolean backSideUp : new boolean[]{false, true}) {
            var scn = startedObjective(false);
            if (backSideUp) {
                scn.gameState().flipCard(scn.game(), scn.GetDSCard("hunt"), true);
            }
            scn.MoveCardsToDSHand(scn.GetDSCard("maul"), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(10);
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(scn.DSDeployAvailable(scn.GetDSCard("maul")));
            assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
        }
    }

    @Test
    public void HuntDownAndDestroyTheJediAddsTwoToGalensImmunityForEachJediPresentWhileFrontSideUp() {
        var scn = startedObjective(false);
        var galen = scn.GetDSCard("galen");
        var site = scn.GetLSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        //test1: Galen alone: his own immunity < 4
        //test2: one Jedi present: < 6; two: < 8; a non-Jedi does not count
        //test3: the clause is on the front side only
        scn.MoveCardsToLocation(site, galen, scn.GetLSCard("rebel"));
        assertEquals(4, q.getImmunityToAttritionLessThan(scn.gameState(), galen), scn.epsilon); //test1
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"));
        assertEquals(6, q.getImmunityToAttritionLessThan(scn.gameState(), galen), scn.epsilon); //test2
        scn.MoveCardsToLocation(site, scn.GetLSCard("jedi"));
        assertEquals(8, q.getImmunityToAttritionLessThan(scn.gameState(), galen), scn.epsilon); //test2
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("hunt"), true);
        assertEquals(4, q.getImmunityToAttritionLessThan(scn.gameState(), galen), scn.epsilon); //test3
    }

    /** Deploys Stormtrooper with the given cards on table (a table change) and returns whether the back side is up. */
    private boolean backSideUpAfterDeployment(boolean startOnBack, boolean vaderAtBattleground, PhysicalCardMover opponent) {
        var scn = startedObjective(false);
        var hunt = scn.GetDSCard("hunt");
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        if (startOnBack) {
            scn.gameState().flipCard(scn.game(), hunt, true);
        }
        if (vaderAtBattleground) {
            scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetDSCard("vader"));
        }
        opponent.move(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("trooper"));
        scn.DSChooseCard(scn.GetDSCard("city"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("city"), scn.GetDSCard("trooper"));
        return hunt.isFlipped();
    }

    private interface PhysicalCardMover {
        void move(VirtualTableScenario scn);
    }

    /** Obi-Wan aboard a Sandcrawler (enclosed) is at the battleground site but not present there. */
    private static void obiwanInSandcrawler(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetLSCard("crawler"));
        scn.BoardAsPassenger(scn.GetLSCard("crawler"), scn.GetLSCard("obiwan"));
    }

    @Test
    public void HuntDownAndDestroyTheJediFlipsWithVaderAtBattlegroundUnlessOpponentsAbilityFourCharacterPresentAtOne() {
        //test1: Vader at a battleground site, no such opponent's character: flips
        //test2: Obi-Wan present at a battleground site: does not
        //test3: a non-unique character of low ability does not matter: flips
        //test4: Obi-Wan in an enclosed vehicle there is not present: flips
        //test5: no Vader or Galen at a battleground site: does not
        assertTrue(backSideUpAfterDeployment(false, true, scn -> { })); //test1
        assertFalse(backSideUpAfterDeployment(false, true, scn -> scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetLSCard("obiwan")))); //test2
        assertTrue(backSideUpAfterDeployment(false, true, scn -> scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetLSCard("rebel")))); //test3
        assertTrue(backSideUpAfterDeployment(false, true, Card_1117_017_Tests::obiwanInSandcrawler)); //test4
        assertFalse(backSideUpAfterDeployment(false, false, scn -> { })); //test5
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseFlipsOnlyForOpponentsAbilityFourCharacterPresentAtABattlegroundSite() {
        //test1: neither Vader nor Galen on table: stays (the current Block 4 text would flip)
        //test2: Obi-Wan present at a battleground site: flips back
        //test3: Obi-Wan in an enclosed vehicle there is not present: stays
        assertTrue(backSideUpAfterDeployment(true, false, scn -> { })); //test1
        assertFalse(backSideUpAfterDeployment(true, true, scn -> scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetLSCard("obiwan")))); //test2
        assertTrue(backSideUpAfterDeployment(true, true, Card_1117_017_Tests::obiwanInSandcrawler)); //test3
    }

    private VirtualTableScenario backSideInControlPhase() {
        var scn = startedObjective(false);
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("hunt"), true);
        scn.EnsureDSForcePile(4);
        return scn;
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseMayRetrieveOneForceOncePerControlPhase() {
        var scn = backSideInControlPhase();
        var hunt = scn.GetDSCard("hunt");
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(hunt, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(hunt, "Retrieve 1 Force"));
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseMayUseTwoForceToTakeACardWithoutAbility() {
        var scn = backSideInControlPhase();
        var hunt = scn.GetDSCard("hunt");
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("fighter"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(hunt, "Take a card into hand");
        scn.PassAllResponses();
        assertTrue(selectable(scn, "fighter"));
        assertFalse(selectable(scn, "trooper"));
        scn.DSChooseCard(scn.GetDSCard("fighter"));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetDSCard("fighter"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(hunt, "Take a card into hand"));
    }

    private boolean selectable(VirtualTableScenario scn, String card) {
        int index = scn.DSGetADParamAsList("blueprintId").indexOf(scn.GetDSCard(card).getBlueprintId(true));
        assertTrue(index >= 0);
        return Boolean.parseBoolean(scn.DSGetADParam("selectable")[index]);
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseCancelsOpponentsForceDrainBonuses() {
        for (boolean backSideUp : new boolean[]{false, true}) {
            var scn = startedObjective(false);
            var site = scn.GetLSStartingLocation();
            var saber = scn.GetLSCard("saber");
            if (backSideUp) {
                scn.gameState().flipCard(scn.game(), scn.GetDSCard("hunt"), true);
            }
            // Obi-Wan's Lightsaber may add 1 to Force drain where present; Obi-Wan is not at a battleground site for the flip.
            scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"));
            scn.AttachCardsTo(scn.GetLSCard("obiwan"), saber);
            scn.SkipToLSTurn(Phase.CONTROL);
            if (backSideUp && !scn.GetDSCard("hunt").isFlipped()) {
                scn.gameState().flipCard(scn.game(), scn.GetDSCard("hunt"), true);
            }
            scn.LSForceDrainAt(site);
            int printed = scn.GetForceDrainTotal();
            if (scn.DSAnyDecisionsAvailable()) {
                scn.DSPass();
            }
            if (scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(saber)) {
                scn.LSUseCardAction(saber);
                scn.PassCardPlayResponses();
            }
            assertEquals(backSideUp ? printed : printed + 1, scn.GetForceDrainTotal());
        }
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseYourForceDrainAtBattlegroundMayNotBeCanceled() {
        for (boolean backSideUp : new boolean[]{false, true}) {
            var scn = startedObjective(false);
            var site = scn.GetDSCard("site");
            scn.MoveLocationToTable(site);
            if (backSideUp) {
                scn.gameState().flipCard(scn.game(), scn.GetDSCard("hunt"), true);
            }
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
            scn.MoveCardsToLSHand(scn.GetLSCard("assault"));
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(site);
            assertEquals(!backSideUp, scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("assault")));
        }
    }
}
