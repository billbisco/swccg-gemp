package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

public class Card_210_035_Tests {
    private static final StartingSetup DSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("starting-location", "1_282");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCard(scn.GetDSCard("starting-location"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("barrier", "1_105");
                    put("wait", "3_44");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>()
                {{
                    put("silencer", "210_35");
                    put("kylo", "209_37");
                    put("oldkylo", "204_43");
                    put("pilot", "1_180");
                    put("tie", "1_304");
                    put("sector", "1_282");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                DSStart,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KyloRensTIESilencerStatsAndKeywordsAreCorrect() {
        /**
         * Title: Kylo Ren's TIE Silencer
         * Side: Dark
         * Type: Starship
         * Subtype: Starfighter
         * Uniqueness: Unique
         * Destiny: 2
         * Deploy: 2
         * Power: 3
         * Maneuver: 4
         * Hyperspeed: 3
         * Forfeit: 4
         * Icons: Nav Computer First Order Episode VII
         * Lore: Blank.
         * Game Text: May add 1 pilot. Kylo deploys -2 aboard. May reveal from hand to ▲ Kylo and deploy both
         *              simultaneously. While Kylo piloting, Kylo and this TIE are immune to It Can Wait, Rebel
         *              Barrier, and attrition < 5.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("silencer").getBlueprint();

        assertEquals("Kylo Ren's TIE Silencer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.STARSHIP, card.getCardCategory());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void KyloRensTIESilencerAddsOnePilot() {
        var scn = GetScenario();

        var silencer = scn.GetDSCard("silencer");
        var pilot = scn.GetDSCard("pilot");
        var dantooine = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(dantooine, silencer);
        scn.MoveCardsToDSHand(pilot);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(silencer);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(silencer, pilot));
        //not immune with another pilot
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), silencer), scn.epsilon);
    }

    @Test
    public void KyloRensTIESilencerMakesKyloDeployAboardForTwoLess() {
        var scn = GetScenario();

        var silencer = scn.GetDSCard("silencer");
        var kylo = scn.GetDSCard("kylo");
        var dantooine = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(dantooine, silencer);
        scn.MoveCardsToDSHand(kylo);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(kylo);
        scn.DSChooseCard(silencer);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(silencer, kylo));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void KyloRensTIESilencerDeploysSimultaneouslyWithKyloFromReserveDeck() {
        var scn = GetScenario();

        var silencer = scn.GetDSCard("silencer");
        var kylo = scn.GetDSCard("kylo");
        var pilot = scn.GetDSCard("pilot");
        var dantooine = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(silencer);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(kylo, pilot);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(silencer, "Reveal");
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(kylo);
        scn.PassAllResponses();
        assertAtLocation(dantooine, silencer);
        assertTrue(scn.IsAboardAsPilot(silencer, kylo));
        assertEquals(force - 5, scn.GetDSForcePileCount());
    }

    @Test
    public void KyloRensTIESilencerIsImmuneWithKyloToAttritionLessThanFiveWhileHePilots() {
        var scn = GetScenario();

        var silencer = scn.GetDSCard("silencer");
        var kylo = scn.GetDSCard("kylo");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(dantooine, silencer);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), silencer), scn.epsilon);
        scn.BoardAsPilot(silencer, kylo);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), silencer), scn.epsilon);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), kylo), scn.epsilon);
    }

    @Test
    public void KyloRensTIESilencerIsImmuneWithKyloToRebelBarrierAndItCanWait() {
        var scn = GetScenario();

        var barrier = scn.GetLSCard("barrier");
        var wait = scn.GetLSCard("wait");
        var silencer = scn.GetDSCard("silencer");
        var kylo = scn.GetDSCard("kylo");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(barrier, wait);
        scn.MoveCardsToDSHand(silencer, tie);
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(kylo);
        scn.DSUseCardAction(silencer, "Reveal");
        scn.DSChooseCard(kylo);
        scn.PassForceUseResponses();
        PassAllResponsesNeverOffering(scn, barrier);
        assertAtLocation(dantooine, silencer);
        assertInHand(wait);
        //test2: another TIE is not immune
        scn.LSPass();
        scn.DSDeployCard(tie);
        scn.DSChooseCard(dantooine);
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        assertTrue(scn.LSCardPlayAvailable(barrier));
    }

    /** Passes every optional response and checks that none of them offered the given card. */
    private void PassAllResponsesNeverOffering(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            var offered = scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId");
            assertFalse(offered != null && offered.contains(String.valueOf(card.getCardId())));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
