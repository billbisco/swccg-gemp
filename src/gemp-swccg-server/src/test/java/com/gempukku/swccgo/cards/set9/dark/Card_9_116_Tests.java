package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Major Turr Phennir */
public class Card_9_116_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("majorTurrPhennir", "9_116");
                    put("saber", "9_163"); // Saber 2
                    put("onyx", "1_299"); // Black 2
                    put("lambda", "1_302"); // Imperial-Class Star Destroyer
                    put("kessel", "1_288"); // Kessel
                    put("coming", "9_94"); // Fighters Coming In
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
    public void MajorTurrPhennirStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("majorTurrPhennir").getBlueprint();
        
        assertEquals("Major Turr Phennir", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SABER_SQUADRON);
        }});
    }

    @Test
    public void MajorTurrPhennirAddsThreeToPowerOfAnyTIEHePilots() {
        var scn = GetScenario();
        //test1: a TIE
        //test2: not a Star Destroyer
        var majorTurrPhennir = scn.GetDSCard("majorTurrPhennir");
        var saber = scn.GetDSCard("saber");
        var lambda = scn.GetDSCard("lambda");
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, saber, lambda);
        int destroyer = scn.GetPower(lambda);
        scn.BoardAsPilot(saber, majorTurrPhennir);
        assertEquals(3 + 3, scn.GetPower(saber)); //test1
        scn.MoveCardsToDSHand(majorTurrPhennir);
        scn.BoardAsPilot(lambda, majorTurrPhennir);
        assertEquals(destroyer, scn.GetPower(lambda)); //test2
    }

    private int GetBattleDestinies(String ship) {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var majorTurrPhennir = scn.GetDSCard("majorTurrPhennir");
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetDSCard(ship), xwing);
        scn.BoardAsPilot(scn.GetDSCard(ship), majorTurrPhennir);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(kessel);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void MajorTurrPhennirPilotingSaberTwoDrawsOneBattleDestinyIfNotAbleToOtherwise() {
        var scn = GetScenario();
        assertEquals(1, GetBattleDestinies("saber"));
        assertEquals(0, GetBattleDestinies("onyx"));
    }

    @Test
    public void MajorTurrPhennirTakesFightersComingInIntoHandOncePerGame() {
        var scn = GetScenario();
        var majorTurrPhennir = scn.GetDSCard("majorTurrPhennir");
        var coming = scn.GetDSCard("coming");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, majorTurrPhennir);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(coming, storm);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(majorTurrPhennir);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(coming));
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(coming);
        scn.PassAllResponses();
        assertInHand(coming);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(majorTurrPhennir));
    }
}
