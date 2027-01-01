package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_8_158_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("forest", "8_158");
                    put("yuzzum", "6_137");
                    put("alien", "1_184");
                    put("trooper", "1_194");
                    put("bounty", "7_167");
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

    /** Force used to deploy the card to the location. */
    private int DeployCost(String name, boolean here) {
        var scn = GetScenario();
        var card = scn.GetDSCard(name);
        var forest = scn.GetDSCard("forest");
        var bounty = scn.GetDSCard("bounty");
        var site = here ? forest : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bounty);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, card);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void EndorAncientForestDarkSideAliensDeployForOneLessHereAndYuzzumForTwoLess() {
        var scn = GetScenario();
        assertEquals(2, DeployCost("alien", false));
        assertEquals(1, DeployCost("alien", true));
        assertEquals(2, DeployCost("yuzzum", false));
        assertEquals(0, DeployCost("yuzzum", true));
        assertEquals(1, DeployCost("trooper", true));
    }

    @Test
    public void EndorAncientForestDarkSideForceDrainsForOneMoreHereIfItsYuzzumPresent() {
        var scn = GetScenario();
        int[] drain = new int[2];
        for (int i = 0; i < 2; ++i) {
            scn = GetScenario();
            var forest = scn.GetDSCard("forest");
            scn.StartGame();
            scn.MoveLocationToTable(forest);
            scn.MoveCardsToLocation(forest, scn.GetDSCard("trooper"));
            if (i == 1)
                scn.MoveCardsToLocation(forest, scn.GetDSCard("yuzzum"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(forest);
            scn.PassAllResponses();
            drain[i] = scn.GetForceDrainTotal();
        }
        assertEquals(1, drain[0]);
        assertEquals(2, drain[1]);
    }

    @Test
    public void EndorAncientForestStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("forest").getBlueprint();

        assertEquals("Endor: Ancient Forest", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("forest")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("forest")));
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
    }
}
