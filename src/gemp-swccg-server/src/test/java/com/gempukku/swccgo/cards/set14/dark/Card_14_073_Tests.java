package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("officer", "14_73");
                    put("infantry", "14_80");
                    put("infantry2", "14_80");
                    put("security", "12_118");
                    put("vader", "1_168");
                    put("cantina", "1_290");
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
    public void BattleDroidOfficerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("officer").getBlueprint();

        assertEquals("Battle Droid Officer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.BATTLE); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.PRESENCE);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.OFFICER_BATTLE_DROID);
        }});
    }

    private int ForceUsedToDeploy(String name, boolean toOfficer) {
        var scn = GetScenario();
        var card = scn.GetDSCard(name);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("officer"));
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, toOfficer ? scn.GetDSStartingLocation() : scn.GetDSCard("cantina"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BattleDroidOfficerMakesYourInfantryBattleDroidsDeployMinusOneToSameSite() {
        //test1: there; test2: elsewhere; test3: another battle droid
        assertEquals(3 - 1, ForceUsedToDeploy("infantry", true)); //test1
        assertEquals(3, ForceUsedToDeploy("infantry", false)); //test2
        assertEquals(2, ForceUsedToDeploy("security", true)); //test3
    }

    /** Dark Side draws battle destiny 2 in a battle with the officer. */
    private int BattleDestinyWith(String name) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("officer"), scn.GetDSCard("vader"), scn.GetDSCard(name), scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(2);
        scn.SkipBattleDestinyDraws(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void BattleDroidOfficerWithAnotherBattleDroidAddsOneToYourTotalBattleDestiny() {
        assertEquals(1, BattleDestinyWith("infantry") - BattleDestinyWith("trooper"));
    }

    @Test
    public void BattleDroidOfficerYourBattleDroidsMayMoveHereForFree() {
        var scn = GetScenario();
        var infantry = scn.GetDSCard("infantry");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("officer"));
        scn.MoveCardsToLocation(cantina, infantry, trooper);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(infantry, scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), infantry);
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSMoveCard(trooper, scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
