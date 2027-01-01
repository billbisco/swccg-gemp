package com.gempukku.swccgo.cards.set3.light;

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

public class Card_3_24_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("cantina", "1_128");
                    put("techie", "3_24");
                    put("rogue4", "7_154");
                    put("dune", "1_130");
                    put("system", "1_127");
                    put("falcon", "1_143");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("devastator", "1_301");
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
    public void TechieDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("techie").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MAINTENANCE);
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

    /** Dark Side wins a battle at Marketplace and Light Side forfeits Rogue 4. */
    private void SpeederForfeited(VirtualTableScenario scn, PhysicalCardImpl techiesSite, boolean hit) {
        var techie = scn.GetLSCard("techie");
        var rogue4 = scn.GetLSCard("rogue4");
        var dune = scn.GetLSCard("dune");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rogue4, vader);
        scn.BoardAsPilot(rogue4, trooper);
        scn.MoveCardsToLocation(techiesSite, techie);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        rogue4.setHit(hit);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(rogue4);
        scn.LSChooseYes();
    }

    @Test
    public void TechieDroidPlacesHitVehicleForfeitedAtSameSiteInUsedPile() {
        var scn = GetScenario();
        //test1: costs 1 Force
        var techie = scn.GetLSCard("techie");
        var rogue4 = scn.GetLSCard("rogue4");

        scn.StartGame();
        SpeederForfeited(scn, scn.GetDSStartingLocation(), true);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(techie));
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(techie, "Used Pile");
        scn.LSChooseCard(rogue4);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, rogue4);
        assertEquals(lost + 1 + 1, scn.GetLSLostPileCount()); //test1
    }

    @Test
    public void TechieDroidPlacesHitVehicleForfeitedAtAdjacentSiteInUsedPile() {
        var scn = GetScenario();
        var techie = scn.GetLSCard("techie");
        var rogue4 = scn.GetLSCard("rogue4");
        var dune = scn.GetLSCard("dune");

        scn.StartGame();
        SpeederForfeited(scn, dune, true);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(techie));
        scn.LSUseCardAction(techie, "Used Pile");
        scn.LSChooseCard(rogue4);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, rogue4);
    }

    @Test
    public void TechieDroidMayDeclineToPlaceHitVehicleInUsedPile() {
        var scn = GetScenario();
        var techie = scn.GetLSCard("techie");
        var rogue4 = scn.GetLSCard("rogue4");

        scn.StartGame();
        SpeederForfeited(scn, scn.GetDSStartingLocation(), true);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(techie));
        scn.PassAllResponses();
        scn.LSChooseCard(rogue4);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, rogue4);
    }

    @Test
    public void TechieDroidDoesNotSaveVehicleThatIsNotHit() {
        var scn = GetScenario();
        var techie = scn.GetLSCard("techie");
        var rogue4 = scn.GetLSCard("rogue4");

        scn.StartGame();
        SpeederForfeited(scn, scn.GetDSStartingLocation(), false);
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("ABOUT_TO"));
        assertFalse(scn.LSCardActionAvailable(techie));
        scn.PassAllResponses();
        scn.LSChooseCard(rogue4);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, rogue4);
    }

    @Test
    public void TechieDroidDoesNotSaveVehicleAtUnrelatedSite() {
        var scn = GetScenario();
        var techie = scn.GetLSCard("techie");

        scn.StartGame();
        SpeederForfeited(scn, scn.GetLSStartingLocation(), true);
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("ABOUT_TO"));
        assertFalse(scn.LSCardActionAvailable(techie));
    }

    /** Dark Side wins a battle at Tatooine and Light Side forfeits its hit starships, the Falcon first. */
    private void StarshipsForfeited(VirtualTableScenario scn, PhysicalCardImpl techiesSite) {
        var xwing = scn.GetLSCard("xwing");
        var cantina = scn.GetLSCard("cantina");
        var techie = scn.GetLSCard("techie");
        var system = scn.GetLSCard("system");
        var falcon = scn.GetLSCard("falcon");
        var trooper = scn.GetLSCard("trooper");
        var devastator = scn.GetDSCard("devastator");
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, falcon, xwing, devastator);
        scn.BoardAsPilot(falcon, trooper);
        scn.MoveCardsToLocation(techiesSite, techie);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        falcon.setHit(true);
        xwing.setHit(true);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(falcon);
        scn.LSChooseYes();
    }

    @Test
    public void TechieDroidPlacesHitStarshipForfeitedAtRelatedSystemInUsedPileOncePerTurn() {
        var scn = GetScenario();
        //test1: the Falcon goes to Used Pile
        //test2: no second starship in the same turn
        var xwing = scn.GetLSCard("xwing");
        var techie = scn.GetLSCard("techie");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        StarshipsForfeited(scn, scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(techie));
        scn.LSUseCardAction(techie, "Used Pile");
        scn.LSChooseCard(falcon);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, falcon); //test1
        scn.LSChooseCard(xwing);
        while (scn.IsActiveBattle() && scn.GetCurrentDecision().getText().contains("esponses")) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(techie)); //test2
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.LOST_PILE, xwing);
    }

    @Test
    public void TechieDroidDoesNotSaveStarshipFromInteriorSite() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var techie = scn.GetLSCard("techie");

        scn.StartGame();
        StarshipsForfeited(scn, cantina);
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("ABOUT_TO"));
        assertFalse(scn.LSCardActionAvailable(techie));
    }
}
