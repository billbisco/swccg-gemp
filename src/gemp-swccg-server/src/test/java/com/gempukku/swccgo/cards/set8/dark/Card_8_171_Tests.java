package com.gempukku.swccgo.cards.set8.dark;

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
import static org.junit.Assert.assertTrue;

/** Tempest Scout */
public class Card_8_171_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "8_171"); // Tempest Scout
                    put("elite", "8_100"); // Elite Squadron Stormtrooper
                    put("trooper", "1_194"); // Stormtrooper
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("far", "1_297"); // Yavin 4: Docking Bay
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TempestScoutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tempest Scout", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.AT_ST);
        }});
    }

    @Test
    public void TempestScoutPermanentPilotProvidesAbilityOfOneAndMayCarryOnePilotOrPassenger() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(1, scn.GetPassengerCapacity(scn.GetDSCard("card")));
    }

    /** Force used to deploy the given card to the given site, with Tempest Scout at the Dark Side starting location. */
    private int GetForceUsedToDeploy(String name, boolean sameSite) {
        var scn = GetScenario();
        var site = sameSite ? scn.GetDSStartingLocation() : scn.GetDSCard("eisley");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(name));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(name), site);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TempestScoutMakesYourEliteSquadronStormtroopersDeployMinusOneToSameSite() {
        assertEquals(2 - 1, GetForceUsedToDeploy("elite", true));
        assertEquals(2, GetForceUsedToDeploy("elite", false));
        assertEquals(1, GetForceUsedToDeploy("trooper", true));
    }

    @Test

    public void TempestScoutMovesAsReactForOneAdditionalForce() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("eisley"));
        scn.PassForceUseResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("eisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard("card"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("card")));
        assertEquals(force - 1 - 1, scn.GetDSForcePileCount());
    }
}
