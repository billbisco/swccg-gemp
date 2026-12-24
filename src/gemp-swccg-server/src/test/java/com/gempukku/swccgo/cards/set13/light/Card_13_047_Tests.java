package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("advice", "13_47");
                    put("push", "2_41");
                    put("shocking", "5_68");
                    put("nightfall", "1_56");
                    put("corridor", "5_84");
                }},
                new HashMap<>() {{
                    put("ornament", "6_151");
                    put("sense", "1_267");
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void WiseAdviceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("advice").getBlueprint();

        assertEquals("Wise Advice", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side plays an Interrupt while Light Side holds an Immediate Effect that costs 3 Force and has no Force. */
    private void PlayInterrupt(VirtualTableScenario scn) {
        var push = scn.GetLSCard("push");
        var ornament = scn.GetDSCard("ornament");
        scn.MoveCardsToDSHand(ornament);
        scn.MoveCardsToLSHand(push);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.DSPlayCard(ornament);
    }

    @Test
    public void WiseAdviceYourImmediateEffectsPlayForFree() {
        var scn = GetScenario();
        var advice = scn.GetLSCard("advice");
        var push = scn.GetLSCard("push");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(advice);
        PlayInterrupt(scn);
        assertTrue(scn.LSCardPlayAvailable(push));
    }

    @Test
    public void WiseAdviceYourImmediateEffectsCostForceWithoutIt() {
        var scn = GetScenario();
        var push = scn.GetLSCard("push");

        scn.StartGame();
        PlayInterrupt(scn);
        assertFalse(scn.LSCardPlayAvailable(push));
    }

    /** Light Side's Shocking Information is canceled with Sense. */
    private void CancelInterruptWithSense(VirtualTableScenario scn) {
        var shocking = scn.GetLSCard("shocking");
        var corridor = scn.GetLSCard("corridor");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLSHand(shocking);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(shocking);
        scn.LSChooseCard(corridor);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(sense);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
    }

    @Test
    public void WiseAdviceYourInterruptCanceledWithSenseIsPlacedInUsedPile() {
        var scn = GetScenario();
        var advice = scn.GetLSCard("advice");
        var shocking = scn.GetLSCard("shocking");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(advice);
        CancelInterruptWithSense(scn);
        assertInZone(Zone.USED_PILE, shocking);
    }

    @Test
    public void WiseAdviceYourInterruptCanceledWithSenseIsLostWithoutIt() {
        var scn = GetScenario();
        var shocking = scn.GetLSCard("shocking");

        scn.StartGame();
        CancelInterruptWithSense(scn);
        assertInZone(Zone.LOST_PILE, shocking);
    }

    @Test
    public void WiseAdviceYourEffectCanceledWithAlterIsPlacedInUsedPile() {
        var scn = GetScenario();
        var advice = scn.GetLSCard("advice");
        var nightfall = scn.GetLSCard("nightfall");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(advice);
        scn.AttachCardsTo(dsLocation, nightfall);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(nightfall);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, nightfall);
    }
}
