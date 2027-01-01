package com.gempukku.swccgo.cards.set9.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("cruiser", "9_80");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("skywalkers", "1_110");
                }},
                new HashMap<>() {{
                    put("order", "9_92");
                    put("tie", "1_304");
                    put("destroyer", "1_302");
                    put("blizzard", "3_155");
                    put("vader", "1_168");
                    put("site", "12_176");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BattleDeploymentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();

        assertEquals("Battle Deployment", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void BattleDeploymentStarshipsWithoutBothStarfighterAndCapitalLoseTwoPower() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var cruiser = scn.GetLSCard("cruiser");
        var order = scn.GetDSCard("order");
        var tie = scn.GetDSCard("tie");
        var destroyer = scn.GetDSCard("destroyer");

        //test1: each player judged on their own starships
        //test2: both types present for either player means no penalty
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, tie, destroyer);
        int xwingPower = scn.GetPower(xwing);
        int tiePower = scn.GetPower(tie);
        int destroyerPower = scn.GetPower(destroyer);
        scn.MoveCardsToDSSideOfTable(order);
        assertEquals(xwingPower - 2, scn.GetPower(xwing)); //test1
        assertEquals(tiePower, scn.GetPower(tie));
        assertEquals(destroyerPower, scn.GetPower(destroyer));
        scn.MoveCardsToLocation(system, cruiser);
        assertEquals(xwingPower, scn.GetPower(xwing)); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tie);
        assertEquals(destroyerPower - 2, scn.GetPower(destroyer));
    }

    @Test
    public void BattleDeploymentDeploysOneCombatVehicleFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var order = scn.GetDSCard("order");
        var blizzard = scn.GetDSCard("blizzard");
        var site = scn.GetDSCard("site");

        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToDSSideOfTable(order);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(order);
        assertTrue(scn.DSHasCardChoiceAvailable(blizzard));
        scn.DSChooseCard(blizzard);
        scn.PassAllResponses();

        assertAtLocation(site, blizzard);
        assertEquals(force - 6, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(order));
    }

    @Test
    public void BattleDeploymentOpponentDrawsNoMoreThanOneBattleDestinyAtSitesRelatedToOccupiedSystem() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var skywalkers = scn.GetLSCard("skywalkers");
        var tatooine = scn.GetLSCard("tatooine");
        var order = scn.GetDSCard("order");
        var vader = scn.GetDSCard("vader");
        var tie = scn.GetDSCard("tie");
        var site = scn.GetDSCard("site");

        //test1: no limit while you do not occupy the related system
        //test2: limited to one battle destiny
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToDSSideOfTable(order);
        scn.MoveCardsToLocation(site, luke, han, leia, vader);
        scn.MoveCardsToLSHand(skywalkers);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.LSPlayCard(skywalkers);
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSBattleDestinyCount());
        int unlimited = scn.GetLSBattleDestinyLimit(); //test1
        scn.MoveCardsToLocation(tatooine, tie);
        assertEquals(1, scn.GetLSBattleDestinyLimit()); //test2
        assertNotEquals(1, unlimited);
    }
}
