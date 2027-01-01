package com.gempukku.swccgo.cards.set1111.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class Card_1111_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scum", "1111_7");
                    put("saber", "1_85");
                    put("luke", "1_19");
                    put("starting", "1105_10");
                    put("grabber", "13_3");
                    put("shield", "13_15");
                    put("xwing", "1_146");
                    put("system", "1_127");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("overload", "1_263");
                    put("assault", "1_238");
                    put("weapons", "6_154");
                    put("smooch", "6_155");
                    put("wookiee", "3_127");
                    put("overload", "1_263");
                    put("slave", "5_177");
                    put("boba", "5_91");
                    put("tie", "1_304");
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
    public void IDontNeedTheirScumEitherStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scum").getBlueprint();

        assertEquals("I Don't Need Their Scum, Either", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void IDontNeedTheirScumEitherSitsInHandAsAUsedInterrupt() {
        var scn = GetScenario();
        var scum = scn.GetLSCard("scum");

        scn.StartGame();
        scn.MoveCardsToLSHand(scum);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(Zone.HAND, scum.getZone());
        assertEquals(CardSubtype.USED, scum.getBlueprint().getCardSubtype());
    }

    private VirtualTableScenario ControlPhase(boolean stacked) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("starting"));
        if (stacked)
            scn.StackCardsFaceDownOn(scn.GetLSCard("starting"), scn.GetLSCard("grabber"), scn.GetLSCard("shield"));
        scn.MoveCardsToLSHand(scn.GetLSCard("scum"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void IDontNeedTheirScumEitherTakesGrabberFromUnderStartingEffect() {
        var scn = ControlPhase(true);
        scn.LSPlayCard(scn.GetLSCard("scum"), "Take grabber into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("grabber"));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("starting"), scn.GetLSCard("shield")));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("scum"));
    }

    @Test
    public void IDontNeedTheirScumEitherPlaysDefensiveShieldFromUnderStartingEffect() {
        var scn = ControlPhase(true);
        scn.LSPlayCard(scn.GetLSCard("scum"), "Play a Defensive Shield");
        scn.LSChooseCard(scn.GetLSCard("shield"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("shield"));
    }

    @Test
    public void IDontNeedTheirScumEitherNeedsCardsUnderStartingEffect() {
        var scn = ControlPhase(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("scum")));
    }

    @Test
    public void IDontNeedTheirScumEitherCancelsCounterAssault() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("scum"));
        scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
        scn.EnsureDSForcePile(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("assault"));
        PassUntilAvailable(scn, scn.LS, scn.GetLSCard("scum"));
        scn.LSPlayCard(scn.GetLSCard("scum"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("assault"));
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    private void PassUntilAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        fail();
    }

    private VirtualTableScenario OpponentReacts() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("scum"));
        scn.MoveCardsToDSHand(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(12);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(scn.GetLSCard("system"));
        return scn;
    }

    @Test
    public void IDontNeedTheirScumEitherCancelsReactOfIndependentStarship() {
        var scn = OpponentReacts();
        scn.DSUseCardAction(scn.GetDSCard("slave"));
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.DSChooseCard(scn.GetLSCard("system"));
        PassUntilAvailable(scn, scn.LS, scn.GetLSCard("scum"));
        scn.LSPlayCard(scn.GetLSCard("scum"), "Cancel 'react'");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        assertTrue(scn.IsActiveBattle());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("scum"));
    }
}
