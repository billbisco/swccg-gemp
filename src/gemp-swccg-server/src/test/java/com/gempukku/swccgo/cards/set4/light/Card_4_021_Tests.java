package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Do, Or Do Not */
public class Card_4_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_21"); // Do, Or Do Not
                    put("leia", "1_17"); // Leia Organa
                    put("reflection", "4_33"); // Reflection
                }},
                new HashMap<>() {{
                    put("alter", "1_234"); // Alter
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DoOrDoNotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Do, Or Do Not", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DoOrDoNotDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertTrue(scn.GetLSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    /** The opponent, whose highest ability on table is 3, plays Alter with the given destiny. */
    private VirtualTableScenario GetAlter(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("reflection"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("alter"));
        scn.DSChooseCard(scn.GetLSCard("reflection"));
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DoOrDoNotMakesPlayerLoseTwoForceForSuccessfulAlterWhichIsLostInterrupt() {
        var scn = GetAlter(2);
        assertTrue(scn.AwaitingDSForceLossPayment());
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("alter"));
    }

    @Test
    public void DoOrDoNotCostsNothingForUnsuccessfulAlterWhichIsStillLostInterrupt() {
        var scn = GetAlter(3);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("alter"));
    }
}
