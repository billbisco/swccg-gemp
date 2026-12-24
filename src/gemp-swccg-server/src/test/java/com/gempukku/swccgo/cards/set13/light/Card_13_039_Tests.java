package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "13_39");
                    put("plains", "12_79");
                    put("saber", "13_40");
                    put("saber2", "1_155");
                    put("blaster", "1_152");
                    put("luke", "1_19");
                    put("mace", "12_13");
                    put("hallway", "14_51");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("echuta", "5_138");
                    put("protocol", "5_97");
                }},
                20, 20,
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
    public void QuiGonJinnJediMasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("quigon").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void LSDeploysQuiGonFor(VirtualTableScenario scn, PhysicalCardImpl site, int cost) {
        var quigon = scn.GetLSCard("quigon");
        scn.MoveCardsToLSHand(quigon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(quigon);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, quigon);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiGonJinnJediMasterDeploysMinusTwoToNaboo() {
        var scn = GetScenario();
        var plains = scn.GetLSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        LSDeploysQuiGonFor(scn, plains, 8 - 2);
    }

    @Test
    public void QuiGonJinnJediMasterDeploysForEightElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        LSDeploysQuiGonFor(scn, scn.GetDSStartingLocation(), 8);
    }

    private boolean ImmuneToAllAttrition(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }

    @Test
    public void QuiGonJinnJediMasterIsImmuneToAttrition() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon);
        assertTrue(ImmuneToAllAttrition(scn, quigon));
    }

    /** Dark Side's E-3PO insults Luke or Qui-Gon with E Chu Ta. */
    private void DSCancelsGameTextOf(VirtualTableScenario scn, PhysicalCardImpl target) {
        var quigon = scn.GetLSCard("quigon");
        var luke = scn.GetLSCard("luke");
        var echuta = scn.GetDSCard("echuta");
        var protocol = scn.GetDSCard("protocol");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon, luke, protocol);
        scn.MoveCardsToDSHand(echuta);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(echuta);
        scn.DSChooseCard(protocol);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, echuta);
    }

    @Test
    public void QuiGonJinnJediMastersGameTextMayNotBeCanceled() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        DSCancelsGameTextOf(scn, quigon);
        assertFalse(quigon.isGameTextCanceled());
        assertTrue(ImmuneToAllAttrition(scn, quigon));
    }

    @Test
    public void QuiGonJinnJediMasterDoesNotProtectGameTextOfOthers() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        DSCancelsGameTextOf(scn, luke);
        assertTrue(luke.isGameTextCanceled());
    }

    /** At Last We Will Have Revenge is on table and Vader fights the Jedi; the draws give Light and Dark these totals. */
    private void VaderFights(VirtualTableScenario scn, PhysicalCardImpl jedi, int light, int dark) {
        var hallway = scn.GetLSCard("hallway");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, jedi, vader);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareLSDestiny(light - 2);
        scn.PrepareLSDestiny(2);
        scn.PrepareDSDestiny(dark - 2);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(vader);
        scn.DSChooseCard(jedi);
        scn.PassAllResponsesUntil("Choose Force to lose");
    }

    @Test
    public void QuiGonJinnJediMasterAddsTwoToForceLossWhenHeWinsLightsaberCombat() {
        var scn = GetScenario();
        //test1: the loser of this Objective's combat loses 2 Force, plus 2
        var quigon = scn.GetLSCard("quigon");
        VaderFights(scn, quigon, 7, 4);
        int life = scn.GetDSLifeForceRemaining();
        assertTrue(scn.DSAnyDecisionsAvailable());
        while (scn.DSDecisionAvailable("Choose Force to lose")) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(life - (2 + 2), scn.GetDSLifeForceRemaining()); //test1
    }

    @Test
    public void QuiGonJinnJediMasterDoesNotAddToForceLossWhenHeLosesLightsaberCombat() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        VaderFights(scn, quigon, 4, 7);
        int life = scn.GetLSLifeForceRemaining();
        while (scn.LSDecisionAvailable("Choose Force to lose")) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void QuiGonJinnJediMasterDoesNotAddToForceLossWhenAnotherJediWinsLightsaberCombat() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var mace = scn.GetLSCard("mace");
        VaderFights(scn, mace, 7, 4);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon);
        int life = scn.GetDSLifeForceRemaining();
        while (scn.DSDecisionAvailable("Choose Force to lose")) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void QuiGonJinnJediMasterMayLoseTwoForceToDeployLightsaberFromLostPileOnHimOncePerGame() {
        var scn = GetScenario();
        //test1: not outside your deploy phase
        //test2: only a lightsaber may be chosen
        //test3: 2 Force lost, plus the lightsaber's own cost used
        //test4: once per game
        var quigon = scn.GetLSCard("quigon");
        var saber = scn.GetLSCard("saber");
        var saber2 = scn.GetLSCard("saber2");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon);
        scn.MoveCardsToTopOfLSLostPile(saber, saber2, blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        assertFalse(scn.LSCardActionAvailable(quigon)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        int life = scn.GetLSLifeForceRemaining();
        scn.LSUseCardAction(quigon);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount()); //test2
        scn.LSChooseCard(saber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(quigon, saber));
        assertEquals(life - 2, scn.GetLSLifeForceRemaining()); //test3
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(quigon)); //test4
    }
}
