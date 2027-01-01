package com.gempukku.swccgo.cards.set207.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_207_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("profundity", "207_18");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("kuat", "1_282");
                }},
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
    public void ProfundityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("profundity").getBlueprint();

        assertEquals("Profundity", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_7);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    /** What Profundity uses to deploy to a system of the given player. */
    private int DeployCost(boolean toOpponentsSystem, boolean occupied) {
        var scn = GetScenario();
        var profundity = scn.GetLSCard("profundity");
        var tie = scn.GetDSCard("tie");
        var system = toOpponentsSystem ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.StartGame();
        if (occupied) scn.MoveCardsToLocation(system, tie);
        scn.MoveCardsToLSHand(profundity);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(7);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(profundity, system);
        assertAtLocation(system, profundity);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ProfundityDeploysForLessToSystemOpponentOccupies() {
        assertEquals(6, DeployCost(false, false));
        assertEquals(6, DeployCost(true, false));
        assertEquals(4, DeployCost(false, true));
        assertEquals(2, DeployCost(true, true));
    }

    @Test
    public void ProfundityPermanentPilotProvidesAbilityTwo() {
        var scn = GetScenario();
        var profundity = scn.GetLSCard("profundity");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, profundity);
        assertEquals(2, scn.GetLSAbilityAtLocation(system));
    }
}
