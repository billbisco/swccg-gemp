package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("support", "9_32");
                    put("z95", "109_5");
                    put("tala1", "9_84");
                    put("scout", "3_16");
                    put("luke", "1_19");
                    put("wedge", "9_31");
                    put("tatooine", "1_127");
                    put("xwing", "1_146");
                    put("clouds", "5_85");
                    put("bespin", "5_76");
                    put("bay", "5_83");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("dantooine", "1_282");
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
    public void CloseAirSupportStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("support").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Light Side attacks Vader at Marketplace with Luke and, when given, a scout; the Z-95 is wherever the test put it. */
        private void BattleAtMarketplace(VirtualTableScenario scn, boolean withScout) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("support"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            if (withScout)
                scn.MoveCardsToLocation(site, scn.GetLSCard("scout"));
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
        }

    @Test
    public void CloseAirSupportAddsOneBattleDestinyOncePerTurnWhileZ95OccupiesRelatedSystem() {
        var scn = GetScenario();
        //test1: one battle destiny is added
        //test2: not twice in the same turn
        //test3: the extra destiny to total power is not offered without Tala 1 or Tala 2
        var support = scn.GetLSCard("support");
        var z95 = scn.GetLSCard("z95");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, z95);
        BattleAtMarketplace(scn, true);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertFalse(scn.LSCardActionAvailable(support, "one destiny to power")); //test3
        scn.LSUseCardAction(support, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount()); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(support)); //test2
    }

    @Test
    public void CloseAirSupportDoesNothingWithoutYourScoutInTheBattle() {
        var scn = GetScenario();
        var support = scn.GetLSCard("support");
        var z95 = scn.GetLSCard("z95");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, z95);
        BattleAtMarketplace(scn, false);

        assertFalse(scn.LSCardActionAvailable(support));
    }

    @Test
    public void CloseAirSupportDoesNothingWhenOnlyAnotherStarfighterOccupiesTheSystem() {
        var scn = GetScenario();
        var support = scn.GetLSCard("support");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing);
        BattleAtMarketplace(scn, true);

        assertFalse(scn.LSCardActionAvailable(support));
    }

    @Test
    public void CloseAirSupportDoesNothingWhenZ95IsAtAnUnrelatedSystem() {
        var scn = GetScenario();
        var support = scn.GetLSCard("support");
        var z95 = scn.GetLSCard("z95");
        var tatooine = scn.GetLSCard("tatooine");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, z95);
        BattleAtMarketplace(scn, true);

        assertFalse(scn.LSCardActionAvailable(support));
    }

    @Test
    public void CloseAirSupportWorksFromCloudSectorRelatedToTheSite() {
        var scn = GetScenario();
        var support = scn.GetLSCard("support");
        var z95 = scn.GetLSCard("z95");
        var bespin = scn.GetLSCard("bespin");
        var clouds = scn.GetLSCard("clouds");
        var bay = scn.GetLSCard("bay");
        var scout = scn.GetLSCard("scout");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSSideOfTable(support);
        scn.MoveCardsToLocation(clouds, z95);
        scn.MoveCardsToLocation(bay, luke, scout, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(bay);
        assertTrue(scn.LSCardActionAvailable(support, "Add one battle destiny"));
    }

    @Test
    public void CloseAirSupportTala1MayAlsoAddOneDestinyToTotalPowerOnly() {
        var scn = GetScenario();
        //test1: both the plain and the combined action are offered
        //test2: one battle destiny and one destiny to total power are added
        //test3: the once per turn use covers both actions
        var support = scn.GetLSCard("support");
        var tala1 = scn.GetLSCard("tala1");
        var tatooine = scn.GetLSCard("tatooine");
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, tala1);
        scn.MoveCardsToLSHand(wedge);
        scn.BoardAsPilot(tala1, wedge);
        BattleAtMarketplace(scn, true);
        assertEquals(2, scn.GetLSAvailableActions().stream().filter(x -> x.contains("Add one battle destiny")).count()); //test1
        scn.LSUseCardAction(support, "one destiny to power");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount()); //test2
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false));
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(support)); //test3
    }

    @Test
    public void CloseAirSupportTala1WithoutAPilotGivesNothing() {
        var scn = GetScenario();
        var support = scn.GetLSCard("support");
        var tala1 = scn.GetLSCard("tala1");
        var tatooine = scn.GetLSCard("tatooine");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, tala1, xwing);
        BattleAtMarketplace(scn, true);

        assertFalse(scn.LSCardActionAvailable(support));
    }
}
