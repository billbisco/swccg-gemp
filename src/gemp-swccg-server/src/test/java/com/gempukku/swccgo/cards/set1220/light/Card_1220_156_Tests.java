package com.gempukku.swccgo.cards.set1220.light;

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

public class Card_1220_156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("u1", "1_28");
                    put("u2", "1_28");
                    put("u3", "1_28");
                    put("through2", "1220_156");
                    put("through", "1220_156");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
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
    public void ThroughTheForceThingsYouWillSeeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("through").getBlueprint();

        assertEquals("Through The Force Things You Will See", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ThroughTheForcePlacesTopCardOfUsedPileOnForcePile() {
        var scn = GetScenario();
        var through = scn.GetLSCard("through");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(through);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(luke);
        for (int i = 0; i < 16; i++) {
            if (scn.LSAnyActionsAvailable()
                    && scn.LSCardPlayAvailable(through, "Place top card of Used Pile on Force Pile")) {
                break;
            }
            if (scn.LSGetDecision() != null && !scn.LSAnyActionsAvailable()) {
                scn.LSPass();
                continue;
            }
            if (scn.DSGetDecision() != null) {
                scn.DSPass();
                continue;
            }
            scn.PassAllResponses();
        }

        assertTrue("ls=" + scn.GetLSAvailableActions() + " lukeZone=" + luke.getZone()
                        + " lsDec=" + (scn.LSGetDecision() != null ? scn.LSGetDecision().getText() : null),
                scn.LSAnyActionsAvailable()
                        && scn.LSCardPlayAvailable(through, "Place top card of Used Pile on Force Pile"));
        scn.LSPlayCard(through, "Place top card of Used Pile on Force Pile");
        for (int i = 0; i < 12; i++) {
            if ((through.getZone() == Zone.LOST_PILE || through.getZone() == Zone.TOP_OF_LOST_PILE)
                    && (luke.getZone() == Zone.FORCE_PILE || luke.getZone() == Zone.TOP_OF_FORCE_PILE)) {
                break;
            }
            scn.PassAllResponses();
        }
        assertInZone(Zone.FORCE_PILE, luke);
        assertInZone(Zone.LOST_PILE, through);
    }

    @org.junit.Test
    public void ThroughTheForceHasTheLatestText() {
        var scn = new com.gempukku.swccgo.framework.VirtualTableScenario(
                new java.util.HashMap<String, String>() {{ put("latest", "1220_156"); }},
                new java.util.HashMap<String, String>() {{  }},
                20, 20,
                com.gempukku.swccgo.framework.StartingSetup.DefaultLSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields,
                com.gempukku.swccgo.framework.VirtualTableScenario.Open);
        var card = scn.GetLSCard("latest").getBlueprint();
        org.junit.Assert.assertEquals("Once per game, choose: if you are about to recirculate at the end of your turn, and you have fewer cards in Used Pile than Force Pile, place your Used Pile under your Force Pile instead. OR Place the top card of your Used Pile on top of your Force Pile.",
                card.getGameText());
        org.junit.Assert.assertNull(card.getLegacyVersion());
        org.junit.Assert.assertFalse(card.getGameText().contains("than in Force Pile"));
    }

    /** Your end of turn with the given number of cards in Used Pile and Force Pile, the Interrupt in hand. */
    private VirtualTableScenario aboutToRecirculate(int used, int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("through"));
        scn.SkipToLSTurn(Phase.DRAW);
        for (var card : new ArrayList<>(scn.GetLSUsedPile())) {
            scn.MoveCardsToTopOfLSReserveDeck((PhysicalCardImpl) card);
        }
        for (int i = 1; i <= used; i++) {
            scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("u" + i));
        }
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.LSPass();
        scn.DSPass();
        for (int i = 0; i < 10 && !(scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(scn.GetLSCard("through")))
                && scn.gameState().getCurrentPlayerId().equals(scn.LS); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void ThroughTheForcePlacesTheUsedPileUnderTheForcePileInsteadOfRecirculating() {
        var scn = aboutToRecirculate(2, 3);
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSPlayCard(scn.GetLSCard("through"), "Place Used Pile under Force Pile");
        scn.PassAllResponsesUntil("");
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertEquals(5, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSForcePile().subList(3, 5).contains(scn.GetLSCard("u1")));
        assertTrue(scn.GetLSForcePile().subList(3, 5).contains(scn.GetLSCard("u2")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("through")));
    }

    @Test
    public void ThroughTheForceMayNotReplaceTheRecirculationWithAsManyUsedAsForceCards() {
        var scn = aboutToRecirculate(3, 3);
        assertEquals(scn.DS, scn.gameState().getCurrentPlayerId());
        assertInHand(scn.GetLSCard("through"));
    }

    @Test
    public void ThroughTheForceMayBePlayedOnlyOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("through"), scn.GetLSCard("through2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("u1"), scn.GetLSCard("u2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("through"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_FORCE_PILE, scn.GetLSCard("u2"));
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("through2")));
    }
}
