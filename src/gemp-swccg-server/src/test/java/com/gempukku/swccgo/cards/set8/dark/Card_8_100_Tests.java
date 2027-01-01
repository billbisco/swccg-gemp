package com.gempukku.swccgo.cards.set8.dark;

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

/** Elite Squadron Stormtrooper */
public class Card_8_100_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("blaster", "1_317"); // Imperial Blaster
                    put("trooper", "1_194"); // Stormtrooper
                    put("elite", "8_100"); // Elite Squadron Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
                    put("card", "8_100"); // Elite Squadron Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EliteSquadronStormtrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Elite Squadron Stormtrooper", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUARD);
            add(Keyword.STORMTROOPER);
        }});
    }

    @Test
    public void EliteSquadronStormtrooperIsPowerPlusTwoWhileArmedWithABlaster() {
        var scn = GetScenario();
        scn.StartGame();
        var elite = scn.GetDSCard("card");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), elite);
        assertEquals(1, scn.GetPower(elite));
        scn.AttachCardsTo(elite, scn.GetDSCard("blaster"));
        assertEquals(3, scn.GetPower(elite));
    }

    @Test
    public void EliteSquadronStormtrooperStormtroopersOfAbilityLessThanTwoAreForfeitPlusTwo() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("motti"));
        int motti = scn.GetForfeit(scn.GetDSCard("motti"));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(motti, scn.GetForfeit(scn.GetDSCard("motti")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("card")));
    }

    @Test
    public void EliteSquadronStormtrooperFiresABlasterForOneForceLess() {
        int[] cost = new int[2];
        for (int i = 0; i < 2; ++i) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            var shooter = scn.GetDSCard(i == 0 ? "trooper" : "card");
            scn.MoveCardsToLocation(site, shooter, scn.GetLSCard("luke"));
            scn.AttachCardsTo(shooter, scn.GetDSCard("blaster"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureDSForcePile(4);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("blaster"));
            scn.DSChooseCard(scn.GetLSCard("luke"));
            scn.PassAllResponses();
            cost[i] = force - scn.GetDSForcePileCount();
        }
        assertEquals(1, cost[0]);
        assertEquals(0, cost[1]);
    }
}
