package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Jedi Pilot */
public class Card_601_171_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_171"); // Jedi Pilot
                    put("fighter", "601_170"); // Jedi Starfighter
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JediPilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jedi Pilot", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.DEATH_STAR_II);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void JediPilotImprovesRepublicStarshipHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("fighter"), scn.GetLSCard("card"));
        assertEquals(8, scn.game().getModifiersQuerying().getManeuver(scn.gameState(), scn.GetLSCard("fighter")), VirtualTableScenario.epsilon); // the starship has the maneuver of its pilot's ability, 6
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("fighter")), VirtualTableScenario.epsilon);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("fighter"), Title.Lateral_Damage));
    }

    @Test
    public void JediPilotRepublicStarshipHePilotsMayMoveAsReactForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("fighter"), scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
