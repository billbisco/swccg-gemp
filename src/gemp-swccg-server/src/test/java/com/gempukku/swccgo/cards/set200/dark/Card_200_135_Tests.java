package com.gempukku.swccgo.cards.set200.dark;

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
import static org.junit.Assert.assertTrue;

public class Card_200_135_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("hound", "200_135");
                    put("bossk", "4_92");
                    put("tarkin", "1_179");
                    put("tatooine", "1_289");
                    put("response", "9_121");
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
    public void HoundsToothStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hound").getBlueprint();

        assertEquals("Hound's Tooth", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(1, card.getPilotCapacity());
        assertEquals(6, card.getPassengerCapacity());
        assertEquals(1, card.getVehicleCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void HoundsToothDeploysAndMovesLikeAStarfighterWithOnlyAnAlienPilot() {
        var scn = GetScenario();
        var hound = scn.GetDSCard("hound");
        var bossk = scn.GetDSCard("bossk");
        var tarkin = scn.GetDSCard("tarkin");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSHand(hound, bossk, tarkin);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(hound);
        scn.DSExpectDecision("Choose a pilot from hand");
        assertTrue(scn.DSHasCardChoiceNotAvailable(tarkin));
        scn.DSChooseCard(bossk);
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(hound, bossk));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(hound, "Land");
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, hound);
    }

    @Test
    public void HoundsToothAddsOneBattleDestinyAndIsImmuneToAttritionLessThanFourWhileBosskPilots() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var hound = scn.GetDSCard("hound");
        var bossk = scn.GetDSCard("bossk");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, hound, xwing);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), hound), scn.epsilon);
        scn.BoardAsPilot(hound, bossk);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), hound), scn.epsilon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void HoundsToothDeploysWithBosskUsingCombatResponse() {
        var scn = GetScenario();
        var hound = scn.GetDSCard("hound");
        var bossk = scn.GetDSCard("bossk");
        var tatooine = scn.GetDSCard("tatooine");
        var response = scn.GetDSCard("response");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSSideOfTable(response);
        scn.MoveCardsToDSHand(hound);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(bossk);
        scn.DSUseCardAction(response);
        scn.DSChooseCard(hound);
        scn.PassAllResponses();
        scn.DSChooseCard(bossk);
        scn.PassAllResponses();
        assertAtLocation(tatooine, hound);
        assertTrue(scn.IsAboardAsPilot(hound, bossk));
    }
}
