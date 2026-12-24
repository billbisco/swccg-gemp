package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("projection", "6_56");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("holotheatre", "4_161");
                    put("shot", "4_131");
                    put("trooper", "1_194");
                    put("chamber", "4_160");
                    put("filler", "1_194");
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
    public void ProjectionOfASkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("projection").getBlueprint();

        assertEquals("Projection Of A Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    private VirtualTableScenario Deployed(boolean onTable) {
        var scn = GetScenario();
        var projection = scn.GetLSCard("projection");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("holotheatre"));
        scn.MoveCardsToLSHand(projection);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(projection, onTable ? "side of table" : "planet site");
        if (!onTable) {
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("holotheatre")));
            scn.LSChooseCard(scn.GetDSStartingLocation());
        }
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ProjectionOfASkywalkerOnTableAddsOneToYourForceDrainsAtHolositesOnly() {
        var scn = Deployed(true);
        //test1: holosite; test2: another site
        var holotheatre = scn.GetDSCard("holotheatre");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("projection"));
        scn.MoveCardsToLocation(holotheatre, scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel2"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(holotheatre);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1 + 1, scn.GetForceDrainTotal()); //test1
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void ProjectionOfASkywalkerOnTableMakesOpponentLoseOneMoreForceToDrawWithShotInTheDark() {
        //test1: on table 1 + 1; test2: on a planet site 1
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = Deployed(onTable);
            var shot = scn.GetDSCard("shot");
            scn.MoveCardsToDSSideOfTable(shot);
            scn.SkipToDSTurn(Phase.CONTROL);
            int lost = scn.GetDSLostPileCount();
            int hand = scn.GetDSHandCount();
            scn.DSUseCardAction(shot);
            scn.PassAllResponses();
            scn.DSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(lost + (onTable ? 2 : 1), scn.GetDSLostPileCount()); //test1 test2
            assertEquals(hand + 1, scn.GetDSHandCount());
        }
    }

    @Test
    public void ProjectionOfASkywalkerOnPlanetSiteMakesOpponentsForceDrainsMinusOneThere() {
        var scn = Deployed(false);
        //test1: Dark Side drains for nothing there; test2: normally elsewhere
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("projection")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("filler"));
        var query = scn.game().getModifiersQuerying();
        assertEquals(0, query.getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), VirtualTableScenario.DS), scn.epsilon); //test1
        assertEquals(1, query.getForceDrainAmount(scn.gameState(), scn.GetLSStartingLocation(), VirtualTableScenario.DS), scn.epsilon); //test2
    }

    @Test
    public void ProjectionOfASkywalkerIsImmuneToAlterOnlyWhenOnTable() {
        var immune = Deployed(true);
        var alterable = Deployed(false);
        assertTrue(immune.game().getModifiersQuerying().isImmuneToCardTitle(immune.gameState(), immune.GetLSCard("projection"), Title.Alter));
        assertFalse(alterable.game().getModifiersQuerying().isImmuneToCardTitle(alterable.gameState(), alterable.GetLSCard("projection"), Title.Alter));
    }
}
