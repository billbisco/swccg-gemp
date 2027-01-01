package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Imperial Justice */
public class Card_2_121_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62"); // Revolution
                    put("war", "1_139"); // Yavin 4 War Room
                    put("ruins", "1_138"); // Massassi Throne Room
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("imperialJustice", "2_121");
                    put("kessel", "1_288"); // Kessel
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
    public void ImperialJusticeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("imperialJustice").getBlueprint();
        
        assertEquals("Imperial Justice", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private float GetForceGeneration(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), player);
    }

    @Test
    public void ImperialJusticeCancelsAllForceGenerationAtALocationIfOpponentGeneratesAtLeastFourMoreForce() {
        var scn = GetScenario();
        //test1: opponent generates 3 more
        //test2: opponent generates 4 more
        //test3: neither player generates Force there, elsewhere they do
        var war = scn.GetLSCard("war");
        var ruins = scn.GetLSCard("ruins");
        var yavin = scn.GetLSCard("yavin");
        var imperialJustice = scn.GetDSCard("imperialJustice");
        scn.StartGame();
        scn.MoveCardsToDSHand(imperialJustice);
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(war);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(3, GetForceGeneration(scn, scn.LS) - GetForceGeneration(scn, scn.DS), scn.epsilon);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(imperialJustice, "cancel Force generation")); //test1
        assertTrue(scn.DSCardPlayAvailable(imperialJustice, "immunity to Revolution"));
        scn.MoveLocationToTable(ruins);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(4, GetForceGeneration(scn, scn.LS) - GetForceGeneration(scn, scn.DS), scn.epsilon);
        scn.DSPlayCard(imperialJustice, "cancel Force generation"); //test2
        scn.DSChooseCard(yavin);
        scn.PassAllResponses();
        assertEquals(8 - 2, GetForceGeneration(scn, scn.LS), scn.epsilon); //test3
        assertEquals(4 - 1, GetForceGeneration(scn, scn.DS), scn.epsilon);
    }

    @Test
    public void ImperialJusticeMakesALocationImmuneToRevolution() {
        var scn = GetScenario();
        //test1: not the location with this Effect
        //test2: another location
        var revolution = scn.GetLSCard("revolution");
        var yavin = scn.GetLSCard("yavin");
        var imperialJustice = scn.GetDSCard("imperialJustice");
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToDSHand(imperialJustice);
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(imperialJustice);
        scn.DSChooseCard(kessel);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(kessel, imperialJustice));
        assertTrue(scn.GetDSIconsOnLocation(kessel) > 0);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(revolution);
        assertTrue(scn.LSHasCardChoiceNotAvailable(kessel)); //test1
        assertTrue(scn.LSHasCardChoiceAvailable(yavin)); //test2
    }
}
