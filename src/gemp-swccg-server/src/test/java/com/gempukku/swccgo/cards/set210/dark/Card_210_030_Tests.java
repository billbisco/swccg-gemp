package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Commander Brandei */
public class Card_210_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "210_30"); // Commander Brandei
                    put("judicator", "9_158"); // Judicator
                    put("devastator", "1_301"); // Devastator
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304"); // TIE Fighter
                    put("advanced", "1_303"); // TIE Advanced x1
                    put("bay", "4_165"); // Launch Bay
                    put("black", "1_300"); // Black 3
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CommanderBrandeiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Commander Brandei", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    @Test
    public void CommanderBrandeiAddsTwoToPowerOfAnythingHePilotsOrThreeIfJudicator() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("judicator"));
        int power = scn.GetPower(scn.GetDSCard("judicator"));
        scn.BoardAsPilot(scn.GetDSCard("judicator"), scn.GetDSCard("card"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("judicator")));
        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("devastator"));
        power = scn.GetPower(scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("devastator")));
    }

    private int GetTotalBattleDestiny(boolean aboard) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("judicator"), scn.GetDSCard("tie"), scn.GetDSCard("tie2"), scn.GetDSCard("advanced"), scn.GetLSCard("xwing"));
        if (aboard)
            scn.BoardAsPilot(scn.GetDSCard("judicator"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("tatooine"));
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(0);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void CommanderBrandeiAddsOneToYourTotalBattleDestinyHereForEachTIESubtypeHere() {
        assertEquals(GetTotalBattleDestiny(false) + 2, GetTotalBattleDestiny(true)); //two TIE/ln and one TIE Advanced x1
    }

    @Test
    public void CommanderBrandeiMayTakeLaunchBayOrNonUniqueTIEIntoHandOnceDuringYourTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("black"), scn.GetDSCard("bay"), scn.GetDSCard("tie"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand from Reserve Deck");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("bay"), scn.GetDSCard("tie")));
        scn.DSChooseCard(scn.GetDSCard("bay"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("bay"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Take card into hand"));
    }
}
