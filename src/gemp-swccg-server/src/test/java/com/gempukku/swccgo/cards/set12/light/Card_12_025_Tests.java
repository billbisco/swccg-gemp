package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "12_22");
                    put("tantive", "2_73");
                    put("card", "12_25");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void SabeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Sabe", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.HANDMAIDEN);
        }});
    }


    @Test
    public void SabeAndAmidalaHelpEachOtherAtSameSiteOnly() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("amidala"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("amidala")));
        scn.MoveCardsToLocation(site, scn.GetLSCard("amidala"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("card")));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("amidala")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
    }

    @Test
    public void SabePlacedOutOfPlayToDeployAmidalaThereForFreeFromReserveDeck() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"));
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("amidala"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "from Lost Pile"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy Amidala from Reserve Deck");
        scn.PassAllResponsesUntil("Choose card");
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("amidala"));
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetLSCard("amidala"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void SabePlacedOutOfPlayToDeployAmidalaThereForFreeFromLostPile() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("amidala"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy Amidala from Lost Pile");
        scn.PassAllResponsesUntil("Choose card");
        scn.LSChooseCard(scn.GetLSCard("amidala"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("card"));
        assertAtLocation(site, scn.GetLSCard("amidala"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void SabeMayNotDeployAmidalaOutsideYourDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
