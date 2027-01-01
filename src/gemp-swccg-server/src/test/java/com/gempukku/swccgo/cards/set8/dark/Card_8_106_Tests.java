package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

/** Major Marquand */
public class Card_8_106_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "8_106"); // Major Marquand
                    put("watts", "8_104"); // Lieutenant Watts
                    put("walker", "3_157"); // Blizzard Walker
                    put("scout", "8_172"); // Tempest Scout 1
                    put("lambda", "8_168"); // Lambda-Class Shuttle
                    put("driver", "3_83"); // AT-AT Driver
                    put("system", "1_282"); // Dantooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MajorMarquandStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Major Marquand", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MajorMarquandAddsThreeToPowerOfCombatVehicleButNotOfAStarshipHePilots() {
        var scn = GetScenario();
        var marquand = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("lambda"));
        int shuttle = scn.GetPower(scn.GetDSCard("lambda"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), marquand);
        assertEquals(3 + 3, scn.GetPower(scn.GetDSCard("scout")));
        scn.BoardAsPilot(scn.GetDSCard("lambda"), marquand);
        assertEquals(shuttle, scn.GetPower(scn.GetDSCard("lambda")));
    }

    /** Marquand and this co-pilot are aboard a Blizzard Walker (immune to attrition < 4). */
    private float GetImmunity(String vehicle, String copilot) {
        var scn = GetScenario();
        var walker = scn.GetDSCard(vehicle);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), walker);
        scn.BoardAsPilot(walker, scn.GetDSCard("card"));
        scn.BoardAsPilot(walker, scn.GetDSCard(copilot));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), walker);
    }

    @Test
    public void MajorMarquandAddsTwoToImmunityOfCombatVehicleHePilotsWithWatts() {
        assertEquals(4, GetImmunity("walker", "driver"), VirtualTableScenario.epsilon);
        assertEquals(4 + 2, GetImmunity("walker", "watts"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("scout", "watts"), VirtualTableScenario.epsilon); // no immunity to add to
    }

    private VirtualTableScenario GetBattleScenario(String copilot) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        scn.MoveCardsToLocation(site, walker, scn.GetLSCard("han"));
        scn.BoardAsPilot(walker, scn.GetDSCard("card"));
        scn.BoardAsPilot(walker, scn.GetDSCard(copilot));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void MajorMarquandMayAddOneBattleDestinyOncePerBattleWhenPilotingWithWatts() {
        var scn = GetBattleScenario("watts");
        var marquand = scn.GetDSCard("card");
        int destinies = scn.GetDSBattleDestinyCount(); // optional: nothing is added yet
        scn.DSUseCardAction(marquand, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(marquand));
    }

    @Test
    public void MajorMarquandDoesNotAddABattleDestinyWithoutWatts() {
        var scn = GetBattleScenario("driver");
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
