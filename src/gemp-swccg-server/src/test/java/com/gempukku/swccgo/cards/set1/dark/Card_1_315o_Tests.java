package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_315o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("stick", "1_315o");
                    put("tusken", "1_196");
                    put("trooper", "1_194");
                }}
        );
    }

    @Test
    public void GaderffiiStickPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stick").getBlueprint();

        assertEquals("Gaderffii Stick", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void GaderffiiStickPrintedDeploysOnTuskenRaiderForTwoForce() {
        var scn = GetScenario();
        var stick = scn.GetDSCard("stick");
        var tusken = scn.GetDSCard("tusken");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, tusken, trooper);
        scn.MoveCardsToDSHand(stick);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(stick);
        assertFalse(scn.DSHasCardChoiceAvailable(trooper));
        scn.DSChooseCard(tusken);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tusken, stick));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void GaderffiiStickPrintedKnocksAwayWeaponsWhenTotalDestinyExceedsFive() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var rifle = scn.GetLSCard("rifle");
        var stick = scn.GetDSCard("stick");
        var tusken = scn.GetDSCard("tusken");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, tusken, luke, han);
        scn.AttachCardsTo(tusken, stick);
        scn.AttachCardsTo(luke, rifle);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(stick);
        assertFalse(scn.DSHasCardChoiceAvailable(han));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(rifle));
        assertTrue(scn.IsAttachedTo(luke, rifle));
    }

    @Test
    public void GaderffiiStickPrintedDoesNothingWhenTotalDestinyIsFive() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var rifle = scn.GetLSCard("rifle");
        var stick = scn.GetDSCard("stick");
        var tusken = scn.GetDSCard("tusken");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, tusken, luke, han);
        scn.AttachCardsTo(tusken, stick);
        scn.AttachCardsTo(luke, rifle);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(stick);
        assertFalse(scn.DSHasCardChoiceAvailable(han));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(rifle));
        assertTrue(scn.IsAttachedTo(luke, rifle));
    }

    @Test
    public void GaderffiiStickPrintedIsOptional() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var rifle = scn.GetLSCard("rifle");
        var stick = scn.GetDSCard("stick");
        var tusken = scn.GetDSCard("tusken");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, tusken, luke, han);
        scn.AttachCardsTo(tusken, stick);
        scn.AttachCardsTo(luke, rifle);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);
        assertTrue(scn.DSCardActionAvailable(stick));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(rifle));
        assertTrue(scn.IsAttachedTo(luke, rifle));
    }
}
