package com.gempukku.swccgo.cards.set110.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_110_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "110_2");
                    put("xwing", "2_71");
                    put("yavin", "1_135");
                    put("lando", "5_5");
                }},
                new HashMap<>() {{
                    put("alien", "5_95");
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
    public void MasterLukeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENHANCED_JABBAS_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LUKE);
        }});
    }

    /** Deploys Luke to the site and returns the Force used. */
    private int ForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl site) {
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(luke, site);
        assertAtLocation(site, luke);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MasterLukeDeploysForTwoLessOnTatooine() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(5, ForceUsedToDeploy(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void MasterLukeDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(7, ForceUsedToDeploy(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void MasterLukeIsPowerMinusTwoOnlyWhilePresentWithVader() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        assertEquals(6, scn.GetPower(luke));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(4, scn.GetPower(luke));
    }

    @Test
    public void MasterLukeAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, xwing);
        scn.BoardAsPilot(xwing, luke);
        assertEquals(3 + 2, scn.GetPower(xwing));
    }

    @Test
    public void MasterLukeIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
    }

    @Test
    public void MasterLukeReturnsOpponentsAlienToHandWhenDestinyExceedsAbility() {
        var scn = GetScenario();
        //test1: only the opponent's alien may be targeted
        //test2: destiny 2 against ability 1 returns the alien to the opponent's hand
        //test3: only once per battle
        var luke = scn.GetLSCard("luke");
        var lando = scn.GetLSCard("lando");
        var alien = scn.GetDSCard("alien");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, lando, alien, trooper);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(luke);
        assertTrue(scn.LSHasCardChoiceAvailable(alien)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(trooper, lando));
        scn.LSChooseCard(alien);
        scn.PassAllResponses();
        assertInHand(alien); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(luke)); //test3
    }

    @Test
    public void MasterLukeLeavesAlienInBattleWhenDestinyOnlyEqualsAbility() {
        var scn = GetScenario();
        //test1: destiny 1 against ability 1 does nothing
        //test2: he may not try again this battle
        var luke = scn.GetLSCard("luke");
        var alien = scn.GetDSCard("alien");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, alien);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(luke);
        scn.LSChooseCard(alien);
        scn.PassAllResponses();
        assertAtLocation(site, alien); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(luke)); //test2
    }

    @Test
    public void MasterLukeMayNotTargetWithoutAnAlienOrOutsideBattle() {
        var scn = GetScenario();
        //test1: an alien present, but no battle
        //test2: a battle, but no alien
        var luke = scn.GetLSCard("luke");
        var alien = scn.GetDSCard("alien");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, alien, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(luke)); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), alien);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(luke)); //test2
    }
}
