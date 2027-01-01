package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_134_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("whiphid", "6_134");
                    put("sunsdown", "1_230");
                    put("tatooine", "1_289");
                    put("perimeter", "3_144");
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
    public void WhiphidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("whiphid").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WHIPHID, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void WhiphidIsPowerPlusTwoOnHothOnly() {
        var scn = GetScenario();
        var whiphid = scn.GetDSCard("whiphid");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, whiphid);
        assertEquals(3 + 2, scn.GetPower(whiphid));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), whiphid);
        assertEquals(3, scn.GetPower(whiphid));
    }

    @Test
    public void WhiphidIsForfeitPlusTwoUnderNighttimeConditionsOnly() {
        var scn = GetScenario();
        var whiphid = scn.GetDSCard("whiphid");
        var sunsdown = scn.GetDSCard("sunsdown");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), whiphid);
        assertEquals(1, scn.GetForfeit(whiphid));
        scn.AttachCardsTo(tatooine, sunsdown);
        assertTrue(scn.IsNighttimeAt(scn.GetDSStartingLocation()));
        assertEquals(1 + 2, scn.GetForfeit(whiphid));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), whiphid);
        assertEquals(1, scn.GetForfeit(whiphid));
    }

    /** Light Side cancels Sunsdown on Tatooine with Alter; five cards lie in Dark Side's Lost Pile. */
    private void LSCancelsSunsdown(VirtualTableScenario scn, PhysicalCardImpl whiphidsSite) {
        var alter = scn.GetLSCard("alter");
        var obiwan = scn.GetLSCard("obiwan");
        var whiphid = scn.GetDSCard("whiphid");
        var sunsdown = scn.GetDSCard("sunsdown");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(tatooine, sunsdown);
        scn.MoveCardsToLocation(whiphidsSite, whiphid);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obiwan);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(sunsdown);
        scn.LSChooseCard(obiwan);
    }

    @Test
    public void WhiphidSendsSunsdownCanceledByOpponentAtRelatedSystemToUsedPileAndMayRetrieveTwoForce() {
        var scn = GetScenario();
        var whiphid = scn.GetDSCard("whiphid");
        var sunsdown = scn.GetDSCard("sunsdown");

        scn.StartGame();
        LSCancelsSunsdown(scn, scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(whiphid, "Retrieve"));
        scn.DSUseCardAction(whiphid, "Retrieve 2 Force");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, sunsdown);
        assertEquals(3, scn.GetDSLostPileCount());
    }

    @Test
    public void WhiphidMayDeclineToRetrieveForce() {
        var scn = GetScenario();
        var sunsdown = scn.GetDSCard("sunsdown");

        scn.StartGame();
        LSCancelsSunsdown(scn, scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, sunsdown);
        assertEquals(5, scn.GetDSLostPileCount());
    }

    @Test
    public void WhiphidDoesNotSaveSunsdownFromUnrelatedSite() {
        var scn = GetScenario();
        var sunsdown = scn.GetDSCard("sunsdown");

        scn.StartGame();
        LSCancelsSunsdown(scn, scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sunsdown);
        assertEquals(6, scn.GetDSLostPileCount());
    }
}
