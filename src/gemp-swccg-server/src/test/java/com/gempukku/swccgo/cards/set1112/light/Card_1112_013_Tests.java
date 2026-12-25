package com.gempukku.swccgo.cards.set1112.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1112_013_Tests {
    private static final String START = "5_79";

    private static final String STACK = "Stack a card from hand face up";

    private static final String TURN = "Turn cards face down instead of using Force";

    protected VirtualTableScenario GetScenario(String startingLocation) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("future", "1112_13");
                    put("battlePlan", "8_35");
                    put("doNot", "4_21");
                    put("immune", "9_47");
                    put("ordinary", "1_66");
                    put("luke", "1_19");
                    put("site", "3_63");
                    put("revolution", "1_62");
                    put("insert", "1_42");
                    put("maintenance", "13_9");
                    put("permanentWeapon", "108_3");
                    put("one", "2_18");
                    put("two", "2_23");
                    put("three", "2_27");
                    put("jess", "6_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("darkInsert", "1_208");
                    put("darkPermanentWeapon", "108_6");
                    put("darkMaintenance", "13_59");
                }},
                40, 40,
                StartingSetup.LSStartingLocation(startingLocation),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario Played(String mode) {
        var scn = GetScenario(START);
        scn.StartGame();
        scn.LSExpectDecision("Choose starting interrupt");
        scn.LSChooseCard(scn.GetLSCard("future"));
        // The order in which the three lost cards reach the Lost Pile.
        scn.LSChooseCard(scn.GetLSCard("insert"));
        scn.LSChooseCard(scn.GetLSCard("maintenance"));
        scn.LSExpectDecision("Choose It Is The Future You See mode");
        scn.LSChooseOption(mode);
        return scn;
    }

    @Test
    public void ItIsTheFutureYouSeeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario(START);
        var card = scn.GetLSCard("future").getBlueprint();

        assertEquals(Title.It_Is_The_Future_You_See, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.EPIC_EVENT)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.DAGOBAH, Icon.EPIC_EVENT)));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ItIsTheFutureYouSeeIsNotOfferedAfterCoruscantOrSpecialEditionStartingLocation() {
        for (String start : List.of("12_74", "7_129")) {
            var scn = GetScenario(start);
            scn.StartGame();
            assertFalse(scn.LSDecisionAvailable("Choose starting interrupt"));
            assertFalse(scn.IsCardActive(scn.GetLSCard("future")));
        }
    }

    @Test
    public void ItIsTheFutureYouSeeIsOfferedAfterReflectionsIIIStartingLocation() {
        var scn = GetScenario("13_31");
        scn.StartGame();
        scn.LSExpectDecision("Choose starting interrupt");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("future")));
    }

    @Test
    public void ItIsTheFutureYouSeeMayNotBePlayedWithTwoLocationsDeployed() {
        var scn = GetScenario(START);
        var future = scn.GetLSCard("future");
        scn.StartGame();
        assertTrue(future.getBlueprint().playableAsStartingInterrupt(scn.game(), future));
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        assertFalse(future.getBlueprint().playableAsStartingInterrupt(scn.game(), future));
    }

    @Test
    public void ItIsTheFutureYouSeeMayBeDeclinedAndIsNotPlayableLater() {
        var scn = GetScenario(START);
        var future = scn.GetLSCard("future");
        scn.StartGame();
        scn.LSExpectDecision("Choose starting interrupt");
        scn.LSPass();
        scn.MoveCardsToLSHand(future);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(future));
        // Battle Plan stays where the shuffle put it: Reserve Deck or opening hand, not on table
        assertFalse(scn.IsCardActive(scn.GetLSCard("battlePlan")));
    }

    @Test
    public void ItIsTheFutureYouSeeDeploysItsThreeEffectsAndYouGoFirstInBothModes() {
        for (String mode : List.of("Jedi", "Agent of Evil")) {
            var scn = Played(mode);
            assertTrue(scn.IsCardActive(scn.GetLSCard("battlePlan")));
            assertTrue(scn.IsCardActive(scn.GetLSCard("doNot")));
            assertTrue(scn.IsCardActive(scn.GetLSCard("immune")));
            assertFalse(scn.IsCardActive(scn.GetLSCard("ordinary")));
            assertEquals(scn.LS, scn.GetCurrentPlayer());
        }
    }

    @Test
    public void ItIsTheFutureYouSeeLosesInsertCardsOfBothPlayersAndOnlyYourPermanentWeaponAndMaintenanceCards() {
        var scn = Played("Jedi");
        for (String key : List.of("insert", "maintenance", "permanentWeapon")) {
            assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard(key)));
        }
        assertEquals(3, scn.GetLSLostPileCount());
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("darkInsert")));
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ItIsTheFutureYouSeeDoesNotLoseRevolution() {
        var scn = Played("Jedi");
        assertFalse(scn.GetLSLostPile().contains(scn.GetLSCard("revolution")));
    }

    @Test
    public void ItIsTheFutureYouSeeJediDeploysOnYourSideAndTakesNoCards() {
        var scn = Played("Jedi");
        var future = scn.GetLSCard("future");
        assertInZone(Zone.SIDE_OF_TABLE, future);
        assertEquals(scn.LS, future.getZoneOwner());
        assertEquals(8, scn.GetLSHandCount());
    }

    @Test
    public void ItIsTheFutureYouSeeAgentOfEvilTakesLukeAndASiteAndDeploysOnOpponentsSide() {
        var scn = Played("Agent of Evil");
        var future = scn.GetLSCard("future");
        assertInZone(Zone.SIDE_OF_TABLE, future);
        assertEquals(scn.DS, future.getZoneOwner());
        assertInHand(scn.GetLSCard("luke"));
        assertInHand(scn.GetLSCard("site"));
        assertEquals(8 + 2, scn.GetLSHandCount());
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(future, STACK));
    }

    private void AssertDarkBattleDestiny(String mode, int expected) {
        var scn = Played(mode);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny());
        assertEquals(expected, scn.GetDSTotalDestiny());
    }

    // Darth Vader adds one to his own battle destiny draw.
    @Test
    public void ItIsTheFutureYouSeeAgentOfEvilAddsThreeToOpponentsTotalBattleDestinyOnly() {
        AssertDarkBattleDestiny("Agent of Evil", 3 + 1 + 3);
    }

    @Test
    public void ItIsTheFutureYouSeeJediDoesNotChangeBattleDestiny() {
        AssertDarkBattleDestiny("Jedi", 3 + 1);
    }

    private float DuelTotalChange(VirtualTableScenario scn, PhysicalCard character) {
        float total = 0;
        for (var modifier : scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.gameState(), ModifierType.DUEL_TOTAL, character)) {
            total += modifier.getValue(scn.gameState(), scn.game().getModifiersQuerying(), character);
        }
        return total;
    }

    @Test
    public void ItIsTheFutureYouSeeAgentOfEvilAddsThreeToOpponentsDuelTotalOnly() {
        for (String mode : List.of("Agent of Evil", "Jedi")) {
            var scn = Played(mode);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            assertEquals(mode.equals("Jedi") ? 0 : 3, DuelTotalChange(scn, scn.GetDSCard("vader")), scn.epsilon);
            assertEquals(0, DuelTotalChange(scn, scn.GetLSCard("luke")), scn.epsilon);
        }
    }

    /** Jedi mode in your deploy phase with cards stacked face up here and exactly the given Force Pile. */
    private VirtualTableScenario JediDeployPhase(int force, String... stacked) {
        var scn = Played("Jedi");
        scn.MoveCardsToLSHand(scn.GetLSCard("jess"), scn.GetLSCard("three"));
        scn.SkipToLSTurn(Phase.CONTROL);
        for (String key : stacked) scn.StackCardsOn(scn.GetLSCard("future"), scn.GetLSCard(key));
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    private long FaceDown(VirtualTableScenario scn) {
        return scn.gameState().getStackedCards(scn.GetLSCard("future")).stream().filter(c -> c.getZone() == Zone.STACKED_FACE_DOWN).count();
    }

    @Test
    public void ItIsTheFutureYouSeeFirstCardIsStackedForFree() {
        var scn = JediDeployPhase(4);
        scn.LSUseCardAction(scn.GetLSCard("future"), STACK);
        scn.LSChooseCard(scn.GetLSCard("three"));
        scn.PassAllResponses();
        assertInZone(Zone.STACKED, scn.GetLSCard("three"));
        assertEquals(4, scn.GetLSForcePileCount());
    }

    @Test
    public void ItIsTheFutureYouSeeThirdCardCostsTwoForceToStack() {
        var scn = JediDeployPhase(4, "one", "two");
        scn.LSUseCardAction(scn.GetLSCard("future"), STACK);
        scn.PassForceUseResponses();
        scn.LSChooseCard(scn.GetLSCard("three"));
        scn.PassAllResponses();
        assertInZone(Zone.STACKED, scn.GetLSCard("three"));
        assertEquals(2, scn.GetLSForcePileCount());
        assertEquals(0, FaceDown(scn));
    }

    @Test
    public void ItIsTheFutureYouSeeStackingIsNotOfferedDuringOpponentsTurn() {
        var scn = JediDeployPhase(4);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("future"), STACK));
    }

    @Test
    public void ItIsTheFutureYouSeeCardsTurnedFaceDownPayForADeployment() {
        var scn = JediDeployPhase(4, "one", "two");
        scn.LSDeployCard(scn.GetLSCard("jess"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("future"), TURN);
        assertEquals(1, scn.LSGetChoiceMin());
        assertEquals(2, scn.LSGetChoiceMax());
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jess")));
        assertEquals(3, scn.GetLSForcePileCount());
        assertEquals(2, FaceDown(scn));
    }

    @Test
    public void ItIsTheFutureYouSeeTurningCardsFaceDownMayBeDeclined() {
        var scn = JediDeployPhase(4, "one", "two");
        scn.LSDeployCard(scn.GetLSCard("jess"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jess")));
        assertEquals(1, scn.GetLSForcePileCount());
        assertEquals(0, FaceDown(scn));
    }

    @Test
    public void ItIsTheFutureYouSeeCardsTurnFaceUpOnlyAtTheStartOfYourTurn() {
        var scn = JediDeployPhase(1, "one", "two");
        scn.LSDeployCard(scn.GetLSCard("jess"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.LSExpectDecision("turn face down instead of using Force");
        assertEquals(2, scn.LSGetChoiceMin());
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertEquals(2, FaceDown(scn));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(2, FaceDown(scn));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(0, FaceDown(scn));
        assertEquals(2, scn.gameState().getStackedCards(scn.GetLSCard("future")).size());
    }

    private VirtualTableScenario fixture(String start, String purge) { return fixture(start, purge, false); }

    private VirtualTableScenario fixture(String start, String purge, boolean arrangeZones) {
        var ls = new HashMap<>(Map.of("future", "1112_13", "battlePlan", "8_35", "doNot", "4_21",
                "immune", "9_47", "ordinary", "1_66", "luke", "1_19", "site", "3_63",
                "stackOne", "2_18", "stackTwo", "2_23", "stackThree", "2_27"));
        ls.putAll(Map.of("jess", "6_21", "beggar", "1_44"));
        if (arrangeZones) ls.putAll(Map.of("tableMaintenance", "13_9", "handWeapon", "108_3", "forceRevolution", "1_62"));
        if (purge != null) ls.put("purge", purge);
        var ds = new HashMap<>(Map.of("darkInsert", "1_208", "darkWeapon", "108_6", "vader", "1_168", "darkMaintenance", "13_59"));
        return new VirtualTableScenario(ls, ds, 40, 40, StartingSetup.LSStartingLocation(start),
                StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
    }

    @Test
    public void ItIsTheFutureYouSeeAllowsAReflectionsIIILocation() {
        var scn = fixture("13_31", null);
        scn.StartGame();
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("future")));
    }
}
