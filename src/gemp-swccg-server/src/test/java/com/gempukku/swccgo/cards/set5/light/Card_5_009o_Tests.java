package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

/** Treva Horme */
public class Card_5_009o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_9o"); // Treva Horme
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TrevaHormePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Treva Horme", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario GetSale(int opponentsForce) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.EnsureDSForcePile(opponentsForce);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Sell");
        return scn;
    }

    @Test
    public void TrevaHormePrintedSellsNonCharacterCardForItsDestiny() {
        var scn = GetSale(5);
        int force = scn.GetLSForcePileCount();
        scn.DSExpectDecision("Choose value for X");
        scn.DSChooseOption("3");
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount());
        assertEquals(force + 3, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("blaster"));
        assertInHand(scn.GetLSCard("luke"));
    }

    @Test
    public void TrevaHormePrintedSellsNonCharacterCardForEntireForcePileAsOpponentChooses() {
        var scn = GetSale(5);
        int force = scn.GetLSForcePileCount();
        scn.DSChooseOption("5");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(force + 5, scn.GetLSForcePileCount());
    }

    @Test
    public void TrevaHormePrintedUsesEntireForcePileWhenItIsSmallerThanDestiny() {
        var scn = GetSale(2);
        int force = scn.GetLSForcePileCount();
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(force + 2, scn.GetLSForcePileCount());
    }
}
