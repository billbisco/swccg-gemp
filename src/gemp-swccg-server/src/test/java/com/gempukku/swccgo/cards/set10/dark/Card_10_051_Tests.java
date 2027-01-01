package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** The Emperor */
public class Card_10_051_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "10_51"); // The Emperor
                    put("vader", "1_168"); // Darth Vader
                    put("xizor", "10_45"); // Prince Xizor
                    put("city", "7_277"); // Coruscant: Imperial City
                    put("square", "7_278"); // Coruscant: Imperial Square
                    put("throne", "9_147"); // Death Star II: Throne Room
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("arica", "10_31"); // Arica
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheEmperorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Emperor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(9, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.DEATH_STAR_II);
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario GetCoruscantScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("city"));
        scn.MoveLocationToTable(scn.GetDSCard("square"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("city"), scn.GetDSCard("square")));
        return scn;
    }

    @Test
    public void TheEmperorDeploysOnlyToCoruscantOrDeathStarII() {
        var scn = GetCoruscantScenario();
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("city"), scn.GetDSCard("square"), scn.GetDSCard("throne")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
    }

    private boolean MayMove(boolean opponentOccupies) {
        var scn = GetCoruscantScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("card"), scn.GetDSCard("tarkin"));
        if (opponentOccupies)
            scn.MoveCardsToLocation(scn.GetDSCard("square"), scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("tarkin")));
        return scn.DSMoveAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void TheEmperorNeverMovesToASiteOccupiedByOpponent() {
        assertTrue(MayMove(false));
        assertFalse(MayMove(true));
    }

    @Test
    public void TheEmperorIsImmuneToAttrition() {
        var scn = GetCoruscantScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")) > 100
                || scn.IsImmuneToAttrition(scn.GetDSCard("card")));
    }

    /** The attrition against Light Side after your Tarkin (with Vader or not) draws a battle destiny of 3 at Marketplace. */
    private int GetAttrition(String companion, String companionAt, boolean lukeOnTable, boolean battleHere) {
        var scn = GetCoruscantScenario();
        var city = scn.GetDSCard("city");
        var battleSite = battleHere ? city : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(city, scn.GetDSCard("card"));
        if (companion != null)
            scn.MoveCardsToLocation(companionAt.equals("here") ? city : scn.GetDSCard("square"), scn.GetDSCard(companion));
        if (lukeOnTable)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(battleSite, scn.GetDSCard("arica"), scn.GetLSCard("leia"), scn.GetLSCard("obi"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(battleSite);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void TheEmperorAddsTwoToAttritionElsewhereWithVaderOrXizorIfLukeIsNotOnTable() {
        assertEquals(3, GetAttrition(null, null, false, false));
        assertEquals(3 + 2, GetAttrition("vader", "here", false, false));
        assertEquals(3 + 2, GetAttrition("xizor", "here", false, false));
        assertEquals(3, GetAttrition("vader", "square", false, false));
        assertEquals(3, GetAttrition("vader", "here", true, false));
    }

    @Test
    public void TheEmperorDoesNotAddToAttritionAtHisOwnLocation() {
        assertEquals(3, GetAttrition("xizor", "here", false, true));
    }
}
