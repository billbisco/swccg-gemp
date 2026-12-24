package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("levitation", "4_53");
                    put("obi", "1_21");
                    put("luke", "1_19");
                    put("yoda", "4_2");
                    put("wedge", "2_23");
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
    public void JediLevitationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("levitation").getBlueprint();

        assertEquals("Jedi Levitation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side plays the Interrupt in its deploy phase and takes Wedge; returns the Force used. */
    private int ForceUsed(VirtualTableScenario scn) {
        var levitation = scn.GetLSCard("levitation");
        var wedge = scn.GetLSCard("wedge");
        scn.MoveCardsToLSHand(levitation);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(wedge, scn.GetLSFiller(1));
        scn.LSPass();
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(levitation);
        scn.PassAllResponses();
        scn.LSChooseCard(wedge);
        scn.PassAllResponses();
        assertInHand(wedge);
        assertInZone(Zone.USED_PILE, scn.GetLSFiller(1));
        assertInZone(Zone.LOST_PILE, levitation);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void JediLevitationUsesSevenMinusHighestAbilityForceToTakeCardFromUsedPile() {
        var scn = GetScenario();
        //Obi-Wan (6), not Luke (4) or opponent's Vader (6)
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, luke, obi, vader);
        assertEquals(7 - 6, ForceUsed(scn));
    }

    @Test
    public void JediLevitationUsesThreeForceWithAbilityFour() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, luke, vader);
        assertEquals(7 - 4, ForceUsed(scn));
    }

    @Test
    public void JediLevitationIsFreeWithAbilitySeven() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, yoda);
        assertEquals(0, ForceUsed(scn));
    }

    @Test
    public void JediLevitationMayNotBePlayedWithTooLittleForce() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        var luke = scn.GetLSCard("luke");
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(levitation);
        scn.MoveCardsToLocation(dsLocation, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(wedge);
        scn.DrainLSForcePileTo(2);
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(levitation));
    }
}
