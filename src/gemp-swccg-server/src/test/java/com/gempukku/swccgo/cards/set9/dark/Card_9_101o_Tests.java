package com.gempukku.swccgo.cards.set9.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_9_101o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("home", "9_74");
                }},
                new HashMap<>() {{
                    put("jonus", "9_101o");
                    put("scimitar", "9_167");
                    put("kessel", "1_288");
                    put("saber", "9_162");
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void CaptainJonusPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jonus").getBlueprint();

        assertEquals("Captain Jonus", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCIMITAR_SQUADRON);
            add(Keyword.DEATH_SQUADRON);
            add(Keyword.CAPTAIN);
        }});
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    private void jonusLosesBattleAboard(VirtualTableScenario scn, PhysicalCardImpl ship) {
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, ship, scn.GetLSCard("home"));
        scn.BoardAsPilot(ship, scn.GetDSCard("jonus"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(kessel);
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertTrue(scn.GetUnpaidDSBattleDamage() > 3);
    }


    @Test
    public void CaptainJonusPrintedDeploysTwoCheaperAboardScimitar2() {
        var scn = GetScenario();
        var jonus = scn.GetDSCard("jonus");
        var scimitar = scn.GetDSCard("scimitar");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scimitar);
        scn.MoveCardsToDSHand(jonus);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(jonus);
        scn.DSChooseCard(scimitar);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scimitar, jonus));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void CaptainJonusPrintedPaysFullCostAboardAnotherShip() {
        var scn = GetScenario();
        var jonus = scn.GetDSCard("jonus");
        var saber = scn.GetDSCard("saber");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, saber);
        scn.MoveCardsToDSHand(jonus);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(jonus);
        scn.DSChooseCard(saber);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void CaptainJonusPrintedAddsTwoToThePowerOfAnythingHePilots() {
        var scn = GetScenario();
        var jonus = scn.GetDSCard("jonus");
        var scimitar = scn.GetDSCard("scimitar");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scimitar);
        scn.BoardAsPilot(scimitar, jonus);
        assertEquals(3, scn.GetPower(scimitar)); //printed power 1
    }

    @Test
    public void CaptainJonusPrintedForfeitedFromATieBomberSatisfiesAllAttritionAndBattleDamage() {
        var scn = GetScenario();
        var jonus = scn.GetDSCard("jonus");
        var scimitar = scn.GetDSCard("scimitar");
        jonusLosesBattleAboard(scn, scimitar);
        scn.DSPayBattleDamageFromCardInPlay(jonus);
        scn.PassAllResponses();
        assertNull(scn.gameState().getBattleState()); //nothing left to pay
        assertInZone(Zone.AT_LOCATION, scimitar);
        assertEquals(1, scn.GetDSLostPileCount());
        assertInZone(Zone.LOST_PILE, jonus);
    }

    @Test
    public void CaptainJonusPrintedForfeitedFromAnotherShipSatisfiesOnlyHisForfeit() {
        var scn = GetScenario();
        var jonus = scn.GetDSCard("jonus");
        var saber = scn.GetDSCard("saber");
        jonusLosesBattleAboard(scn, saber);
        int damage = scn.GetUnpaidDSBattleDamage();
        scn.DSPayBattleDamageFromCardInPlay(jonus);
        scn.PassAllResponses();
        assertEquals(damage - 3, scn.GetUnpaidDSBattleDamage());
    }
}
