package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** Brangus Glee */
public class Card_7_169_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "7_169"); // Brangus Glee
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("bay2", "1_297"); // Yavin 4: Docking Bay
                    put("otherBay", "7_276"); // Coruscant: Docking Bay
                    put("tie", "1_305"); // TIE Scout
                    put("system", "1_282"); // Dantooine
                    put("vader", "1_168"); // Darth Vader
                    put("vader2", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BrangusGleeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Brangus Glee", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
        }});
    }

    @Test
    public void BrangusGleePowerPlusTwoAtCantinaOnly() {
        var scn = GetScenario();
        var glee = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), glee);
        assertEquals(1, scn.GetPower(glee));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), glee);
        assertEquals(1 + 2 + 1, scn.GetPower(glee)); // the Cantina adds 1 to power of your aliens there
    }

    @Test
    public void BrangusGleeAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), tie);
        scn.BoardAsPilot(tie, scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(tie));
    }

    @Test
    public void BrangusGleeIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), VirtualTableScenario.epsilon);
    }

    @Test
    public void BrangusGleeExchangesADockingBayFromHandWithTopCardOfLostPileOncePerTurn() {
        var scn = GetScenario();
        var glee = scn.GetDSCard("card");
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), glee);
        scn.MoveCardsToDSHand(bay, scn.GetDSCard("bay2"), scn.GetDSCard("cantina"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(glee)); // Lost Pile is empty
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
        scn.DSPass();
        scn.LSPass();
        scn.SkipToPhase(Phase.BATTLE);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(glee);
        scn.DSChooseCard(bay);
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("vader"));
        assertEquals(hand, scn.GetDSHandCount());
        assertSame(bay, scn.GetTopOfDSLostPile());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(glee));
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(glee));
    }

    @Test
    public void BrangusGleeNeedsADockingBayInHandToExchange() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSHand().toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToDSHand(scn.GetDSCard("cantina"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** What Tarkin's docking bay transit between Docking Bay 94 and the Yavin 4 docking bay uses. */
    private int GetTransitCost(String from, String to, String gleeAt) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("bay2"));
        scn.MoveCardsToLocation(scn.GetDSCard(from), scn.GetDSCard("vader2"));
        if (gleeAt != null)
            scn.MoveCardsToLocation(scn.GetDSCard(gleeAt), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(6);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard(from), "ransit");
        scn.DSChooseCard(scn.GetDSCard(to));
        scn.DSChooseCard(scn.GetDSCard("vader2"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(to), scn.GetDSCard("vader2"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BrangusGleeMakesYourDockingBayTransitFreeToAndFromHisSite() {
        assertTrue(GetTransitCost("bay", "bay2", null) > 0);
        assertEquals(0, GetTransitCost("bay", "bay2", "bay"));
        assertEquals(0, GetTransitCost("bay", "bay2", "bay2"));
    }
}
