package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_078B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("team", "8_78");
                    put("door", "8_69");
                    put("dense", "8_72");
                    put("great", "8_74");
                    put("bunker", "8_70");
                    put("deactivate", "8_43");
                    put("scout1", "8_10");
                    put("scout2", "8_10");
                    put("scout3", "8_10");
                    put("scout4", "8_10");
                    put("scout5", "8_10");
                    put("scout6", "8_10");
                    put("junkin", "8_29");
                    put("page", "8_19");
                    put("son", "4_1");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("audience", "6_162");
                    put("destroyer", "1_302");
                    put("reserves", "7_242");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                }},
                60, 60,
                STRIKE_TEAM,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private static final StartingSetup STRIKE_TEAM = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("team", "8_78"); // Objective
                put("endor", "8_68"); // Endor
                put("landing", "8_77"); // Endor: Rebel Landing Site
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private void scoutThreeSites(VirtualTableScenario scn, boolean everyPair) {
        scn.StartGame();
        placeExteriorSites(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("door"), scn.GetLSCard("scout1"), scn.GetLSCard("scout2"));
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("scout3"), scn.GetLSCard("scout4"));
        scn.MoveCardsToLocation(scn.GetLSCard("great"), scn.GetLSCard("scout5"), scn.GetLSCard("rebel"));
        if (everyPair) scn.MoveCardsToLocation(scn.GetLSCard("great"), scn.GetLSCard("scout6"));
    }

    private void placeExteriorSites(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("door"));
        scn.MoveLocationToTable(scn.GetLSCard("dense"));
        scn.MoveLocationToTable(scn.GetLSCard("great"));
    }

    private void attemptToBlowAwayBunker(VirtualTableScenario scn, int eachDestiny) {
        var bunker = scn.GetLSCard("bunker");
        var deactivate = scn.GetLSCard("deactivate");
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(bunker, deactivate);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(eachDestiny);
        scn.PrepareLSDestiny(eachDestiny);
        scn.LSUseCardAction(deactivate, "Attempt to 'blow away' Bunker");
        scn.PassAllResponses();
    }

    private void finishBlowingAwayBunker(VirtualTableScenario scn) {
        scn.LSChooseYes(); //relocate to Back Door
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
    }

    private void startFlipped(VirtualTableScenario scn) {
        scn.StartGame();
        placeExteriorSites(scn);
        scn.gameState().flipCard(scn.game(), scn.GetLSCard("team"), true);
    }


    @Test
    public void RebelStrikeTeamStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        for (var card : java.util.List.of(team.getBlueprint(), team.getOtherSideBlueprint())) {
            assertEquals(Side.LIGHT, card.getSide());
            assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
            scn.BlueprintIconCheck(card, new ArrayList<>() {{
                add(Icon.OBJECTIVE);
                add(Icon.ENDOR);
            }});
            scn.BlueprintKeywordCheck(card, new ArrayList<>());
            assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
            assertEquals(Rarity.R, card.getRarity());
        }
        assertEquals(Title.Rebel_Strike_Team, team.getBlueprint().getTitle());
        assertEquals(0, team.getBlueprint().getDestiny(), scn.epsilon);
        assertEquals(Title.Garrison_Destroyed, team.getOtherSideBlueprint().getTitle());
        assertEquals(7, team.getOtherSideBlueprint().getDestiny(), scn.epsilon);
    }

    @Test
    public void RebelStrikeTeamDeploysEndorSystemAndRebelLandingSite() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var endor = scn.GetLSCard("endor");
        var landing = scn.GetLSCard("landing");

        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, team);
        assertInZone(Zone.LOCATIONS, endor, landing);
    }

    @Test
    public void RebelStrikeTeamLimitsForceLossToOneFromYourForceDrainsAtEndor() {
        var scn = GetScenario();
        var door = scn.GetLSCard("door");
        var son = scn.GetLSCard("son");

        scn.StartGame();
        placeExteriorSites(scn);
        scn.MoveCardsToLocation(door, son);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(door);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void RebelStrikeTeamDoesNotLimitYourForceDrainsElsewhere() {
        var scn = GetScenario();
        var son = scn.GetLSCard("son");
        var audience = scn.GetDSCard("audience");

        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(audience, son);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(audience);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }

    @Test
    public void RebelStrikeTeamTakesBunkerOrDeactivateTheShieldGeneratorForTwoForceOncePerDeployPhase() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var bunker = scn.GetLSCard("bunker");
        var deactivate = scn.GetLSCard("deactivate");
        var door = scn.GetLSCard("door");

        scn.StartGame();
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(bunker, deactivate, door);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(team, "Take card from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(bunker);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, bunker);
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(team));
    }

    @Test
    public void RebelStrikeTeamFlipsInYourMovePhaseWithTwoScoutsAtThreeExteriorEndorSites() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        scoutThreeSites(scn, true);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(team.isFlipped());
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(team.isFlipped());
    }

    @Test
    public void RebelStrikeTeamDoesNotFlipWhenOneSiteHasOnlyOneScout() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        scoutThreeSites(scn, false);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(team.isFlipped());
    }

    @Test
    public void GarrisonDestroyedMakesYourRebelScoutsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var scout1 = scn.GetLSCard("scout1");
        var rebel = scn.GetLSCard("rebel");
        var great = scn.GetLSCard("great");
        startFlipped(scn);
        scn.MoveCardsToLocation(great, scout1, rebel);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scout1), scn.epsilon);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), rebel), scn.epsilon);
    }

    @Test
    public void GarrisonDestroyedRetrievesOneScoutOfAbilityUnderThreeEachDrawPhase() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var scout1 = scn.GetLSCard("scout1");
        var junkin = scn.GetLSCard("junkin");
        var page = scn.GetLSCard("page");
        var rebel = scn.GetLSCard("rebel");
        startFlipped(scn);
        scn.MoveCardsToTopOfOwnLostPile(scout1, junkin, page, rebel);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSUseCardAction(team, "Retrieve a Rebel scout");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount()); //not the ability 3 scout or the Rebel who is not a scout
        scn.LSChooseCard(junkin);
        scn.PassAllResponses();
        assertNotEquals(Zone.LOST_PILE, junkin.getZone());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(team));
    }

    @Test
    public void GarrisonDestroyedKeepsOpponentFromCancelingYourForceDrainWhereYouHaveAScout() {
        var scn = GetScenario();
        var scout1 = scn.GetLSCard("scout1");
        var great = scn.GetLSCard("great");
        var reserves = scn.GetDSCard("reserves");
        var trooper = scn.GetDSCard("trooper");
        startFlipped(scn);
        scn.MoveCardsToLocation(great, scout1);
        scn.MoveCardsToDSSideOfTable(reserves);
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(great);
        assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardActionAvailable(reserves));
    }

    @Test
    public void GarrisonDestroyedLetsOpponentCancelYourForceDrainWhereYouHaveNoScout() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var great = scn.GetLSCard("great");
        var reserves = scn.GetDSCard("reserves");
        var trooper = scn.GetDSCard("trooper");
        startFlipped(scn);
        scn.MoveCardsToLocation(great, rebel);
        scn.MoveCardsToDSSideOfTable(reserves);
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(great);
        assertTrue(scn.DSCardActionAvailable(reserves));
    }

    @Test
    public void RebelStrikeTeamFlipsWhenBunkerIsBlownAway() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var bunker = scn.GetLSCard("bunker");

        scn.StartGame();
        placeExteriorSites(scn);
        attemptToBlowAwayBunker(scn, 7);
        finishBlowingAwayBunker(scn);
        assertTrue(bunker.isBlownAway());
        assertTrue(team.isFlipped());
    }

    @Test
    public void RebelStrikeTeamAddsNothingToEpicEventDestinyDraws() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var bunker = scn.GetLSCard("bunker");

        scn.StartGame();
        attemptToBlowAwayBunker(scn, 5);
        assertFalse(bunker.isBlownAway());
        assertFalse(team.isFlipped());
    }

    @Test
    public void GarrisonDestroyedAddsTwoToEachOfYourEpicEventDestinyDraws() {
        var scn = GetScenario();
        var bunker = scn.GetLSCard("bunker");
        startFlipped(scn);
        attemptToBlowAwayBunker(scn, 5);
        finishBlowingAwayBunker(scn);
        assertTrue(bunker.isBlownAway());
    }

    @Test
    public void GarrisonDestroyedStaysWhenBunkerIsBlownAwayEvenIfOpponentControlsEndorSystem() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var bunker = scn.GetLSCard("bunker");
        var endor = scn.GetLSCard("endor");
        var destroyer = scn.GetDSCard("destroyer");
        startFlipped(scn);
        attemptToBlowAwayBunker(scn, 5);
        finishBlowingAwayBunker(scn);
        scn.MoveCardsToLocation(endor, destroyer);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(bunker.isBlownAway());
        assertTrue(team.isFlipped());
    }

    @Test
    public void GarrisonDestroyedFlipsBackWhenOpponentControlsEndorSystemInTheirMovePhase() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var endor = scn.GetLSCard("endor");
        var destroyer = scn.GetDSCard("destroyer");
        startFlipped(scn);
        scn.MoveCardsToLocation(endor, destroyer);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(team.isFlipped());
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(team.isFlipped());
    }

    @Test
    public void GarrisonDestroyedFlipsBackWhenOpponentControlsThreeExteriorEndorSites() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var door = scn.GetLSCard("door");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        startFlipped(scn);
        scn.MoveCardsToLocation(door, trooper);
        scn.MoveCardsToLocation(dense, trooper2);
        scn.MoveCardsToLocation(great, trooper3);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(team.isFlipped());
    }

    @Test
    public void GarrisonDestroyedStaysWhenOpponentControlsOnlyTwoExteriorEndorSites() {
        var scn = GetScenario();
        var team = scn.GetLSCard("team");
        var door = scn.GetLSCard("door");
        var dense = scn.GetLSCard("dense");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        startFlipped(scn);
        scn.MoveCardsToLocation(door, trooper);
        scn.MoveCardsToLocation(dense, trooper2);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(team.isFlipped());
    }
}
