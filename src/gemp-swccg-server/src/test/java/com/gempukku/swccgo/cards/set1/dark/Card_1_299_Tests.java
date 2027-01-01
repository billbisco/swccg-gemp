package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_299_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1_299");
                    put("wing", "1_173");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_135"),
                StartingSetup.DSStartingLocation("1_289"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Black2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Black 2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.BLACK_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.BLACK_2);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_LN);
        }});
    }

    @Test
    public void Black2UsesPowerAndManeuverOnlyWithItsOnePilotAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(0, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(0, scn.GetManeuver(scn.GetDSCard("card")));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("wing"));
        assertEquals(1 + 3, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(4 + 1, scn.GetManeuver(scn.GetDSCard("card")));
        assertEquals(0, scn.GetPassengerCapacity(scn.GetDSCard("card")));
    }

    @Test
    public void Black2HasRoomForOnlyOnePilot() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wing"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
        scn.DSDeployCard(scn.GetDSCard("wing"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("wing")));
        scn.LSPass();
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("vader")));
    }
}
