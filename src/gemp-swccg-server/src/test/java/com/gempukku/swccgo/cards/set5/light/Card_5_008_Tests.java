package com.gempukku.swccgo.cards.set5.light;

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

public class Card_5_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("miner", "5_8");
                    put("miner2", "5_8");
                    put("bespin", "5_76");
                    put("clouds", "5_85");
                    put("cloudCity", "5_77");
                    put("ship", "1_146");
                }},
                new HashMap<>(),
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
        var card = scn.GetLSCard("miner").getBlueprint();

        assertEquals("Tibanna Gas Miner", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** What Light Side's Force drain at Clouds is worth with the miner at the given site. */
    private int DrainAtClouds(boolean atRelatedSite) {
        var scn = GetScenario();
        var miner = scn.GetLSCard("miner");
        var clouds = scn.GetLSCard("clouds");
        var bespin = scn.GetLSCard("bespin");
        var ship = scn.GetLSCard("ship");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLocation(clouds, ship);
        scn.MoveCardsToLocation(atRelatedSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), miner);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(clouds);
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
        var miner = scn.GetLSCard("miner");
        var clouds = scn.GetLSCard("clouds");
        var bespin = scn.GetLSCard("bespin");
        var cloudCity = scn.GetLSCard("cloudCity");
        var ship = scn.GetLSCard("ship");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLocation(cloudCity, ship);
        scn.MoveCardsToLocation(site, miner);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(miner, "Activate 2 Force");
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(miner));
    }

    @Test
    public void TibannaGasMinerActivationIsCumulative() {
        var scn = GetScenario();
        var miner = scn.GetLSCard("miner");
        var miner2 = scn.GetLSCard("miner2");
        var cloudCity = scn.GetLSCard("cloudCity");
        var ship = scn.GetLSCard("ship");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(cloudCity, ship);
        scn.MoveCardsToLocation(site, miner, miner2);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(miner, "Activate 1 Force");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(miner2, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void TibannaGasMinerMayNotActivateWithoutControllingBespinCloudCity() {
        var scn = GetScenario();
        var miner = scn.GetLSCard("miner");
        var cloudCity = scn.GetLSCard("cloudCity");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(site, miner);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertFalse(scn.LSCardActionAvailable(miner));
    }

    @Test
    public void TibannaGasMinerMayNotActivateAwayFromCloudCitySite() {
        var scn = GetScenario();
        var miner = scn.GetLSCard("miner");
        var cloudCity = scn.GetLSCard("cloudCity");
        var ship = scn.GetLSCard("ship");
        var elsewhere = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(cloudCity, ship);
        scn.MoveCardsToLocation(elsewhere, miner);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertFalse(scn.LSCardActionAvailable(miner));
    }
}
