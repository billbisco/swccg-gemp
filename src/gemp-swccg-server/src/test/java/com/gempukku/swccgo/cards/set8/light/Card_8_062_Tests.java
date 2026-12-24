package com.gempukku.swccgo.cards.set8.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("absolutely", "8_62"); // This Is Absolutely Right
                    put("falcon", "13_21"); // Han, Chewie, And The Falcon
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                    put("platform", "8_76"); // Endor: Landing Platform (Docking Bay)
                    put("forest", "8_70");
                }},
                new HashMap<>() {{
                    put("dark", "8_161");
                    put("trooper", "1_194");
                    put("wrong", "5_157");
                    put("justWrong", "3_112");
                }},
                10,
                10,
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
    public void ThisIsAbsolutelyRightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("absolutely").getBlueprint();
        
        assertEquals("This Is Absolutely Right", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ThisIsAbsolutelyRightCannotPlayWhenHanIsOnlyAPermanentPilot() {
        var scn = GetScenario();

        var absolutely = scn.GetLSCard("absolutely");
        var falcon = scn.GetLSCard("falcon");
        var leia = scn.GetLSCard("leia");
        var platform = scn.GetLSCard("platform");

        scn.StartGame();
        scn.MoveCardsToLSHand(absolutely);
        scn.MoveLocationToTable(platform);
        scn.MoveCardsToLocation(platform, falcon, leia);

        scn.SkipToLSTurn();

        assertFalse(scn.LSCardPlayAvailable(absolutely, "Make Force drains +1 this turn"));
    }

    @Test
    public void ThisIsAbsolutelyRightCanPlayWithCharacterHanAndLeiaPresent() {
        var scn = GetScenario();

        var absolutely = scn.GetLSCard("absolutely");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var platform = scn.GetLSCard("platform");

        scn.StartGame();
        scn.MoveCardsToLSHand(absolutely);
        scn.MoveLocationToTable(platform);
        scn.MoveCardsToLocation(platform, han, leia);

        scn.SkipToLSTurn();

        assertTrue(scn.LSCardPlayAvailable(absolutely, "Make Force drains +1 this turn"));
    }

    private void SetUpHanAndLeia(VirtualTableScenario scn) {
        var platform = scn.GetLSCard("platform");
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("absolutely"));
        scn.MoveLocationToTable(platform);
        scn.MoveLocationToTable(scn.GetDSCard("dark"));
        scn.MoveCardsToLocation(platform, scn.GetLSCard("han"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetDSCard("dark"), scn.GetDSCard("trooper"));
    }

    @Test
    public void ThisIsAbsolutelyRightAddsOneToYourForceDrainAtThatSiteThisTurn() {
        var scn = GetScenario();
        //test1: the drain at that site is one more than its Dark Side icons
        //test2: next turn it is back to normal

        var platform = scn.GetLSCard("platform");
        int icons = scn.GetIconCount(platform, Icon.DARK_FORCE);

        SetUpHanAndLeia(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("absolutely"), "Make Force drains +1 this turn");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("absolutely"));
        scn.DSPass();
        scn.LSForceDrainAt(platform);
        scn.PassForceDrainStartResponses();
        assertEquals(icons + 1, scn.GetForceDrainTotal()); //test1
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(platform);
        scn.PassForceDrainStartResponses();
        assertEquals(icons, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void ThisIsAbsolutelyRightReducesOpponentsForceDrainsAtRelatedLocationsNextTurn() {
        var scn = GetScenario();
        //test1: opponent's next turn, the drain at a related site is one less
        //test2: the turn after that it is back to normal

        var dark = scn.GetDSCard("dark");

        SetUpHanAndLeia(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("absolutely"), "Make Force drains -1 next turn");
        scn.PassAllResponses();

        // 1 Light Side icon + 1 for the Imperial at Endor: Dark Forest
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(dark);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test1
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(dark);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void ThisIsAbsolutelyRightCancelsThisIsStillWrongIfHanAndLeiaArePresentTogether() {
        var scn = GetScenario();
        //test1: with Han and Leia together it cancels
        //test2: with Leia elsewhere Light Side may not play it

        var absolutely = scn.GetLSCard("absolutely");
        var wrong = scn.GetDSCard("wrong");
        var justWrong = scn.GetDSCard("justWrong");

        SetUpHanAndLeia(scn);
        scn.MoveCardsToDSHand(wrong);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(wrong);
        scn.LSPlayCard(absolutely, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, absolutely); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, wrong); //test1

        scn = GetScenario();
        SetUpHanAndLeia(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wrong"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("wrong"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("absolutely"))); //test2
    }
}
