package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_172_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("trooper", "1_28");
                    put("lando", "5_5");
                }},
                new HashMap<>() {{
                    put("prescott", "7_172");
                    put("corridor", "1_284");
                    put("deathstar", "2_143");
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
    public void CorporalPrescottStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("prescott").getBlueprint();

        assertEquals("Corporal Prescott", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_STAR_TROOPER);
            add(Keyword.GUARD);
        }});
    }

    /** Prescott is at the Detention Block Corridor, where the two Rebels and Lando are imprisoned. */
    private void Setup(VirtualTableScenario scn) {
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetLSCard("trooper");
        var lando = scn.GetLSCard("lando");
        var prescott = scn.GetDSCard("prescott");
        var corridor = scn.GetDSCard("corridor");
        var deathstar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, prescott, leia, trooper, lando);
        scn.gameState().imprisonCharacter(scn.game(), leia, corridor);
        scn.gameState().imprisonCharacter(scn.game(), trooper, corridor);
        scn.gameState().imprisonCharacter(scn.game(), lando, corridor);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
    }

    @Test
    public void CorporalPrescottMayUseForceToRetrieveForceForEachRebelImprisonedThereInsteadOfForceDraining() {
        var scn = GetScenario();
        var prescott = scn.GetDSCard("prescott");
        var corridor = scn.GetDSCard("corridor");
        //test1: 2 Rebels (Lando is an alien): 2 Force used, 2 retrieved
        //test2: no Force drain there this turn, and only once
        Setup(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(prescott, "Retrieve 2 Force");
        scn.PassAllResponses();
        assertEquals(2, force - scn.GetDSForcePileCount()); //test1
        assertEquals(2, scn.GetDSLostPileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSForceDrainAvailable(corridor)); //test2
        assertFalse(scn.DSCardActionAvailable(prescott));
    }

    @Test
    public void CorporalPrescottCannotRetrieveForceAfterForceDrainingThere() {
        var scn = GetScenario();
        var prescott = scn.GetDSCard("prescott");
        var corridor = scn.GetDSCard("corridor");

        Setup(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(corridor);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(prescott));
    }

    @Test
    public void CorporalPrescottPowerIsMinusTwoWhenNotOnDeathStar() {
        var scn = GetScenario();
        var prescott = scn.GetDSCard("prescott");
        var corridor = scn.GetDSCard("corridor");
        var deathstar = scn.GetDSCard("deathstar");

        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, prescott);
        assertEquals(4, scn.GetPower(prescott));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), prescott);
        assertEquals(4 - 2, scn.GetPower(prescott));
    }
}
