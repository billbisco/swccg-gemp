package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_056_Tests {
    /** The Objectives are set up by each test, so they are not in the deck. */
    private static final StartingSetup ObjectivesOutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>(Map.of("objective", "10_29", "otherObjective", "7_300"));
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("sirln", "1_16"),
                        Map.entry("luke", "1_19"),
                        Map.entry("han", "1_11"),
                        Map.entry("blaster", "1_152"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("bargain", "1115_56"),
                        Map.entry("chyler", "7_170"),
                        Map.entry("kitik", "1_183"),
                        Map.entry("shada", "1115_62"),
                        Map.entry("xizor", "10_45"),
                        Map.entry("guri", "10_41"),
                        Map.entry("aurra", "212_3"),
                        Map.entry("djas", "1_171"),
                        Map.entry("trooper", "1_194"),
                        Map.entry("droid", "6_100"),
                        Map.entry("tooth", "7_301"),
                        Map.entry("tie", "7_305"),
                        Map.entry("system", "1_288"))),
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, ObjectivesOutsideDeck, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Started(boolean attached) {
        var scn = GetScenario();
        scn.StartGame();
        var objective = scn.GetDSCard("objective");
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        if (attached) scn.AttachCardsTo(objective, scn.GetDSCard("bargain"));
        return scn;
    }

    @Test
    public void NoBargainStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bargain").getBlueprint();
        assertEquals(Title.No_Bargain, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'Zeet tu seet. Jabba no tuzindy honkabee.'", card.getLore());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.EFFECT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.EFFECT, Icon.SPECIAL_EDITION)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NoBargainDeploysOnlyOnYourReflectionsIIObjective() {
        var scn = Started(false);
        var bargain = scn.GetDSCard("bargain");
        scn.MoveCardsToDSHand(bargain);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(bargain);
        scn.DSChooseCard(scn.GetDSCard("objective"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("objective"), bargain));

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("otherObjective"));
        scn.MoveCardsToDSHand(scn.GetDSCard("bargain"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("bargain")));
    }

    @Test
    public void NoBargainMakesAlienFemalesMistrylAndBlackSunAgents() {
        var scn = Started(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("chyler"), scn.GetLSCard("sirln"), scn.GetDSCard("djas"));
        for (Keyword keyword : List.of(Keyword.MISTRYL, Keyword.BLACK_SUN_AGENT)) {
            assertTrue(scn.HasKeyword(scn.GetDSCard("chyler"), keyword));
            assertTrue(scn.HasKeyword(scn.GetLSCard("sirln"), keyword));
            assertFalse(scn.HasKeyword(scn.GetDSCard("djas"), keyword));
        }
    }

    @Test
    public void NoBargainAlienFemaleWithPermanentWeaponIsNotMistryl() {
        var scn = Started(true);
        var aurra = scn.GetDSCard("aurra");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra);
        assertFalse(scn.HasKeyword(aurra, Keyword.MISTRYL));
        assertFalse(scn.HasKeyword(aurra, Keyword.BLACK_SUN_AGENT));
        assertEquals(4, scn.GetPower(aurra));
    }

    @Test
    public void NoBargainUniqueMistrylExceptKitikArePowerPlusTwo() {
        var scn = Started(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("chyler"), scn.GetDSCard("kitik"), scn.GetLSCard("sirln"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("chyler")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("sirln")));
        assertEquals(8, scn.GetPower(scn.GetDSCard("kitik")));
    }

    @Test
    public void NoBargainStopsYouDeployingCardsWithAbilityExceptMistrylAndIndependentStarships() {
        for (boolean attached : new boolean[]{true, false}) {
            var scn = Started(attached);
            scn.MoveCardsToDSHand(scn.GetDSCard("trooper"), scn.GetDSCard("djas"), scn.GetDSCard("tie"), scn.GetDSCard("chyler"), scn.GetDSCard("tooth"), scn.GetDSCard("droid"));
            scn.EnsureDSForcePile(12);
            scn.SkipToPhase(Phase.DEPLOY);
            for (String key : List.of("trooper", "djas", "tie")) assertEquals(!attached, scn.DSDeployAvailable(scn.GetDSCard(key)));
            for (String key : List.of("chyler", "tooth", "droid")) assertTrue(scn.DSDeployAvailable(scn.GetDSCard(key)));
        }
    }

    @Test
    public void NoBargainDoesNotRestrictOpponent() {
        var scn = Started(true);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("luke")));
    }

    private boolean ObjectiveFlips(boolean bargain, String leader) {
        var scn = Started(bargain);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(leader));
        scn.SkipToPhase(Phase.BATTLE);
        scn.SkipToLSTurn(Phase.CONTROL);
        return !scn.GetDSCard("objective").getBlueprint().getTitle().equals(Title.Agents_Of_Black_Sun);
    }

    @Test
    public void NoBargainMakesTheObjectiveCareAboutShadaInsteadOfXizor() {
        assertTrue(ObjectiveFlips(false, "xizor"));
        assertFalse(ObjectiveFlips(false, "shada"));
        assertFalse(ObjectiveFlips(true, "xizor"));
        assertTrue(ObjectiveFlips(true, "shada"));
    }

    private boolean CompanionOfGuriMayBeTargeted(boolean bargain, String companion) {
        var scn = Started(bargain);
        var site = scn.GetDSStartingLocation();
        var han = scn.GetLSCard("han");
        // With Luke at a battleground site the Objective does not flip
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(site, scn.GetDSCard("guri"), scn.GetDSCard(companion), han);
        scn.AttachCardsTo(han, scn.GetLSCard("blaster"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("guri")));
        return scn.LSHasCardChoiceAvailable(scn.GetDSCard(companion));
    }

    @Test
    public void NoBargainMakesGuriProtectShadaInsteadOfXizorFromWeapons() {
        assertFalse(CompanionOfGuriMayBeTargeted(false, "xizor"));
        assertTrue(CompanionOfGuriMayBeTargeted(true, "xizor"));
        assertFalse(CompanionOfGuriMayBeTargeted(true, "shada"));
    }
}
