package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Senate Hovercam */
public class Card_14_100_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("senateHovercam", "14_100");
                    put("senate", "12_167"); // Galactic Senate
                    put("aks", "12_97"); // Aks Moe
                    put("battle", "12_166"); // Coruscant: Docking Bay
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() { public HashMap<String, String> Cards() { return new HashMap<>() {{ put("watch", "10_26"); }}; } public void Setup(VirtualTableScenario scn) { } },
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SenateHovercamStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("senateHovercam").getBlueprint();
        
        assertEquals("Senate Hovercam", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private float GetForceGeneration(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), player);
    }

    @Test
    public void SenateHovercamDeploysOnGalacticSenateOnly() {
        var scn = GetScenario();
        var senateHovercam = scn.GetDSCard("senateHovercam");
        var senate = scn.GetDSCard("senate");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToDSHand(senateHovercam);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(senateHovercam);
        assertTrue(scn.DSHasCardChoiceAvailable(senate));
        assertTrue(scn.DSHasCardChoicesNotAvailable(dstart, lstart));
        scn.DSChooseCard(senate);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(senate, senateHovercam));
    }

    @Test
    public void SenateHovercamAddsThreeToYourForceGenerationWhileYouHaveASenateMajority() {
        var scn = GetScenario();
        //test1: no majority without politics
        //test2: majority
        //test3: not opponent's
        var senateHovercam = scn.GetDSCard("senateHovercam");
        var senate = scn.GetDSCard("senate");
        var aks = scn.GetDSCard("aks");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.AttachCardsTo(senate, senateHovercam);
        float dark = GetForceGeneration(scn, scn.DS);
        scn.MoveCardsToLocation(senate, vader);
        assertEquals(dark, GetForceGeneration(scn, scn.DS), scn.epsilon); //test1
        float light = GetForceGeneration(scn, scn.LS);
        scn.MoveCardsToLocation(senate, aks);
        assertEquals(dark + 3, GetForceGeneration(scn, scn.DS), scn.epsilon); //test2
        assertEquals(light, GetForceGeneration(scn, scn.LS), scn.epsilon); //test3
    }

    @Test
    public void SenateHovercamMakesYourForceGenerationAtCoruscantLocationsImmuneToThisPlaceCanBeALittleRoughWithASenateMajority() {
        var scn = GetScenario();
        //test1: Vader alone: limited to 1
        //test2: majority: icons + 3
        var watch = scn.GetLSCard("watch");
        var senateHovercam = scn.GetDSCard("senateHovercam");
        var senate = scn.GetDSCard("senate");
        var aks = scn.GetDSCard("aks");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.AttachCardsTo(senate, senateHovercam);
        scn.MoveCardsToLocation(senate, vader);
        int icons = scn.GetDSIconsOnLocation(senate);
        scn.MoveCardsToLSSideOfTable(watch);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(watch, new com.gempukku.swccgo.logic.effects.FlipCardEffect(null, watch));
        assertTrue(watch.isFlipped());
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), senate, scn.DS), scn.epsilon); //test1
        scn.MoveCardsToLocation(senate, aks);
        assertEquals(icons + 3, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), senate, scn.DS), scn.epsilon); //test2
    }

    @Test
    public void SenateHovercamIsPlacedInLostPileIfOpponentControlsTheSenate() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var senateHovercam = scn.GetDSCard("senateHovercam");
        var senate = scn.GetDSCard("senate");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.AttachCardsTo(senate, senateHovercam);
        scn.MoveCardsToLocation(senate, luke, vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(senate, senateHovercam));
        scn.MoveCardsToDSHand(vader);
        scn.SkipToPhase(Phase.MOVE);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, senateHovercam);
    }
}
