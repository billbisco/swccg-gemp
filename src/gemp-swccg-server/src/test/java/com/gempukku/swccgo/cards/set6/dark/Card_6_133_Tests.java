package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Weequay Skiff Master */
public class Card_6_133_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("weequaySkiffMaster", "6_133");
                    put("skiff", "112_18"); // Racing Skiff
                    put("guard", "6_130"); // Weequay Guard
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
    public void WeequaySkiffMasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("weequaySkiffMaster").getBlueprint();
        
        assertEquals("Weequay Skiff Master", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WEEQUAY, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void WeequaySkiffMasterDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var weequaySkiffMaster = scn.GetDSCard("weequaySkiffMaster");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(weequaySkiffMaster);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(weequaySkiffMaster);
        assertTrue(scn.DSHasCardChoiceAvailable(dstart));
        assertTrue(scn.DSHasCardChoiceNotAvailable(lstart));
    }

    @Test
    public void WeequaySkiffMasterPowerPlusTwoWhenDefendingABattle() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var weequaySkiffMaster = scn.GetDSCard("weequaySkiffMaster");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, weequaySkiffMaster, storm, trooper);
        assertEquals(2, scn.GetPower(weequaySkiffMaster));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        assertEquals(2 + 2, scn.GetPower(weequaySkiffMaster));
    }

    @Test
    public void WeequaySkiffMasterHasNoPowerBonusInitiatingABattleWithoutAnotherWeequay() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var weequaySkiffMaster = scn.GetDSCard("weequaySkiffMaster");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, weequaySkiffMaster, storm, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        assertEquals(2, scn.GetPower(weequaySkiffMaster));
    }

    @Test
    public void WeequaySkiffMasterPowerPlusTwoWithAnotherWeequayInBattleWhenInitiating() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var weequaySkiffMaster = scn.GetDSCard("weequaySkiffMaster");
        var guard = scn.GetDSCard("guard");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, weequaySkiffMaster, guard, trooper);
        assertEquals(2, scn.GetPower(weequaySkiffMaster));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        assertEquals(2 + 2, scn.GetPower(weequaySkiffMaster));
    }

    @Test
    public void WeequaySkiffMasterAddsThreeToPowerOfAnySkiffHeDrives() {
        var scn = GetScenario();
        var weequaySkiffMaster = scn.GetDSCard("weequaySkiffMaster");
        var skiff = scn.GetDSCard("skiff");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, skiff);
        scn.BoardAsPilot(skiff, weequaySkiffMaster);
        assertEquals(1 + 3, scn.GetPower(skiff));
    }
}
