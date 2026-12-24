package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_11");
                    put("obiwan", "1_21");
                    put("alien", "7_33");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("djas", "1_171");
                    put("merc", "7_207");
                    put("trooper", "1_194");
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
    public void QuiGonJinnStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("quigon").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.QUIGON);
        }});
    }

    /** Light Side deploys Qui-Gon to the site and it costs exactly this much Force. */
    private void LSDeploysQuiGon(VirtualTableScenario scn, PhysicalCardImpl site, int cost) {
        var quigon = scn.GetLSCard("quigon");
        scn.MoveCardsToLSHand(quigon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(quigon, site);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiGonJinnDeploysForTwoLessToTatooine() {
        var scn = GetScenario();

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        LSDeploysQuiGon(scn, site, 6);
    }

    @Test
    public void QuiGonJinnDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        LSDeploysQuiGon(scn, chasm, 8);
    }

    @Test
    public void QuiGonJinnPowerPlusOneAtSameSiteAsMaul() {
        var scn = GetScenario();
        //test1: Maul at another site does not count
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, quigon);
        scn.MoveCardsToLocation(chasm, maul);
        assertEquals(6, scn.GetPower(quigon)); //test1
        scn.MoveCardsToLocation(site, maul);
        assertEquals(7, scn.GetPower(quigon));
    }

    @Test
    public void QuiGonJinnMakesOpponentsAliensAtSameSitePowerMinusOne() {
        var scn = GetScenario();
        //test1: every alien of the opponent there
        //test2: not their other characters, not your own aliens
        //test3: not at another site
        var quigon = scn.GetLSCard("quigon");
        var alien = scn.GetLSCard("alien");
        var djas = scn.GetDSCard("djas");
        var merc = scn.GetDSCard("merc");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, quigon, merc, trooper, alien);
        scn.MoveCardsToLocation(chasm, djas);
        assertEquals(2 - 1, scn.GetPower(merc)); //test1
        assertEquals(1, scn.GetPower(trooper)); //test2
        assertEquals(1, scn.GetPower(alien));
        int elsewhere = scn.GetPower(djas);
        scn.MoveCardsToLocation(chasm, quigon);
        assertEquals(elsewhere - 1, scn.GetPower(djas)); //test3
        assertEquals(2, scn.GetPower(merc));
    }

    @Test
    public void QuiGonJinnIsImmuneToAttrition() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, quigon);
        assertEquals(Float.MAX_VALUE, q.getImmunityToAttritionLessThan(scn.gameState(), quigon), scn.epsilon);
    }

    /** Maul (power 7) duels the Jedi here. Each side draws the given destiny and then a 1. A canceled first draw is replaced by a 5 for Light Side or a 0 for Dark Side. */
    private void MaulDuels(VirtualTableScenario scn, PhysicalCardImpl jedi, int darkFirst, int lightFirst) {
        var maul = scn.GetDSCard("maul");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, maul, jedi);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(maul);
        scn.DSChooseCard(jedi);
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromForcePile();
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(darkFirst);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(lightFirst);
    }

    private void PassUntilLightSideMayRespondTo(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 40 && !scn.LSDecisionAvailable(text); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSExpectDecision(text);
    }

    /** Passes everything to the end of the duel; Light Side never gets to use Qui-Gon on the way. */
    private void FinishDuelWithoutQuiGonBeingAvailable(VirtualTableScenario scn) {
        var quigon = scn.GetLSCard("quigon");
        for (int i = 0; i < 80 && scn.gameState().isDuringDuel(); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(quigon));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PassAllResponses();
        assertFalse(scn.gameState().isDuringDuel());
    }

    @Test
    public void QuiGonJinnCancelsAndRedrawsOpponentsDuelDestinyOnceDuringDuel() {
        var scn = GetScenario();
        //test1: Dark Side's 7 is replaced by a 0
        //test2: he may not do it again during this duel
        //test3: he wins with 7 + 2 + 5 against 7 + 0 + 1; the 7 would have made it a tie
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        MaulDuels(scn, quigon, 7, 2);
        PassUntilLightSideMayRespondTo(scn, "Closed Door");
        scn.LSUseCardAction(quigon); //test1
        FinishDuelWithoutQuiGonBeingAvailable(scn); //test2
        assertAtLocation(site, quigon); //test3
        assertInZone(Zone.LOST_PILE, maul);
    }

    @Test
    public void QuiGonJinnCancelsAndRedrawsYourOwnDuelDestiny() {
        var scn = GetScenario();
        //test1: Light Side's 0 is replaced by a 5
        //test2: he wins with 7 + 5 + 1 against 7 + 5 + 0; the 0 would have made it a tie
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        MaulDuels(scn, quigon, 5, 0);
        PassUntilLightSideMayRespondTo(scn, "Ahch-To");
        scn.LSUseCardAction(quigon); //test1
        FinishDuelWithoutQuiGonBeingAvailable(scn);
        assertAtLocation(site, quigon); //test2
        assertInZone(Zone.LOST_PILE, maul);
    }

    @Test
    public void QuiGonJinnMayLeaveDuelDestinyAlone() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        MaulDuels(scn, quigon, 7, 0);
        scn.PassAllResponsesUntil("Choose Control action");
        assertAtLocation(site, maul);
        assertInZone(Zone.LOST_PILE, quigon);
    }

    @Test
    public void QuiGonJinnCannotCancelDuelDestinyInDuelHeIsNotIn() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var obiwan = scn.GetLSCard("obiwan");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, quigon);
        MaulDuels(scn, obiwan, 7, 0);
        FinishDuelWithoutQuiGonBeingAvailable(scn);
        assertInZone(Zone.LOST_PILE, obiwan);
    }
}
