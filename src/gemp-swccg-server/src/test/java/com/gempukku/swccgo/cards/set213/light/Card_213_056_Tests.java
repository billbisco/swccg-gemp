package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Death Star II: Chasm Walkway */
public class Card_213_056_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_56"); // Death Star II: Chasm Walkway
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                    put("conflict", "9_34"); // I Feel The Conflict
                    put("stack1", "1_28"); // Rebel Trooper
                    put("stack2", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarIIChasmWalkwayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Death Star II: Chasm Walkway", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarIIChasmWalkwayAddsTwoToPowerOfLukeWhileAloneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("luke")));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("rebel"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
    }

    @Test
    public void DeathStarIIChasmWalkwayReducesDarkSideTotalPowerHereForEachCardOnIFeelTheConflict() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("conflict"));
        float power = scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), scn.GetLSCard("card"), scn.DS, false, false);
        scn.StackCardsOn(scn.GetLSCard("conflict"), scn.GetLSCard("stack1"), scn.GetLSCard("stack2"));
        assertEquals(power - 2, scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), scn.GetLSCard("card"), scn.DS, false, false), VirtualTableScenario.epsilon);
    }
}
