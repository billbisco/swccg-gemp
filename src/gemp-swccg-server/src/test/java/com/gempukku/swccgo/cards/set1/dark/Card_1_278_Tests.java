package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_278_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("compactor", "1_125");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("thinner", "1_278");
                    put("vader", "1_168");
                    put("mynock", "4_110");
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
    public void WereAllGonnaBeALotThinnerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("thinner").getBlueprint();

        assertEquals("We're All Gonna Be A Lot Thinner!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void WereAllGonnaBeALotThinnerLosesEverythingInTrashCompactor() {
        var scn = GetScenario();
        //test1: characters of both players, a creature, and weapons
        //test2: a character elsewhere stays, and so does the site
        var compactor = scn.GetLSCard("compactor");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var han = scn.GetLSCard("han");
        var thinner = scn.GetDSCard("thinner");
        var vader = scn.GetDSCard("vader");
        var mynock = scn.GetDSCard("mynock");

        scn.StartGame();
        scn.MoveLocationToTable(compactor);
        scn.MoveCardsToLocation(compactor, luke, vader, mynock);
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToDSHand(thinner);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(thinner);
        scn.PassAllResponses();
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        scn.DSChooseCard(mynock);
        scn.PassAllResponses();
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().containsAll(java.util.List.of(luke, blaster))); //test1
        assertTrue(scn.GetDSLostPile().containsAll(java.util.List.of(vader, mynock)));
        assertAtLocation(scn.GetLSStartingLocation(), han); //test2
        assertInZone(Zone.LOCATIONS, compactor);
    }

    @Test
    public void WereAllGonnaBeALotThinnerNeedsTrashCompactorOnTable() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var thinner = scn.GetDSCard("thinner");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToDSHand(thinner);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(thinner));
    }
}
