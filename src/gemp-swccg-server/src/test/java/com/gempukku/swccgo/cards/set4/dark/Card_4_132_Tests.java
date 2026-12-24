package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Sudden Impact */
public class Card_4_132_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("siesta", "1_51"); // Jawa Siesta
                    put("forever", "11_20"); // Keeping The Empire Out Forever
                    put("plastoid", "1_59"); // Plastoid Armor
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("suddenImpact", "4_132");
                    put("pack", "1_219"); // Jawa Pack
                    put("field", "4_155"); // Asteroid Field
                    put("tie", "1_304"); // TIE Fighter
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
    public void SuddenImpactStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("suddenImpact").getBlueprint();
        
        assertEquals("Sudden Impact", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SuddenImpactDeploysOnAnyEffectOrUtinniEffectExceptThoseImmuneToAlter() {
        var scn = GetScenario();
        //test1: opponent's Effect, your Effect, a Utinni Effect
        //test2: not an Effect immune to Alter, not another card
        var siesta = scn.GetLSCard("siesta");
        var forever = scn.GetLSCard("forever");
        var plastoid = scn.GetLSCard("plastoid");
        var luke = scn.GetLSCard("luke");
        var suddenImpact = scn.GetDSCard("suddenImpact");
        var pack = scn.GetDSCard("pack");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(siesta, forever);
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLocation(dstart, luke);
        scn.AttachCardsTo(dstart, plastoid);
        scn.MoveCardsToDSHand(suddenImpact);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(suddenImpact);
        assertTrue(scn.DSHasCardChoicesAvailable(siesta, pack, plastoid)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(forever, luke)); //test2
        scn.DSChooseCard(siesta);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(siesta, suddenImpact));
    }

    /** Sudden Impact is on opponent's Jawa Siesta; Dark Side has a TIE at the asteroid sector if asked. */
    private void Setup(VirtualTableScenario scn, boolean occupies) {
        var siesta = scn.GetLSCard("siesta");
        var suddenImpact = scn.GetDSCard("suddenImpact");
        var field = scn.GetDSCard("field");
        var tie = scn.GetDSCard("tie");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveCardsToLSSideOfTable(siesta);
        scn.AttachCardsTo(siesta, suddenImpact);
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(occupies ? field : tatooine, tie);
    }

    @Test
    public void SuddenImpactOwnerMayLoseOneForceDuringOwnersDrawPhase() {
        var scn = GetScenario();
        //test1: Light Side, the owner of the Effect, chooses
        //test2: once per draw phase
        var siesta = scn.GetLSCard("siesta");
        var suddenImpact = scn.GetDSCard("suddenImpact");
        scn.StartGame();
        Setup(scn, true);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(suddenImpact);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose effect"); //test1
        scn.LSChoose("Lose 1 Force");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertTrue(scn.IsAttachedTo(siesta, suddenImpact));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(suddenImpact)); //test2
    }

    @Test
    public void SuddenImpactOwnerMayCancelTheEffectInstead() {
        var scn = GetScenario();
        var siesta = scn.GetLSCard("siesta");
        var suddenImpact = scn.GetDSCard("suddenImpact");
        scn.StartGame();
        Setup(scn, true);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(suddenImpact);
        scn.PassAllResponses();
        scn.LSChoose("Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, siesta, suddenImpact);
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void SuddenImpactIsEnforcedAtEndOfOwnersDrawPhase() {
        var scn = GetScenario();
        scn.StartGame();
        Setup(scn, true);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.PassDrawActions();
        scn.LSExpectDecision("Choose effect");
    }

    @Test
    public void SuddenImpactDoesNothingWithoutOccupyingAnAsteroidSector() {
        var scn = GetScenario();
        var suddenImpact = scn.GetDSCard("suddenImpact");
        scn.StartGame();
        Setup(scn, false);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(suddenImpact));
        scn.DSPass();
        assertFalse(scn.LSDecisionAvailable("Choose effect"));
    }

    @Test
    public void SuddenImpactDoesNothingDuringYourOwnDrawPhaseForOpponentsEffect() {
        var scn = GetScenario();
        var suddenImpact = scn.GetDSCard("suddenImpact");
        scn.StartGame();
        Setup(scn, true);
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(scn.DSCardActionAvailable(suddenImpact));
    }
}
