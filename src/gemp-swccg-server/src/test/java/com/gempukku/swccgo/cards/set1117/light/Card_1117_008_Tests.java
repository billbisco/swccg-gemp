package com.gempukku.swccgo.cards.set1117.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1117_008_Tests {
    /** The objectives are kept outside the deck so that the game does not start with one. */
    private static final StartingSetup ObjectivesOutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{ put("objective", "1117_10"); put("other", "1250_82"); }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guardian", "1117_8");
                    put("guardian2", "1117_8");
                    put("saber", "1117_5");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                ObjectivesOutsideDeck,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void JediGuardianVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("guardian").getBlueprint();
        assertEquals("Jedi Guardian", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, bp.getUniqueness());
        assertEquals(1, bp.getDestiny(), scn.epsilon);
        assertEquals(5, bp.getPower(), scn.epsilon);
        assertEquals(6, bp.getAbility(), scn.epsilon);
        assertEquals(5, bp.getDeployCost(), scn.epsilon);
        assertEquals(6, bp.getForfeit(), scn.epsilon);
        assertEquals("A Jedi may choose to intervene in the natural course of events, but must accept responsibility for the consequences.", bp.getLore());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private int deployCost(String objective) {
        var scn = GetScenario();
        var guardian = scn.GetLSCard("guardian");
        scn.StartGame();
        if (objective != null) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard(objective));
        }
        scn.MoveCardsToLSHand(guardian);
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(guardian, scn.GetLSStartingLocation());
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void JediGuardianVDeploysForThreeMoreUnlessYourVirtualSet17ObjectiveOnTable() {
        assertEquals(5, deployCost("objective"));
        assertEquals(8, deployCost("other"));
        assertEquals(8, deployCost(null));
    }

    @Test
    public void JediGuardianVIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("guardian"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("guardian")), scn.epsilon);
    }

    /** A Guardian fires the given weapon at Vader with a second Guardian also in the battle. */
    private boolean opponentLosesForce(String weapon, int destiny) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("guardian"), scn.GetLSCard("guardian2"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("guardian"), scn.GetLSCard(weapon));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(destiny > 5, scn.GetDSCard("vader").isHit());
        boolean lost = scn.AwaitingDSForceLossPayment();
        if (lost) {
            int before = scn.GetDSLostPileCount();
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(before + 1, scn.GetDSLostPileCount());
            assertFalse(scn.AwaitingDSForceLossPayment());
        }
        return lost;
    }

    @Test
    public void JediGuardianVMakesOpponentLoseOneForceWhenHittingCharacterWithLightsaber() {
        assertTrue(opponentLosesForce("saber", 7));
    }

    @Test
    public void JediGuardianVCausesNoForceLossWhenLightsaberMisses() {
        assertFalse(opponentLosesForce("saber", 2));
    }

    @Test
    public void JediGuardianVCausesNoForceLossWhenHittingWithBlaster() {
        assertFalse(opponentLosesForce("rifle", 7));
    }
}
