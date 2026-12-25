package com.gempukku.swccgo.cards.set204.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Masanya */
public class Card_204_033_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_33"); // Masanya
                    put("cruiser", "9_79"); // Mon Calamari Star Cruiser
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("tie", "1_303"); // TIE Advanced x1
                    put("cannon", "9_181"); // SFS L-s7.2 TIE Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MasanyaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Masanya", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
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
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_4);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(3, card.getPilotCapacity());
        assertEquals(4, card.getPassengerCapacity());
    }

    private int GetForceUsedToDeploy(boolean withStarCruiser) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        if (withStarCruiser)
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("cruiser"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), scn.GetLSCard("kessel"));
        assertAtLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MasanyaDeploysMinusTwoToSameSystemAsStarCruiser() {
        assertEquals(4 - 2, GetForceUsedToDeploy(true));
        assertEquals(4, GetForceUsedToDeploy(false));
    }

    @Test

    public void MasanyaPermanentPilotProvidesAbilityOfTwo() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("kessel")));
    }

    /** A TIE fires at the Star Cruiser (armor 5) with destiny 7, with or without Masanya here. */
    private boolean IsStarCruiserHit(boolean masanya) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("cruiser"), scn.GetDSCard("tie"));
        if (masanya)
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("cruiser"));
        scn.PassAllResponses();
        return scn.GetLSCard("cruiser").isHit();
    }

    @Test
    public void MasanyaSubtractsTwoFromWeaponDestiniesTargetingYourStarshipsHere() {
        assertTrue(IsStarCruiserHit(false));
        assertFalse(IsStarCruiserHit(true));
    }
}
