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

public class Card_6_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tessek", "6_44");
                    put("chamber", "6_81");
                    put("spy", "7_5");
                    put("lando", "5_5");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("tusken", "1_196");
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
    public void TessekStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tessek").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.QUARREN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
            add(Keyword.LEADER);
        }});
    }

    /** Tessek is on Cloud City; Dark Side deploys the character to the Marketplace. */
    private void DSDeploysWithTessekOnTable(VirtualTableScenario scn, PhysicalCardImpl character) {
        var tessek = scn.GetLSCard("tessek");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tessek);
        scn.MoveCardsToDSHand(character);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(character);
        scn.DSChooseCard(scn.GetDSStartingLocation());
    }

    @Test
    public void TessekMayActivateOneForceWhenOpponentDeploysACharacterOfDestinyOne() {
        var scn = GetScenario();
        var tessek = scn.GetLSCard("tessek");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        DSDeploysWithTessekOnTable(scn, stormtrooper);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(tessek, "Activate 1 Force"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(tessek, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }

    @Test
    public void TessekMayDeclineToActivateForce() {
        var scn = GetScenario();
        var tessek = scn.GetLSCard("tessek");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        DSDeploysWithTessekOnTable(scn, stormtrooper);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(tessek, "Activate 1 Force"));
        int force = scn.GetLSForcePileCount();
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void TessekIgnoresOpponentsCharacterOfDestinyTwo() {
        var scn = GetScenario();
        var tessek = scn.GetLSCard("tessek");
        var tusken = scn.GetDSCard("tusken");
        scn.StartGame();
        DSDeploysWithTessekOnTable(scn, tusken);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardActionAvailable(tessek));
            return scn.LSDecisionAvailable("Choose Deploy action");
        });
        assertAtLocation(scn.GetDSStartingLocation(), tusken);
    }

    @Test
    public void TessekIgnoresYourOwnCharacterOfDestinyOne() {
        var scn = GetScenario();
        var tessek = scn.GetLSCard("tessek");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tessek);
        scn.MoveCardsToLSHand(trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardActionAvailable(tessek));
            return scn.DSDecisionAvailable("Choose Deploy action");
        });
    }

    private int LSForceDrainAtMarketplace(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl tessekSite) {
        var tessek = scn.GetLSCard("tessek");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, character);
        scn.MoveCardsToLocation(tessekSite, tessek);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void TessekAtAudienceChamberAddsOneToForceDrainsWhereYouHaveANonUniqueAlien() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var spy = scn.GetLSCard("spy");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        assertEquals(1 + 1, LSForceDrainAtMarketplace(scn, spy, chamber));
    }

    @Test
    public void TessekAtAudienceChamberDoesNotAddToForceDrainsWhereYouHaveOnlyAUniqueAlien() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var lando = scn.GetLSCard("lando");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        assertEquals(1, LSForceDrainAtMarketplace(scn, lando, chamber));
    }

    @Test
    public void TessekAtAudienceChamberDoesNotAddToForceDrainsWhereYouHaveOnlyANonUniqueRebel() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        assertEquals(1, LSForceDrainAtMarketplace(scn, trooper, chamber));
    }

    @Test
    public void TessekDoesNotAddToForceDrainsWhileNotAtAudienceChamber() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");
        scn.StartGame();
        assertEquals(1, LSForceDrainAtMarketplace(scn, spy, scn.GetLSStartingLocation()));
    }

    @Test
    public void TessekAtAudienceChamberMakesYourNonUniqueAliensDeployMinusOne() {
        var scn = GetScenario();
        //test1: a non-unique alien
        //test2: not a unique alien, not a Rebel, not opponent's alien
        //test3: nothing while Tessek is elsewhere
        var tessek = scn.GetLSCard("tessek");
        var chamber = scn.GetLSCard("chamber");
        var spy = scn.GetLSCard("spy");
        var lando = scn.GetLSCard("lando");
        var trooper = scn.GetLSCard("trooper");
        var tusken = scn.GetDSCard("tusken");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSHand(spy, lando, trooper);
        scn.MoveCardsToDSHand(tusken);
        scn.MoveCardsToLocation(chamber, tessek);
        assertEquals(2 - 1, scn.GetDeployCost(spy)); //test1
        assertEquals(3, scn.GetDeployCost(lando)); //test2
        assertEquals(1, scn.GetDeployCost(trooper));
        assertEquals(2, scn.GetDeployCost(tusken));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tessek);
        assertEquals(2, scn.GetDeployCost(spy)); //test3
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
