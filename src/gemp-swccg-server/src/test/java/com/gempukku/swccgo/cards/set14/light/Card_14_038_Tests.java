package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** We Didn't Hit It */
public class Card_14_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_38"); // We Didn't Hit It
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("strikeforce", "9_42"); // Strikeforce
                }},
                new HashMap<>() {{
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("black2", "1_299"); // Black 2
                    put("veers", "3_87"); // General Veers
                    put("devastator", "1_301"); // Devastator
                    put("alter", "1_234"); // Alter
                }},
                20, 20,
                StartingSetup.LSStartingLocation("6_87"), StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WeDidntHitItStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("We Didn't Hit It", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private float GetForceGeneration(boolean withEffect, boolean darkAlsoThere, boolean lightThere) {
        var scn = GetScenario();
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        if (withEffect)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        if (lightThere)
            scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
        if (darkAlsoThere)
            scn.MoveCardsToLocation(system, scn.GetDSCard("defender"));
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS);
    }

    @Test
    public void WeDidntHitItYourForceGenerationIsPlusOneAtASystemYouControl() {
        assertEquals(GetForceGeneration(false, false, true) + 1, GetForceGeneration(true, false, true), VirtualTableScenario.epsilon);
    }

    @Test
    public void WeDidntHitItDoesNotAddForceGenerationAtASystemYouDoNotControl() {
        assertEquals(GetForceGeneration(false, false, false), GetForceGeneration(true, false, false), VirtualTableScenario.epsilon);
        assertEquals(GetForceGeneration(false, true, true), GetForceGeneration(true, true, true), VirtualTableScenario.epsilon);
    }

    @Test
    public void WeDidntHitItAddsForceGenerationAtEachSystemYouControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        var query = scn.game().getModifiersQuerying();
        float before = query.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing2"));
        assertEquals(before + 2, query.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS), VirtualTableScenario.epsilon);
    }

    /** The Force Dark Side uses to deploy this starship to a system that Light Side occupies or does not. */
    private int GetForceUsed(String starship, boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard(starship));
        if (starship.equals("black2"))
            scn.MoveCardsToDSHand(scn.GetDSCard("veers"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(11);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(starship));
        if (starship.equals("black2"))
            scn.DSChooseCard(scn.GetDSCard("veers"));
        scn.DSChooseCard(occupied ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void WeDidntHitItOpponentsNonUniqueStarfightersAreDeployPlusOneOrPlusTwoToASystemYouOccupy() {
        assertEquals(3 + 1, GetForceUsed("defender", false));
        assertEquals(3 + 2, GetForceUsed("defender", true));
    }

    @Test
    public void WeDidntHitItDoesNotRaiseDeployCostOfUniqueStarfightersOrCapitalStarships() {
        assertEquals(1 + 3, GetForceUsed("black2", false));
        assertEquals(1 + 3, GetForceUsed("black2", true));
        assertEquals(8, GetForceUsed("devastator", true));
    }

    @Test
    public void WeDidntHitItDoesNotRaiseDeployCostOfYourOwnStarfighters() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("xwing2"), scn.GetLSStartingLocation());
        assertEquals(2, force - scn.GetLSForcePileCount());
    }

    @Test
    public void WeDidntHitItIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"), scn.GetLSCard("strikeforce"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("veers"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("alter"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("strikeforce")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("card")));
    }
}
