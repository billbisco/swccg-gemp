package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_138_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("planned", "9_138");
                    put("deathstar", "9_142");
                    put("jerjerrod", "9_117");
                    put("influence", "7_231");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                new StartingSetup.StartingLocation("8_157"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OperationalAsPlannedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("planned").getBlueprint();

        assertEquals("Operational As Planned", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OperationalAsPlannedUsedPlacesCardFromHandOnForcePile() {
        var scn = GetScenario();
        var planned = scn.GetDSCard("planned");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.DSPass(); // not played as a Starting Interrupt
        scn.MoveCardsToDSHand(planned, vader);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(planned);
        scn.PassAllResponses();
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertSame(vader, scn.GetTopOfDSForcePile());
        assertEquals(force + 1, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, planned);
    }

    @Test
    public void OperationalAsPlannedStartingTakesDeathStarIIJerjerrodAndAnyEffectAndDrawsOnlySixMoreCards() {
        var scn = GetScenario();
        var planned = scn.GetDSCard("planned");
        var deathstar = scn.GetDSCard("deathstar");
        var jerjerrod = scn.GetDSCard("jerjerrod");
        var influence = scn.GetDSCard("influence");

        scn.StartGame();
        scn.DSChooseCard(planned);
        scn.PassAllResponses();
        scn.DSChooseCards(deathstar);
        scn.DSChooseCards(deathstar, jerjerrod);
        scn.DSChooseCards(deathstar, jerjerrod, influence);
        scn.PassAllResponses();
        assertInHand(deathstar, jerjerrod, influence);
        assertEquals(3 + 6, scn.GetDSHandCount());
        assertEquals(8, scn.GetLSHandCount());
        assertInZone(Zone.LOST_PILE, planned);
    }
}
