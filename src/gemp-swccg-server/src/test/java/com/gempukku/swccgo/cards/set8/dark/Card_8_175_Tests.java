package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_8_175_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("scout4", "8_175");
                    put("scout", "8_171");
                    put("cannon", "8_178");
                    put("eisley", "1_295");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void TempestScout4StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scout4").getBlueprint();

        assertEquals("Tempest Scout 4", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.VEHICLE);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void TempestScout4PermanentPilotProvidesAbilityOfOneAndOneSlotIsLeft() {
        var scn = GetScenario();
        var scout4 = scn.GetDSCard("scout4");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scout4);
        assertEquals(1, scn.GetDSAbilityAtLocation(dsSite));
        assertEquals(1, scn.GetPassengerCapacity(scout4));
    }

    @Test
    public void TempestScout4DualCannonDeploysFreeAboard() {
        var scn = GetScenario();
        var scout4 = scn.GetDSCard("scout4");
        var scout = scn.GetDSCard("scout");
        var cannon = scn.GetDSCard("cannon");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scout4, scout);
        scn.MoveCardsToDSHand(cannon);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cannon);
        scn.DSChooseCard(scout4);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scout4, cannon));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void TempestScout4DualCannonDeploysAtNormalCostOnOtherWalkers() {
        var scn = GetScenario();
        var scout4 = scn.GetDSCard("scout4");
        var scout = scn.GetDSCard("scout");
        var cannon = scn.GetDSCard("cannon");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scout4, scout);
        scn.MoveCardsToDSHand(cannon);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cannon);
        scn.DSChooseCard(scout);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario BattleAtSiteAdjacentTo(String walker) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSStartingLocation(), scn.GetDSCard("eisley")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(walker));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard(walker), scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("eisley"));
        return scn;
    }

    @Test
    public void TempestScout4DualCannonMayTargetAtAdjacentSite() {
        var scn = BattleAtSiteAdjacentTo("scout4");
        var rebel = scn.GetLSCard("rebel");
        var cannon = scn.GetDSCard("cannon");
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(cannon);
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertTrue(rebel.isHit());
    }

    @Test
    public void TempestScout4DualCannonOfAnotherWalkerMayNotTargetAtAdjacentSite() {
        var scn = BattleAtSiteAdjacentTo("scout");
        var cannon = scn.GetDSCard("cannon");
        scn.DSExpectDecision("weapons");
        assertFalse(scn.DSCardActionAvailable(cannon));
    }
}
