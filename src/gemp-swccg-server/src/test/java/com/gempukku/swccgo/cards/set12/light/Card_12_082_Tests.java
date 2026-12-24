package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Naboo: Theed Palace Docking Bay */
public class Card_12_082_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "12_82");
                    put("bay94", "1_129"); // Docking Bay 94
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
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
    public void NabooTheedPalaceDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bay").getBlueprint();
        
        assertEquals("Naboo: Theed Palace Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
            add(Keyword.THEED_PALACE_SITE);
        }});
    }

    /** The Force used for a docking bay transit from this docking bay to Docking Bay 94. */
    private int GetTransitCost(boolean light) {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        var bay94 = scn.GetLSCard("bay94");
        var luke = scn.GetLSCard("luke");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(bay94);
        PhysicalCardImpl character = light ? luke : storm;
        scn.MoveCardsToLocation(bay, character);
        if (light) {
            scn.SkipToLSTurn(Phase.CONTROL);
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureForcePile(light ? scn.LS : scn.DS, 4);
        scn.SkipToPhase(Phase.MOVE);
        int force = light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (light) {
            scn.LSUseCardAction(bay, "Docking bay transit");
            scn.LSChooseCard(bay94);
            scn.LSChooseCard(luke);
        }
        else {
            scn.DSUseCardAction(bay, "Docking bay transit");
            scn.DSChooseCard(bay94);
            scn.DSChooseCard(storm);
        }
        scn.PassAllResponses();
        assertAtLocation(bay94, character);
        return force - (light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    @Test
    public void NabooTheedPalaceDockingBayTransitFromHereRequiresOneForceForLightSideAndTwoForDarkSide() {
        var scn = GetScenario();
        assertEquals(1, GetTransitCost(true));
        assertEquals(2, GetTransitCost(false));
    }
}
