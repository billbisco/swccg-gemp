package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("skate", "1115_7");
                    put("mirax", "10_12");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("devastator", "1_301");
                    put("turbolaser", "1_323");
                    put("lateral", "1_222");
                    put("system", "1_281");
                }},
                30, 30,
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
    public void BoosterInPulsarSkateVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("skate").getBlueprint();
        assertEquals("Booster In Pulsar Skate", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(2, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, bp.getCardSubtype());
        assertEquals(4, bp.getPower(), scn.epsilon);
        assertEquals(4, bp.getManeuver(), scn.epsilon);
        assertEquals(5, bp.getHyperspeed(), scn.epsilon);
        assertEquals(4, bp.getDeployCost(), scn.epsilon);
        assertEquals(4, bp.getForfeit(), scn.epsilon);
        assertEquals(1, bp.getPilotCapacity());
        assertEquals(6, bp.getPassengerCapacity());
        scn.BlueprintModelTypeCheck(bp, new ArrayList<>() {{
                    add(ModelType.BAUDO_CLASS_STAR_YACHT);
                }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private static final String DEPLOY_MIRAX = "Deploy Mirax from Reserve Deck";

    private VirtualTableScenario skateAtTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("skate"));
        return scn;
    }

    @Test
    public void BoosterInPulsarSkateVPermanentPilotIsBoosterWithAbilityThree() {
        var scn = skateAtTatooine();
        assertEquals(3, scn.GetLSAbilityAtLocation(scn.GetLSCard("tatooine")));
        assertTrue(Filters.hasPermanentPilot.accepts(scn.game(), scn.GetLSCard("skate")));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("skate")), scn.epsilon);
    }

    @Test
    public void BoosterInPulsarSkateVMayNotBeTargetedByWeapons() {
        var scn = skateAtTatooine();
        var tatooine = scn.GetLSCard("tatooine");
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"), scn.GetDSCard("devastator"));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("turbolaser"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tatooine);
        scn.PassAllResponses();
        scn.DSUseCardAction(scn.GetDSCard("turbolaser"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("skate")));
    }

    @Test
    public void BoosterInPulsarSkateVMayNotBeTargetedByUtinniEffects() {
        var scn = skateAtTatooine();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lateral"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("lateral")));

        // Lateral Damage may be played once another starship can be targeted
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("lateral")));
    }

    @Test
    public void BoosterInPulsarSkateVDeploysMiraxHereFromReserveDeckOncePerGame() {
        var scn = skateAtTatooine();
        var skate = scn.GetLSCard("skate");
        var mirax = scn.GetLSCard("mirax");
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(skate, DEPLOY_MIRAX);
        scn.LSChooseCard(mirax);
        scn.LSExpectDecision("capacity");
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(skate, mirax));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.MoveCardsToTopOfLSReserveDeck(mirax);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(skate, DEPLOY_MIRAX));
    }
}
