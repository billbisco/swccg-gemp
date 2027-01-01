package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Kelnacca */
public class Card_226_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("homestead", "216_46"); // Wookiee Homestead
                    put("kachirho", "215_14"); // Kashyyyk: Kachirho
                    put("forest", "215_13"); // Kashyyyk: Forest Depths
                    put("generic", "7_121"); // Forest
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "226_19"); // Kelnacca
                }},
                new HashMap<>() {{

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
    public void KelnaccaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kelnacca", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertTrue(card.isImmuneToCardTitle(Title.Wookiee_Strangle));
        assertTrue(card.isImmuneToCardTitle(Title.You_Are_Beaten));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
            add(Icon.VIRTUAL_SET_26);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void KelnaccaPlacesCardFromHandOnForcePileToDrawBottomCardWhileWookieeHomesteadOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Place card"));
        scn.AttachCardsTo(scn.GetLSCard("kachirho"), scn.GetLSCard("homestead"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        var bottom = scn.GetLSForcePile().get(scn.GetLSForcePileCount() - 1);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Place card");
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("luke"), scn.GetTopOfLSForcePile());
        assertEquals(Zone.HAND, bottom.getZone());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Place card"));
    }

    @Test
    public void KelnaccaDeploysUniqueForestFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("forest"), scn.GetLSCard("generic"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), "forest");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("forest"));
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("forest"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "forest"));
    }
}
