package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_1116_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("pride", "1116_61");
                    put("scimitar", "9_167");
                    put("devastator", "1_301");
                    put("sat", "9_168");
                    put("tie", "1_304");
                    put("bombing", "4_117");
                    put("comscan", "3_119");
                    put("vader", "1_168");
                    put("tatooine", "1_289");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void PrideOfTheEmpireStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pride").getBlueprint();

        assertEquals("Pride Of The Empire", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void PrideOfTheEmpireAttachesToAUniqueTIE() {
        var scn = GetScenario();
        var pride = scn.GetDSCard("pride");
        var scimitar = scn.GetDSCard("scimitar");
        var devastator = scn.GetDSCard("devastator");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, devastator, scimitar);
        scn.AttachCardsTo(scimitar, pride);
        assertEquals(scimitar, pride.getAttachedTo());
    }

    /** The named starfighter just deployed to Tatooine, where unique Scimitar 2 may already be. */
    private VirtualTableScenario Deploys(String starfighter, boolean uniqueHere) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        if (uniqueHere) {
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("scimitar"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("pride"), scn.GetDSCard(starfighter));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("pride")));
        scn.DSDeployCard(scn.GetDSCard(starfighter));
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("pride"))) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void PrideOfTheEmpireDeploysOnAUniqueTIESaAfterYouDeployAnyTIESa() {
        var scn = Deploys("sat", true);
        assertTrue(Offered(scn));
        scn.DSPlayCard(scn.GetDSCard("pride"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("sat")));
        scn.DSChooseCard(scn.GetDSCard("scimitar"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("scimitar"), scn.GetDSCard("pride")));
    }

    @Test
    public void PrideOfTheEmpireNeedsAUniqueTIESa() {
        assertFalse(Offered(Deploys("sat", false)));
    }

    @Test
    public void PrideOfTheEmpireDoesNotDeployAfterAnotherTIE() {
        assertFalse(Offered(Deploys("tie", true)));
    }

    @Test
    public void PrideOfTheEmpireMakesBombingRunImmuneToControl() {
        var scn = GetScenario();
        var bombing = scn.GetDSCard("bombing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), bombing);
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), bombing, Title.Control));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("scimitar"));
        scn.AttachCardsTo(scn.GetDSCard("scimitar"), scn.GetDSCard("pride"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), bombing, Title.Control));
    }

    private VirtualTableScenario OnScimitar() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("scimitar"));
        scn.AttachCardsTo(scn.GetDSCard("scimitar"), scn.GetDSCard("pride"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private void CheckTakes(String card) {
        var scn = OnScimitar();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(card));
        scn.DSUseCardAction(scn.GetDSCard("pride"), "Take Bombing Run or ComScan Detection");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard(card));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard(card));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("pride"));
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void PrideOfTheEmpireTakesBombingRunIntoHandAndOpponentLosesOneForce() {
        CheckTakes("bombing");
    }

    @Test
    public void PrideOfTheEmpireTakesComScanDetectionIntoHandAndOpponentLosesOneForce() {
        CheckTakes("comscan");
    }

    @Test
    public void PrideOfTheEmpireRetrievesOncePerGameAndOpponentLosesOneForce() {
        var scn = OnScimitar();
        var pride = scn.GetDSCard("pride");
        var comscan = scn.GetDSCard("comscan");
        scn.MoveCardsToTopOfDSLostPile(comscan, scn.GetDSCard("vader"));
        scn.DSUseCardAction(pride, "Retrieve");
        scn.PassAllResponses();
        scn.DSChooseCard(comscan);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, pride, comscan);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"));
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();

        scn.AttachCardsTo(scn.GetDSCard("scimitar"), pride);
        scn.MoveCardsToTopOfDSLostPile(comscan);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(pride, "Take Bombing Run"));
        assertFalse(scn.DSCardActionAvailable(pride, "Retrieve"));
    }
}
