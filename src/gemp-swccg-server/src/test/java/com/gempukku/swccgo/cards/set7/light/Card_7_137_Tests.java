package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Local Uprising / Liberation */
public class Card_7_137_Tests {
    private static final StartingSetup LOCAL_UPRISING = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_137");
                put("alderaan", "1_121");
                put("desert", "7_119");
                put("forest", "7_121");
                put("jungle", "7_122");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("desert"));
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("op1", "7_1"); // Alderaan Operative
                    put("op2", "7_1");
                    put("op3", "7_1");
                    put("op4", "7_1");
                    put("corelliaOp", "7_13");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("corridor", "1_284");
                    put("cantina", "1_290");
                }},
                20, 20,
                LOCAL_UPRISING, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LocalUprisingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("Local Uprising", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LocalUprisingDeploysPlanetSystemAndGenericSiteToIt() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("alderaan"), scn.GetLSCard("desert"));
        assertEquals("Alderaan", scn.gameState().getSubjugatedPlanet());
        assertEquals("Alderaan", scn.GetLSCard("desert").getPartOfSystem());
    }

    @Test
    public void LocalUprisingDeploysOneGenericSiteToSubjugatedPlanetInEachOfYourDeployPhases() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("jungle"), forest);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(objective, "Deploy site from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(forest);
        scn.LSExpectDecision("On which side");
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertEquals("Alderaan", forest.getPartOfSystem());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    private void PlaceOnAlderaan(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Alderaan", null).getFirst());
    }

    /**
     * A Rebel trooper is at each of three Alderaan sites (a matching operative adds no ability for control on its planet),
     * with an Alderaan Operative at this many of them; stops in Light Side's control phase.
     */
    private VirtualTableScenario OperativesAtSites(int sites) {
        var scn = GetScenario();
        String[] names = {"desert", "forest", "jungle"};
        scn.StartGame();
        PlaceOnAlderaan(scn, scn.GetLSCard("forest"));
        PlaceOnAlderaan(scn, scn.GetLSCard("jungle"));
        for (int i = 0; i < 3; i++) scn.MoveCardsToLocation(scn.GetLSCard(names[i]), scn.GetLSFiller(i + 1));
        for (int i = 0; i < sites; i++) scn.MoveCardsToLocation(scn.GetLSCard(names[i]), scn.GetLSCard("op" + (i + 1)));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void LocalUprisingFlipsIfMatchingOperativesControlThreeBattlegroundSites() {
        assertTrue(OperativesAtSites(3).GetLSCard("objective").isFlipped());
        assertFalse(OperativesAtSites(2).GetLSCard("objective").isFlipped());
    }

    @Test
    public void LiberationAddsToForfeitAndNextToAnImperialToPowerOfMatchingOperativesOnSubjugatedPlanet() {
        //test1: forfeit +2 on Alderaan, power +2 only with an Imperial
        //test2: nothing for another operative or elsewhere
        var front = OperativesAtSites(2);
        int power = front.GetPower(front.GetLSCard("op1"));
        int forfeit = front.GetForfeit(front.GetLSCard("op1"));

        var scn = OperativesAtSites(3);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetDSCard("vader"), scn.GetLSCard("corelliaOp"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetLSCard("op4"), scn.GetDSCard("tarkin"));
        assertEquals(power, scn.GetPower(scn.GetLSCard("op1"))); //test1
        assertEquals(forfeit + 2, scn.GetForfeit(scn.GetLSCard("op1")));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("op2")));
        assertEquals(forfeit + 2, scn.GetForfeit(scn.GetLSCard("op2")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("corelliaOp"))); //test2
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("corelliaOp")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("op4")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("op4")));
    }

    @Test
    public void LiberationReducesOpponentsForceDrainsByOne() {
        var scn = OperativesAtSites(3);
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(cantina);
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetLSIconsOnLocation(cantina) - 1, scn.GetForceDrainTotal());
    }

    /**
     * The Alderaan Operative of the Desert is in hand; Light Side deploys the given operative there with one card in its Lost
     * Pile. Returns whether the Objective may retrieve.
     */
    private boolean MayRetrieveAfterDeployingToDesert(VirtualTableScenario scn, String operative) {
        var objective = scn.GetLSCard("objective");
        var card = scn.GetLSCard(operative);
        scn.MoveCardsToLSHand(scn.GetLSCard("op1"));
        if (!operative.equals("op1")) scn.MoveCardsToLSHand(card);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(10));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.LSChooseCard(scn.GetLSCard("desert"));
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(objective, "Retrieve 1 Force")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void LiberationMayRetrieveOneForceWhenYouDeployMatchingOperativeToSubjugatedPlanet() {
        //test1: taken
        //test2: not for another operative
        var scn = OperativesAtSites(3);
        assertTrue(MayRetrieveAfterDeployingToDesert(scn, "op1"));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount()); //test1

        assertFalse(MayRetrieveAfterDeployingToDesert(OperativesAtSites(3), "corelliaOp")); //test2
    }

    @Test
    public void LiberationMayAddOneBattleDestinyOncePerBattleWithMatchingOperativeOnSubjugatedPlanet() {
        //test1: with an operative in the battle, once
        //test2: not in a battle elsewhere
        var scn = OperativesAtSites(3);
        var objective = scn.GetLSCard("objective");
        var desert = scn.GetLSCard("desert");
        scn.MoveCardsToLocation(desert, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(desert);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSUseCardAction(objective, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount()); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));

        var elsewhere = OperativesAtSites(3);
        var corridor = elsewhere.GetDSCard("corridor");
        elsewhere.MoveLocationToTable(corridor);
        elsewhere.MoveCardsToLocation(corridor, elsewhere.GetDSCard("vader"), elsewhere.GetLSCard("op4"));
        elsewhere.SkipToPhase(Phase.BATTLE);
        elsewhere.LSInitiateBattle(corridor);
        assertFalse(elsewhere.LSCardActionAvailable(elsewhere.GetLSCard("objective"))); //test2
    }

    @Test
    public void LiberationFlipsBackIfYouOccupyFewerThanTwoBattlegroundSitesOfSubjugatedPlanet() {
        var scn = OperativesAtSites(3);
        var objective = scn.GetLSCard("objective");
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("op1"), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("op2"), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(objective.isFlipped());
    }
}
