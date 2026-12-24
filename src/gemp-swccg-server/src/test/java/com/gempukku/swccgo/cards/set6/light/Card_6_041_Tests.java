package com.gempukku.swccgo.cards.set6.light;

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

public class Card_6_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("snivvian", "6_41");
                    put("nightfall", "1_56");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void SnivvianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("snivvian").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SNIVVIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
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
    public void SnivvianIsPowerPlusTwoUnderNighttimeConditionsOnly() {
        var scn = GetScenario();
        var snivvian = scn.GetLSCard("snivvian");
        var nightfall = scn.GetLSCard("nightfall");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), snivvian);
        assertEquals(1, scn.GetPower(snivvian));
        scn.AttachCardsTo(tatooine, nightfall);
        assertEquals(1 + 2, scn.GetPower(snivvian));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), snivvian);
        assertEquals(1, scn.GetPower(snivvian));
    }

    @Test
    public void SnivvianMayDeployAsReact() {
        var scn = GetScenario();
        var snivvian = scn.GetLSCard("snivvian");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(snivvian);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DSForceDrainAt(site);
        scn.LSUseCardAction(snivvian);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, snivvian);
    }

    /** Dark Side cancels Nightfall on Tatooine with Alter; five cards lie in Light Side's Lost Pile. */
    private void DSCancelsNightfall(VirtualTableScenario scn, PhysicalCardImpl snivviansSite) {
        var snivvian = scn.GetLSCard("snivvian");
        var nightfall = scn.GetLSCard("nightfall");
        var tatooine = scn.GetLSCard("tatooine");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(tatooine, nightfall);
        scn.MoveCardsToLocation(snivviansSite, snivvian);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetLSFillerRange(5));
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(nightfall);
        scn.DSChooseCard(vader);
    }

    @Test
    public void SnivvianSendsNightfallCanceledByOpponentAtRelatedSystemToUsedPileAndMayRetrieveTwoForce() {
        var scn = GetScenario();
        var snivvian = scn.GetLSCard("snivvian");
        var nightfall = scn.GetLSCard("nightfall");

        scn.StartGame();
        DSCancelsNightfall(scn, scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(snivvian, "Retrieve"));
        scn.LSUseCardAction(snivvian, "Retrieve 2 Force");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, nightfall);
        assertEquals(3, scn.GetLSLostPileCount());
    }

    @Test
    public void SnivvianMayDeclineToRetrieveForce() {
        var scn = GetScenario();
        var nightfall = scn.GetLSCard("nightfall");

        scn.StartGame();
        DSCancelsNightfall(scn, scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, nightfall);
        assertEquals(5, scn.GetLSLostPileCount());
    }

    @Test
    public void SnivvianDoesNotSaveNightfallFromUnrelatedSite() {
        var scn = GetScenario();
        var nightfall = scn.GetLSCard("nightfall");

        scn.StartGame();
        DSCancelsNightfall(scn, scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, nightfall);
        assertEquals(6, scn.GetLSLostPileCount());
    }
}
