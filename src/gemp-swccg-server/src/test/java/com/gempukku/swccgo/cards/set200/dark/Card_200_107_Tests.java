package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Image Of The Dark Lord */
public class Card_200_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("storm", "1_194"); // Stormtrooper
                    put("card", "200_107"); // Image Of The Dark Lord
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
    public void ImageOfTheDarkLordStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Image Of The Dark Lord", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
            add(Keyword.HOLOGRAM);
        }});
    }
    @Test
    public void ImageOfTheDarkLordDeploysOnPlanetSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("kessel")));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("card")));
    }

    @Test
    public void ImageOfTheDarkLordReducesOpponentsForceDrainsHereMoreIfVaderControlsAdjacentSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        var modifiers = scn.game().getModifiersQuerying();
        float drain = modifiers.getForceDrainAmount(scn.gameState(), scn.GetDSCard("eisley"), scn.LS);
        scn.AttachCardsTo(scn.GetDSCard("eisley"), scn.GetDSCard("card"));
        assertEquals(drain - 1, modifiers.getForceDrainAmount(scn.gameState(), scn.GetDSCard("eisley"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        assertEquals(drain - 1, modifiers.getForceDrainAmount(scn.gameState(), scn.GetDSCard("eisley"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(drain - 2, modifiers.getForceDrainAmount(scn.gameState(), scn.GetDSCard("eisley"), scn.LS), scn.epsilon);
        assertEquals(1, modifiers.getForceDrainAmount(scn.gameState(), scn.GetDSCard("eisley"), scn.DS), scn.epsilon);
    }
}
