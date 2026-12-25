package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Danz Borin */
public class Card_2_085o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140"); // Corellian Corvette
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "2_85o");
                    put("black2", "1_299"); // Black 2
                    put("walker", "3_157"); // Blizzard Walker
                    put("slave", "5_177"); // Slave I
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("ion", "1_318"); // Ion Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void DanzBorinPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Danz Borin", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUNNER);
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private int GetPowerWhenPiloted(String craft) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("black2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard(craft), scn.GetDSCard("card"));
        return scn.GetPower(scn.GetDSCard(craft));
    }

    @Test
    public void DanzBorinPrintedAddsThreeToPowerOfStarshipHePilotsButNotOfVehicle() {
        assertEquals(1 + 3, GetPowerWhenPiloted("black2"));
        assertEquals(6, GetPowerWhenPiloted("walker"));
    }

    private boolean IonCannonHits(boolean asPassenger) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("destroyer"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("ion"));
        if (asPassenger)
            scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        else
            scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("tatooine"));
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(scn.GetDSCard("ion"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        return scn.IsIonized(scn.GetLSCard("corvette"));
    }

    @Test
    public void DanzBorinPrintedAddsOneToWeaponDestinyDrawsOfStarshipHeIsAboardAsPassenger() {
        assertTrue(IonCannonHits(true)); //2 + 1 + 2 is more than armor of 4
        assertFalse(IonCannonHits(false)); //2 + 2 is not
    }
}
