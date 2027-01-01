package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("scum", "5_51");
                }},
                new HashMap<>() {{
                    put("ssa", "14_91");
                    put("droid", "14_80");
                    put("hallway", "12_174");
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
    public void SSA719StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ssa").getBlueprint();

        assertEquals("SSA-719", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PRESENCE);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SECURITY_BATTLE_DROID);
        }});
    }

    private void VerifyReserveDeck(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... droids) {
        var scum = scn.GetLSCard("scum");
        var hallway = scn.GetDSCard("hallway");
        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(site, droids);
        scn.MoveCardsToLSHand(scum);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayUsedInterrupt(scum);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.LSPass();
    }

    @Test
    public void SSA719PowerIsPlusThreeWithAnotherBattleDroid() {
        var scn = GetScenario();
        var ssa = scn.GetDSCard("ssa");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ssa);
        assertEquals(2, scn.GetPower(ssa));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid);
        assertEquals(5, scn.GetPower(ssa));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), droid);
        assertEquals(2, scn.GetPower(ssa));
    }

    @Test
    public void SSA719LosesTwoForceToPlaceCardFromJustVerifiedReserveDeckOutOfPlay() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var ssa = scn.GetDSCard("ssa");
        var droid = scn.GetDSCard("droid");
        var hallway = scn.GetDSCard("hallway");

        VerifyReserveDeck(scn, hallway, ssa, droid);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(ssa, "out of play");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, luke);
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }

    @Test
    public void SSA719CannotSearchReserveDeckWithoutAnotherBattleDroid() {
        var scn = GetScenario();
        var ssa = scn.GetDSCard("ssa");
        var hallway = scn.GetDSCard("hallway");

        VerifyReserveDeck(scn, hallway, ssa);
        scn.DSExpectDecision("VERIFY_CARD_PILE");
        assertFalse(scn.DSActionAvailable("out of play"));
    }

    @Test
    public void SSA719CannotSearchReserveDeckAwayFromNaboo() {
        var scn = GetScenario();
        var ssa = scn.GetDSCard("ssa");
        var droid = scn.GetDSCard("droid");

        VerifyReserveDeck(scn, scn.GetDSStartingLocation(), ssa, droid);
        scn.DSExpectDecision("VERIFY_CARD_PILE");
        assertFalse(scn.DSActionAvailable("out of play"));
    }
}
