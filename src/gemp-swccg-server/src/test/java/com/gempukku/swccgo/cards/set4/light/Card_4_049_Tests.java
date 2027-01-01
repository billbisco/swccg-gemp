package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("repairs", "4_49");
                    put("effect", "9_37");
                    put("utinni", "1_46");
                    put("political", "12_48");
                    put("luke", "1_19");
                    put("interrupt", "1_109");
                }},
                new HashMap<>() {{
                    put("limited", "1_255");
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
    public void EffectiveRepairsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("repairs").getBlueprint();

        assertEquals("Effective Repairs", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EffectiveRepairsUsedCancelsLimitedResources() {
        var scn = GetScenario();
        var repairs = scn.GetLSCard("repairs");
        var effect = scn.GetLSCard("effect");
        var limited = scn.GetDSCard("limited");
        //test1: it has no effect
        scn.StartGame();
        scn.MoveCardsToDSHand(limited);
        scn.MoveCardsToLSHand(repairs);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.DSPlayCard(limited);
        assertTrue(Offered(scn, VirtualTableScenario.LS, repairs));
        scn.LSPlayUsedInterrupt(repairs);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, repairs);
        assertInZone(Zone.TOP_OF_LOST_PILE, limited);
        assertEquals(0, scn.GetLSLostPileCount()); //test1
    }

    @Test
    public void EffectiveRepairsLostRetrievesEffectOfAnyKindIntoHandForThreeForce() {
        var scn = GetScenario();
        var repairs = scn.GetLSCard("repairs");
        var effect = scn.GetLSCard("effect");
        var utinni = scn.GetLSCard("utinni");
        var political = scn.GetLSCard("political");
        var luke = scn.GetLSCard("luke");
        var interrupt = scn.GetLSCard("interrupt");
        //test1: an Effect, a Utinni Effect or a Political Effect
        //test2: 3 Force
        scn.StartGame();
        scn.MoveCardsToLSHand(repairs);
        scn.MoveCardsToTopOfLSLostPile(effect, utinni, political, luke, interrupt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayLostInterrupt(repairs);
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, effect)); //test1
        assertTrue(Selectable(scn, VirtualTableScenario.LS, utinni));
        assertTrue(Selectable(scn, VirtualTableScenario.LS, political));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, luke));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, interrupt));
        scn.LSChooseCard(utinni);
        scn.PassAllResponses();
        assertInHand(utinni);
        assertEquals(3, force - scn.GetLSForcePileCount()); //test2
        assertInZone(Zone.TOP_OF_LOST_PILE, repairs);
    }

    @Test
    public void EffectiveRepairsLostNeedsThreeForce() {
        var scn = GetScenario();
        var repairs = scn.GetLSCard("repairs");
        var effect = scn.GetLSCard("effect");

        scn.StartGame();
        scn.MoveCardsToLSHand(repairs);
        scn.MoveCardsToTopOfLSLostPile(effect);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(repairs));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
