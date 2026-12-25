package com.gempukku.swccgo.cards.set221.light;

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

public class Card_221_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("endurance", "221_58");
                    put("kilian", "217_26");
                    put("fives", "203_2");
                    put("pilot", "1_27");
                    put("tatooine", "1_127");
                }},
                new HashMap<>(),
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
    public void EnduranceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("endurance").getBlueprint();

        assertEquals("Endurance", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(5, card.getPilotCapacity());
        assertEquals(5, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_21);
            add(Icon.STARSHIP);
            add(Icon.SCOMP_LINK);
            add(Icon.REPUBLIC);
            add(Icon.CLONE_ARMY);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.REPUBLIC);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private int DeployCostAboard(String name) {
        var scn = GetScenario();
        var endurance = scn.GetLSCard("endurance");
        var system = scn.GetLSStartingLocation();
        var character = scn.GetLSCard(name);
        scn.StartGame();
        scn.MoveCardsToLocation(system, endurance);
        scn.MoveCardsToLSHand(character);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(character);
        scn.LSChooseCard(endurance);
        // only a pilot has two kinds of capacity slot to choose from
        if (!name.equals("fives")) scn.LSChoose("Pilot");
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EnduranceKilianAndClonesDeployAboardForOneLess() {
        assertEquals(2, DeployCostAboard("kilian"));
        assertEquals(1, DeployCostAboard("fives"));
        assertEquals(2, DeployCostAboard("pilot"));
    }

    private int ShuttleCost(String name) {
        var scn = GetScenario();
        var endurance = scn.GetLSCard("endurance");
        var tatooine = scn.GetLSCard("tatooine");
        var site = scn.GetDSStartingLocation();
        var character = scn.GetLSCard(name);
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, endurance);
        scn.BoardAsPassenger(endurance, character);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(character, "Shuttle");
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, character);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EnduranceKilianAndClonesShuttleFromHereForFree() {
        assertEquals(0, ShuttleCost("kilian"));
        assertEquals(0, ShuttleCost("fives"));
        assertEquals(1, ShuttleCost("pilot"));
    }

    @Test
    public void EndurancePermanentPilotProvidesAbilityTwoAndShipIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var endurance = scn.GetLSCard("endurance");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, endurance);
        assertEquals(2, scn.GetLSAbilityAtLocation(system));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), endurance), scn.epsilon);
    }
}
