package com.gempukku.swccgo.cards.set4.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_098_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("controlRoom", "1_123");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("derdram", "4_98");
                    put("hypo", "2_112");
                    put("ito", "2_93");
                    put("corridor", "1_284");
                    put("comm", "4_159");
                    put("warRoom", "1_287");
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
    public void CorporalDerdramStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("derdram").getBlueprint();

        assertEquals("Corporal Derdram", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CorporalDerdramIsPowerPlusOneAtAnyExecutorSite() {
        var scn = GetScenario();
        var derdram = scn.GetDSCard("derdram");
        var comm = scn.GetDSCard("comm");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(comm);
        scn.MoveCardsToLocation(dsSite, derdram);
        assertEquals(3, scn.GetPower(derdram));
        scn.MoveCardsToLocation(comm, derdram);
        assertEquals(4, scn.GetPower(derdram));
    }

    @Test
    public void CorporalDerdramCancelsGameTextOfDetentionBlockControlRoomWhileAtDetentionBlockCorridor() {
        var scn = GetScenario();
        var controlRoom = scn.GetLSCard("controlRoom");
        var derdram = scn.GetDSCard("derdram");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(controlRoom);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, derdram);
        assertFalse(controlRoom.isGameTextCanceled());
        scn.MoveCardsToLocation(corridor, derdram);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(controlRoom.isGameTextCanceled());
        assertFalse(warRoom.isGameTextCanceled());
    }

    @Test
    public void CorporalDerdramTakesOneITOOrHypoIntoHandForOneForce() {
        var scn = GetScenario();
        var derdram = scn.GetDSCard("derdram");
        var hypo = scn.GetDSCard("hypo");
        var ito = scn.GetDSCard("ito");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, derdram);
        scn.MoveCardsToTopOfDSReserveDeck(hypo, ito);
        scn.DSActivateForceCheat(0);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(hypo, ito);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(derdram);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(hypo);
        scn.PassAllResponses();
        assertInHand(hypo);
        assertInZone(Zone.RESERVE_DECK, ito);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
