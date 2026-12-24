package com.gempukku.swccgo.cards.set1108.dark;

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
import com.gempukku.swccgo.logic.modifiers.querying.Deploy;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_040B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("generators", "3_61");
                    put("trench", "3_63");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("jquille", "1108_40");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("barrier", "1_249");
                }},
                10,
                10,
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
    public void JQuilleStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jquille").getBlueprint();

        assertEquals("J'Quille", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Snow Trench covered by the Hoth Energy Shield, J'Quille in hand, Dark Side's deploy phase. */
    private VirtualTableScenario Shielded() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveCardsToDSHand(scn.GetDSCard("jquille"), scn.GetDSCard("trooper"));
        scn.EnsureDSForcePile(8);
        assertTrue(ShieldCovers(scn));
        return scn;
    }

    private boolean ShieldCovers(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().isLocationUnderHothEnergyShield(scn.gameState(), scn.GetLSCard("trench"));
    }

    @Test
    public void JQuilleDeploysToAShieldedSiteAndSuspendsTheShieldThereThisTurn() {
        var scn = Shielded();
        var trench = scn.GetLSCard("trench");
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("trooper"));
        assertFalse(scn.DSHasCardChoiceAvailable(trench));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSPass();

        scn.DSDeployCard(scn.GetDSCard("jquille"));
        scn.DSChooseCard(trench);
        scn.PassAllResponses();
        assertAtLocation(trench, scn.GetDSCard("jquille"));
        assertFalse(ShieldCovers(scn));
        scn.SkipToLSTurn();
        assertTrue(ShieldCovers(scn));
    }

    private void Deploy(VirtualTableScenario scn) {
        scn.DSDeployCard(scn.GetDSCard("jquille"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
    }

    @Test
    public void JQuilleMakesOpponentLoseOneForceForEachLightSideCharacterPresentOncePerGame() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("jquille"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int lost = scn.GetLSLostPileCount();
        Deploy(scn);
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());

        scn.MoveCardsToDSHand(scn.GetDSCard("jquille"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        Deploy(scn);
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertAtLocation(site, scn.GetDSCard("jquille"));
    }

    @Test
    public void JQuilleWithNoLightSideCharacterPresentKeepsTheForceLossForLater() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("jquille"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        Deploy(scn);
        assertFalse(scn.AwaitingLSForceLossPayment());

        scn.MoveCardsToDSHand(scn.GetDSCard("jquille"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        Deploy(scn);
        assertTrue(scn.AwaitingLSForceLossPayment());
    }
}
