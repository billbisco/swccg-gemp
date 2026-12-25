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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("frigate", "9_80");
                    put("battery", "9_89");
                    put("quad", "1_159");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("xwing3", "1_146");
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void NebulonBFrigateStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("frigate").getBlueprint();

        assertEquals("Nebulon-B Frigate", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void NebulonBFrigatePermanentPilotProvidesAbilityOne() {
        var scn = GetScenario();
        var frigate = scn.GetLSCard("frigate");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, frigate);
        assertEquals(1, scn.GetLSAbilityAtLocation(system));
        assertEquals(4, scn.GetPower(frigate));
    }

    @Test
    public void NebulonBFrigateHasCapacityForFourPilotsAndFourPassengers() {
        var scn = GetScenario();
        var frigate = scn.GetLSCard("frigate");
        assertEquals(4, frigate.getBlueprint().getPilotCapacity());
        assertEquals(4, frigate.getBlueprint().getPassengerCapacity());
    }

    @Test
    public void NebulonBFrigateTurbolaserBatteriesAndLaserCannonsDeployAboardForFree() {
        var scn = GetScenario();
        var frigate = scn.GetLSCard("frigate");
        var battery = scn.GetLSCard("battery");
        var quad = scn.GetLSCard("quad");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, frigate);
        scn.MoveCardsToLSHand(battery, quad);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(battery, frigate);
        assertTrue(scn.IsAttachedTo(frigate, battery));
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(quad, frigate);
        assertTrue(scn.IsAttachedTo(frigate, quad));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void NebulonBFrigateCarriesTwoStarfighters() {
        var scn = GetScenario();
        var frigate = scn.GetLSCard("frigate");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var xwing3 = scn.GetLSCard("xwing3");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, frigate);
        scn.MoveCardsToLSHand(xwing, xwing2, xwing3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(12);
        for (var starfighter : List.of(xwing, xwing2)) {
            scn.LSDeployCard(starfighter);
            scn.LSChooseCard(frigate);
            scn.PassAllResponses();
            assertTrue(scn.IsAboard(frigate, starfighter));
            scn.DSPass();
        }
        scn.LSDeployCard(xwing3);
        assertTrue(scn.LSHasCardChoiceNotAvailable(frigate));
    }
}
