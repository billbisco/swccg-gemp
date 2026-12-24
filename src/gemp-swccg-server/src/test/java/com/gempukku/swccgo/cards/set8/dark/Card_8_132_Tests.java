package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Security Precautions */
public class Card_8_132_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("corvette", "1_140"); // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("securityPrecautions", "8_132");
                    put("hoth2", "3_143"); // Hoth
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
                    put("tatooine", "1_289"); // Tatooine
                    put("alderaan", "1_281"); // Alderaan
                    put("probe", "1_194"); // Stormtrooper
                    put("probe2", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() { public HashMap<String, String> Cards() { return new HashMap<>() {{ put("hiddenbase", "7_136"); put("hoth", "3_55"); put("kessel", "1_126"); }}; } public void Setup(VirtualTableScenario scn) { } },
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SecurityPrecautionsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("securityPrecautions").getBlueprint();
        
        assertEquals("Security Precautions", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private float GetForceGeneration(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), player);
    }

    @Test
    public void SecurityPrecautionsDeploysOnAnyLocationAndAddsOneToYourForceGenerationHere() {
        var scn = GetScenario();
        var securityPrecautions = scn.GetDSCard("securityPrecautions");
        var tatooine = scn.GetDSCard("tatooine");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSHand(securityPrecautions);
        scn.SkipToPhase(Phase.DEPLOY);
        float dark = GetForceGeneration(scn, scn.DS);
        float light = GetForceGeneration(scn, scn.LS);
        scn.DSDeployCard(securityPrecautions);
        assertTrue(scn.DSHasCardChoicesAvailable(tatooine, dstart));
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tatooine, securityPrecautions));
        assertEquals(dark + 1, GetForceGeneration(scn, scn.DS), scn.epsilon);
        assertEquals(light, GetForceGeneration(scn, scn.LS), scn.epsilon);
    }

    /** The 'Hidden Base' is at Hoth; Dark Side may 'probe' with a card from hand. */
    private void SetUpHiddenBase(VirtualTableScenario scn) {
        var hiddenbase = scn.GetLSCard("hiddenbase");
        var hoth = scn.GetLSCard("hoth");
        var probe = scn.GetDSCard("probe");
        scn.MoveCardsToLSSideOfTable(hiddenbase);
        hiddenbase.setObjectiveDeploymentComplete(true);
        scn.StackCardsFaceDownOn(hiddenbase, hoth);
        scn.MoveCardsToDSHand(probe);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(hiddenbase, new com.gempukku.swccgo.logic.effects.FlipCardEffect(null, hiddenbase));
        assertTrue(hiddenbase.isFlipped());
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void SecurityPrecautionsOpponentLosesFifteenMinusNumberOfSystemsForceWhenYouProbeTheHiddenBase() {
        var scn = GetScenario();
        var hiddenbase = scn.GetLSCard("hiddenbase");
        var securityPrecautions = scn.GetDSCard("securityPrecautions");
        var hoth2 = scn.GetDSCard("hoth2");
        var tie = scn.GetDSCard("tie");
        var tatooine = scn.GetDSCard("tatooine");
        var alderaan = scn.GetDSCard("alderaan");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(alderaan);
        scn.MoveLocationToTable(hoth2);
        scn.MoveCardsToLocation(hoth2, tie);
        scn.AttachCardsTo(tatooine, securityPrecautions);
        SetUpHiddenBase(scn);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(hiddenbase, "'Probe'");
        scn.DSChooseCard(hoth2);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 15 - 3, scn.GetLSLostPileCount());
    }

    @Test
    public void SecurityPrecautionsTakesNoBattleDamageWhereYouHaveAProbeCard() {
        var scn = GetScenario();
        assertFalse(TakesBattleDamageAfterProbing(true));
        assertTrue(TakesBattleDamageAfterProbing(false));
    }

    /** A TIE loses a battle at Alderaan after Dark Side 'probes' there or not; returns whether there is battle damage to pay. */
    private boolean TakesBattleDamageAfterProbing(boolean probed) {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var hiddenbase = scn.GetLSCard("hiddenbase");
        var securityPrecautions = scn.GetDSCard("securityPrecautions");
        var tie = scn.GetDSCard("tie");
        var alderaan = scn.GetDSCard("alderaan");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, securityPrecautions);
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(alderaan, tie, corvette);
        SetUpHiddenBase(scn);
        if (probed) {
            scn.DSUseCardAction(hiddenbase, "'Probe'");
            scn.DSChooseCard(alderaan);
            scn.PassAllResponses();
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(alderaan);
        scn.SkipToDamageSegment(false);
        return scn.AwaitingDSBattleDamagePayment();
    }
}
