package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Rebel Leadership (V) (Legacy Block 3, 1230_109 / 601_158); text per the Virtual Cards Master List (2013). */
public class Card_601_158_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leadership", "601_158");
                    put("leadershipMapped", "1230_109");
                    put("ackbar", "9_6");
                    put("dodonna", "1_10");
                    put("gungan", "14_12");
                    put("kenobi", "209_6");
                    put("solo", "8_15");
                    put("chewie", "2_3");
                    put("falcon", "1_143");
                    put("yavin", "1_139");
                    put("echo", "3_57");
                    put("rebel", "1_28");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("enfield", "7_203");
                    put("trooper", "1_194");
                    put("dstrooper", "1_170");
                    put("tie", "1_304");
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
    public void RebelLeadershipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leadership").getBlueprint();
        
        assertEquals("Rebel Leadership", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RebelLeadershipVLoadsFromTheLightPackageUnderBothIds() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leadership").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals("com.gempukku.swccgo.cards.set601.light.Card601_158", card.getClass().getName());
        assertEquals(card.getClass(), scn.GetLSCard("leadershipMapped").getBlueprint().getClass());
    }

    @Test
    public void RebelLeadershipVTakesAnAdmiralOrNonJediGeneralIntoHand() {
        //test1: admiral and generals may be chosen
        //test2: Jedi general may not
        var scn = GetScenario();
        var leadership = scn.GetLSCard("leadership");
        var ackbar = scn.GetLSCard("ackbar");

        scn.StartGame();
        scn.MoveCardsToLSHand(leadership);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(leadership, "Take card into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(ackbar, scn.GetLSCard("dodonna"), scn.GetLSCard("gungan"), scn.GetLSCard("solo"))); //test1
        assertEquals(4, scn.LSGetSelectableCount()); //test2
        scn.LSChooseCard(ackbar);
        scn.PassAllResponses();
        assertInHand(ackbar); //test1
        assertInZone(Zone.TOP_OF_USED_PILE, leadership);
    }

    @Test
    public void RebelLeadershipVDeploysAWarRoomOncePerGame() {
        var scn = GetScenario();
        var leadership = scn.GetLSCard("leadership");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveCardsToLSHand(leadership);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(leadership, "Deploy a war room");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(yavin);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, yavin);

        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLSHand(leadership);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(leadership, "Take card into hand"));
        assertFalse(scn.LSCardPlayAvailable(leadership, "Deploy a war room"));
    }

    private VirtualTableScenario BattleAtMarketplace(String... lightSide) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        for (var key : lightSide)
            scn.MoveCardsToLocation(site, scn.GetLSCard(key));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("enfield"), scn.GetDSCard("dstrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void RebelLeadershipVAddsOneBattleDestinyWithYourAdmiralOrNonEpisodeIGeneralInBattle() {
        //test1: General Dodonna and a trooper (ability 3) draw nothing by themselves
        //test2: with this Interrupt they draw one
        //test3: an admiral in a battle at a site is enough
        //test4: an [Episode I] general is not
        var scn = BattleAtMarketplace("dodonna", "rebel");
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertEquals(0, scn.GetLSTotalDestiny()); //test1

        scn = BattleAtMarketplace("dodonna", "rebel");
        scn.LSPlayCard(scn.GetLSCard("leadership"), "Add one battle destiny");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertEquals(5, scn.GetLSTotalDestiny()); //test2

        scn = BattleAtMarketplace("ackbar");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Add one battle destiny")); //test3

        scn = BattleAtMarketplace("gungan", "rebel");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Take card into hand")); //test4
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Add one battle destiny")); //test4
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Limit opponent")); //test4
    }

    @Test
    public void RebelLeadershipVWorksWithAGeneralInABattleAtASystem() {
        var scn = GetScenario();
        var system = scn.GetLSCard("tibrin");
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, falcon, scn.GetDSCard("tie"));
        scn.BoardAsPilot(falcon, scn.GetLSCard("solo"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Limit opponent"));
    }

    @Test
    public void RebelLeadershipVLimitsOpponentToOneBattleDestinyThatMayNotBeCanceled() {
        //test1: Vader and Sergeant Major Enfield draw two battle destiny (2 each, Vader adds 1 to each)
        //test2: with this Interrupt they draw one, and General Solo may not cancel it
        var scn = BattleAtMarketplace("solo", "chewie");
        assertEquals(6, DarkSideTotalBattleDestiny(scn, true)); //test1

        scn = BattleAtMarketplace("solo", "chewie");
        scn.LSPlayCard(scn.GetLSCard("leadership"), "Limit opponent");
        scn.PassAllResponses();
        assertEquals(3, DarkSideTotalBattleDestiny(scn, false)); //test2
    }

    private int DarkSideTotalBattleDestiny(VirtualTableScenario scn, boolean mayBeCanceled) {
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(2);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertEquals(mayBeCanceled, scn.LSCardActionAvailable(scn.GetLSCard("solo"), "Cancel"));
        scn.PassAllResponsesUntil("");
        return scn.GetDSTotalDestiny();
    }
}
