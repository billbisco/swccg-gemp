package com.gempukku.swccgo.cards.set210.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Quite A Mercenary */
public class Card_210_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "210_24"); // Quite A Mercenary
                    put("armor", "10_11"); // Mercenary Armor
                    put("chewie", "10_3"); // Chewbacca, Protector
                    put("otherChewie", "2_3"); // Chewbacca
                    put("alter", "1_71"); // Alter
                }},
                new HashMap<>() {{
                    put("wooof", "6_136"); // Wooof
                    put("elis", "1_243"); // Elis Helrot
                    put("trooper", "1_194"); // Stormtrooper
                    put("garindan", "1_177"); // Garindan
                    put("avenger", "4_172"); // TIE Avenger
                    put("tatooine", "1_289"); // Tatooine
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
    public void QuiteAMercenaryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Quite A Mercenary", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_10);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void QuiteAMercenaryCancelsElisHelrot() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var elis = scn.GetDSCard("elis");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToDSHand(elis);
        scn.MoveCardsToLSHand(card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(elis);
        scn.DSChooseCard(dsSite);
        scn.DSChooseCard(lsSite);
        scn.PrepareDSDestiny(1);
        scn.DSChooseCard(trooper);
        scn.PassAllResponsesUntil("Do you want to use 1 Force");
        scn.DSChooseYes();
        scn.PassForceUseResponses();
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        assertAtLocation(dsSite, trooper);
        assertTrue(scn.GetDSLostPile().contains(elis));
        assertInZone(Zone.TOP_OF_USED_PILE, card);
    }

    @Test
    public void QuiteAMercenaryCancelsGameTextOfSmugglerForRemainderOfTurn() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var wooof = scn.GetDSCard("wooof");
        var avenger = scn.GetDSCard("avenger");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, avenger);
        scn.BoardAsPilot(avenger, wooof);
        scn.MoveCardsToLSHand(card);
        assertEquals(2 + 2, scn.GetPower(avenger));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(card, "smuggler");
        scn.LSChooseCard(wooof);
        scn.PassAllResponses();
        assertEquals(2, scn.GetPower(avenger));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.DS, scn.GetCurrentPlayer());
        assertEquals(2 + 2, scn.GetPower(avenger));
    }

    @Test
    public void QuiteAMercenaryTakesMercenaryArmorOrReflectionsIIChewieIntoHand() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var armor = scn.GetLSCard("armor");
        var chewie = scn.GetLSCard("chewie");
        var otherChewie = scn.GetLSCard("otherChewie");
        var alter = scn.GetLSCard("alter");

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(armor, chewie, otherChewie, alter);
        scn.LSPlayCard(card, "into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        assertTrue(scn.LSHasCardChoicesAvailable(armor, chewie));
        scn.LSChooseCard(armor);
        scn.PassAllResponses();
        assertInHand(armor);
        assertInZone(Zone.TOP_OF_USED_PILE, card);
    }

    @Test
    public void QuiteAMercenaryLostBreaksCoverOfSpyDuringYourMovePhaseOnly() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var garindan = scn.GetDSCard("garindan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, garindan);
        scn.MakeCardGoUndercover(garindan);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSPlayLostInterruptAvailable(card));
        scn.SkipToPhase(Phase.MOVE);
        scn.LSPlayLostInterrupt(card);
        scn.LSChooseCard(garindan);
        scn.PassAllResponses();
        assertFalse(garindan.isUndercover());
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }
}
