package com.gempukku.swccgo.cards.set5.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_5_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("miner", "5_102");
                    put("miner2", "5_102");
                    put("bespin", "5_164");
                    put("clouds", "5_174");
                    put("cloudCity", "5_165");
                    put("ship", "1_304");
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
    public void TibannaGasMinerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("miner").getBlueprint();

        assertEquals("Tibanna Gas Miner", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAS_MINER);
        }});
    }

    /** What Dark Side's Force drain at Clouds is worth with the miner at the given site. */
    private int DrainAtClouds(boolean atRelatedSite) {
        var scn = GetScenario();
        var miner = scn.GetDSCard("miner");
        var clouds = scn.GetDSCard("clouds");
        var bespin = scn.GetDSCard("bespin");
        var ship = scn.GetDSCard("ship");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLocation(clouds, ship);
        scn.MoveCardsToLocation(atRelatedSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), miner);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(clouds);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void TibannaGasMinerAddsOneToForceDrainsAtRelatedCloudSectorOnly() {
        assertEquals(2, DrainAtClouds(true));
        assertEquals(1, DrainAtClouds(false));
    }

    @Test
    public void TibannaGasMinerActivatesOneForcePerCloudSectorWhenControllingBespinCloudCity() {
        var scn = GetScenario();
        var miner = scn.GetDSCard("miner");
        var clouds = scn.GetDSCard("clouds");
        var bespin = scn.GetDSCard("bespin");
        var cloudCity = scn.GetDSCard("cloudCity");
        var ship = scn.GetDSCard("ship");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLocation(cloudCity, ship);
        scn.MoveCardsToLocation(site, miner);
        scn.SkipToDSTurn(Phase.ACTIVATE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(miner, "Activate 2 Force");
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(miner));
    }

    @Test
    public void TibannaGasMinerActivationIsCumulative() {
        var scn = GetScenario();
        var miner = scn.GetDSCard("miner");
        var miner2 = scn.GetDSCard("miner2");
        var cloudCity = scn.GetDSCard("cloudCity");
        var ship = scn.GetDSCard("ship");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(cloudCity, ship);
        scn.MoveCardsToLocation(site, miner, miner2);
        scn.SkipToDSTurn(Phase.ACTIVATE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(miner, "Activate 1 Force");
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSUseCardAction(miner2, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetDSForcePileCount());
    }

    @Test
    public void TibannaGasMinerMayNotActivateWithoutControllingBespinCloudCity() {
        var scn = GetScenario();
        var miner = scn.GetDSCard("miner");
        var cloudCity = scn.GetDSCard("cloudCity");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(site, miner);
        scn.SkipToDSTurn(Phase.ACTIVATE);
        assertFalse(scn.DSCardActionAvailable(miner));
    }

    @Test
    public void TibannaGasMinerMayNotActivateAwayFromCloudCitySite() {
        var scn = GetScenario();
        var miner = scn.GetDSCard("miner");
        var cloudCity = scn.GetDSCard("cloudCity");
        var ship = scn.GetDSCard("ship");
        var elsewhere = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(cloudCity, ship);
        scn.MoveCardsToLocation(elsewhere, miner);
        scn.SkipToDSTurn(Phase.ACTIVATE);
        assertFalse(scn.DSCardActionAvailable(miner));
    }
}
