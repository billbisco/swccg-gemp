package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Ni Chuba Na?? */
public class Card_11_073_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "1_129"); // Docking Bay 94
                    put("bay327", "1_124"); // Docking Bay 327
                    put("cantina", "1_128"); // Cantina
                    put("a", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("niChubaNa", "11_73");
                    put("sebulba", "11_62"); // Sebulba
                    put("vader", "1_168"); // Darth Vader
                    put("arena", "11_94"); // Podrace Arena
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
    public void NiChubaNaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("niChubaNa").getBlueprint();
        
        assertEquals("Ni Chuba Na??", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void NiChubaNaPlacesAllDockingBaysInOpponentsLostPileOutOfPlayForOneForceOncePerTurn() {
        var scn = GetScenario();
        //test1: docking bays only
        //test2: once per turn
        var bay = scn.GetLSCard("bay");
        var bay327 = scn.GetLSCard("bay327");
        var cantina = scn.GetLSCard("cantina");
        var a = scn.GetLSCard("a");
        var niChubaNa = scn.GetDSCard("niChubaNa");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(niChubaNa);
        scn.MoveCardsToTopOfLSLostPile(bay, bay327, cantina, a);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(niChubaNa);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, bay, bay327); //test1
        assertInZone(Zone.LOST_PILE, cantina, a);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(niChubaNa)); //test2
    }

    @Test
    public void NiChubaNaDeploysSebulbaFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var niChubaNa = scn.GetDSCard("niChubaNa");
        var sebulba = scn.GetDSCard("sebulba");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(niChubaNa);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.MoveCardsToTopOfDSReserveDeck(sebulba);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(niChubaNa, "Sebulba");
        scn.PassAllResponses();
        scn.DSChooseCard(sebulba);
        scn.DSChooseCard(dstart);
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, sebulba);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(niChubaNa, "Sebulba"));
    }
}
