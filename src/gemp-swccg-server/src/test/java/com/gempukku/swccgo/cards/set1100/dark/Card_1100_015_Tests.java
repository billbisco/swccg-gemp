package com.gempukku.swccgo.cards.set1100.dark;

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

public class Card_1100_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("reinforcements", "1_106");
                    put("sense", "1_109");
                    put("opalter", "1_071");
                    put("clash", "5_38");
                    put("opgrabber", "2_33");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("starting", "13_69");
                    put("grabber", "2_127");
                    put("reinforcements", "1_251");
                    put("effect", "1_227");
                    put("vader", "1_168");
                    put("sense", "1_267");
                    put("shield", "1100_15");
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
    public void OppressiveEnforcementStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Oppressive Enforcement", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void OppressiveEnforcementPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void OppressiveEnforcementPlaysOnTableFromUnderAStartingEffectForFree() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var starting = scn.GetDSCard("starting");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(starting);
        scn.StackCardsOn(starting, shield);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DrainDSForcePileTo(0);
        scn.DSUseCardAction(starting, "Defensive Shield");
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** Opponent plays an Interrupt that you could answer with your grabber, an Immediate Effect that costs 1 Force. */
    private void opponentPlaysAnInterruptYouCanGrab(VirtualTableScenario scn, boolean withShield, int yourForce) {
        var reinforcements = scn.GetLSCard("reinforcements");

        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("grabber"), scn.GetDSCard("sense"));
        scn.MoveCardsToLSHand(reinforcements);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.EnsureDSForcePile(yourForce);
        scn.DrainDSForcePileTo(yourForce);
        scn.LSPlayCard(reinforcements);
        scn.PassForceUseResponses();
    }

    @Test
    public void OppressiveEnforcementLetsYourImmediateEffectPlayForFreeWithoutForce() {
        var scn = GetScenario();
        var grabber = scn.GetDSCard("grabber");
        opponentPlaysAnInterruptYouCanGrab(scn, true, 0);
        scn.DSPlayCard(grabber);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, grabber);
        assertTrue(scn.IsStackedOn(grabber, scn.GetLSCard("reinforcements")));
    }

    @Test
    public void OppressiveEnforcementImmediateEffectNeedsForceWithoutTheShield() {
        var scn = GetScenario();
        opponentPlaysAnInterruptYouCanGrab(scn, false, 0);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("grabber")));
    }

    @Test
    public void OppressiveEnforcementYouMayStillPayForYourImmediateEffect() {
        var scn = GetScenario();
        var grabber = scn.GetDSCard("grabber");
        opponentPlaysAnInterruptYouCanGrab(scn, true, 1);
        assertTrue(scn.DSCardPlayAvailable(grabber, "for free"));
        scn.DSPlayCard(grabber, "for 1 Force");
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, grabber);
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void OppressiveEnforcementDoesNotMakeOpponentsImmediateEffectFree() {
        var scn = GetScenario();
        var reinforcements = scn.GetDSCard("reinforcements");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("opgrabber"));
        scn.MoveCardsToDSHand(reinforcements);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.DSPlayCard(reinforcements);
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("opgrabber"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }

    /** You play an Interrupt; opponent, who has a character of ability 6, cancels it with Sense and a destiny of 1. */
    private void opponentCancelsYourInterruptWith(VirtualTableScenario scn, boolean withShield, String cancelKey) {
        var reinforcements = scn.GetDSCard("reinforcements");
        var cancel = scn.GetLSCard(cancelKey);
        var character = scn.GetLSCard("luke");

        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), character);
        scn.MoveCardsToLSHand(cancel);
        scn.MoveCardsToDSHand(reinforcements);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DSPlayCard(reinforcements);
        scn.PassForceUseResponses();
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(cancel);
        if (cancelKey.equals("sense")) {
            scn.LSChooseCard(character);
        }
        scn.PassAllResponses();
    }

    @Test
    public void OppressiveEnforcementPlacesYourInterruptCanceledBySenseInUsedPile() {
        var scn = GetScenario();
        opponentCancelsYourInterruptWith(scn, true, "sense");
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("reinforcements"));
    }

    @Test
    public void OppressiveEnforcementYourInterruptCanceledBySenseIsLostWithoutTheShield() {
        var scn = GetScenario();
        opponentCancelsYourInterruptWith(scn, false, "sense");
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("reinforcements"));
    }

    /** Your Effect on table is canceled by opponent on opponent's turn. */
    private void opponentCancelsYourEffectWith(VirtualTableScenario scn, String cancelKey) {
        var effect = scn.GetDSCard("effect");
        var cancel = scn.GetLSCard(cancelKey);
        var character = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), effect);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), character);
        scn.MoveCardsToLSHand(cancel);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(cancel, cancelKey.equals("clash") ? "Cancel Presence" : "");
        scn.LSChooseCard(effect);
        if (cancelKey.equals("opalter")) {
            scn.LSChooseCard(character);
        }
        scn.PassAllResponses();
    }

    @Test
    public void OppressiveEnforcementPlacesYourEffectCanceledByAlterInUsedPile() {
        var scn = GetScenario();
        opponentCancelsYourEffectWith(scn, "opalter");
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("effect"));
    }

    @Test
    public void OppressiveEnforcementYourEffectCanceledByAnotherCardIsStillLost() {
        var scn = GetScenario();
        opponentCancelsYourEffectWith(scn, "clash");
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("effect"));
    }

    @Test
    public void OppressiveEnforcementOpponentsInterruptCanceledByYourSenseIsStillLost() {
        var scn = GetScenario();
        var sense = scn.GetDSCard("sense");
        opponentPlaysAnInterruptYouCanGrab(scn, true, 0);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(sense);
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("reinforcements"));
    }
}
