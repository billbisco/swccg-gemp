package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Juno Eclipse, Black Leader (AI) (Virtual Block 4 sheet,AI), a version of the AI printing 1240_3. */
public class Card_2240_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("blackLeader", "2240_3");
                    put("galen", "1117_13");
                    put("empiresBack", "1_272");
                    put("watchYourBack", "12_158");
                    put("stormtrooper", "1_194");
                    put("blaster", "12_188");
                    put("rifle", "1_312");
                    put("tie", "1_305");
                    put("vader", "1_168");
                    put("system", "1_289");
                    put("fighter", "1117_14");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BlackLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("blackLeader").getBlueprint();
        assertEquals("Juno Eclipse, Black Leader", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("A shining example of Imperial honor and bravery. Female.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    @Test
    public void BlackLeaderAddsThreeToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), tie);
        int power = scn.GetPower(tie);
        scn.BoardAsPilot(tie, scn.GetDSCard("blackLeader"));
        assertEquals(power + 3, scn.GetPower(tie));
    }

    @Test
    public void BlackLeaderDeploysForOneLessToAStarshipOnly() {
        //test1: with 2 Force she may deploy aboard a starship
        //test2: but not to a site
        var scn = GetScenario();
        var blackLeader = scn.GetDSCard("blackLeader");
        var tie = scn.GetDSCard("tie");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), tie);
        scn.MoveCardsToDSHand(blackLeader);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(2, scn.GetDSForcePileCount());
        scn.DSDeployCard(blackLeader);
        assertTrue(scn.DSHasCardChoiceAvailable(tie)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(site)); //test2
        scn.DSChooseCard(tie);
        scn.DSChooseOption("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(tie, blackLeader));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void BlackLeaderMatchingWeaponIsNabooBlasterOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var matching = Filters.matchingWeaponForCharacter(scn.GetDSCard("blackLeader"));
        assertTrue(matching.accepts(scn.game(), scn.GetDSCard("blaster")));
        assertFalse(matching.accepts(scn.game(), scn.GetDSCard("rifle")));
    }

    private int BattleDestiniesWithBlackLeader(boolean galenHere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("blackLeader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(galenHere ? "galen" : "vader"));
        if (!galenHere) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("galen"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void BlackLeaderAddsOneBattleDestinyWhileWithGalenAtASite() {
        assertEquals(2, BattleDestiniesWithBlackLeader(true));
    }

    @Test
    public void BlackLeaderDoesNotAddBattleDestinyWhileGalenAtAnotherSite() {
        assertEquals(1, BattleDestiniesWithBlackLeader(false));
    }

    @Test
    public void BlackLeaderDoesNotAddBattleDestinyWithGalenAtASystem() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("fighter"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetDSCard("fighter"), scn.GetDSCard("vader"));
        scn.BoardAsPassenger(scn.GetDSCard("fighter"), scn.GetDSCard("galen"), scn.GetDSCard("blackLeader"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassBattleStartResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    private VirtualTableScenario ControlPhaseWithLostPile(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("blackLeader"));
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("empiresBack"), scn.GetDSCard("watchYourBack"), scn.GetDSCard("stormtrooper"));
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void BlackLeaderMayUseTwoForceToRetrieveACardWithBackInTitleOncePerControlPhase() {
        //test1: only cards with "back" in title may be retrieved
        //test2: costs 2 Force
        //test3: the card is retrieved to Used Pile
        //test4: once per control phase
        var scn = ControlPhaseWithLostPile(4);
        var blackLeader = scn.GetDSCard("blackLeader");
        var watchYourBack = scn.GetDSCard("watchYourBack");
        assertTrue(scn.DSCardActionAvailable(blackLeader, "Retrieve"));
        scn.DSUseCardAction(blackLeader, "Retrieve");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(watchYourBack);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.USED_PILE, watchYourBack); //test3
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("stormtrooper")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("empiresBack")));
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(blackLeader)); //test4
    }

    @Test
    public void BlackLeaderCannotRetrieveWithOnlyOneForce() {
        var scn = ControlPhaseWithLostPile(1);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("blackLeader")));
    }

    @Test
    public void BlackLeaderCannotRetrieveOutsideYourControlPhase() {
        var scn = ControlPhaseWithLostPile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("blackLeader")));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("blackLeader")));
    }

    @Test
    public void BlackLeaderIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("blackLeader"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("blackLeader")), scn.epsilon);
    }

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of()), new HashMap<>(Map.of("v", "2240_3", "ai", "1240_3", "base", "1240_2", "baseVersion", "2240_2")),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JunoEclipseBlackLeaderSameCardAsTheAiPrintingWithTheOldText() {
        var scn = scenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("ai").getBlueprint(), scn.GetDSCard("v").getBlueprint(),
                "Adds 3 to power of anything she pilots.  Deploys -1 to starships.  Naboo Blaster is a matching weapon for Black Leader.  While with Galen at a site, adds one battle destiny.  During your control phase, may use 2 Force to retrieve a card with 'back' in title.  Immune to attrition < 3.",
                "1240_3", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 4, 27));
    }

    @Test
    public void JunoEclipseBlackLeaderSameTextAndDatesAsTheBasePrintingsVersion() {
        var scn = scenario();
        var version = scn.GetDSCard("v").getBlueprint();
        var baseVersion = scn.GetDSCard("baseVersion").getBlueprint();
        assertEquals(baseVersion.getGameText(), version.getGameText());
        assertEquals(baseVersion.getLegacyVersion().printedOn(), version.getLegacyVersion().printedOn());
        assertEquals(baseVersion.getLegacyVersion().supersededOn(), version.getLegacyVersion().supersededOn());
        assertEquals("1240_2", baseVersion.getLegacyVersion().currentPrintingId());
        assertEquals(scn.GetDSCard("base").getBlueprint().getTitle(), version.getTitle());
    }

    @Test
    public void JunoEclipseBlackLeaderSameUniqueCardAsTheBaseAndAiPrintings() {
        for (String other : new String[]{"base", "ai", "baseVersion"}) {
            var scn = scenario();
            var version = scn.GetDSCard("v");
            var otherCard = scn.GetDSCard(other);
            scn.StartGame();
            var q = scn.game().getModifiersQuerying();
            assertFalse(other, q.isUniquenessOnTableLimitReached(scn.gameState(), otherCard));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), version);
            assertTrue(other, q.isUniquenessOnTableLimitReached(scn.gameState(), otherCard));
        }
    }
}
