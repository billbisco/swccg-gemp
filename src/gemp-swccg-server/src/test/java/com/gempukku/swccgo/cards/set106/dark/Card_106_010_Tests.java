package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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

/** Black Squadron TIE */
public class Card_106_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140"); // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("card", "106_10"); // Black Squadron TIE
                    put("deathstar", "2_143"); // Death Star
                    put("kessel", "1_289"); // Tatooine
                    put("vader", "1_168"); // Darth Vader
                    put("interceptor", "1_302"); // Imperial-Class Star Destroyer
                    put("cannon", "9_181"); // SFS L-s7.2 TIE Cannon
                    put("interceptor2", "9_175"); // TIE Interceptor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlackSquadronTIEStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Black Squadron TIE", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.TIE_LN);
        }});
    }

    private int GetForceUsedToDeployTo(boolean vaderAtKessel, String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("interceptor"));
        if (vaderAtKessel)
            scn.BoardAsPassenger(scn.GetDSCard("interceptor"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSCard(system));
        assertAtLocation(scn.GetDSCard(system), scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BlackSquadronTIEDeploysMinusTwoToDeathStarOrSameLocationAsVader() {
        assertEquals(4 - 2, GetForceUsedToDeployTo(false, "deathstar"));
        assertEquals(4, GetForceUsedToDeployTo(false, "kessel"));
        assertEquals(4 - 2, GetForceUsedToDeployTo(true, "kessel"));
    }

    @Test

    public void BlackSquadronTIEPermanentPilotProvidesAbilityOfTwoAndAddsTwoToPower() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("kessel")));
    }

    /** The given TIE fires a TIE Cannon at a Corellian Corvette (armor 4) with destiny 4. */
    private boolean IsCorvetteHitBy(String tie) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard(tie), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetDSCard(tie), scn.GetDSCard("cannon"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("kessel"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        return scn.GetLSCard("corvette").isHit();
    }

    @Test
    public void BlackSquadronTIEAddsOneToItsWeaponDestinyDraws() {
        assertTrue(IsCorvetteHitBy("card"));
        assertFalse(IsCorvetteHitBy("interceptor2"));
    }
}
