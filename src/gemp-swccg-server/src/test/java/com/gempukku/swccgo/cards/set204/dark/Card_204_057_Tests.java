package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** F-11D Blaster Rifle */
public class Card_204_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("kylo", "204_43"); // Kylo Ren
                    put("fo", "204_40"); // First Order Stormtrooper
                    put("storm", "1_194"); // Stormtrooper
                    put("card", "204_57"); // F-11D Blaster Rifle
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
    public void F11DBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("F-11D Blaster Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }
    @Test
    public void F11DBlasterRifleDeploysOnYourFirstOrderWarriorOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"), scn.GetDSCard("storm"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("kylo"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("kylo"), scn.GetDSCard("card")));
    }
    private VirtualTableScenario FireAtLuke(String shooter, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(shooter), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }
    @Test
    public void F11DBlasterRifleHitsTargetThatMayNotBeUsedToSatisfyAttrition() {
        var scn = FireAtLuke("kylo", 5);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertTrue(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetLSCard("luke")));
        scn = FireAtLuke("kylo", 4);
        assertFalse(scn.GetLSCard("luke").isHit());
    }
    @Test
    public void F11DBlasterRifleAddsOneIfFiredByStormtrooper() {
        var scn = FireAtLuke("fo", 4);
        assertTrue(scn.GetLSCard("luke").isHit());
    }
}
