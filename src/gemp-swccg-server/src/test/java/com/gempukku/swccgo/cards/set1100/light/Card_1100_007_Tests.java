package com.gempukku.swccgo.cards.set1100.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1100_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "1100_7");
                    put("starting", "13_5");
                    put("grabber", "2_33");
                    put("reinforcements", "1_106");
                    put("effect", "1_62");
                    put("luke", "1_19");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("reinforcements", "1_251");
                    put("sense", "1_267");
                    put("opalter", "1_234");
                    put("evader", "2_131");
                    put("vader", "1_168");
                    put("opgrabber", "2_127");
                }},
                10, 10,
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
    public void WiseAdviceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Wise Advice", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void WiseAdvicePlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void WiseAdvicePlaysOnTableFromUnderAStartingEffectForFree() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        var starting = scn.GetLSCard("starting");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(starting);
        scn.StackCardsOn(starting, shield);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSUseCardAction(starting, "Defensive Shield");
        scn.LSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** Opponent plays an Interrupt that you could answer with your grabber, an Immediate Effect that costs 1 Force. */
    private void opponentPlaysAnInterruptYouCanGrab(VirtualTableScenario scn, boolean withShield, int yourForce) {
        var reinforcements = scn.GetDSCard("reinforcements");

        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("grabber"), scn.GetLSCard("sense"));
        scn.MoveCardsToDSHand(reinforcements);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.EnsureLSForcePile(yourForce);
        scn.DrainLSForcePileTo(yourForce);
        scn.DSPlayCard(reinforcements);
        scn.PassForceUseResponses();
    }

    @Test
    public void WiseAdviceLetsYourImmediateEffectPlayForFreeWithoutForce() {
        var scn = GetScenario();
        var grabber = scn.GetLSCard("grabber");
        opponentPlaysAnInterruptYouCanGrab(scn, true, 0);
        scn.LSPlayCard(grabber);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, grabber);
        assertTrue(scn.IsStackedOn(grabber, scn.GetDSCard("reinforcements")));
    }

    @Test
    public void WiseAdviceImmediateEffectNeedsForceWithoutTheShield() {
        var scn = GetScenario();
        opponentPlaysAnInterruptYouCanGrab(scn, false, 0);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("grabber")));
    }

    @Test
    public void WiseAdviceYouMayStillPayForYourImmediateEffect() {
        var scn = GetScenario();
        var grabber = scn.GetLSCard("grabber");
        opponentPlaysAnInterruptYouCanGrab(scn, true, 1);
        assertTrue(scn.LSCardPlayAvailable(grabber, "for free"));
        scn.LSPlayCard(grabber, "for 1 Force");
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, grabber);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void WiseAdviceDoesNotMakeOpponentsImmediateEffectFree() {
        var scn = GetScenario();
        var reinforcements = scn.GetLSCard("reinforcements");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("opgrabber"));
        scn.MoveCardsToLSHand(reinforcements);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(1);
        scn.LSPlayCard(reinforcements);
        scn.PassForceUseResponses();
        scn.DSPlayCard(scn.GetDSCard("opgrabber"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
    }

    /** You play an Interrupt; opponent, who has a character of ability 6, cancels it with Sense and a destiny of 1. */
    private void opponentCancelsYourInterruptWith(VirtualTableScenario scn, boolean withShield, String cancelKey) {
        var reinforcements = scn.GetLSCard("reinforcements");
        var cancel = scn.GetDSCard(cancelKey);
        var character = scn.GetDSCard("vader");

        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), character);
        scn.MoveCardsToDSHand(cancel);
        scn.MoveCardsToLSHand(reinforcements);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.LSPlayCard(reinforcements);
        scn.PassForceUseResponses();
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(cancel);
        if (cancelKey.equals("sense")) {
            scn.DSChooseCard(character);
        }
        scn.PassAllResponses();
    }

    @Test
    public void WiseAdvicePlacesYourInterruptCanceledBySenseInUsedPile() {
        var scn = GetScenario();
        opponentCancelsYourInterruptWith(scn, true, "sense");
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("reinforcements"));
    }

    @Test
    public void WiseAdviceYourInterruptCanceledBySenseIsLostWithoutTheShield() {
        var scn = GetScenario();
        opponentCancelsYourInterruptWith(scn, false, "sense");
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("reinforcements"));
    }

    /** Your Effect on table is canceled by opponent on opponent's turn. */
    private void opponentCancelsYourEffectWith(VirtualTableScenario scn, String cancelKey) {
        var effect = scn.GetLSCard("effect");
        var cancel = scn.GetDSCard(cancelKey);
        var character = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.AttachCardsTo(scn.GetLSStartingLocation(), effect);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), character);
        scn.MoveCardsToDSHand(cancel);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(cancel);
        if (cancelKey.equals("opalter")) {
            scn.DSChooseCard(effect);
            scn.DSChooseCard(character);
        }
        scn.PassAllResponses();
    }

    @Test
    public void WiseAdvicePlacesYourEffectCanceledByAlterInUsedPile() {
        var scn = GetScenario();
        opponentCancelsYourEffectWith(scn, "opalter");
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("effect"));
    }

    @Test
    public void WiseAdviceYourEffectCanceledByAnotherCardIsStillLost() {
        var scn = GetScenario();
        opponentCancelsYourEffectWith(scn, "evader");
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("effect"));
    }

    @Test
    public void WiseAdviceOpponentsInterruptCanceledByYourSenseIsStillLost() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        opponentPlaysAnInterruptYouCanGrab(scn, true, 0);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(sense);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("reinforcements"));
    }
}
