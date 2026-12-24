package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Trooper Jerrol Blendin */
public class Card_5_103_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("trooperJerrolBlendin", "5_103");
                    put("storm", "1_194"); // Stormtrooper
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
    public void TrooperJerrolBlendinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("trooperJerrolBlendin").getBlueprint();
        
        assertEquals("Trooper Jerrol Blendin", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_TROOPER);
            add(Keyword.GUARD);
            add(Keyword.CAPTAIN);
        }});
    }

    @Test
    public void TrooperJerrolBlendinDeploysOnlyOnCloudCityForFree() {
        var scn = GetScenario();
        var trooperJerrolBlendin = scn.GetDSCard("trooperJerrolBlendin");
        var storm = scn.GetDSCard("storm");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(trooperJerrolBlendin);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(lstart, storm);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(trooperJerrolBlendin);
        assertTrue(scn.DSHasCardChoiceAvailable(lstart));
        assertTrue(scn.DSHasCardChoiceNotAvailable(dstart));
        scn.DSChooseCard(lstart);
        scn.PassAllResponses();
        assertAtLocation(lstart, trooperJerrolBlendin);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void TrooperJerrolBlendinPowerPlusTwoInABattleYouInitiate() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var trooperJerrolBlendin = scn.GetDSCard("trooperJerrolBlendin");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, trooperJerrolBlendin, trooper);
        assertEquals(2, scn.GetPower(trooperJerrolBlendin));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        assertEquals(2 + 2, scn.GetPower(trooperJerrolBlendin));
    }

    @Test
    public void TrooperJerrolBlendinHasNoPowerBonusInABattleOpponentInitiates() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var trooperJerrolBlendin = scn.GetDSCard("trooperJerrolBlendin");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, trooperJerrolBlendin, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        assertEquals(2, scn.GetPower(trooperJerrolBlendin));
    }

    @Test
    public void TrooperJerrolBlendinOpponentMayBribeHimForTwoForceToExcludeHimFromBattle() {
        var scn = GetScenario();
        //test1: only opponent may bribe him
        var luke = scn.GetLSCard("luke");
        var trooperJerrolBlendin = scn.GetDSCard("trooperJerrolBlendin");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, trooperJerrolBlendin, storm, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        assertFalse(scn.DSCardActionAvailable(trooperJerrolBlendin)); //test1
        while (!(scn.LSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int force = scn.GetLSForcePileCount();
        assertTrue(scn.IsParticipatingInBattle(trooperJerrolBlendin));
        scn.LSUseCardAction(trooperJerrolBlendin);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(trooperJerrolBlendin));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }
}
