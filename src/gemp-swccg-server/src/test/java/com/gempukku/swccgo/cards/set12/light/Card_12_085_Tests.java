package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_12_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("marketplace", "12_85");
                    put("trooper", "1_28");
                    put("lost", "1_28");
                }},
                new HashMap<>() {{
                    put("imperial", "1_194");
                    put("lostImperial", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("1_290"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MarketplaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("marketplace").getBlueprint();

        assertEquals("Tatooine: Marketplace", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("marketplace")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("marketplace")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MarketplaceLightSideControllingMayUseTwoForceToRetrieveOneOncePerControlPhase() {
        var scn = GetScenario();
        var marketplace = scn.GetLSCard("marketplace");
        var trooper = scn.GetLSCard("trooper");
        var lost = scn.GetLSCard("lost");

        scn.StartGame();
        scn.MoveLocationToTable(marketplace);
        scn.MoveCardsToLocation(marketplace, trooper);
        scn.MoveCardsToTopOfLSLostPile(lost);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(marketplace, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(marketplace, "Retrieve"));
    }

    @Test
    public void MarketplaceDarkSideControllingMayUseFourForceToRetrieveOne() {
        var scn = GetScenario();
        var marketplace = scn.GetLSCard("marketplace");
        var imperial = scn.GetDSCard("imperial");
        var lostImperial = scn.GetDSCard("lostImperial");

        scn.StartGame();
        scn.MoveLocationToTable(marketplace);
        scn.MoveCardsToLocation(marketplace, imperial);
        scn.MoveCardsToTopOfDSLostPile(lostImperial);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(marketplace, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void MarketplaceGivesNothingWhileOccupiedByBothSides() {
        var scn = GetScenario();
        var marketplace = scn.GetLSCard("marketplace");
        var trooper = scn.GetLSCard("trooper");
        var lost = scn.GetLSCard("lost");
        var imperial = scn.GetDSCard("imperial");

        scn.StartGame();
        scn.MoveLocationToTable(marketplace);
        scn.MoveCardsToLocation(marketplace, imperial, trooper);
        scn.MoveCardsToTopOfLSLostPile(lost);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(marketplace));
    }
}
