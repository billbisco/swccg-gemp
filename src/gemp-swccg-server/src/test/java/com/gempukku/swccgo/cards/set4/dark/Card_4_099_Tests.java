package com.gempukku.swccgo.cards.set4.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

public class Card_4_099_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("vandolay", "4_99");
                    put("mines", "2_125");
                    put("corridor", "1_284");
                    put("other", "1_285");
                    put("prisoner", "2_142");
                    put("comm", "4_159");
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
    public void CorporalVandolayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vandolay").getBlueprint();

        assertEquals("Corporal Vandolay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CorporalVandolayTakesSpiceMinesOfKesselOrDetentionBlockCorridorIntoHandForOneForce() {
        var scn = GetScenario();
        var vandolay = scn.GetDSCard("vandolay");
        var mines = scn.GetDSCard("mines");
        var corridor = scn.GetDSCard("corridor");
        var other = scn.GetDSCard("other");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vandolay);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(mines, corridor, other);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(vandolay);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(corridor);
        scn.PassAllResponses();
        assertInHand(corridor);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void CorporalVandolayMakesWeHaveAPrisonerAUsedInterruptWhileAtAMobileSite() {
        var scn = GetScenario();
        var vandolay = scn.GetDSCard("vandolay");
        var prisoner = scn.GetDSCard("prisoner");
        var comm = scn.GetDSCard("comm");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(comm);
        scn.MoveCardsToDSHand(prisoner);
        scn.MoveCardsToLocation(dsSite, vandolay);
        assertEquals(CardSubtype.LOST, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), prisoner));
        scn.MoveCardsToLocation(comm, vandolay);
        assertEquals(CardSubtype.USED, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), prisoner));
    }
}
