package com.gempukku.swccgo.cards.set206.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

public class Card_206_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("k2so", "206_5");
                    put("cassian", "206_3");
                    put("jyn", "206_4");
                    put("vault", "209_25");
                    put("speeder", "3_67");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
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
    public void K2SOStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("k2so").getBlueprint();

        assertEquals("K-2SO (Kay-Tuesso)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_6);
            add(Icon.DROID);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PRESENCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    @Test
    public void K2SODeploysForOneLessToDataVault() {
        var scn = GetScenario();
        var k2so = scn.GetLSCard("k2so");
        var vault = scn.GetLSCard("vault");

        scn.StartGame();
        scn.MoveLocationToTable(vault);
        scn.MoveCardsToLSHand(k2so);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(k2so, vault);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void K2SOAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var k2so = scn.GetLSCard("k2so");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder);
        scn.BoardAsPilot(speeder, k2so);
        assertEquals(5, scn.GetPower(speeder));
    }

    private int GetTotalWithDestinyThree(boolean withCassian) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("k2so"), scn.GetDSCard("trooper"));
        if (withCassian)
            scn.MoveCardsToLocation(site, scn.GetLSCard("cassian"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void K2SODrawsOneBattleDestinyAndAddsOneToTheTotalWithCassian() {
        assertEquals(3, GetTotalWithDestinyThree(false));
        assertEquals(4, GetTotalWithDestinyThree(true));
    }

    @Test
    public void K2SOTakesJynIntoHandWhenLostFromASite() {
        var scn = GetScenario();
        var k2so = scn.GetLSCard("k2so");
        var jyn = scn.GetLSCard("jyn");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, k2so, vader, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment();
        scn.MoveCardsToTopOfLSReserveDeck(jyn);
        scn.PassAllResponses();
        scn.LSChooseCard(k2so);
        scn.DSPass();
        scn.LSUseCardAction(k2so, "Take Jyn into hand");
        scn.PassAllResponses();
        scn.LSChooseCard(jyn);
        scn.PassAllResponses();
        assertInHand(jyn);
    }
}
