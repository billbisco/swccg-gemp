package com.gempukku.swccgo.cards.set1220.dark;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("system", "1_127");
                    put("anger", "4_16");
                    put("cantina", "1_128");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("decree", "1220_38");
                    put("t1", "1_194");
                    put("t2", "1_194");
                    put("t3", "1_194");
                    put("t4", "1_194");
                }},
                10, 10,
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
    public void ImperialDecreeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("decree").getBlueprint();

        assertEquals("Imperial Decree", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImperialDecreeDeploysOnTable() {
        var scn = GetScenario();
        var decree = scn.GetDSCard("decree");

        scn.StartGame();
        scn.MoveCardsToDSHand(decree);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(decree));
        scn.DSDeployCard(decree);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, decree);
    }

    private boolean mayUse(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.DSDecisionAvailable("response") && scn.DSCardActionAvailable(scn.GetDSCard("decree"), text)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSDecisionAvailable("response") && scn.DSCardActionAvailable(scn.GetDSCard("decree"), text);
    }

    /** The end of Light's first turn, with the Tatooine system (2 Light, 1 Dark side Force icon) on table. */
    private VirtualTableScenario startOfYourTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        assertTrue(mayUse(scn, "Activate using Light Side icons"));
        return scn;
    }

    @Test
    public void ImperialDecreeAtStartOfYourTurnMayLoseOneForceToActivateWithLightSideForceIcons() {
        var scn = startOfYourTurn();
        scn.PassAllResponses();
        int normal = scn.DSActivateMaxForceAndPass();

        scn = startOfYourTurn();
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("decree"), "Activate using Light Side icons");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertEquals(normal + 1, scn.DSActivateMaxForceAndPass());
    }

    /** You must lose 4 Force to Anger, Fear, Aggression while you occupy the given number of battlegrounds. */
    private VirtualTableScenario aboutToLoseFourForce(int battlegrounds) {
        var scn = GetScenario();
        var anger = scn.GetLSCard("anger");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        var sites = List.of(scn.GetDSStartingLocation(), scn.GetLSStartingLocation(), scn.GetLSCard("cantina"), scn.GetLSCard("farm"));
        for (int i = 0; i < battlegrounds; i++) {
            scn.MoveCardsToLocation(sites.get(i), scn.GetDSCard("t" + (i + 1)));
        }
        scn.MoveCardsToTopOfDSReserveDeck(anger, scn.GetDSFiller(1));
        anger.setInserted(true);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(1);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        scn.LSPass();
        return scn;
    }

    private void reducesLossTo(int battlegrounds, int loss) {
        var scn = aboutToLoseFourForce(battlegrounds);
        int before = scn.GetDSLostPileCount();
        assertTrue(mayUse(scn, "Reduce Force loss"));
        scn.DSUseCardAction(scn.GetDSCard("decree"), "Reduce Force loss");
        scn.PassAllResponsesUntil("Force to lose");
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(before + loss, scn.GetDSLostPileCount());
    }

    @Test
    public void ImperialDecreeReducesForceLossByTheNumberOfBattlegroundsYouOccupy() {
        reducesLossTo(2, 2);
    }

    @Test
    public void ImperialDecreeReducesForceLossToAMinimumOfOne() {
        reducesLossTo(4, 1);
    }

    @Test
    public void ImperialDecreeDoesNotReduceLossWithoutABattleground() {
        assertFalse(mayUse(aboutToLoseFourForce(0), "Reduce Force loss"));
    }

    @Test
    public void ImperialDecreeDoesNotReduceLossFromForceDrains() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("t1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("cantina"));
        assertFalse(mayUse(scn, "Reduce Force loss"));
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertEquals(2, scn.GetForceDrainRemaining());
    }
}
