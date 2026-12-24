package com.gempukku.swccgo.cards.set601.dark;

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
import static org.junit.Assert.assertTrue;

/** A Useless Gesture (V) (Legacy Block 6.1, 1261_20 / 601_31); text per the Virtual Cards Master List (2014) and card image. */
public class Card_601_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62");
                    put("solo", "204_11");
                    put("stew", "1_72");
                }},
                new HashMap<>() {{
                    put("gesture", "601_31");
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
    public void AUselessGestureStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gesture").getBlueprint();
        
        assertEquals("A Useless Gesture", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.GRABBER);
            add(Icon.REFLECTIONS_III);
            add(Icon.LEGACY_BLOCK_D);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AUselessGestureVTextIsTheMasterListText() {
        var card = GetScenario().GetDSCard("gesture").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertEquals("Plays on table. In order to play an Interrupt from Lost Pile, opponent must first stack it here (if possible) and use +1 Force for each card here, even if Interrupt is normally free.", card.getGameText());
    }

    @Test
    public void AUselessGestureVDoesNotCancelRevolution() {
        var scn = GetScenario();
        var revolution = scn.GetLSCard("revolution");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("gesture"));
        scn.MoveCardsToLSHand(revolution);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(revolution);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, revolution));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.IsAttachedTo(site, revolution));
    }

    private int PlayBeruStewFromLostPile(VirtualTableScenario scn, boolean gesture, boolean cardStacked) {
        var solo = scn.GetLSCard("solo");
        var stew = scn.GetLSCard("stew");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), solo);
        scn.MoveCardsToTopOfLSLostPile(stew);
        if (gesture)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("gesture"));
        if (cardStacked)
            scn.StackCardsOn(scn.GetDSCard("gesture"), scn.GetLSFiller(1));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        int used = scn.GetLSUsedPileCount();
        scn.LSUseCardAction(solo, "Play an Interrupt from Lost Pile");
        scn.LSChooseCard(stew);
        scn.PassAllResponses();
        return scn.GetLSUsedPileCount() - used;
    }

    @Test
    public void AUselessGestureVStacksAnInterruptPlayedFromLostPileAndChargesForEachCardHere() {
        //test1: without this Defensive Shield the Interrupt costs nothing and is placed out of play by Solo
        //test2: with it, the Interrupt is stacked here and costs 1 (itself)
        //test3: with a card here already it costs 2
        var scn = GetScenario();
        assertEquals(0, PlayBeruStewFromLostPile(scn, false, false)); //test1
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("stew")); //test1

        scn = GetScenario();
        assertEquals(1, PlayBeruStewFromLostPile(scn, true, false)); //test2
        assertTrue(scn.IsStackedOn(scn.GetDSCard("gesture"), scn.GetLSCard("stew"))); //test2

        scn = GetScenario();
        assertEquals(2, PlayBeruStewFromLostPile(scn, true, true)); //test3
        assertTrue(scn.IsStackedOn(scn.GetDSCard("gesture"), scn.GetLSCard("stew"))); //test3
    }
}
