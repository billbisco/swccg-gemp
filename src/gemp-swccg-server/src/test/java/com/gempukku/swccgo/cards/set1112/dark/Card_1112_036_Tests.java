package com.gempukku.swccgo.cards.set1112.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1112_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return GetScenario("other", "1_28");
    }

    private VirtualTableScenario GetScenario(String extraName, String extraLightCard) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put(extraName, extraLightCard);
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("lifttube", "1_148");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("gate", "1112_36");
                    put("corridor", "1_284");
                    put("military", "1_286");
                    put("warroom", "1_287");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void LaserGateStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gate").getBlueprint();

        assertEquals("Laser Gate", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Security corridors are guarded by a grid of laser emplacements which can be activated upon demand to seal off sensitive areas from intrusion.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DEVICE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LaserGateDeploysBetweenTwoInteriorDeathStarSites() {
        var scn = GetScenario();
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.MoveCardsToHand(gate);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);

        assertTrue(scn.DSDeployAvailable(gate));
        scn.DSDeployCard(gate);
        scn.DSChooseCard(corridor);
        scn.DSChooseCard(military);
        scn.PassAllResponses();

        assertEquals(Zone.BETWEEN_SITES, gate.getZone());
    }

    @Test
    public void LaserGateOpponentsCharactersDeployPlusTwoToAdjacentSitesOnly() {
        var scn = GetScenario();
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");
        var warroom = scn.GetDSCard("warroom");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.MoveLocationToTable(warroom);

        int base = (int) scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), luke, luke, corridor, false, null, false, 0, null, false);
        scn.PlaceBetweenSites(corridor, military, gate);
        int withGate = (int) scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), luke, luke, corridor, false, null, false, 0, null, false);
        assertEquals(base + 2, withGate);
        int withGateMilitary = (int) scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), luke, luke, military, false, null, false, 0, null, false);
        assertEquals(base + 2, withGateMilitary);
        int warroomCost = (int) scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), luke, luke, warroom, false, null, false, 0, null, false);
        assertEquals(base, warroomCost);
    }

    @Test
    public void LaserGateOpponentLosesOneForceToPassCharacterAcrossGate() {
        var scn = GetScenario();
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.PlaceBetweenSites(corridor, military, gate);
        scn.MoveCardsToLocation(corridor, luke);

        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(5);
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSMoveCard(luke, military);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(military.getCardId(), scn.game().getModifiersQuerying().getLocationThatCardIsAt(scn.gameState(), luke).getCardId());
        assertEquals(lostBefore + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void LaserGateDoesNotChargeYourOwnCharacters() {
        var scn = GetScenario();
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.PlaceBetweenSites(corridor, military, gate);
        scn.MoveCardsToLocation(corridor, trooper);

        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(5);
        int lostBefore = scn.GetDSLostPileCount();
        int lsLostBefore = scn.GetLSLostPileCount();
        scn.DSMoveCard(trooper, military);
        scn.PassAllResponses();

        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lostBefore, scn.GetDSLostPileCount());
        assertEquals(lsLostBefore, scn.GetLSLostPileCount());
    }

    @Test
    public void LaserGateCharacterAboardLiftTubePassesFree() {
        var scn = GetScenario();
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");
        var lifttube = scn.GetLSCard("lifttube");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.PlaceBetweenSites(corridor, military, gate);
        scn.MoveCardsToLocation(corridor, lifttube);
        scn.BoardAsPassenger(lifttube, luke);

        scn.SkipToLSTurn(Phase.MOVE);
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSMoveCard(lifttube, military);
        scn.PassAllResponses();

        assertFalse(scn.AwaitingLSForceLossPayment());
        assertAtLocation(military, lifttube);
        assertTrue(scn.IsAboard(lifttube, luke));
        assertEquals(lostBefore, scn.GetLSLostPileCount());
    }

    @Test
    public void LaserGateCannotDeployNextToAnExteriorSite() {
        var scn = GetScenario();
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToHand(gate);
        scn.SkipToPhase(Phase.DEPLOY);

        //test1: the only other sites on table are the (exterior) starting sites
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(gate)); //test1
    }

    @Test
    public void LaserGateLeavingTableEndsTheDeployCostIncrease() {
        var scn = GetScenario();
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.PlaceBetweenSites(corridor, military, gate);
        assertEquals(5, deployCostTo(scn, luke, corridor));
        scn.MoveCardsToHand(gate);
        assertEquals(3, deployCostTo(scn, luke, corridor));
    }

    @Test
    public void LaserGateDoesNotRaiseDeployCostOfYourOwnCharacters() {
        var scn = GetScenario();
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.PlaceBetweenSites(corridor, military, gate);
        assertEquals(1, deployCostTo(scn, scn.GetDSCard("trooper"), corridor));
    }

    private int deployCostTo(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return (int) scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site, false, null, false, 0, null, false);
    }

    /** Luke fires a Blaster Rifle (destiny +1) at a Stormtrooper (defense value 1), drawing destiny 1. */
    private boolean rifleHitsAt(String siteName) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var trooper = scn.GetDSCard("trooper");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");
        var site = scn.GetDSCard(siteName);

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.PlaceBetweenSites(corridor, military, scn.GetDSCard("gate"));
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.AttachCardsTo(luke, rifle);
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);

        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(rifle, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw();
        return trooper.isHit();
    }

    @Test
    public void LaserGateReducesWeaponDestinyByOneAtBothAdjacentSites() {
        assertFalse(rifleHitsAt("corridor"));
        assertFalse(rifleHitsAt("military"));
    }

    @Test
    public void LaserGateDoesNotReduceWeaponDestinyAtOtherSites() {
        assertTrue(rifleHitsAt("warroom"));
    }

    @Test
    public void LaserGateYourForceGenerationAtAdjacentSitesMayNotBeLimited() {
        var scn = GetScenario("objective", "10_26");
        var gate = scn.GetDSCard("gate");
        var corridor = scn.GetDSCard("corridor");
        var military = scn.GetDSCard("military");
        var warroom = scn.GetDSCard("warroom");
        var objective = scn.GetLSCard("objective");

        scn.MoveOutOfPlay(objective);
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(military);
        scn.MoveLocationToTable(warroom);
        // The back of the objective limits Dark Side's Force generation to 1 at each non-battleground location
        scn.MoveCardsToLSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);

        assertEquals(1, generationAt(scn, warroom));
        scn.PlaceBetweenSites(military, warroom, gate);
        assertEquals(2, generationAt(scn, warroom));
    }

    private int generationAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        return (int) scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), site, scn.DS);
    }
}
