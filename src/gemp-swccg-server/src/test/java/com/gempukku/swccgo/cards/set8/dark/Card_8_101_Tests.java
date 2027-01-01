package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_101_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("sentry", "8_11");
                    put("arcona", "2_1");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("arnet", "8_101");
                    put("blizzardScout", "3_156");
                    put("tempestScout", "8_172");
                    put("blizzard", "3_154");
                    put("forest", "8_162");
                    put("stormtrooper", "1_194");
                    put("camp", "1_292");
                    put("victory", "2_155");
                    put("carida", "8_156");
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
    public void LieutenantArnetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("arnet").getBlueprint();

        assertEquals("Lieutenant Arnet", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LieutenantArnetDeploysFreeOnlyAboardBlizzardScoutOne() {
        for (String vehicle : new String[]{"blizzardScout", "tempestScout"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
            scn.MoveCardsToDSHand(scn.GetDSCard("arnet"));
            scn.EnsureDSForcePile(4);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(scn.GetDSCard("arnet"));
            scn.DSChooseCard(scn.GetDSCard(vehicle));
            scn.DSChoose("Pilot");
            scn.PassAllResponses();
            assertTrue(scn.IsAboard(scn.GetDSCard(vehicle), scn.GetDSCard("arnet")));
            assertEquals(vehicle.equals("blizzardScout") ? force : force - 2, scn.GetDSForcePileCount());
        }
    }

    /** Power of the vehicle or starship with Arnet as its pilot. */
    private float PowerWithArnetPiloting(String vehicle) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveCardsToLocation(vehicle.equals("victory") ? scn.GetDSCard("carida") : scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
        scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("arnet"));
        return scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetDSCard(vehicle));
    }

    @Test
    public void LieutenantArnetAddsTwoToPowerOfCombatVehicleOrThreeIfAtSt() {
        //test1: AT-ST with power 3
        //test2: AT-AT with power 7
        //test3: a starship with power 6 gets nothing
        assertEquals(6, PowerWithArnetPiloting("tempestScout"), VirtualTableScenario.epsilon); //test1
        assertEquals(9, PowerWithArnetPiloting("blizzard"), VirtualTableScenario.epsilon); //test2
        assertEquals(6, PowerWithArnetPiloting("victory"), VirtualTableScenario.epsilon); //test3
    }

    @Test
    public void LieutenantArnetDrawsOneBattleDestinyOnlyWhenPilotingTempestScoutOne() {
        for (String vehicle : new String[]{"tempestScout", "blizzardScout"}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard(vehicle), scn.GetLSCard("luke"));
            scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("arnet"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            // the ability there is less than 4
            assertTrue(scn.GetDSAbilityAtLocation(site) < 4);
            assertEquals(vehicle.equals("tempestScout") ? 1 : 0, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.DS, false, false));
        }
    }

    @Test
    public void LieutenantArnetPreventsOpponentFromReactingToSameSite() {
        for (String imperial : new String[]{"arnet", "stormtrooper"}) {
            var scn = GetScenario();
            var forest = scn.GetDSCard("forest");
            scn.StartGame();
            scn.MoveLocationToTable(forest);
            scn.MoveCardsToLocation(forest, scn.GetDSCard(imperial), scn.GetLSCard("trooper"));
            scn.MoveCardsToLSHand(scn.GetLSCard("sentry"));
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSUseCardAction(forest, "Initiate battle");
            scn.PassForceUseResponses();
            assertEquals(imperial.equals("stormtrooper"), Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sentry")));
        }
    }

    @Test
    public void LieutenantArnetPreventsOpponentFromReactingFromSameSite() {
        for (String imperial : new String[]{"arnet", "stormtrooper"}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
            scn.MoveCardsToLocation(site, scn.GetDSCard(imperial), scn.GetLSCard("arcona"));
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            assertEquals(imperial.equals("stormtrooper"), Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("arcona")));
        }
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
