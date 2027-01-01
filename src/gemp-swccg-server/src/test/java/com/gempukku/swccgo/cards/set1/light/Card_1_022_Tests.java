package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("owen", "1_22");
                    put("beru", "1_2");
                    put("luke", "1_19");
                    put("farm", "1_132");
                    put("vaporator", "1_41");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                40, 40,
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
    public void OwenLarsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("owen").getBlueprint();

        assertEquals("Owen Lars", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    private int forceSpentDeploying(VirtualTableScenario scn, PhysicalCardImpl site) {
        var owen = scn.GetLSCard("owen");
        scn.MoveCardsToLSHand(owen);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(owen, site);
        assertAtLocation(site, owen);
        return force - scn.GetLSForcePileCount();
    }

    private void loseOwenInBattle(VirtualTableScenario scn, boolean opponentsTurn) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("owen"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        if (opponentsTurn) scn.SkipToPhase(Phase.BATTLE); else scn.SkipToLSTurn(Phase.BATTLE);
        if (opponentsTurn) scn.DSStartBattleAndSkipToWeaponsSegment(site); else scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("owen"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("owen"));
    }


    @Test
    public void OwenLarsDeploysFreeAtLarsMoistureFarm() {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        assertEquals(0, forceSpentDeploying(scn, farm));
    }

    @Test
    public void OwenLarsDeploysForTwoElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(2, forceSpentDeploying(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void OwenLarsIsPowerPlusTwoWithBeruOrAVaporatorAtSameSite() {
        var scn = GetScenario();
        var owen = scn.GetLSCard("owen");
        var beru = scn.GetLSCard("beru");
        var vaporator = scn.GetLSCard("vaporator");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, owen, han);
        assertEquals(1, scn.GetPower(owen));
        scn.MoveCardsToLocation(site, beru);
        assertEquals(3, scn.GetPower(owen));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), beru);
        assertEquals(1, scn.GetPower(owen));
        scn.AttachCardsTo(site, vaporator);
        assertEquals(3, scn.GetPower(owen));
    }

    @Test
    public void OwenLarsLostDuringOpponentsTurnMakesLukePowerPlusThreeUntilEndOfYourNextTurn() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        loseOwenInBattle(scn, true);
        assertEquals(6, scn.GetPower(luke)); //3 printed
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(6, scn.GetPower(luke));
        scn.SkipToDSTurn();
        assertEquals(3, scn.GetPower(luke));
    }

    @Test
    public void OwenLarsLostDuringYourOwnTurnDoesNothingForLuke() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        loseOwenInBattle(scn, false);
        assertEquals(3, scn.GetPower(luke));
    }
}
