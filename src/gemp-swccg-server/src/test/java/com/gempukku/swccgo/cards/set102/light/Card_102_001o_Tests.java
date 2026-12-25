package com.gempukku.swccgo.cards.set102.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** For Luck (printed) */
public class Card_102_001o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "102_1o"); // ?
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("alter", "1_71"); // Alter
                }},
                new HashMap<>() {{
                    put("assault", "1_238"); // Counter Assault
                    put("vader", "1_168"); // Darth Vader
                    put("waters", "2_119"); // Dark Waters
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ForLuckPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("For Luck", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ForLuckPrintedDeploysOnOwnSideOfTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
    }

    @Test
    public void ForLuckPrintedUsesOneForceToAddDestinyToTotalAgainstCounterAssault() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.EnsureDSForcePile(1);
        int force = scn.GetLSForcePileCount();
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(4);
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("assault"), "Cancel Force drain");
        scn.PassForceUseResponses();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add one destiny to total");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingDSForceLossPayment());
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
    }
}
