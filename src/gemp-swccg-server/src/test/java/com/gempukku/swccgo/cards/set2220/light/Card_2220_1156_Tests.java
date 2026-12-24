package com.gempukku.swccgo.cards.set2220.light;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Through The Force Things You Will See: PC-E1 version of 1220_156 (2012 PC website card list text). */
public class Card_2220_1156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("u1", "1_28");
                    put("u2", "1_28");
                    put("u3", "1_28");
                    put("through2", "2220_1156");
                    put("through", "2220_1156");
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
        assertEquals(CardSubtype.OUT_OF_PLAY, card.getCardSubtype());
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
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("through"));
    }

    @Test
    public void ThroughTheForceMayNotReplaceTheRecirculationWithAsManyUsedAsForceCards() {
        var scn = aboutToRecirculate(3, 3);
        assertEquals(scn.DS, scn.gameState().getCurrentPlayerId());
        assertInHand(scn.GetLSCard("through"));
    }


    @Test
    public void ThroughTheForceMayBePlayedMoreThanOncePerGameAndIsPlacedOutOfPlay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("through"), scn.GetLSCard("through2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("u1"), scn.GetLSCard("u2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("through"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_FORCE_PILE, scn.GetLSCard("u2"));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("through"));
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("through2"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_FORCE_PILE, scn.GetLSCard("u1"));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("through2"));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("second", "2220_1156");
                    put("version", "2220_1156");
                    put("original", "2220_156");
                    put("current", "1220_156");
                }},
                new HashMap<>() {{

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
    public void ThroughTheForceThingsYouWillSeeVersionHasTheOldTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("If you are about to recirculate at the end of your turn, and you have fewer cards in Used Pile than in Force Pile, place your Used Pile under your Force Pile instead. OR Place the top card of your Used Pile on top of your Force Pile.",
                card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_156", version.currentPrintingId());
        assertEquals("PC-E1", version.label());
        assertEquals(LocalDate.of(2012, 7, 21), version.printedOn());
        assertEquals(LocalDate.of(2012, 11, 19), version.supersededOn());
        assertEquals(GameUtils.getFullName(current) + " [PC-E1]", GameUtils.getFullName(card));
        var original = scn.GetLSCard("original").getBlueprint();
        assertEquals(CardSubtype.OUT_OF_PLAY, card.getCardSubtype());
        assertEquals(original.getCardSubtype(), card.getCardSubtype());
        assertNotEquals(original.getGameText(), card.getGameText());
    }

    private static final String PLACE = "Place top card of Used Pile on Force Pile";

    private void play(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl card, com.gempukku.swccgo.game.PhysicalCardImpl used) {
        for (int i = 0; i < 16; i++) {
            if (scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(card, PLACE))
                break;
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
        assertTrue(scn.LSCardPlayAvailable(card, PLACE));
        scn.LSPlayCard(card, PLACE);
        for (int i = 0; i < 12 && used.getZone() != Zone.FORCE_PILE && used.getZone() != Zone.TOP_OF_FORCE_PILE; i++)
            scn.PassAllResponses();
        assertInZone(Zone.FORCE_PILE, used);
    }

    @Test
    public void ThroughTheForceThingsYouWillSeeIsAnOutOfPlayInterruptWithNoOncePerGameLimit() {
        var scn = GetVersionScenario();
        var through = scn.GetLSCard("version");
        var second = scn.GetLSCard("second");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");

        //test1: Out Of Play Interrupt
        //test2: placed out of play after use
        //test3: a second copy is still playable in the same game (the current card: once per game)
        assertEquals(CardSubtype.OUT_OF_PLAY, through.getBlueprint().getCardSubtype()); //test1
        scn.StartGame();
        scn.MoveCardsToLSHand(through, second);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(luke);
        play(scn, through, luke);
        assertInZone(Zone.OUT_OF_PLAY, through); //test2
        scn.MoveCardsToTopOfLSUsedPile(obiwan);
        play(scn, second, obiwan); //test3
    }
}
