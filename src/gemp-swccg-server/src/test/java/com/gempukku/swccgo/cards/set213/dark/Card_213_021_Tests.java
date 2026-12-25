package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Imperial Code Cylinder */
public class Card_213_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("commando", "8_9"); // Dresselian Commando
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "213_21"); // Imperial Code Cylinder
                    put("krennic", "207_20"); // Director Orson Krennic
                    put("godherdt", "9_100"); // Captain Godherdt
                    put("sarkli", "9_102"); // Captain Sarkli
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("jawa", "12_108"); // Jawa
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
    public void ImperialCodeCylinderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Code Cylinder", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ImperialCodeCylinderTakesKrennicOrNonSpyCaptainIntoHand() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var krennic = scn.GetDSCard("krennic");
        var godherdt = scn.GetDSCard("godherdt");
        var sarkli = scn.GetDSCard("sarkli");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(krennic, godherdt, sarkli, tarkin);
        scn.DSPlayCard(card, "into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        assertTrue(scn.DSHasCardChoicesAvailable(krennic, godherdt));
        scn.DSChooseCard(godherdt);
        scn.PassAllResponses();
        assertInHand(godherdt);
        assertInZone(Zone.TOP_OF_USED_PILE, card);
    }

    @Test
    public void ImperialCodeCylinderPeeksAtBottomCardOfAnyPile() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(luke);
        scn.DSPlayCard(card, "Peek");
        scn.PassAllResponses();
        scn.DSChooseOption("Light");
        scn.PassAllResponses();
        scn.DSExpectDecision("Bottom card of");
        assertEquals(1, scn.DSGetBPChoices().size());
        assertEquals(luke.getBlueprintId(true), scn.DSGetBPChoices().get(0));
    }

    @Test
    public void ImperialCodeCylinderCancelsDestinyThatIsNotBattleDestinyDuringPowerSegment() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        DrawDestinyToPower(scn, true);
        int power = scn.GetLSTotalPower();
        scn.DSPlayCard(card);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, card);
        assertEquals(2, scn.GetLSTotalPower());
    }

    @Test
    public void ImperialCodeCylinderNeedsLeaderInBattleWithCaptainToCancelDestiny() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        DrawDestinyToPower(scn, false);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(card));
    }

    private void DrawDestinyToPower(VirtualTableScenario scn, boolean withLeader) {
        var card = scn.GetDSCard("card");
        var commando = scn.GetLSCard("commando");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, commando, scn.GetDSCard("godherdt"), scn.GetDSCard("jawa"));
        if (withLeader)
            scn.MoveCardsToLocation(dsSite, scn.GetDSCard("tarkin"));
        scn.MoveCardsToDSHand(card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(5);
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        for (int i = 0; i < 12 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(card)) && scn.GetCurrentDecision().getText().contains("esponses"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }
}
