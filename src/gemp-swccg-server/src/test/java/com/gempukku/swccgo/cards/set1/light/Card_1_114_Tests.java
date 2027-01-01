package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Thank The Maker */
public class Card_1_114_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("droid", "1_5"); // C-3PO (See-Threepio)
                    put("one", "2_64"); // Kashyyyk
                    put("two", "1_127"); // Tatooine
                    put("three", "4_80"); // Anoat
                    put("card", "1_114"); // Thank The Maker
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304"); // TIE Fighter
                    put("tie3", "1_304"); // TIE Fighter
                }},
                30, 30,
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
    public void ThankTheMakerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Thank The Maker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    private VirtualTableScenario Drained(int drains, boolean droidOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        var systems = new PhysicalCardImpl[]{scn.GetLSCard("one"), scn.GetLSCard("two"), scn.GetLSCard("three")};
        var ties = new PhysicalCardImpl[]{scn.GetDSCard("tie"), scn.GetDSCard("tie2"), scn.GetDSCard("tie3")};
        for (int i = 0; i < 3; i++) {
            scn.MoveLocationToTable(systems[i]);
            scn.MoveCardsToLocation(systems[i], ties[i]);
        }
        if (droidOnTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        for (int i = 0; i < drains; i++) {
            if (i > 0) scn.LSPass();
            scn.DSForceDrainAt(systems[i]);
            scn.PassAllResponses();
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn;
    }
    @Test
    public void ThankTheMakerRetrievesDestinyNumberOfCardsForOneForceAfterDrainsOfFive() {
        var scn = Drained(3, true);
        assertEquals(6, scn.GetLSLostPileCount());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(6 - 3 + 1, scn.GetLSLostPileCount());
    }
    @Test
    public void ThankTheMakerMayNotBePlayedAfterDrainsOfFourOrWithoutDroid() {
        var scn = Drained(2, true);
        assertEquals(4, scn.GetLSLostPileCount());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn = Drained(3, false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ThankTheMakerMayNotBePlayedDuringYourControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
