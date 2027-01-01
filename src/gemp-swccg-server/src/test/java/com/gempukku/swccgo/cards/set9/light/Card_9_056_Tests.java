package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("aquaris", "9_56");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("dreadnaught", "106_13");
                    put("vsd", "2_155");
                    put("tatooine", "1_289");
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
    public void AquarisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("aquaris").getBlueprint();

        assertEquals("Aquaris", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(4, card.getParsec());
    }

    @Test
    public void AquarisForceIconsAreCorrect() {
        var scn = GetScenario();
        var aquaris = scn.GetLSCard("aquaris");

        scn.StartGame();
        scn.MoveLocationToTable(aquaris);
        assertEquals(1, scn.GetLSIconsOnLocation(aquaris));
        assertEquals(1, scn.GetDSIconsOnLocation(aquaris));
    }

    /** Light Side has the starship at Aquaris. Force used by Dark Side to deploy the starship to Tatooine. */
    private int DeployCost(VirtualTableScenario scn, PhysicalCardImpl atAquaris, PhysicalCardImpl deployed) {
        var aquaris = scn.GetLSCard("aquaris");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(aquaris);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(aquaris, atAquaris);
        scn.MoveCardsToDSHand(deployed);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(deployed, tatooine);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void AquarisLightSideControlWithStarfighterMakesDreadnaughtsDeployPlusThree() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var dreadnaught = scn.GetDSCard("dreadnaught");
        //test1: a Dreadnaught
        //test2: not another capital starship
        //test3: control without a starfighter
        assertEquals(5 + 3, DeployCost(scn, xwing, dreadnaught)); //test1
        var other = GetScenario();
        assertEquals(6, DeployCost(other, other.GetLSCard("xwing"), other.GetDSCard("vsd"))); //test2
        other = GetScenario();
        assertEquals(5, DeployCost(other, other.GetLSCard("corvette"), other.GetDSCard("dreadnaught"))); //test3
    }

    @Test
    public void AquarisLightSideControlWithStarfighterAddsThreeToForceGenerationHere() {
        var scn = GetScenario();
        var aquaris = scn.GetLSCard("aquaris");
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        scn.MoveLocationToTable(aquaris);
        scn.MoveCardsToLocation(aquaris, corvette);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), aquaris, VirtualTableScenario.LS), scn.epsilon);
        scn.MoveCardsToLocation(aquaris, xwing);
        assertEquals(1 + 3, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), aquaris, VirtualTableScenario.LS), scn.epsilon);
    }
}
