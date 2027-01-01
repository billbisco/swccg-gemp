package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("endor", "8_68");
                    put("xwing", "1_146");
                    put("droid", "1_5");
                    put("scout", "8_10");
                    put("luke", "1_19");
                    put("card", "8_77");
                }},
                new HashMap<>() {{
                    put("tagge", "1_178");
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
    public void EndorRebelLandingSiteStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Endor: Rebel Landing Site (Forest)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.ENDOR);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
    }


    private int forceUsedToDeploy(String name, boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (occupied) {
    scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tagge"));
}
        scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard(name), scn.GetLSCard("card"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EndorRebelLandingSiteYourDroidsAndEndorRebelsDeployMinus1Here() {
        var scn = GetScenario();
        assertEquals(2, forceUsedToDeploy("droid", false));
        assertEquals(1, forceUsedToDeploy("scout", false));
    }

    @Test
    public void EndorRebelLandingSiteOtherRebelsPayTheUsualCost() {
        var scn = GetScenario();
        assertEquals(3, forceUsedToDeploy("luke", false));
    }

    @Test
    public void EndorRebelLandingSiteDeployReductionIsCanceledWhileDarkSideOccupies() {
        var scn = GetScenario();
        assertEquals(3, forceUsedToDeploy("droid", true));
        assertEquals(2, forceUsedToDeploy("scout", true));
    }

    private int forceUsedToLand(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetLSCard("xwing"));
        if (occupied) {
    scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tagge"));
}
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("xwing"), "Land");
        if (scn.LSDecisionAvailable("Choose")) {
    scn.LSChooseCard(scn.GetLSCard("card"));
}
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("xwing"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EndorRebelLandingSiteYourStarfightersLandForFreeUnlessDarkSideOccupies() {
        var scn = GetScenario();
        assertEquals(0, forceUsedToLand(false));
        assertEquals(1, forceUsedToLand(true));
    }
}
