package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luminous", "9_77");
                    put("scout", "8_10");
                    put("covert", "8_45");
                    put("kessel", "1_126");
                    put("bay", "1_129");
                    put("pilot", "1_27");
                    put("tat", "1_127");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("trooper", "1_194");
                }},
                60, 60,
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
    public void LuminousStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luminous").getBlueprint();

        assertEquals("Luminous", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MEDIUM_TRANSPORT);
        }});
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    @Test
    public void LuminousPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var luminous = scn.GetLSCard("luminous");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, luminous);
        assertEquals(2, scn.GetLSAbilityAtLocation(kessel));
        assertEquals(1, scn.GetPower(luminous));
        assertEquals(1, luminous.getBlueprint().getPilotCapacity());
        assertEquals(6, luminous.getBlueprint().getPassengerCapacity());
    }

    @Test
    public void LuminousDeploysLikeAStarfighterToADockingBay() {
        var scn = GetScenario();
        var luminous = scn.GetLSCard("luminous");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSHand(luminous);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(luminous, bay);
        assertAtLocation(bay, luminous);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void LuminousTakesOffFromADockingBayLikeAStarfighter() {
        var scn = GetScenario();
        var luminous = scn.GetLSCard("luminous");
        var bay = scn.GetLSCard("bay");
        var tat = scn.GetLSCard("tat");

        scn.StartGame();
        scn.MoveLocationToTable(tat);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, luminous);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(luminous, "Take off");
        scn.LSChooseCard(tat);
        scn.PassAllResponses();
        assertAtLocation(tat, luminous);
    }

    @Test
    public void LuminousInBattleLetsCovertLandingAddOneBattleDestiny() {
        var scn = GetScenario();
        var luminous = scn.GetLSCard("luminous");
        var covert = scn.GetLSCard("covert");
        var kessel = scn.GetLSCard("kessel");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, luminous, tie);
        scn.MoveCardsToLSHand(covert);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(kessel);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(covert);
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LuminousLetsCovertLandingAddOneBattleDestinyEvenWhileLanded() {
        var scn = GetScenario();
        var luminous = scn.GetLSCard("luminous");
        var covert = scn.GetLSCard("covert");
        var bay = scn.GetLSCard("bay");
        var pilot = scn.GetLSCard("pilot");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, luminous, pilot, trooper);
        scn.MoveCardsToLSHand(covert);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(bay);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(covert);
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LuminousThatJustLandedLetsCovertLandingDeployScoutsAboard() {
        var scn = GetScenario();
        var luminous = scn.GetLSCard("luminous");
        var covert = scn.GetLSCard("covert");
        var tat = scn.GetLSCard("tat");
        var bay = scn.GetLSCard("bay");
        var scout = scn.GetLSCard("scout");
        var pilot = scn.GetLSCard("pilot");

        scn.StartGame();
        scn.MoveLocationToTable(tat);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(tat, luminous);
        scn.MoveCardsToLSHand(covert);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToTopOfOwnReserveDeck(scout, pilot);
        scn.LSUseCardAction(luminous, "Land");
        scn.LSChooseCard(bay);
        scn.PassResponses("LANDING");
        scn.DSPass();
        scn.LSPlayCard(covert);
        scn.PassAllResponses();
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(luminous, scout));
    }
}
