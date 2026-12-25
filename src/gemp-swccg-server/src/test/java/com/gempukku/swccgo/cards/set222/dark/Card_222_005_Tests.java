package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Boba Fett With Blaster Rifle */
public class Card_222_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "222_5"); // Boba Fett With Blaster Rifle
                    put("cruiser", "7_304"); // Jabbas Space Cruiser
                    put("tatooine", "12_175"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BobaFettWithBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Boba Fett With Blaster Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PILOT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_22);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void BobaFettWithBlasterRifleCapturesTargetIfDestinyIsMoreThanDefenseValue() {
        var scn = GetFired(5);
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isCaptive());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("card"), scn.GetLSCard("luke")));
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void BobaFettWithBlasterRifleOtherwiseHitsTargetForfeitMinusThreeAndOpponentLosesOneForceIfDestinyPlusTwoIsMoreThanDefenseValue() {
        var scn = GetFired(3);
        assertTrue(scn.AwaitingLSForceLossPayment());
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertTrue(scn.GetLSCard("luke").isHit());
        assertFalse(scn.GetLSCard("luke").isCaptive());
        assertEquals(7 - 3, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    @Test
    public void BobaFettWithBlasterRifleMissesIfDestinyPlusTwoIsNotMoreThanDefenseValue() {
        var scn = GetFired(2);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.GetLSCard("luke").isHit());
        assertFalse(scn.GetLSCard("luke").isCaptive());
    }

    @Test
    public void BobaFettWithBlasterRifleAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("cruiser"));
        scn.BoardAsPilot(scn.GetDSCard("cruiser"), scn.GetDSCard("card"));
        assertEquals(5 + 2, scn.GetPower(scn.GetDSCard("cruiser")));
    }
}
