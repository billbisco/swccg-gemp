package com.gempukku.swccgo.cards.set8.light;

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
import static org.junit.Assert.assertTrue;

public class Card_8_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "8_15");
                    put("chewie", "2_3");
                    put("falcon", "1_143");
                    put("tydirium", "8_79");
                    put("kessel", "1_126");
                    put("spearman", "8_12");
                    put("sentry", "8_11");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("forest", "8_163");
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
    public void GeneralSoloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("solo").getBlueprint();

        assertEquals("General Solo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
            add(Keyword.GENERAL);
        }});
    }

    private boolean LSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card);
    }

    private int forceUsedToDeploySoloTo(VirtualTableScenario scn, PhysicalCardImpl target) {
        var solo = scn.GetLSCard("solo");

        scn.MoveCardsToLSHand(solo);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(solo);
        scn.LSChooseCard(target);
        if (scn.LSDecisionAvailable("capacity")) {
            scn.LSChoose("Pilot");
        }
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void GeneralSoloDeploysForTwoLessOnEndor() {
        var scn = GetScenario();
        var forest = scn.GetDSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        assertEquals(4, forceUsedToDeploySoloTo(scn, forest));
    }

    @Test
    public void GeneralSoloDeploysForSixElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(6, forceUsedToDeploySoloTo(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void GeneralSoloDeploysForTwoLessOnFalconAndAddsThreeToItsPower() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, falcon);
        assertEquals(4, forceUsedToDeploySoloTo(scn, falcon));
        assertEquals(6, scn.GetPower(falcon));
    }

    @Test
    public void GeneralSoloDeploysForTwoLessOnTydiriumWhichTakesOffAnotherForAScout() {
        var scn = GetScenario();
        var tydirium = scn.GetLSCard("tydirium");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, tydirium);
        assertEquals(3, forceUsedToDeploySoloTo(scn, tydirium));
    }

    private void battleAgainstVader(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl companion) {
        var solo = scn.GetLSCard("solo");
        var vader = scn.GetDSCard("vader");

        scn.MoveCardsToLocation(site, solo, companion, vader);
        scn.LSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        if (!scn.LSAnyDecisionsAvailable()) {
            scn.DSPass();
        }
    }

    @Test
    public void GeneralSoloCancelsBattleDestinyWithChewieForTwoForce() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var chewie = scn.GetLSCard("chewie");

        scn.StartGame();
        battleAgainstVader(scn, scn.GetLSStartingLocation(), chewie);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(solo, "Cancel");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void GeneralSoloCancelsBattleDestinyWithAnotherScoutAtExteriorSiteOnly() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var sentry = scn.GetLSCard("sentry");

        //test1: exterior site
        scn.StartGame();
        battleAgainstVader(scn, scn.GetDSStartingLocation(), sentry);
        assertTrue(LSOffered(scn, solo)); //test1

        //test2: interior site
        var scn2 = GetScenario();
        scn2.StartGame();
        battleAgainstVader(scn2, scn2.GetLSStartingLocation(), scn2.GetLSCard("sentry"));
        assertFalse(LSOffered(scn2, scn2.GetLSCard("solo"))); //test2
    }

    @Test
    public void GeneralSoloDoesNotCancelBattleDestinyWithNonScout() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        battleAgainstVader(scn, scn.GetDSStartingLocation(), trooper);
        assertFalse(LSOffered(scn, solo));
    }
}
