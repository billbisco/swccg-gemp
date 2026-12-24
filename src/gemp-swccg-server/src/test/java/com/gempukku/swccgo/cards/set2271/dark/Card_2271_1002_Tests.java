package com.gempukku.swccgo.cards.set2271.dark;

import com.gempukku.swccgo.cards.set1271.dark.LegacyVaderScenario;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertSameUniqueCard;
import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertSameUniqueCard;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertVersion;

/** Darth Vader, More Machine Than Man as on the PC card list (PC-E2, by 2012-07-21; Batch S1 date order), a version of 1271_2: same play as the current card, sentence order only. */
public class Card_2271_1002_Tests {
    @Test public void DarthVaderMoreMachineThanManPrintedStatsIconsAndKeywordsAreCorrect() {
        var s = LegacyVaderScenario.scenario("2271_1002");
        var b = s.GetDSCard("vader").getBlueprint();
        assertEquals("Darth Vader, More Machine Than Man", b.getTitle());
        assertEquals(Side.DARK, b.getSide());
        assertEquals(1, b.getDestiny(), s.epsilon);
        assertEquals(6, b.getDeployCost(), s.epsilon);
        assertEquals(6, b.getPower(), s.epsilon);
        assertEquals(6, b.getAbility(), s.epsilon);
        assertEquals(8, b.getForfeit(), s.epsilon);
        assertEquals(Uniqueness.UNIQUE, b.getUniqueness());
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_7_1, b.getExpansionSet());
        assertFalse(b.hasVirtualSuffix());
        assertEquals(CardCategory.CHARACTER, b.getCardCategory());
        s.BlueprintCardTypeCheck(b, List.of(CardType.IMPERIAL));
        s.BlueprintPersonaCheck(b, List.of(Persona.VADER));
        s.BlueprintKeywordCheck(b, List.of());
        s.BlueprintIconCheck(b, List.of(Icon.IMPERIAL, Icon.VADER, Icon.PILOT, Icon.WARRIOR, Icon.LEGACY_BLOCK_7));
    }

    @Test public void DarthVaderMoreMachineThanManCannotDeployWithoutRiseOfTheDarkLord() { deploy(false); }
    @Test public void DarthVaderMoreMachineThanManActuallyDeploysWithRiseOfTheDarkLord() { deploy(true); }

    private void deploy(boolean rise) {
        var s = LegacyVaderScenario.scenario("2271_1002");
        var vader = s.GetDSCard("vader");
        s.StartGame();
        if (rise) s.MoveCardsToDSSideOfTable(s.GetDSCard("rise"));
        s.SkipToDSTurn(Phase.CONTROL);
        s.MoveCardsToDSHand(vader);
        s.EnsureDSForcePile(10);
        s.SkipToPhase(Phase.DEPLOY);
        assertEquals(rise, s.DSDeployAvailable(vader));
        if (!rise) return;
        s.DSDeployCard(vader);
        if (s.DSHasCardChoiceAvailable(s.GetDSStartingLocation())) s.DSChooseCard(s.GetDSStartingLocation());
        s.PassAllResponses();
        assertTrue(s.CardsAtLocation(s.GetDSStartingLocation(), vader));
    }

    @Test public void DarthVaderMoreMachineThanManAddsThreePowerWhenHePilots() {
        var s = LegacyVaderScenario.board("2271_1002", null);
        var ship = s.GetDSCard("customTie");
        var system = s.GetDSCard("system");
        s.MoveLocationToTable(system);
        s.MoveCardsToLocation(system, ship);
        var vader = s.GetDSCard("vader");
        s.MoveCardsToDSHand(vader);
        s.SkipToDSTurn(Phase.CONTROL);
        s.EnsureDSForcePile(10);
        s.SkipToPhase(Phase.DEPLOY);
        s.DSDeployCard(vader);
        s.DSChooseCard(ship);
        s.PassAllResponses();
        assertTrue(s.IsAboardAsPilot(ship, vader));
        assertEquals(5, s.GetPower(ship));
    }

    private void applyAtAnotherBattle(boolean controlsVaderSite) {
        var s = LegacyVaderScenario.board("2271_1002", null);
        var vader = s.GetDSCard("vader");
        var farm = s.GetLSCard("farm");
        s.MoveCardsToLocation(farm, s.GetDSCard("trooper"), s.GetLSCard("luke"));
        if (!controlsVaderSite) s.MoveCardsToLocation(s.GetDSStartingLocation(), s.GetLSCard("obi"));
        s.SkipToDSTurn(Phase.CONTROL);
        s.EnsureDSForcePile(5);
        s.SkipToPhase(Phase.BATTLE);
        s.StartBattleAndSkipToWeaponsSegment(s.DS, farm);
        s.PrepareDSDestiny(5);
        s.PrepareLSDestiny(0);
        assertEquals(controlsVaderSite, s.DSCardActionAvailable(vader, "Apply Vader's ability"));
        if (controlsVaderSite) {
            s.DSUseCardAction(vader, "Apply Vader's ability");
            s.PassAllResponses();
        }
        s.SkipToDamageSegment(true);
        assertEquals(controlsVaderSite ? 5 : 0, s.GetDSTotalDestiny());
        assertTrue(s.CardsAtLocation(s.GetDSStartingLocation(), vader));
    }

    @Test public void DarthVaderMoreMachineThanManAppliesAbilityToActualBattleAtAnotherSite() {
        applyAtAnotherBattle(true);
    }

    @Test public void DarthVaderMoreMachineThanManCannotApplyAbilityIfHeDoesNotControlHisSite() {
        applyAtAnotherBattle(false);
    }

    @Test public void DarthVaderMoreMachineThanManIsImmuneToClashOfSabersAndAttritionBelowFiveAndMayNotBeDisarmed() {
        var s = LegacyVaderScenario.board("2271_1002", null);
        var vader = s.GetDSCard("vader");
        var premiereVader = s.GetDSCard("premiereVader");
        s.SkipToDSTurn(Phase.CONTROL);
        var q = s.game().getModifiersQuerying();
        assertEquals(5f, q.getImmunityToAttritionLessThan(s.gameState(), vader), s.epsilon);
        assertTrue(q.isImmuneToCardTitle(s.gameState(), vader, Title.Clash_Of_Sabers));
        assertFalse(q.getModifiersAffectingCard(s.gameState(),
            com.gempukku.swccgo.logic.modifiers.ModifierType.MAY_NOT_BE_DISARMED, vader).isEmpty());
        // Inverse: another Vader (not in play) has none of these defenses.
        assertFalse(q.isImmuneToCardTitle(s.gameState(), premiereVader, Title.Clash_Of_Sabers));
        assertTrue(q.getModifiersAffectingCard(s.gameState(),
            com.gempukku.swccgo.logic.modifiers.ModifierType.MAY_NOT_BE_DISARMED, premiereVader).isEmpty());
    }

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>() {{
        }}, new HashMap<>() {{
            put("rise", "1271_19");
            put("version", "2271_1002");
            put("current", "1271_2");
        }}, 30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields,
                StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DarthVaderMoreMachineThanManCardListVaderIsTheCurrentCardWithItsOwnText() {
        assertVersion(VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("2271_1002"),
                VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("1271_2"), "1271_2", "PC-E2",
                LocalDate.of(2012, 7, 21), LocalDate.of(2013, 2, 25),
                "Adds 3 to power of anything he pilots. [Vader] cards never deploy unless Rise Of The Dark Lord on table. Once per turn, if at a site you control, may apply his ability to draw battle destiny elsewhere. Immune to Clash Of Sabers and attrition < 5. May not be Disarmed.");
    }

    @Test
    public void DarthVaderMoreMachineThanManCardListVaderIsTheSameUniqueCardAsTheCurrentCard() {
        assertSameUniqueCard(this::scenario, true, "version", "current", (s, c) -> {
            s.MoveCardsToDSSideOfTable(s.GetDSCard("rise")); if (c != null) s.MoveCardsToLocation(s.GetDSStartingLocation(), c);
        });
    }

    @Test
    public void DarthVaderMoreMachineThanManCardListVaderMayNotBeDisarmedLikeTheCurrentCard() {
        var s = scenario();
        var vader = s.GetDSCard("version");
        s.StartGame();
        s.MoveCardsToDSSideOfTable(s.GetDSCard("rise"));
        s.MoveCardsToLocation(s.GetDSStartingLocation(), vader);
        s.SkipToDSTurn(Phase.CONTROL);
        var q = s.game().getModifiersQuerying();
        assertFalse(q.getModifiersAffectingCard(s.gameState(), com.gempukku.swccgo.logic.modifiers.ModifierType.MAY_NOT_BE_DISARMED, vader).isEmpty());
        assertTrue(q.isImmuneToCardTitle(s.gameState(), vader, Title.Clash_Of_Sabers));
        assertFalse(q.isImmuneToCardTitle(s.gameState(), vader, Title.Disarmed));
        assertEquals(5f, q.getImmunityToAttritionLessThan(s.gameState(), vader), s.epsilon);
    }
}
