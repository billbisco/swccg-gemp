package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertFalse;

/** Beru Stew */
public class Card_1_072_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_72"); // Beru Stew
                    put("beru", "1_2"); // Beru Lars
                    put("owen", "1_22"); // Owen Lars
                    put("station", "1_37"); // Hydroponics Station
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BeruStewStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Beru Stew", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side plays Beru Stew with the given cards on table; both players activate 2 Force. */
    private VirtualTableScenario GetPlayed(boolean family) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        if (family) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("beru"), scn.GetLSCard("owen"));
            scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("station"));
        }
        int light = scn.GetLSForcePileCount();
        int dark = scn.GetDSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(light + 2, scn.GetLSForcePileCount());
        assertEquals(dark + 2, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void BeruStewMakesEachPlayerActivateTwoForce() {
        var scn = GetPlayed(false);
        assertFalse(scn.LSDecisionAvailable("additional Force"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void BeruStewMayActivateOneAdditionalForceForEachNamedCardOnTable() {
        var scn = GetPlayed(true);
        scn.LSExpectDecision("Choose number of additional Force to activate");
        assertEquals(3, scn.LSGetChoiceMax());
        int light = scn.GetLSForcePileCount();
        int dark = scn.GetDSForcePileCount();
        scn.LSDecided(3);
        scn.PassAllResponses();
        assertEquals(light + 3, scn.GetLSForcePileCount());
        assertEquals(dark, scn.GetDSForcePileCount());
    }

    @Test
    public void BeruStewAdditionalForceMayBeDeclined() {
        var scn = GetPlayed(true);
        int light = scn.GetLSForcePileCount();
        scn.LSDecided(0);
        scn.PassAllResponses();
        assertEquals(light, scn.GetLSForcePileCount());
    }
}
