package com.gempukku.swccgo.cards.set7.dark;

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

/** Imperial Occupation / Imperial Control */
public class Card_7_298_Tests {
    private static final StartingSetup IMPERIAL_OCCUPATION = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_298");
                put("dantooine", "1_282");
                put("desert", "7_281");
                put("forest", "7_284");
                put("jungle", "7_285");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCard(scn.GetDSCard("desert"));
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("op1", "7_174"); // Dantooine Operative
                    put("op2", "7_174");
                    put("op3", "7_174");
                    put("op4", "7_174");
                    put("corulagOp", "7_173");
                    put("corridor", "1_284");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, IMPERIAL_OCCUPATION,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialOccupationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Imperial Occupation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
    public void ImperialOccupationDeploysPlanetSystemAndGenericSiteToIt() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("dantooine"), scn.GetDSCard("desert"));
        assertEquals("Dantooine", scn.gameState().getRenegadePlanet());
        assertEquals("Dantooine", scn.GetDSCard("desert").getPartOfSystem());
    }

    @Test
    public void ImperialOccupationDeploysOneGenericSiteToRenegadePlanetInEachOfYourDeployPhases() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("corridor"), scn.GetDSCard("jungle"), forest);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Deploy site from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(forest);
        scn.DSExpectDecision("On which side");
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertEquals("Dantooine", forest.getPartOfSystem());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    private void PlaceOnDantooine(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Dantooine", null).getFirst());
    }

    /**
     * A stormtrooper is at each of three Dantooine sites (a matching operative adds no ability for control on its planet),
     * with a Dantooine Operative at this many of them; stops in Dark Side's control phase.
     */
    private VirtualTableScenario OperativesAtSites(int sites) {
        var scn = GetScenario();
        String[] names = {"desert", "forest", "jungle"};
        scn.StartGame();
        PlaceOnDantooine(scn, scn.GetDSCard("forest"));
        PlaceOnDantooine(scn, scn.GetDSCard("jungle"));
        for (int i = 0; i < 3; i++) scn.MoveCardsToLocation(scn.GetDSCard(names[i]), scn.GetDSFiller(i + 1));
        for (int i = 0; i < sites; i++) scn.MoveCardsToLocation(scn.GetDSCard(names[i]), scn.GetDSCard("op" + (i + 1)));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ImperialOccupationFlipsIfMatchingOperativesControlThreeBattlegroundSites() {
        assertTrue(OperativesAtSites(3).GetDSCard("objective").isFlipped());
        assertFalse(OperativesAtSites(2).GetDSCard("objective").isFlipped());
    }

    @Test
    public void ImperialControlAddsToForfeitAndNextToARebelToPowerOfMatchingOperativesOnRenegadePlanet() {
        //test1: forfeit +2 on Dantooine, power +2 only with a Rebel
        //test2: nothing for another operative or elsewhere
        var front = OperativesAtSites(2);
        int power = front.GetPower(front.GetDSCard("op1"));
        int forfeit = front.GetForfeit(front.GetDSCard("op1"));

        var scn = OperativesAtSites(3);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("luke"), scn.GetDSCard("corulagOp"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("op4"), scn.GetLSCard("han"));
        assertEquals(power, scn.GetPower(scn.GetDSCard("op1"))); //test1
        assertEquals(forfeit + 2, scn.GetForfeit(scn.GetDSCard("op1")));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("op2")));
        assertEquals(forfeit + 2, scn.GetForfeit(scn.GetDSCard("op2")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("corulagOp"))); //test2
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("corulagOp")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("op4")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("op4")));
    }

    @Test
    public void ImperialControlReducesOpponentsForceDrainsByOne() {
        var scn = OperativesAtSites(3);
        var corridor = scn.GetDSCard("corridor");
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corridor);
        scn.PassForceDrainStartResponses();
        //1 icon and +1 from the site's own text
        assertEquals(1 + 1 - 1, scn.GetForceDrainTotal());
    }

    /**
     * The Dantooine Operative of the Desert is in hand; Dark Side deploys the given operative there with one card in its Lost
     * Pile. Returns whether the Objective may retrieve.
     */
    private boolean MayRetrieveAfterDeployingToDesert(VirtualTableScenario scn, String operative) {
        var objective = scn.GetDSCard("objective");
        var card = scn.GetDSCard(operative);
        scn.MoveCardsToDSHand(scn.GetDSCard("op1"));
        if (!operative.equals("op1")) scn.MoveCardsToDSHand(card);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(10));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(scn.GetDSCard("desert"));
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(objective, "Retrieve 1 Force")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ImperialControlMayRetrieveOneForceWhenYouDeployMatchingOperativeToRenegadePlanet() {
        //test1: taken
        //test2: not for another operative
        var scn = OperativesAtSites(3);
        assertTrue(MayRetrieveAfterDeployingToDesert(scn, "op1"));
        scn.DSUseCardAction(scn.GetDSCard("objective"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSLostPileCount()); //test1

        assertFalse(MayRetrieveAfterDeployingToDesert(OperativesAtSites(3), "corulagOp")); //test2
    }

    @Test
    public void ImperialControlMayAddOneBattleDestinyOncePerBattleWithMatchingOperativeOnRenegadePlanet() {
        //test1: with an operative in the battle, once
        //test2: not in a battle elsewhere
        var scn = OperativesAtSites(3);
        var objective = scn.GetDSCard("objective");
        var desert = scn.GetDSCard("desert");
        scn.MoveCardsToLocation(desert, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(desert);
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSUseCardAction(objective, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective));

        var elsewhere = OperativesAtSites(3);
        var corridor = elsewhere.GetDSCard("corridor");
        elsewhere.MoveLocationToTable(corridor);
        elsewhere.MoveCardsToLocation(corridor, elsewhere.GetLSCard("luke"), elsewhere.GetDSCard("op4"));
        elsewhere.SkipToPhase(Phase.BATTLE);
        elsewhere.DSInitiateBattle(corridor);
        assertFalse(elsewhere.DSCardActionAvailable(elsewhere.GetDSCard("objective"))); //test2
    }

    @Test
    public void ImperialControlFlipsBackIfYouOccupyFewerThanTwoBattlegroundSitesOfRenegadePlanet() {
        var scn = OperativesAtSites(3);
        var objective = scn.GetDSCard("objective");
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("op1"), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("op2"), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(objective.isFlipped());
    }
}
