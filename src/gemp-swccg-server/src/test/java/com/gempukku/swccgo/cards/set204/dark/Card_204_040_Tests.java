package com.gempukku.swccgo.cards.set204.dark;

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

/** First Order Stormtrooper */
public class Card_204_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "204_40"); // First Order Stormtrooper
                    put("hux", "204_41"); // Hux
                    put("t2", "204_40"); // First Order Stormtrooper
                    put("t3", "204_40"); // First Order Stormtrooper
                    put("t4", "204_40"); // First Order Stormtrooper
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FirstOrderStormtrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("First Order Stormtrooper", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.FIRST_ORDER);
            add(Icon.VIRTUAL_SET_4);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
        }});
    }

    @Test
    public void FirstOrderStormtrooperDeploysMinusOneToSameSiteAsFirstOrderLeader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hux"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("t2"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("t2"));
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 1 - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void FirstOrderStormtrooperOpponentsCharactersHereAreCumulativelyDefenseValueMinusOneLimitThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        int defense = scn.GetDefense(scn.GetLSCard("luke"));
        int own = scn.GetDefense(scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(defense - 1, scn.GetDefense(scn.GetLSCard("luke")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("t2"));
        assertEquals(defense - 2, scn.GetDefense(scn.GetLSCard("luke")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("t3"), scn.GetDSCard("t4"));
        assertEquals(defense - 3, scn.GetDefense(scn.GetLSCard("luke")));
        assertEquals(own, scn.GetDefense(scn.GetDSCard("stormtrooper")));
    }
}
