package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "216_35"); // Lando, Hero of the Rebellion (Resistance Agent)
                    put("trooper", "1_28");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("mitaka", "208_33");
                    put("kylo", "204_43"); // Kylo Ren
                    put("vader", "1_168");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LieutenantDopheldMitakaStatsAreCorrect() {
        /**
         * Title: Lieutenant Dopheld Mitaka
         * Side: Dark
         * Type: First Order
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: First Order, Episode Vii, Pilot, Virtual Set 8
         * Set: Virtual Set 8
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("mitaka").getBlueprint();

        assertEquals("Lieutenant Dopheld Mitaka", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void LieutenantDopheldMitakaAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("mitaka"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int Cost(String companion) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(companion));
        scn.MoveCardsToDSHand(scn.GetDSCard("mitaka"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("mitaka"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mitaka"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void LieutenantDopheldMitakaDeploysMinusTwoToLocationOfKylo() {
        assertEquals(0, Cost("kylo"));
        assertEquals(2, Cost("vader"));
    }

    @Test
    public void LieutenantDopheldMitakaIsForfeitMinusTwoWithKylo() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mitaka"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("kylo"));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("mitaka")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("mitaka")));
    }

    private VirtualTableScenario DeployPhase(boolean kyloHere) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mitaka"));
        scn.MoveCardsToLocation(kyloHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("kylo"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("lando"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("mitaka"), "Relocate Kylo"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void LieutenantDopheldMitakaMayRelocateKyloFromHereToSiteOfResistanceAgent() {
        //test1: only to the site of a Resistance Agent; test2: for free
        var scn = DeployPhase(true);
        scn.DSUseCardAction(scn.GetDSCard("mitaka"), "Relocate Kylo");
        scn.DSChooseCard(scn.GetDSCard("kylo"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation())); //test1
        scn.DSChooseCard(scn.GetLSCard("dunes"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("dunes"), scn.GetDSCard("kylo")); //test2
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mitaka"));
    }

    @Test
    public void LieutenantDopheldMitakaDoesNotRelocateKyloFromElsewhere() {
        var scn = DeployPhase(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("mitaka"), "Relocate Kylo"));
    }
}
