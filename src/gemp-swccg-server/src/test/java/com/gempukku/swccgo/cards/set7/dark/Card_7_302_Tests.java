package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_302_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("destroyer", "7_302");
                    put("executor", "4_167");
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
    public void DeathSquadronStarDestroyerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("destroyer").getBlueprint();

        assertEquals("Death Squadron Star Destroyer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(9, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_SQUADRON);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void DeathSquadronStarDestroyerDeploysForTwoLessToSameSystemAsExecutor() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");
        var executor = scn.GetDSCard("executor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), executor);
        scn.MoveCardsToDSHand(destroyer);
        scn.DSActivateForceCheat(9);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(7);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(destroyer);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), destroyer);
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void DeathSquadronStarDestroyerPermanentPilotProvidesAbilityOfOneAndItIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer);
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(7, scn.GetPower(destroyer));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), destroyer), scn.epsilon);
    }
}
