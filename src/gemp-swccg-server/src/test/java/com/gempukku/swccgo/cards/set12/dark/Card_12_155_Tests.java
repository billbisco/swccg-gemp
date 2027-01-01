package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_155_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lsleia", "1_17");
                }},
                new HashMap<>() {{
                    put("civility", "12_155");
                    put("guard", "12_100");
                    put("senate", "12_167");
                    put("tikkes", "12_122");
                    put("toora", "12_123");
                    put("vader", "1_168");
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
    public void NoCivilityOnlyPoliticsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("civility").getBlueprint();

        assertEquals("No Civility, Only Politics", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NoCivilityOnlyPoliticsUsedTakesYourCharacterWithPoliticsAtGalacticSenateIntoHandDuringYourMovePhase() {
        var scn = GetScenario();
        var civility = scn.GetDSCard("civility");
        var senate = scn.GetDSCard("senate");
        var tikkes = scn.GetDSCard("tikkes");
        var toora = scn.GetDSCard("toora");
        var vader = scn.GetDSCard("vader");
        //test1: not in another phase
        //test2: only yours with politics at the Galactic Senate
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, tikkes, vader);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), toora);
        scn.MoveCardsToDSHand(civility);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(civility)); //test1
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayUsedInterrupt(civility);
        assertTrue(scn.DSHasCardChoiceAvailable(tikkes));
        assertTrue(scn.DSHasCardChoicesNotAvailable(vader, toora)); //test2
        scn.DSChooseCard(tikkes);
        scn.PassAllResponses();
        assertInHand(tikkes);
        assertInZone(Zone.TOP_OF_USED_PILE, civility);
    }

    /** Dark Side battles Luke at Marketplace with Vader and the given character. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl character) {
        var luke = scn.GetLSCard("luke");
        var civility = scn.GetDSCard("civility");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, character, luke);
        scn.MoveCardsToDSHand(civility);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
    }

    @Test
    public void NoCivilityOnlyPoliticsLostAddsBattleDestinyAndResetsPowerAndPoliticsUntilEndOfTurn() {
        var scn = GetScenario();
        var civility = scn.GetDSCard("civility");
        var tikkes = scn.GetDSCard("tikkes");
        //test1: one battle destiny more
        //test2: power and politics are 0
        //test3: until the end of the turn
        Battle(scn, tikkes);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        int power = scn.GetPower(tikkes);
        assertTrue(power > 0);
        scn.DSPlayLostInterrupt(civility);
        scn.DSChooseCard(tikkes);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSBattleDestinyCount()); //test1
        assertEquals(0, scn.GetPower(tikkes)); //test2
        assertEquals(0, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), tikkes), scn.epsilon);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToLSTurn();
        assertEquals(power, scn.GetPower(tikkes)); //test3
        assertTrue(scn.game().getModifiersQuerying().getPolitics(scn.gameState(), tikkes) > 0);
    }

    @Test
    public void NoCivilityOnlyPoliticsLostNeedsRepublicCharacterWithPoliticsInBattle() {
        var scn = GetScenario();
        var civility = scn.GetDSCard("civility");

        Battle(scn, scn.GetDSCard("toora"));
        assertTrue(scn.DSCardPlayAvailable(civility));
        var other = GetScenario();
        Battle(other, other.GetDSCard("guard"));
        assertFalse(other.DSCardPlayAvailable(other.GetDSCard("civility")));
    }
}
