package com.gempukku.swccgo.cards.set8.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yutani", "8_1");
                    put("cannon", "3_77");
                    put("generator", "4_13");
                    put("luke", "1_19");
                    put("farm", "1_132");
                    put("blaster", "1_153");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void CaptainYutaniStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yutani").getBlueprint();

        assertEquals("Captain Yutani", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.CAPTAIN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }


    /** Light Side's given phase with Captain Yutani at Marketplace and the given Force available. */
    private void SetupYutani(VirtualTableScenario scn, Phase phase, PhysicalCardImpl... alsoThere) {
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("yutani"));
        scn.MoveCardsToLocation(marketplace, alsoThere);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(phase);
    }

    @Test
    public void CaptainYutaniDeploysArtilleryWeaponToSameSiteFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var yutani = scn.GetLSCard("yutani");
        var cannon = scn.GetLSCard("cannon");
        SetupYutani(scn, Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("generator"), cannon);
        int forcePile = scn.GetLSForcePileCount();

        scn.LSUseCardAction(yutani, "Deploy card from Reserve Deck");
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(cannon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), cannon));
        assertEquals(forcePile - 3, scn.GetLSForcePileCount());
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(yutani, "Deploy card from Reserve Deck"));
    }

    @Test
    public void CaptainYutaniDeploysPortableFusionGeneratorOnWarriorAtSameSite() {
        var scn = GetScenario();
        var yutani = scn.GetLSCard("yutani");
        var generator = scn.GetLSCard("generator");
        SetupYutani(scn, Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfOwnReserveDeck(generator);
        scn.LSUseCardAction(yutani, "Deploy card from Reserve Deck");
        scn.LSChooseCard(generator);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(yutani, generator));
    }

    @Test
    public void CaptainYutaniMovesMediumRepeatingBlasterCannonByHimselfAtNoExtraCost() {
        var scn = GetScenario();
        var yutani = scn.GetLSCard("yutani");
        var cannon = scn.GetLSCard("cannon");
        SetupYutani(scn, Phase.MOVE, cannon);
        int forcePile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(cannon, "Move");
        scn.LSChooseCard(scn.GetLSCard("farm"));
        scn.LSChooseCard(yutani);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("farm"), yutani);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("farm"), cannon));
        // his own landspeed still costs 1 Force; the cannon adds nothing
        assertEquals(forcePile - 1, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void CaptainYutaniIsNeededToMoveTheCannonWithOneWarrior() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("luke"), cannon);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSCardActionAvailable(cannon));
    }
}
