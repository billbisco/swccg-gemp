package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_14_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("racks", "14_96");
                    put("officer", "14_73");
                    put("trooper", "1_194");
                    put("mtt", "14_122");
                    put("pilot", "14_74");
                }},
                20,
                20,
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
    public void DroidRacksStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("racks").getBlueprint();

        assertEquals("Droid Racks", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle("Alter"));
    }

    @Test
    public void DroidRacksCostsFourForceToDeploy() {
        var scn = GetScenario();
        var racks = scn.GetDSCard("racks");

        scn.StartGame();
        scn.MoveCardsToDSHand(racks);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(racks);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, racks);
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario ForfeitInBattle(String name) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var racks = scn.GetDSCard("racks");
        var lsSite = scn.GetLSStartingLocation();
        var lost = scn.GetDSCard(name);
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(racks);
        scn.MoveCardsToLocation(lsSite, luke, chewie, lost);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(lost);
        return scn;
    }

    @Test
    public void DroidRacksMayStackBattleDroidJustLostAndTakeItIntoHandForTwoForce() {
        var scn = ForfeitInBattle("officer");
        var racks = scn.GetDSCard("racks");
        var officer = scn.GetDSCard("officer");
        scn.LSPass();
        scn.DSUseCardAction(racks, "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(racks, officer));
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToDSTurn(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(racks, "Take a battle droid");
        scn.PassAllResponses();
        assertInHand(officer);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void DroidRacksDoesNotStackOtherCharacterJustLost() {
        var scn = ForfeitInBattle("trooper");
        var racks = scn.GetDSCard("racks");
        scn.PassAllResponsesUntil("to lose");
        assertTrue(scn.GetStackedCards(racks).isEmpty());
    }

    @Test
    public void DroidRacksTakesBattleDroidIntoHandForOneForceWithPilotedMTT() {
        var scn = GetScenario();
        var racks = scn.GetDSCard("racks");
        var officer = scn.GetDSCard("officer");
        var trooper = scn.GetDSCard("trooper");
        var mtt = scn.GetDSCard("mtt");
        var pilot = scn.GetDSCard("pilot");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: MTT without a pilot; test2: with a pilot
        scn.MoveCardsToDSSideOfTable(racks);
        scn.StackCardsOn(racks, officer, trooper);
        scn.MoveCardsToLocation(dsSite, mtt);
        scn.BoardAsPilot(mtt, pilot);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(racks, "Take a battle droid");
        scn.PassAllResponses();
        assertInHand(officer);
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
    }
}
