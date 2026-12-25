package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_7_170_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "7_170");
                    put("miner", "5_102");
                    put("refinery", "7_216");
                    put("clouds", "5_174");
                    put("bespin", "5_164");
                    put("sentinel", "7_307");
                    put("veers", "3_87");
                }},
                60, 60,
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
    public void ChylerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Chyler", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    private void drainAtClouds(VirtualTableScenario scn, PhysicalCardImpl chylerSite, boolean miner, boolean refinery) {
        var bespin = scn.GetDSCard("bespin");
        var clouds = scn.GetDSCard("clouds");
        var sentinel = scn.GetDSCard("sentinel");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLocation(clouds, sentinel);
        scn.MoveCardsToLocation(chylerSite, card);
        if (miner) scn.BoardAsPassenger(sentinel, scn.GetDSCard("miner"));
        scn.SkipToPhase(Phase.CONTROL);
        if (refinery) scn.AttachCardsTo(clouds, scn.GetDSCard("refinery"));
        scn.DSForceDrainAt(clouds);
        scn.PassForceDrainStartResponses();
    }

    @Test
    public void ChylerAddsOneToForceDrainAtRelatedCloudSectorWithAMiner() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();

        drainAtClouds(scn, lsite, true, false);
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void ChylerAddsOneToForceDrainAtRelatedCloudSectorWithARefinery() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();

        drainAtClouds(scn, lsite, false, true);
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void ChylerAddsTwoToForceDrainAtRelatedCloudSectorWithBoth() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();

        drainAtClouds(scn, lsite, true, true);
        assertEquals(3, scn.GetForceDrainTotal());
    }

    @Test
    public void ChylerAddsNothingToForceDrainWithNeither() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();

        drainAtClouds(scn, lsite, false, false);
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void ChylerAddsNothingToForceDrainWhileNotOnCloudCity() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();

        drainAtClouds(scn, dsite, true, true);
        assertEquals(1, scn.GetForceDrainTotal());
    }

    private void drawMinerForBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl site) {
        var card = scn.GetDSCard("card");
        var veers = scn.GetDSCard("veers");
        var rebel = scn.GetLSCard("rebel");
        var miner = scn.GetDSCard("miner");
        scn.StartGame();
        scn.MoveCardsToLocation(site, card, veers, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(miner);
        scn.SkipToEndOfPowerSegment(true);
    }

    @Test
    public void ChylerAddsFourToYourMinerDrawnForBattleDestinyWhileOnCloudCity() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();

        drawMinerForBattleDestiny(scn, lsite);
        assertEquals(6, scn.GetDSTotalDestiny());
    }

    @Test
    public void ChylerDoesNotAddToYourMinerDrawnForBattleDestinyElsewhere() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();

        drawMinerForBattleDestiny(scn, dsite);
        assertEquals(2, scn.GetDSTotalDestiny());
    }
}
