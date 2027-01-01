package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_180_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("arica", "601_180");
                    put("lost", "1_194");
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
    public void AricaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("arica").getBlueprint();

        assertEquals("Arica", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertTrue(card.isLegacy());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.MUSICIAN);
            add(Keyword.SPY);
        }});
    }

    @Test
    public void AricaIsPowerPlusOneOnTatooineAndImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var arica = scn.GetDSCard("arica");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, arica);
        assertEquals(4, scn.GetPower(arica));
        scn.MoveCardsToLocation(dsSite, arica);
        assertEquals(5, scn.GetPower(arica));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), arica), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), arica, "Undercover"));
    }

    @Test
    public void AricaRelocatesToLukesLocationOncePerGame() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var arica = scn.GetDSCard("arica");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, arica);
        scn.MoveCardsToLocation(lsSite, luke);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(arica, "Relocate to Luke's location");
        scn.PassAllResponses();
        assertAtLocation(lsSite, arica);
        scn.MoveCardsToLocation(dsSite, luke);
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(arica, "Relocate"));
    }

    @Test
    public void AricaRetrievesOneForceWhilePresentAtABattlegroundWithoutLuke() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var arica = scn.GetDSCard("arica");
        var lost = scn.GetDSCard("lost");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, arica);
        scn.MoveCardsToTopOfDSLostPile(lost);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(arica, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSLostPileCount());
        scn.MoveCardsToLocation(dsSite, luke);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(arica, "Retrieve"));
    }
}
