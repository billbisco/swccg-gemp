package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeModifier;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_022B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("professor", "1109_22");
                    put("wait", "3_44");
                    put("vapor", "6_2");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("boba", "5_91");
                    put("lynme", "7_188");
                    put("droid", "1_192");
                    put("darkalter", "1_234");
                    put("vader", "1_168");
                    put("praji", "1_167");
                    put("pellaeon", "10_33");
                    put("thrawn", "10_40");
                }},
                10, 10,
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
    public void TheProfessorStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("professor").getBlueprint();
        assertEquals("The Professor", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void TheProfessorItCanWaitMayNotBePlayed() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");
        var wait = scn.GetLSCard("wait");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(professor);
        scn.MoveCardsToLSHand(wait);
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(trooper));
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(site);
        scn.PassAllResponses();

        assertFalse(scn.LSCardPlayAvailable(wait));
    }


    /**
     * Puts The Professor (V) on table (or not) and Commander Praji (printed deploy cost 2, ability 2) in Dark's hand.
     */
    private void setUpDarkDeployOfPraji(VirtualTableScenario scn, boolean professorOnTable) {
        var professor = scn.GetLSCard("professor");
        var praji = scn.GetDSCard("praji");

        scn.StartGame();
        if (professorOnTable) {
            scn.MoveCardsToLSSideOfTable(professor);
        }
        scn.MoveCardsToDSHand(praji);
        assertEquals(2, praji.getBlueprint().getDeployCost(), scn.epsilon);
    }

    /**
     * Dark deploys Praji to the Dark starting site, asserting that the given amount of Force is used in total.
     */
    private void darkDeploysPrajiUsing(VirtualTableScenario scn, int forceUsed) {
        var praji = scn.GetDSCard("praji");
        var site = scn.GetDSStartingLocation();

        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertTrue(scn.DSDeployAvailable(praji));
        int forceBefore = scn.GetDSForcePileCount();
        scn.DSDeployCard(praji);
        assertTrue(scn.DSDecisionAvailable("Choose where to deploy"));
        scn.DSChooseCard(site);
        if (forceUsed > 0) {
            assertTrue(scn.LSDecisionAvailable("Use " + forceUsed + " Force - Optional responses"));
        }
        scn.PassAllResponses();
        assertAtLocation(site, praji);
        assertEquals(forceBefore - forceUsed, scn.GetDSForcePileCount());
    }


    @Test
    public void TheProfessorDoesNotAddForceWhenDeployCostIsReducedToZero() {
        var scn = GetScenario();
        var praji = scn.GetDSCard("praji");
        var site = scn.GetDSStartingLocation();

        setUpDarkDeployOfPraji(scn, true);
        scn.ApplyAdHocModifier(new DeployCostModifier(site, Filters.sameCardId(praji), -2));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(0, scn.GetDeployCost(praji));

        darkDeploysPrajiUsing(scn, 0);
    }

    @Test
    public void TheProfessorDoesNotAddForceWhenCharacterDeploysForItsNormalCost() {
        var scn = GetScenario();
        var praji = scn.GetDSCard("praji");

        setUpDarkDeployOfPraji(scn, true);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(2, scn.GetDeployCost(praji));

        // Printed cost 2, not reduced and not free: just the normal 2 Force
        darkDeploysPrajiUsing(scn, 2);
    }

    @Test
    public void TheProfessorChargesOnlyHalfPrintedCostWhenCharacterDeploysForFree() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");
        var praji = scn.GetDSCard("praji");

        setUpDarkDeployOfPraji(scn, true);
        scn.ApplyAdHocModifier(new DeploysFreeModifier(professor, Filters.sameCardId(praji)));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(0, scn.GetDeployCost(praji));

        // Deploying for free: half of printed cost 2 (rounded up) = 1, the printed cost
        darkDeploysPrajiUsing(scn, 1);
    }

    @Test
    public void TheProfessorRequiresHalfPrintedCostRoundedUpWhenCharacterDeploysFreeByItsOwnGameText() {
        var scn = GetScenario();
        var pellaeon = scn.GetDSCard("pellaeon");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("professor"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("thrawn"));
        scn.MoveCardsToDSHand(pellaeon);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(pellaeon);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, pellaeon);
        // printed deploy cost 3
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void TheProfessorDeploysOnTable() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");
        scn.StartGame();
        scn.MoveCardsToLSHand(professor);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(professor);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, professor);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void TheProfessorMayNotBeCanceledByAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("professor"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("darkalter"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("darkalter")));
    }

    @Test
    public void TheProfessorChargesWhenAnotherCardLetsTheCharacterDeployFree() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("professor"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("lynme"));
        scn.MoveCardsToDSHand(boba);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(boba);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, boba);
        // printed deploy cost 5
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void TheProfessorDoesNotChargeForADroidWithoutAbility() {
        var scn = GetScenario();
        var droid = scn.GetDSCard("droid");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("professor"));
        scn.MoveCardsToDSHand(droid);
        scn.ApplyAdHocModifier(new DeploysFreeModifier(site, Filters.sameCardId(droid)));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(droid);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, droid);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void TheProfessorDoesNotChargeYou() {
        var scn = GetScenario();
        var vapor = scn.GetLSCard("vapor");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("professor"));
        scn.MoveCardsToLSHand(vapor);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(vapor);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, vapor);
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
