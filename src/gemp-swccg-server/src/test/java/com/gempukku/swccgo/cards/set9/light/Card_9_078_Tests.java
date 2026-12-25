package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Masanya */
public class Card_9_078_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_78"); // Masanya
                    put("cruiser", "9_79"); // Mon Calamari Star Cruiser
                    put("homeOne", "9_74"); // Home One
                    put("tatooine", "1_127"); // Tatooine
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("missiles", "9_177"); // Concussion Missiles
                    put("cannon", "9_181"); // SFS L-s7.2 TIE Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MasanyaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Masanya", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void MasanyaDeploysForFourLessToSystemOfNonUniqueStarCruiser() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var cruiser = scn.GetLSCard("cruiser");
        var homeOne = scn.GetLSCard("homeOne");
        var tatooine = scn.GetLSCard("tatooine");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(lsSite, cruiser);
        scn.MoveCardsToLocation(tatooine, homeOne);
        assertEquals(5 - 4, Cost(scn, card, lsSite), scn.epsilon);
        assertEquals(5, Cost(scn, card, tatooine), scn.epsilon);
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.LSChooseCard(lsSite);
        scn.PassAllResponses();
        assertAtLocation(lsSite, card);
        assertEquals(force - (5 - 4), scn.GetLSForcePileCount());
    }

    @Test
    public void MasanyaHasPrintedCapacitiesAndAbilityOfOne() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        assertEquals(1, scn.GetLSAbilityAtLocation(lsSite));
        assertEquals(3, card.getBlueprint().getPilotCapacity());
        assertEquals(4, card.getBlueprint().getPassengerCapacity());
        assertEquals(1, card.getBlueprint().getVehicleCapacity());
    }

    @Test
    public void MasanyaCannotBeTargetedToBeHitByMissiles() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var missiles = scn.GetDSCard("missiles");

        PrepareToFire(scn, missiles);
        assertTrue(scn.DSHasCardChoiceAvailable(xwing));
        assertTrue(scn.DSHasCardChoiceNotAvailable(card));
    }

    @Test
    public void MasanyaCanBeHitByCannon() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var cannon = scn.GetDSCard("cannon");

        PrepareToFire(scn, cannon);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(card.isHit());
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl system) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, system, false, null, false, 0, null, false);
    }

    private void PrepareToFire(VirtualTableScenario scn, PhysicalCardImpl weapon) {
        var card = scn.GetLSCard("card");
        var defender = scn.GetDSCard("defender");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card, scn.GetLSCard("xwing"), defender);
        scn.AttachCardsTo(defender, weapon);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(weapon, "Fire");
    }
}
