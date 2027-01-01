package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hovercam", "14_35");
                    put("senate", "12_75");
                    put("amidala", "12_22");
                    put("bendon", "12_32");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("aks", "12_97");
                    put("vader", "1_168");
                    put("baskol", "12_98");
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
    public void SenateHovercamStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hovercam").getBlueprint();

        assertEquals("Senate Hovercam", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    private int Politics(VirtualTableScenario scn, PhysicalCardImpl card) {
        return Math.round(scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card));
    }

    private float ForceGenerationAtSenate(VirtualTableScenario scn, String player) {
        var senate = scn.GetLSCard("senate");
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), senate, player);
    }

    @Test
    public void SenateHovercamDeploysOnlyOnGalacticSenate() {
        var scn = GetScenario();
        var hovercam = scn.GetLSCard("hovercam");
        var senate = scn.GetLSCard("senate");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLSHand(hovercam);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(hovercam);
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(senate);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(senate, hovercam));
    }

    @Test
    public void SenateHovercamMayNotDeployWithoutGalacticSenate() {
        var scn = GetScenario();
        var hovercam = scn.GetLSCard("hovercam");

        scn.StartGame();
        scn.MoveCardsToLSHand(hovercam);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(hovercam));
    }

    @Test
    public void SenateHovercamAddsOneToPoliticsOfAmidalaHereOnly() {
        var scn = GetScenario();
        //test1: not before the Effect is there
        //test2: Amidala here, nobody else
        //test3: not elsewhere
        var hovercam = scn.GetLSCard("hovercam");
        var senate = scn.GetLSCard("senate");
        var amidala = scn.GetLSCard("amidala");
        var bendon = scn.GetLSCard("bendon");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, amidala, bendon);
        int before = Politics(scn, amidala);
        int other = Politics(scn, bendon);
        assertEquals(2, before); //test1
        scn.AttachCardsTo(senate, hovercam);
        assertEquals(before + 1, Politics(scn, amidala)); //test2
        assertEquals(other, Politics(scn, bendon));
        scn.MoveCardsToLocation(dsLocation, amidala);
        assertEquals(before, Politics(scn, amidala)); //test3
    }

    @Test
    public void SenateHovercamAddsThreeToYourForceGenerationHereWhileYouHaveSenateMajority() {
        var scn = GetScenario();
        //test1: no majority
        //test2: your majority: yours +3, opponent's unchanged
        //test3: opponent's majority: nothing
        var hovercam = scn.GetLSCard("hovercam");
        var senate = scn.GetLSCard("senate");
        var bendon = scn.GetLSCard("bendon");
        var aks = scn.GetDSCard("aks");
        var baskol = scn.GetDSCard("baskol");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.AttachCardsTo(senate, hovercam);
        float yours = ForceGenerationAtSenate(scn, scn.LS);
        float opponents = ForceGenerationAtSenate(scn, scn.DS);
        assertEquals(1, yours, scn.epsilon); //test1
        scn.MoveCardsToLocation(senate, bendon);
        assertEquals(yours + 3, ForceGenerationAtSenate(scn, scn.LS), scn.epsilon); //test2
        assertEquals(opponents, ForceGenerationAtSenate(scn, scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(senate, aks, baskol);
        assertEquals(yours, ForceGenerationAtSenate(scn, scn.LS), scn.epsilon); //test3
        assertEquals(opponents, ForceGenerationAtSenate(scn, scn.DS), scn.epsilon);
    }

    @Test
    public void SenateHovercamIsLostWhenOpponentControlsGalacticSenate() {
        var scn = GetScenario();
        //test1: stays while you are there too
        //test2: lost when opponent controls
        var hovercam = scn.GetLSCard("hovercam");
        var senate = scn.GetLSCard("senate");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(senate);
        scn.AttachCardsTo(senate, hovercam);
        scn.MoveCardsToLocation(senate, vader, luke);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(senate, hovercam)); //test1
        scn.MoveCardsToLocation(lsLocation, luke);
        scn.PassControlActions();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, hovercam); //test2
    }

    @Test
    public void SenateHovercamStaysWhileYouControlGalacticSenate() {
        var scn = GetScenario();
        var hovercam = scn.GetLSCard("hovercam");
        var senate = scn.GetLSCard("senate");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.AttachCardsTo(senate, hovercam);
        scn.MoveCardsToLocation(senate, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(senate, hovercam));
    }
}
