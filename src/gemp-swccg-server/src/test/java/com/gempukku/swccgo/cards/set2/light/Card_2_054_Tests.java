package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Out Of Commission */
public class Card_2_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_54"); // Out Of Commission
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("bay327", "1_124"); // Death Star: Docking Bay 327
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("beam", "2_115"); // Tractor Beam
                    put("beam327", "2_111"); // Death Star Tractor Beam
                    put("core", "1_283"); // Death Star: Central Core
                    put("rack", "1_211"); // Blaster Rack
                    put("tatooine", "1_289"); // Tatooine
                    put("deathstar", "2_143"); // Death Star
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OutOfCommissionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Out Of Commission", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Falcon, piloted by Luke, is held at Docking Bay 327 or by a Star Destroyer. */
    private VirtualTableScenario GetFalconHeld(boolean at327) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetLSCard("bay327"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("beam"));
        scn.AttachCardsTo(scn.GetLSCard("bay327"), scn.GetDSCard("beam327"));
        scn.gameState().captureStarship(scn.game(), scn.GetLSCard("falcon"), at327 ? scn.GetLSCard("bay327") : scn.GetDSCard("destroyer"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }
    @Test
    public void OutOfCommissionReleasesStarshipHeldByAnyTractorBeamForTwoForce() {
        for (boolean at327 : new boolean[] {false, true}) {
            var scn = GetFalconHeld(at327);
            int force = scn.GetLSForcePileCount();
            scn.LSPlayCard(scn.GetLSCard("card"), "Release a starship");
            if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("falcon"))) scn.LSChooseCard(scn.GetLSCard("falcon"));
            scn.PassAllResponsesUntil("release option");
            scn.LSChoose("Launch");
            scn.PassAllResponses();
            assertEquals(force - 2, scn.GetLSForcePileCount());
            assertFalse(scn.GetLSCard("falcon").isCapturedStarship());
            assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        }
    }
    @Test
    public void OutOfCommissionIsNotEffectiveOnDeathStarTractorBeamIfCentralCoreInPlay() {
        for (boolean at327 : new boolean[] {false, true}) {
            var scn = GetFalconHeld(at327);
            scn.MoveLocationToTable(scn.GetDSCard("core"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.SkipToDSTurn();
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!at327, scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Release a starship"));
        }
    }
    @Test
    public void OutOfCommissionReleasesStarshipOnlyDuringYourControlPhaseAndWithTwoForce() {
        var scn = GetFalconHeld(false);
        scn.DrainLSForcePileTo(1);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Release a starship"));
    }
    @Test
    public void OutOfCommissionPlacesRandomCardFromOpponentsLostPileOutOfPlay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"), "from Lost Pile");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        assertTrue(scn.GetDSFiller(1).getZone() == Zone.OUT_OF_PLAY ^ scn.GetDSFiller(2).getZone() == Zone.OUT_OF_PLAY);
    }
    @Test
    public void OutOfCommissionPlacesCardFromOpponentsBlasterRackOutOfPlay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("rack"));
        scn.StackCardsOn(scn.GetDSCard("rack"), scn.GetDSCard("blaster"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"), "from Blaster Rack");
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("rack"))) scn.LSChooseCard(scn.GetDSCard("rack"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("blaster"));
    }
    @Test
    public void OutOfCommissionMayNotTakeCardsFromYourOwnLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
