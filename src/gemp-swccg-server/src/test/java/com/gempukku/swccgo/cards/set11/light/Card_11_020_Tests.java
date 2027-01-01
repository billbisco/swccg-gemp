package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Keeping The Empire Out Forever */
public class Card_11_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("keepingTheEmpireOutForever", "11_20");
                    put("colony", "109_4"); // Quiet Mining Colony
                    put("bespin", "5_76"); // Bespin
                    put("quarters", "5_80"); // Cloud City: Guest Quarters
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("xwing", "1_146"); // X-wing
                    put("chewie", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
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
    public void KeepingTheEmpireOutForeverStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("keepingTheEmpireOutForever").getBlueprint();
        
        assertEquals("Keeping The Empire Out Forever", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side controls two Cloud City sites. */
    private void SetUp(VirtualTableScenario scn) {
        var colony = scn.GetLSCard("colony");
        var bespin = scn.GetLSCard("bespin");
        var quarters = scn.GetLSCard("quarters");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var lstart = scn.GetLSStartingLocation();
        scn.MoveCardsToLSSideOfTable(colony);
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(quarters);
        scn.MoveCardsToLocation(lstart, luke);
        scn.MoveCardsToLocation(quarters, han);
    }

    @Test
    public void KeepingTheEmpireOutForeverFlipsQuietMiningColonyIfYouControlTwoCloudCitySitesAndOccupyBespinSystem() {
        var scn = GetScenario();
        var keepingTheEmpireOutForever = scn.GetLSCard("keepingTheEmpireOutForever");
        var colony = scn.GetLSCard("colony");
        var bespin = scn.GetLSCard("bespin");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        SetUp(scn);
        scn.MoveCardsToLocation(bespin, xwing, tie);
        scn.MoveCardsToLSHand(keepingTheEmpireOutForever);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(colony.isFlipped());
        scn.LSPlayCard(keepingTheEmpireOutForever);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, keepingTheEmpireOutForever);
        assertTrue(colony.isFlipped());
    }

    @Test
    public void KeepingTheEmpireOutForeverDoesNotFlipWithoutOccupyingBespinSystemOrWithOneSite() {
        var scn = GetScenario();
        //test1: no starship at Bespin
        //test2: one site only
        var keepingTheEmpireOutForever = scn.GetLSCard("keepingTheEmpireOutForever");
        var colony = scn.GetLSCard("colony");
        var bespin = scn.GetLSCard("bespin");
        var han = scn.GetLSCard("han");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        SetUp(scn);
        scn.MoveCardsToLSHand(keepingTheEmpireOutForever);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(keepingTheEmpireOutForever);
        scn.PassAllResponses();
        assertFalse(colony.isFlipped()); //test1
        scn.MoveCardsToLSHand(han);
        scn.MoveCardsToLocation(bespin, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(colony.isFlipped()); //test2
    }

    private boolean IsFlippedAfterOpponentControlsBespinSystem(boolean withEffect) {
        var scn = GetScenario();
        var keepingTheEmpireOutForever = scn.GetLSCard("keepingTheEmpireOutForever");
        var colony = scn.GetLSCard("colony");
        var bespin = scn.GetLSCard("bespin");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        SetUp(scn);
        scn.MoveCardsToLocation(bespin, xwing);
        scn.MoveCardsToLSSideOfTable(keepingTheEmpireOutForever);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(colony.isFlipped());
        if (!withEffect) {
            scn.MoveCardsToLSHand(keepingTheEmpireOutForever);
        }
        scn.MoveCardsToLSHand(xwing);
        scn.MoveCardsToLocation(bespin, tie);
        scn.SkipToLSTurn(Phase.CONTROL);
        return colony.isFlipped();
    }

    @Test
    public void KeepingTheEmpireOutForeverIndependentOperationMayNotFlip() {
        var scn = GetScenario();
        assertTrue(IsFlippedAfterOpponentControlsBespinSystem(true));
        assertFalse(IsFlippedAfterOpponentControlsBespinSystem(false));
    }

    @Test
    public void KeepingTheEmpireOutForeverTakesOneCardFromForcePileIntoHandOncePerTurnWhileIndependentOperationOnTable() {
        var scn = GetScenario();
        //test1: not while Quiet Mining Colony is on table
        //test2: any card in Force Pile
        //test3: once per turn
        var keepingTheEmpireOutForever = scn.GetLSCard("keepingTheEmpireOutForever");
        var colony = scn.GetLSCard("colony");
        var bespin = scn.GetLSCard("bespin");
        var xwing = scn.GetLSCard("xwing");
        var chewie = scn.GetLSCard("chewie");
        scn.StartGame();
        SetUp(scn);
        scn.MoveCardsToLSSideOfTable(keepingTheEmpireOutForever);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSForcePile(chewie);
        assertFalse(scn.LSCardActionAvailable(keepingTheEmpireOutForever, "Force Pile")); //test1
        scn.MoveCardsToLocation(bespin, xwing);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(colony.isFlipped());
        scn.LSUseCardAction(keepingTheEmpireOutForever, "Force Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(chewie);
        scn.PassAllResponses();
        assertInHand(chewie); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(keepingTheEmpireOutForever, "Force Pile")); //test3
    }
}
