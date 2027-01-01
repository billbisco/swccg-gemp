package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_8_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("platform", "8_76");
                    put("bay", "1_129");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("ponda", "1_192");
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
    public void LandingPlatformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("platform").getBlueprint();

        assertEquals("Endor: Landing Platform (Docking Bay)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("platform")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("platform")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    /** What docking bay transit from Landing Platform to Docking Bay 94 costs the player. */
    private int TransitCost(boolean light, String...darkCharacters) {
        var scn = GetScenario();
        var platform = scn.GetLSCard("platform");
        var bay = scn.GetLSCard("bay");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(platform);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(platform, trooper);
        for (var character : darkCharacters) scn.MoveCardsToLocation(platform, scn.GetDSCard(character));
        if (light) scn.SkipToLSTurn(Phase.CONTROL);
        else scn.SkipToDSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (light) {
            scn.LSUseCardAction(platform, "Docking bay transit");
            scn.LSChooseCard(bay);
            scn.LSChooseCard(trooper);
        }
        else {
            scn.DSUseCardAction(platform, "Docking bay transit");
            scn.DSChooseCard(bay);
            scn.DSChooseCard(scn.GetDSCard(darkCharacters[0]));
        }
        scn.PassAllResponses();
        assertAtLocation(bay, light ? trooper : scn.GetDSCard(darkCharacters[0]));
        return force - (light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    @Test
    public void LandingPlatformLightSideTransitRequiresTwoForceEvenWithImperialPresent() {
        assertEquals(2, TransitCost(true));
        assertEquals(2, TransitCost(true, "stormtrooper"));
    }

    @Test
    public void LandingPlatformDarkSideTransitRequiresOneForceWithoutImperialPresent() {
        assertEquals(1, TransitCost(false, "ponda"));
    }

    @Test
    public void LandingPlatformDarkSideTransitIsFreeWithOwnImperialPresent() {
        assertEquals(0, TransitCost(false, "ponda", "stormtrooper"));
    }
}
