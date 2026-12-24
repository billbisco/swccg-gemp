package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_122_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("counter", "9_122");
                    put("endor", "8_157");
                    put("ds2", "9_142");
                    put("caps", "9_143");
                    put("shaft", "9_144");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("tie4", "1_304");
                    put("cannon1", "2_158");
                    put("cannon2", "2_158");
                    put("cannon3", "2_158");
                    put("cannon4", "2_158");
                    put("response", "9_121");
                    put("iao", "8_126");
                    put("fear", "9_130");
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
    public void DesperateCounterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("counter").getBlueprint();

        assertEquals("Desperate Counter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private void PutDeathStarIIOnTable(VirtualTableScenario scn) {
        var endor = scn.GetDSCard("endor");
        var ds2 = scn.GetDSCard("ds2");
        var caps = scn.GetDSCard("caps");
        var shaft = scn.GetDSCard("shaft");
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(ds2);
        scn.MoveLocationToTable(shaft);
        scn.MoveLocationToTable(caps);
    }

    private void MoveXwingFromCapacitors(VirtualTableScenario scn, int destiny, PhysicalCardImpl... armed) {
        var xwing = scn.GetLSCard("xwing");
        var counter = scn.GetDSCard("counter");
        var ds2 = scn.GetDSCard("ds2");
        var caps = scn.GetDSCard("caps");
        var shaft = scn.GetDSCard("shaft");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        var tie4 = scn.GetDSCard("tie4");
        var ties = new PhysicalCardImpl[] { tie1, tie2, tie3, tie4 };
        scn.StartGame();
        PutDeathStarIIOnTable(scn);
        scn.AttachCardsTo(ds2, counter);
        scn.MoveCardsToLocation(caps, xwing);
        for (int i = 0; i < armed.length; i++) {
            scn.MoveCardsToLocation(caps, ties[i]);
            scn.AttachCardsTo(ties[i], armed[i]);
        }
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(xwing, "Move");
        scn.LSChooseCard(shaft);
        scn.PassAllResponses();
    }

    @Test
    public void DesperateCounterDeploysOnlyOnDeathStarIISystemAndIsImmuneToAlter() {
        var scn = GetScenario();
        var counter = scn.GetDSCard("counter");
        var ds2 = scn.GetDSCard("ds2");

        scn.StartGame();
        PutDeathStarIIOnTable(scn);
        scn.MoveCardsToDSHand(counter);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(counter);
        assertTrue(scn.DSHasCardChoiceAvailable(ds2));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(ds2);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ds2, counter));
        assertTrue(counter.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void DesperateCounterSubtractsThreeFromMovementDestinyForArmedTie() {
        var scn = GetScenario();
        //test1: 0 + 4 - 3 is less than 2: lost
        var xwing = scn.GetLSCard("xwing");
        var cannon1 = scn.GetDSCard("cannon1");

        MoveXwingFromCapacitors(scn, 0, cannon1);
        assertInZone(Zone.TOP_OF_LOST_PILE, xwing); //test1
    }

    @Test
    public void DesperateCounterSubtractsOnlyThreeFromMovementDestinyForOneArmedTie() {
        var scn = GetScenario();
        //test1: 1 + 4 - 3 is 2: safe
        var xwing = scn.GetLSCard("xwing");
        var shaft = scn.GetDSCard("shaft");
        var cannon1 = scn.GetDSCard("cannon1");

        MoveXwingFromCapacitors(scn, 1, cannon1);
        assertAtLocation(shaft, xwing); //test1
    }

    @Test
    public void DesperateCounterSubtractsForEachArmedTie() {
        var scn = GetScenario();
        //test1: 3 + 4 - 6 is less than 2: lost
        var xwing = scn.GetLSCard("xwing");
        var cannon1 = scn.GetDSCard("cannon1");
        var cannon2 = scn.GetDSCard("cannon2");

        MoveXwingFromCapacitors(scn, 3, cannon1, cannon2);
        assertInZone(Zone.TOP_OF_LOST_PILE, xwing); //test1
    }

    @Test
    public void DesperateCounterSubtractsNoMoreThanNine() {
        var scn = GetScenario();
        //test1: four armed TIEs, 7 + 4 - 9 is 2: safe
        var xwing = scn.GetLSCard("xwing");
        var shaft = scn.GetDSCard("shaft");
        var cannon1 = scn.GetDSCard("cannon1");
        var cannon2 = scn.GetDSCard("cannon2");
        var cannon3 = scn.GetDSCard("cannon3");
        var cannon4 = scn.GetDSCard("cannon4");

        MoveXwingFromCapacitors(scn, 7, cannon1, cannon2, cannon3, cannon4);
        assertAtLocation(shaft, xwing); //test1
    }

    @Test
    public void DesperateCounterDoesNotCountUnarmedTieOrTieElsewhere() {
        var scn = GetScenario();
        //test1: 0 + 4 is 4: safe
        var xwing = scn.GetLSCard("xwing");
        var counter = scn.GetDSCard("counter");
        var ds2 = scn.GetDSCard("ds2");
        var caps = scn.GetDSCard("caps");
        var shaft = scn.GetDSCard("shaft");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        var cannon2 = scn.GetDSCard("cannon2");
        var cannon3 = scn.GetDSCard("cannon3");

        scn.StartGame();
        PutDeathStarIIOnTable(scn);
        scn.AttachCardsTo(ds2, counter);
        scn.MoveCardsToLocation(caps, xwing, tie1);
        scn.MoveCardsToLocation(shaft, tie2);
        scn.AttachCardsTo(tie2, cannon2);
        scn.MoveCardsToLocation(ds2, tie3);
        scn.AttachCardsTo(tie3, cannon3);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(xwing, "Move");
        scn.LSChooseCard(shaft);
        scn.PassAllResponses();
        assertAtLocation(shaft, xwing); //test1
    }

    @Test
    public void DesperateCounterDeploysCombatResponseAndImperialArrestOrderFromReserveDeckInTheSameTurn() {
        var scn = GetScenario();
        var counter = scn.GetDSCard("counter");
        var ds2 = scn.GetDSCard("ds2");
        var response = scn.GetDSCard("response");
        var iao = scn.GetDSCard("iao");
        var fear = scn.GetDSCard("fear");

        scn.StartGame();
        PutDeathStarIIOnTable(scn);
        scn.AttachCardsTo(ds2, counter);
        scn.MoveCardsToBottomOfDSReserveDeck(response, iao, fear);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(counter, "Deploy card from Reserve Deck");
        assertTrue(scn.DSHasCardChoicesAvailable(response, iao));
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(response);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, response);
        scn.LSPass();
        scn.DSUseCardAction(counter, "Deploy card from Reserve Deck");
        scn.DSChooseCard(iao);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, iao);
    }
}
