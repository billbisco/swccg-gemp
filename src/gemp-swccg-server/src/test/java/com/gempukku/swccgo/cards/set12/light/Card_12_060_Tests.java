package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("back", "12_60");
                    put("senate", "12_75");
                    put("amidala", "12_22");
                    put("luke", "1_19");
                    put("yarua", "12_34");
                    put("panaka", "12_2");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("toora", "12_123");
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
    public void IveDecidedToGoBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("back").getBlueprint();

        assertEquals("I've Decided To Go Back", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void IveDecidedToGoBackUsedTakesYourCharacterWithPoliticsAtGalacticSenateIntoHandDuringYourMovePhase() {
        var scn = GetScenario();
        //test1: only during your move phase
        //test2: only your characters with politics at the Galactic Senate
        //test3: into hand
        var back = scn.GetLSCard("back");
        var senate = scn.GetLSCard("senate");
        var amidala = scn.GetLSCard("amidala");
        var yarua = scn.GetLSCard("yarua");
        var panaka = scn.GetLSCard("panaka");
        var toora = scn.GetDSCard("toora");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, amidala, panaka, toora);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yarua);
        scn.MoveCardsToLSHand(back);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(back)); //test1
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(back));
        scn.SkipToPhase(Phase.MOVE);
        scn.LSPlayUsedInterrupt(back);
        assertTrue(scn.LSHasCardChoiceAvailable(amidala)); //test2
        assertTrue(scn.LSHasCardChoicesNotAvailable(panaka, toora, yarua));
        scn.LSChooseCard(amidala);
        scn.PassAllResponses();
        assertInHand(amidala); //test3
        assertTrue(scn.GetLSUsedPile().contains(back));
    }

    @Test
    public void IveDecidedToGoBackLostAddsBattleDestinyAndResetsPowerAndPoliticsUntilEndOfTurn() {
        var scn = GetScenario();
        //test1: only the Republic character with politics
        //test2: one more battle destiny
        //test3: power and politics 0 until end of turn
        var back = scn.GetLSCard("back");
        var amidala = scn.GetLSCard("amidala");
        var luke = scn.GetLSCard("luke");
        var panaka = scn.GetLSCard("panaka");
        var vader = scn.GetDSCard("vader");

        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, amidala, panaka, luke, vader);
        scn.MoveCardsToLSHand(back);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayLostInterrupt(back);
        assertTrue(scn.LSHasCardChoiceAvailable(amidala)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(panaka, luke, vader));
        scn.LSChooseCard(amidala);
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetLSBattleDestinyCount()); //test2
        assertEquals(0, scn.GetPower(amidala)); //test3
        assertEquals(0, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), amidala), scn.epsilon);
        assertInZone(Zone.TOP_OF_LOST_PILE, back);
        scn.DSPass();
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToDSTurn();
        assertEquals(2, scn.GetPower(amidala));
        assertEquals(2, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), amidala), scn.epsilon);
    }

    @Test
    public void IveDecidedToGoBackLostNeedsCharacterWithPoliticsInBattle() {
        var scn = GetScenario();
        var back = scn.GetLSCard("back");
        var luke = scn.GetLSCard("luke");
        var panaka = scn.GetLSCard("panaka");
        var vader = scn.GetDSCard("vader");
        var toora = scn.GetDSCard("toora");

        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, panaka, luke, vader, toora);
        scn.MoveCardsToLSHand(back);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(back));
    }
}
