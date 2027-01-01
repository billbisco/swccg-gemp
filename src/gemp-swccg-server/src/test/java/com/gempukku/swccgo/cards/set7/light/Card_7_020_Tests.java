package com.gempukku.swccgo.cards.set7.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("harc", "7_20");
                    put("speeder", "3_67");
                    put("swamp", "12_80");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("mosEisley", "1_295");
                    put("trooper2", "1_194");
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
    public void HarcSeffStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("harc").getBlueprint();

        assertEquals("Harc Seff", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
        }});
    }

    @Test
    public void HarcSeffIsPowerPlusOneAtASwamp() {
        var scn = GetScenario();
        var harc = scn.GetLSCard("harc");
        var swamp = scn.GetLSCard("swamp");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(dsSite, harc);
        assertEquals(2, scn.GetPower(harc));
        scn.MoveCardsToLocation(swamp, harc);
        assertEquals(3, scn.GetPower(harc));
    }

    @Test
    public void HarcSeffAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var harc = scn.GetLSCard("harc");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder);
        scn.BoardAsPilot(speeder, harc);
        assertEquals(5, scn.GetPower(speeder));
    }

    @Test
    public void HarcSeffReducesForceLossFromAForceDrainAtAnAdjacentSiteByForceUsed() {
        var scn = GetScenario();
        var harc = scn.GetLSCard("harc");
        var trooper = scn.GetDSCard("trooper");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, harc);
        scn.MoveCardsToLocation(mosEisley, trooper);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.DSForceDrainAt(mosEisley);
        scn.PassForceDrainStartResponses();
        int drain = scn.GetForceDrainTotal();
        scn.DSPass();
        scn.LSUseCardAction(harc, "Reduce Force loss");
        scn.LSDecided(1);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        for (int i = 1; i < drain; i++) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(drain - 1, scn.GetLSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void HarcSeffMayNotReduceForceLossFromAForceDrainAtANonAdjacentSite() {
        var scn = GetScenario();
        var harc = scn.GetLSCard("harc");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, harc);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }
}
