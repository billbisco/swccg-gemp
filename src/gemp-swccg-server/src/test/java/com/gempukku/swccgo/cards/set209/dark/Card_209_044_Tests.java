package com.gempukku.swccgo.cards.set209.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** They Will Be No Match For You */
public class Card_209_044_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "209_44");
                    put("maul", "11_54");
                    put("saber", "11_99");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheyWillBeNoMatchForYouVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("They Will Be No Match For You", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheyWillBeNoMatchForYouVDeploysMaulsLightsaberFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("saber"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("saber"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reserve Deck");
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("Choose"))
            scn.DSChooseCard(scn.GetDSCard("saber"));
        if (scn.DSDecisionAvailable("Choose where"))
            scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("maul"), scn.GetDSCard("saber")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Reserve Deck"));
    }

    @Test
    public void TheyWillBeNoMatchForYouVPlacedOutOfPlayDeploysMaulsLightsaberFromLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Lost Pile");
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("Choose"))
            scn.DSChooseCard(scn.GetDSCard("saber"));
        if (scn.DSDecisionAvailable("Choose where"))
            scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("maul"), scn.GetDSCard("saber")));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("card"));
    }

    /** At the start of Light Side's control phase this character is at Light Side's site and Maul elsewhere. May he relocate? */
    private boolean MayRelocateTo(VirtualTableScenario scn, String character) {
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateMaxForceAndPass();
        for (int i = 0; i < 10; i++) {
            if (scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("ptional responses") && scn.DSCardActionAvailable(scn.GetDSCard("card")))
                return true;
            if (scn.GetCurrentDecision().getText().contains("Control action"))
                return false;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void TheyWillBeNoMatchForYouVRelocatesMaulToSiteOfJediAtStartOfOpponentsControlPhase() {
        var scn = GetScenario();
        assertTrue(MayRelocateTo(scn, "obi"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        if (scn.DSDecisionAvailable("Choose site"))
            scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"));
        assertFalse(MayRelocateTo(GetScenario(), "luke"));
    }
}
