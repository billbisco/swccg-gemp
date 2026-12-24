package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dexter", "219_32"); // Dexter Jettster
                    put("club", "200_57"); // Coruscant: Night Club
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("mace", "12_13"); // Mace Windu
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("wedge", "15_16"); // Wedge
                    put("luke", "15_18"); // Young Skywalker
                }},
                new HashMap<>() {{
                    put("fett", "15_157"); // Boba Fett, a bounty hunter
                    put("evazan", "1_172"); // Dr. Evazan, an alien
                    put("stunning", "2_140"); // Stunning Leader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DexterJettsterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dexter").getBlueprint();
        assertEquals("Dexter Jettster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BESALISK, card.getSpecies());
        assertEquals("Besalisk information broker.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
        }});
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), null, card, location, false, null, false, 0, null, false);
    }

    @Test
    public void DexterJettsterIsCheaperAndStrongerAtCantinaOrNightClub() {
        var scn = GetScenario();
        var dexter = scn.GetLSCard("dexter");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("club"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLSHand(dexter);
        assertEquals(2, DeployCost(scn, dexter, scn.GetLSCard("club")), scn.epsilon);
        assertEquals(2, DeployCost(scn, dexter, scn.GetLSCard("cantina")), scn.epsilon);
        assertEquals(3, DeployCost(scn, dexter, market), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("club"), dexter);
        assertEquals(4, scn.GetPower(dexter));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), dexter);
        assertEquals(4 + 1, scn.GetPower(dexter)); // the Cantina itself also adds 1
        scn.MoveCardsToLocation(market, dexter);
        assertEquals(3, scn.GetPower(dexter));
    }

    /** Light Side deploys Dexter to the Marketplace, where Mace and Wedge are; Boba Fett is on table if wanted. */
    private VirtualTableScenario DeployDexter(boolean bountyHunter) {
        var scn = GetScenario();
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(market, scn.GetLSCard("mace"), scn.GetLSCard("wedge"));
        if (bountyHunter)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("fett"));
        scn.MoveCardsToLSHand(scn.GetLSCard("dexter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("ben"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("dexter"));
        scn.LSChooseCard(market);
        for (int i = 0; i < 12 && !(scn.LSAnyDecisionsAvailable() && (scn.LSCardActionAvailable(scn.GetLSCard("dexter")) || scn.AwaitingLSDeployPhaseActions())); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void DexterJettsterTakesJediHereIntoHandWhenDeployed() {
        var scn = DeployDexter(false);
        var dexter = scn.GetLSCard("dexter");
        assertFalse(scn.LSCardActionAvailable(dexter, "Take Obi-Wan"));
        scn.LSUseCardAction(dexter, "Take a Jedi into hand");
        if (scn.LSDecisionAvailable("Target a Jedi")) {
            assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("wedge")));
            scn.LSChooseCard(scn.GetLSCard("mace"));
        }
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("mace"));
        assertAtLocation(scn.GetDSStartingLocation(), dexter, scn.GetLSCard("wedge"));
    }

    @Test
    public void DexterJettsterInsteadTakesObiWanFromReserveDeckWithBountyHunterOnTable() {
        var scn = DeployDexter(true);
        //test1: only Obi-Wan
        //test2: instead of the Jedi here
        var dexter = scn.GetLSCard("dexter");
        assertTrue(scn.LSCardActionAvailable(dexter, "Take a Jedi into hand"));
        scn.LSUseCardAction(dexter, "Take Obi-Wan into hand from Reserve Deck");
        assertTrue(LSMayChoose(scn, scn.GetLSCard("ben"))); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("luke"))); //test1
        scn.LSChooseCard(scn.GetLSCard("ben"));
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); ++i) {
            if (scn.LSAnyDecisionsAvailable())
                assertFalse(scn.LSCardActionAvailable(dexter)); //test2
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(scn.GetLSCard("ben"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("mace")); //test2
    }

    @Test
    public void DexterJettsterActionIsOptional() {
        var scn = DeployDexter(true);
        scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("mace"), scn.GetLSCard("dexter"));
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("ben"));
    }

    @Test
    public void DexterJettsterKeepsYourAliensHereInBattleDespiteStunningLeader() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("dexter"), scn.GetLSCard("wedge"), scn.GetDSCard("evazan"), scn.GetDSCard("fett"));
        scn.MoveCardsToDSHand(scn.GetDSCard("stunning"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(cantina, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("stunning"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("stunning"));
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("dexter")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("wedge")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("fett")));
    }
}
