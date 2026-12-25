package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_14_111_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bay", "14_111");
                    put("coruscantBay", "12_166");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void BlockadeFlagshipDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bay").getBlueprint();

        assertEquals("Blockade Flagship: Docking Bay", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    private int TransitCost(boolean light, boolean from) {
        var scn = GetScenario();
        var bay = scn.GetDSCard("bay");
        var other = scn.GetDSCard("coruscantBay");
        var traveler = light ? scn.GetLSCard("luke") : scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(other);
        scn.MoveCardsToLocation(from ? bay : other, traveler);
        scn.DSActivateForceCheat(8);
        scn.LSActivateForceCheat(8);
        if (light) {
            scn.SkipToLSTurn(Phase.MOVE);
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(from ? bay : other, "ransit");
            scn.LSChooseCard(from ? other : bay);
            scn.LSChooseCard(traveler);
            scn.PassAllResponses();
            assertAtLocation(from ? other : bay, traveler);
            return force - scn.GetLSForcePileCount();
        }
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(from ? bay : other, "ransit");
        scn.DSChooseCard(from ? other : bay);
        scn.DSChooseCard(traveler);
        scn.PassAllResponses();
        assertAtLocation(from ? other : bay, traveler);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BlockadeFlagshipDockingBayDarkSideTransitFromHereIsFreeButNotToHere() {
        //test1: from here; test2: to here, at the other docking bay's price of 1
        assertEquals(0, TransitCost(false, true)); //test1
        assertEquals(1, TransitCost(false, false)); //test2
    }

    @Test
    public void BlockadeFlagshipDockingBayLightSideTransitToAndFromHereRequiresEightMoreForce() {
        //test1: to here, 2 at the other docking bay + 8
        assertEquals(2 + 8, TransitCost(true, false)); //test1
    }
}
