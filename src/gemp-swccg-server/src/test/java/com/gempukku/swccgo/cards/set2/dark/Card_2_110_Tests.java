package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Dianoga */
public class Card_2_110_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("compactor", "1_125"); // Death Star: Trash Compactor
                    put("swamp", "4_87"); // Dagobah: Swamp
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("waters", "2_119"); // Dark Waters
                    put("card", "2_110"); // Dianoga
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
    public void DianogaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dianoga", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SWAMP);
        }});
    }
    @Test
    public void DianogaDeploysToItsHabitatOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("compactor"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.AttachCardsTo(scn.GetLSCard("eisley"), scn.GetDSCard("waters"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("compactor"), scn.GetLSCard("swamp"), scn.GetLSCard("eisley")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetLSCard("swamp"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("swamp"), scn.GetDSCard("card"));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void DianogaFerocityIsDestinyPlusPowerOfLastCharacterEaten() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("trooper")));
    }
}
