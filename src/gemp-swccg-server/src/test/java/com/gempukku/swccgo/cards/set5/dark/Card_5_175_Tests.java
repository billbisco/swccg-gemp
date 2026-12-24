package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Obsidian 7 */
public class Card_5_175_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{ }},
                new HashMap<>() {{
                    put("obsidianSeven", "5_175");
                    put("bespin", "5_164"); // Bespin
                    put("clouds", "5_174"); // Clouds
                    put("cloudcity", "5_165"); // Bespin Cloud City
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
    public void ObsidianSevenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("obsidianSeven").getBlueprint();
        
        assertEquals("Obsidian 7", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(ModelType.TIE_LN, card.getModelTypes().iterator().next());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.OBSIDIAN_SQUADRON);
        }});
    }

    @Test
    public void ObsidianSevenDeploysMinusOneAndIsPowerPlusThreeAtACloudSector() {
        var scn = GetScenario();
        //test1: 1 Force at the cloud sector only
        //test2: 1 + 3, less 2 for the text of Clouds
        //test3: not at the system
        var obsidianSeven = scn.GetDSCard("obsidianSeven");
        var bespin = scn.GetDSCard("bespin");
        var clouds = scn.GetDSCard("clouds");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToDSHand(obsidianSeven);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(obsidianSeven);
        assertTrue(scn.DSHasCardChoiceAvailable(clouds)); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(bespin));
        scn.DSChooseCard(clouds);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(1 + 3 - 2, scn.GetPower(obsidianSeven)); //test2
        assertEquals(2, scn.GetDSAbilityAtLocation(clouds));
        scn.MoveCardsToLocation(bespin, obsidianSeven);
        assertEquals(1, scn.GetPower(obsidianSeven)); //test3
    }
}
