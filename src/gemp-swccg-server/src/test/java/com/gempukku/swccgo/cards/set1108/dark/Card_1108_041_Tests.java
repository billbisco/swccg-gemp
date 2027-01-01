package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("malakili", "1108_41");
                    put("rancor", "6_139");
                    put("mos", "1_295");
                    put("stormtrooper", "1_194");
                }},
                40, 40,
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
    public void MalakiliStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("malakili").getBlueprint();

        assertEquals("Malakili", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void readyToDeploy(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void MalakiliDeploysForFourLessOnTatooine() {
        var scn = GetScenario();
        var malakili = scn.GetDSCard("malakili");

        scn.StartGame();
        readyToDeploy(scn, malakili);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(malakili, scn.GetDSStartingLocation());
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void MalakiliDeploysForFullCostElsewhere() {
        var scn = GetScenario();
        var malakili = scn.GetDSCard("malakili");

        scn.StartGame();
        readyToDeploy(scn, malakili);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(malakili, scn.GetLSStartingLocation());
        assertEquals(force - 6, scn.GetDSForcePileCount());
    }

    @Test
    public void MalakiliLetsARancorDeployHereWithOtherCharacters() {
        var scn = GetScenario();
        var malakili = scn.GetDSCard("malakili");
        var rancor = scn.GetDSCard("rancor");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili, stormtrooper, han);
        readyToDeploy(scn, rancor);
        scn.DSDeployCardAndPassResponses(rancor, scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), rancor);
    }

    @Test
    public void MalakiliLetsNoRancorDeployOutsideItsHabitat() {
        var scn = GetScenario();
        var malakili = scn.GetDSCard("malakili");
        var rancor = scn.GetDSCard("rancor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), malakili);
        readyToDeploy(scn, rancor);
        assertFalse(scn.DSDeployAvailable(rancor));
    }

    @Test
    public void MalakiliMakesRancorsHereDefenseValuePlusFour() {
        var scn = GetScenario();
        var malakili = scn.GetDSCard("malakili");
        var rancor = scn.GetDSCard("rancor");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, rancor);
        int defense = scn.GetDefense(rancor);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili);
        assertEquals(defense, scn.GetDefense(rancor));
        scn.MoveCardsToLocation(mos, malakili);
        assertEquals(defense + 4, scn.GetDefense(rancor));
    }

    @Test
    public void MalakiliMayNotBeAttackedByARancorButOthersMay() {
        var scn = GetScenario();
        var malakili = scn.GetDSCard("malakili");
        var rancor = scn.GetDSCard("rancor");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), malakili, rancor);
        var mq = scn.game().getModifiersQuerying();
        assertTrue(mq.isProhibitedFromAttackingTarget(scn.gameState(), rancor, malakili));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han);
        assertFalse(mq.isProhibitedFromAttackingTarget(scn.gameState(), rancor, han));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("luke", "1_19");
                    put("palace", "7_131");
                }},
                new HashMap<>() {{
                    put("malakili", "1108_41");
                    put("rancor", "6_139");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Malakili at the given site with a stormtrooper, Dark Side's deploy phase. */
    private VirtualTableScenario WithMalakiliAndAnotherCharacterAt(boolean exteriorPlanetSite) {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        scn.MoveCardsToLocation(exteriorPlanetSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(),
                scn.GetDSCard("malakili"), scn.GetDSCard("trooper"));
        scn.EnsureDSForcePile(8);
        return scn;
    }

    @Test
    public void MalakiliDoesNotRaiseDefenseValueOfARancorElsewhere() {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("palace"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("malakili"));
        scn.MoveCardsToLocation(scn.GetLSCard("palace"), scn.GetDSCard("rancor"));
        assertEquals(5, scn.GetDefense(scn.GetDSCard("rancor")));
    }

    @Test
    public void MalakiliDeploysOneRancorHereFromReserveDeckEachOfYourDeployPhases() {
        var scn = WithMalakiliAndAnotherCharacterAt(true);
        var malakili = scn.GetDSCard("malakili");
        var rancor = scn.GetDSCard("rancor");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(rancor);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(malakili, "Deploy Rancor");
        scn.PassAllResponses();
        scn.DSChooseCard(rancor);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), rancor);
        assertEquals(force - 6, scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(malakili, "Deploy Rancor"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(malakili, "Deploy Rancor"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(malakili, "Deploy Rancor"));
    }
}
