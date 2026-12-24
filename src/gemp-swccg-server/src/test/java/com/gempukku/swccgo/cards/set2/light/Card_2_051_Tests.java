package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("feeling", "2_51");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("trooper4", "1_194");
                    put("trooper5", "1_194");
                    put("atst", "8_171");
                    put("nysad", "6_117");
                    put("vader", "1_168");
                    put("chamber", "6_162");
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
    public void IHaveAVeryBadFeelingAboutThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("feeling").getBlueprint();

        assertEquals("I Have A Very Bad Feeling About This", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void DeployTroopers(VirtualTableScenario scn, int count) {
        var feeling = scn.GetLSCard("feeling");
        var luke = scn.GetLSCard("luke");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var trooper4 = scn.GetDSCard("trooper4");
        var trooper5 = scn.GetDSCard("trooper5");
        var atst = scn.GetDSCard("atst");
        var troopers = new PhysicalCardImpl[] { trooper1, trooper2, trooper3, trooper4 };
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, trooper5);
        scn.MoveCardsToDSHand(trooper1, trooper2, trooper3, trooper4, atst);
        scn.MoveCardsToLSHand(feeling);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(atst);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSPass();
        for (int i = 0; i < count; i++) {
            scn.DSDeployCard(troopers[i]);
            scn.DSChooseCard(scn.GetDSStartingLocation());
            scn.PassCardAndForceUseResponses();
            if (i < 3) {
                assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(feeling));
                scn.PassAllResponses();
                scn.LSPass();
            }
        }
    }

    private boolean MayBattle(VirtualTableScenario scn, PhysicalCardImpl card) {
        return Filters.canParticipateInBattleAt(scn.GetDSStartingLocation(), scn.DS).accepts(scn.game(), card);
    }

    private void InitiateBattleAtChamber(VirtualTableScenario scn) {
        var feeling = scn.GetLSCard("feeling");
        var luke = scn.GetLSCard("luke");
        var nysad = scn.GetDSCard("nysad");
        var vader = scn.GetDSCard("vader");
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, luke, vader);
        scn.MoveCardsToDSHand(nysad);
        scn.MoveCardsToLSHand(feeling);
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(chamber);
    }

    @Test
    public void IHaveAVeryBadFeelingAboutThisPreventsFourCharactersDeployedToSameLocationFromBattlingThisTurn() {
        var scn = GetScenario();
        //test1: the four characters
        //test2: not a vehicle deployed there this turn, nor a character that was there before
        var feeling = scn.GetLSCard("feeling");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var trooper4 = scn.GetDSCard("trooper4");
        var trooper5 = scn.GetDSCard("trooper5");
        var atst = scn.GetDSCard("atst");

        DeployTroopers(scn, 4);
        scn.LSPlayCard(feeling, "Prevent characters from battling");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, feeling);
        assertFalse(MayBattle(scn, trooper1)); //test1
        assertFalse(MayBattle(scn, trooper2));
        assertFalse(MayBattle(scn, trooper3));
        assertFalse(MayBattle(scn, trooper4));
        assertTrue(MayBattle(scn, atst)); //test2
        assertTrue(MayBattle(scn, trooper5));
    }

    @Test
    public void IHaveAVeryBadFeelingAboutThisCannotBePlayedWhenOpponentDeployedOnlyThreeCharacters() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");

        DeployTroopers(scn, 3);
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(feeling));
    }

    @Test
    public void IHaveAVeryBadFeelingAboutThisCancelsBattleToWhichOpponentJustReacted() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var luke = scn.GetLSCard("luke");
        var nysad = scn.GetDSCard("nysad");
        var vader = scn.GetDSCard("vader");
        var chamber = scn.GetDSCard("chamber");

        InitiateBattleAtChamber(scn);
        scn.DSPlayCard(nysad);
        scn.DSChooseCard(chamber);
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        scn.LSPlayCard(feeling, "Cancel battle");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(chamber, luke, vader, nysad);
        assertInZone(Zone.TOP_OF_USED_PILE, feeling);
    }

    @Test
    public void IHaveAVeryBadFeelingAboutThisCannotCancelBattleWithoutReact() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");

        InitiateBattleAtChamber(scn);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(feeling));
    }
}
