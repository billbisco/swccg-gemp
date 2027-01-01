package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nabrun", "1_97");
                    put("trooper", "1_28");
                    put("jyn", "206_4");
                }},
                new HashMap<>() {{
                    put("solo", "210_41");
                    put("rodian", "2_104");
                    put("vader", "1_168");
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
    public void OotaGootaSoloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("solo").getBlueprint();

        assertEquals("Oo-ta Goo-ta, Solo?", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_10);
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void OotaGootaSoloCancelsNabrunLeids() {
        var scn = GetScenario();
        var solo = scn.GetDSCard("solo");
        var nabrun = scn.GetLSCard("nabrun");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLSHand(nabrun);
        scn.MoveCardsToDSHand(solo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(site);
        scn.LSChooseCard(elsewhere);
        scn.LSChooseCard(trooper);
        scn.PassDestinyDrawResponses();
        scn.LSChooseYes();
        scn.PassForceUseResponses();
        scn.DSPlayCard(solo);
        scn.PassAllResponses();
        assertAtLocation(site, trooper);
        assertInZone(Zone.TOP_OF_LOST_PILE, nabrun);
        assertInZone(Zone.TOP_OF_USED_PILE, solo);
    }

    @Test
    public void OotaGootaSoloTakesRodianIntoHandForOneForce() {
        var scn = GetScenario();
        var solo = scn.GetDSCard("solo");
        var rodian = scn.GetDSCard("rodian");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToDSHand(solo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(rodian, vader);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(solo, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(rodian);
        scn.PassAllResponses();
        assertInHand(rodian);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void OotaGootaSoloBreaksCoverOfUndercoverSpyDuringOwnMovePhase() {
        var scn = GetScenario();
        var solo = scn.GetDSCard("solo");
        var jyn = scn.GetLSCard("jyn");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToOpponentLocation(site, jyn);
        scn.MakeCardGoUndercover(jyn);
        scn.MoveCardsToDSHand(solo);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(solo, "Break a spy's cover"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(solo, "Break a spy's cover");
        scn.DSChooseCard(jyn);
        scn.PassAllResponses();
        assertFalse(jyn.isUndercover());
        assertInZone(Zone.TOP_OF_LOST_PILE, solo);
    }
}
