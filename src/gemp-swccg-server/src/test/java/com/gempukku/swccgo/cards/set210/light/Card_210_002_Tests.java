package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ambush */
public class Card_210_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "210_2");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("luke", "1_19");
                    put("clone1", "210_8");
                    put("clone2", "210_8");
                    put("clone3", "210_8");
                    put("cantina", "1_128");
                    put("dune", "1_130");
                }},
                new HashMap<>() {{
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
    public void AmbushVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ambush", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AmbushVLosesOneForceToTakeUpToThreeTroopersIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"), scn.GetLSCard("trooper3"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"), scn.GetLSCard("trooper3"), scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("card"), "troopers");
        scn.PassAllResponses();
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponses();
        assertEquals("3", scn.LSGetFirstADParam("max"));
        scn.LSChooseCards(scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"), scn.GetLSCard("trooper3"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"), scn.GetLSCard("trooper3"));
        assertEquals(2, scn.GetLSLostPileCount());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    /** Clones occupy the Marketplace, the Cantina and perhaps the Dune Sea in Light Side's control phase. */
    private VirtualTableScenario GetClones(boolean third) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("clone1"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("clone2"));
        scn.MoveCardsToLocation(scn.GetLSCard("dune"), third ? scn.GetLSCard("clone3") : scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void AmbushVAddsOneToForceDrainsWhenClonesOccupyThreeRelatedBattlegrounds() {
        var scn = GetClones(true);
        float before = GetForceDrain(scn, scn.GetLSCard("dune"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Force drains");
        if (scn.LSDecisionAvailable("Target three"))
            scn.LSChooseCards(scn.GetDSStartingLocation(), scn.GetLSCard("cantina"), scn.GetLSCard("dune"));
        scn.PassAllResponses();
        assertEquals(before + 1, GetForceDrain(scn, scn.GetLSCard("dune")), scn.epsilon);
        scn.SkipToDSTurn();
        assertEquals(before, GetForceDrain(scn, scn.GetLSCard("dune")), scn.epsilon);
        assertFalse(GetClones(false).LSCardPlayAvailable(scn.GetLSCard("card"), "Force drains"));
    }

    private float GetForceDrain(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), site, scn.LS);
    }
}
