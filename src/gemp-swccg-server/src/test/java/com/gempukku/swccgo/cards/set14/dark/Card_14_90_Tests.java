package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_90_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "1_20");
                    put("trooper", "1_28");
                    put("smuggler", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ssa", "14_90");
                    put("droid", "12_118");
                    put("vader", "1_168");
                    put("warrior", "1_194");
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
    public void SSA306StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ssa").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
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
            add(Keyword.SECURITY_BATTLE_DROID);
            add(Keyword.GUARD);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BATTLE);
        }});
    }

    private void CheckDeployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl ssasSite, int cost) {
        var ssa = scn.GetDSCard("ssa");
        scn.MoveCardsToLocation(ssasSite, ssa);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), card);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void SSA306MakesOpponentsSpyDeployPlusFourToSameSite() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");

        scn.StartGame();
        CheckDeployCost(scn, spy, scn.GetDSStartingLocation(), 2 + 4);
    }

    @Test
    public void SSA306MakesOpponentsSmugglerDeployPlusFourToSameSite() {
        var scn = GetScenario();
        var smuggler = scn.GetLSCard("smuggler");

        scn.StartGame();
        CheckDeployCost(scn, smuggler, scn.GetDSStartingLocation(), 3 + 4);
    }

    @Test
    public void SSA306DoesNotChangeDeployCostOfOtherCharacter() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        CheckDeployCost(scn, trooper, scn.GetDSStartingLocation(), 1);
    }

    @Test
    public void SSA306DoesNotChangeDeployCostOfSpyToOtherSite() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");

        scn.StartGame();
        CheckDeployCost(scn, spy, scn.GetLSStartingLocation(), 2);
    }

    /** Momaw Nadon (a spy of ability 3) and a Rebel trooper of ability 1 battle at Marketplace. */
    private void CheckLSBattleDestinies(VirtualTableScenario scn, PhysicalCardImpl ssasSite, int count) {
        var spy = scn.GetLSCard("spy");
        var trooper = scn.GetLSCard("trooper");
        var ssa = scn.GetDSCard("ssa");
        var warrior = scn.GetDSCard("warrior");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), spy, trooper, warrior);
        scn.MoveCardsToLocation(ssasSite, ssa);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(count, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void SSA306StopsOpponentsSpyAtSameSiteFromApplyingAbilityTowardBattleDestiny() {
        var scn = GetScenario();

        scn.StartGame();
        CheckLSBattleDestinies(scn, scn.GetDSStartingLocation(), 0);
    }

    @Test
    public void SSA306DoesNotStopSpyAtOtherSiteFromApplyingAbility() {
        var scn = GetScenario();

        scn.StartGame();
        CheckLSBattleDestinies(scn, scn.GetLSStartingLocation(), 1);
    }

    @Test
    public void SSA306DoesNotStopOtherCharactersFromApplyingAbility() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var ssa = scn.GetDSCard("ssa");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, trooper, ssa);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void SSA306DrawsOneBattleDestinyWithAnotherBattleDroidAtSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var ssa = scn.GetDSCard("ssa");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ssa, droid, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void SSA306DrawsNoBattleDestinyWithoutAnotherBattleDroid() {
        var scn = GetScenario();
        //test1: a battle droid at another site does not help
        var luke = scn.GetLSCard("luke");
        var ssa = scn.GetDSCard("ssa");
        var droid = scn.GetDSCard("droid");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ssa, warrior, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), droid);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(0, scn.GetDSBattleDestinyCount()); //test1
    }

    @Test
    public void SSA306DoesNotAddBattleDestinyWhenYouCanAlreadyDraw() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var ssa = scn.GetDSCard("ssa");
        var droid = scn.GetDSCard("droid");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ssa, droid, vader, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
