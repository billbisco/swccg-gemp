package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_213_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "213_12");
                    put("probe", "11_64");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SeventhSisterStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Seventh Sister", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Species.MIRIALAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INQUISITOR);
            add(Keyword.FEMALE);
        }});
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario Table(boolean probeOwnedByOpponent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("probe"));
        if (probeOwnedByOpponent) scn.GetDSCard("probe").setOwner(scn.LS);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        return scn;
    }

    private int ForceUsedToDraw(VirtualTableScenario scn) {
        int force = scn.GetDSForcePileCount();
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Draw top card of Reserve Deck");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SeventhSisterDrawsForFreeWithYourProbeDroidHere() {
        assertEquals(0, ForceUsedToDraw(Table(false)));
    }

    @Test
    public void SeventhSisterUsesOneForceToDrawWithOnlyOpponentsProbeDroidHere() {
        assertEquals(1, ForceUsedToDraw(Table(true)));
    }

    @Test
    public void SeventhSisterDrawsOnlyOncePerTurn() {
        var scn = Table(false);
        ForceUsedToDraw(scn);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Draw top card of Reserve Deck"));
    }

    @Test
    public void SeventhSisterMakesYourInquisitorsAndProbeDroidsHereImmuneToAttritionLessThanFour() {
        var scn = Table(false);
        var query = scn.game().getModifiersQuerying();
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("probe")), scn.epsilon);
        scn = Table(true);
        query = scn.game().getModifiersQuerying();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("probe")), scn.epsilon);
    }

    /** Light draws battle destiny 5 at Seventh Sister's site; returns the attrition Dark must satisfy. */
    private int Attrition(boolean withProbeDroid) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
        if (withProbeDroid) scn.MoveCardsToLocation(site, scn.GetDSCard("probe"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void SeventhSisterReducesAttritionByOneWhileWithAProbeDroid() {
        assertEquals(5, Attrition(false));
        assertEquals(4, Attrition(true));
    }
}
