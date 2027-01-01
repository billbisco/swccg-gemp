package com.gempukku.swccgo.cards.set1210.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1210_146_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("balanced", "1210_146");
                    put("corvette", "1_140");
                    put("cruiser", "9_79");
                    put("frigate", "9_80");
                    put("republic", "12_93"); // Republic Cruiser: a cruiser that is not a Star Cruiser
                    put("yavin4", "1_135");
                }},
                new HashMap<>() {{
                    put("maneuvers", "1_241");
                    put("dsTie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BalancedAttackStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("balanced").getBlueprint();

        assertEquals("Balanced Attack", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario AtYavin4(Phase phase, String... ships) {
        var scn = GetScenario();
        var yavin4 = scn.GetLSCard("yavin4");
        scn.StartGame();
        scn.MoveLocationToTable(yavin4);
        for (String ship : ships) {
            scn.MoveCardsToLocation(yavin4, scn.GetLSCard(ship));
        }
        scn.MoveCardsToLocation(yavin4, scn.GetDSCard("dsTie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("balanced"));
        scn.MoveCardsToDSHand(scn.GetDSCard("maneuvers"));
        scn.SkipToLSTurn(phase);
        return scn;
    }

    private void DeployFromReserveDeck(VirtualTableScenario scn, String name, String action, int reduction) {
        var balanced = scn.GetLSCard("balanced");
        var ship = scn.GetLSCard(name);
        scn.LSActivateForceCheat(8);
        scn.MoveCardsToTopOfLSReserveDeck(ship);
        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(balanced, action));
        scn.LSPlayCard(balanced, action);
        scn.PassAllResponses();
        scn.LSChooseCard(ship);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("yavin4"), ship);
        assertEquals(force - (ship.getBlueprint().getDeployCost() - reduction), scn.GetLSForcePileCount(), scn.epsilon);
        assertTrue(scn.GetLSUsedPile().contains(balanced));
    }

    @Test
    public void BalancedAttackDeploysFrigateMinusTwoToSameSystemAsCorvetteAndCruiser() {
        DeployFromReserveDeck(AtYavin4(Phase.DEPLOY, "corvette", "cruiser"), "frigate", "Deploy frigate", 2);
    }

    @Test
    public void BalancedAttackDeploysCruiserMinusThreeToSameSystemAsCorvetteAndFrigate() {
        DeployFromReserveDeck(AtYavin4(Phase.DEPLOY, "corvette", "frigate"), "cruiser", "Deploy cruiser", 3);
    }

    @Test
    public void BalancedAttackDeploysFrigateWithACruiserThatIsNotAStarCruiser() {
        DeployFromReserveDeck(AtYavin4(Phase.DEPLOY, "corvette", "republic"), "frigate", "Deploy frigate", 2);
    }

    @Test
    public void BalancedAttackDeploysACruiserThatIsNotAStarCruiser() {
        DeployFromReserveDeck(AtYavin4(Phase.DEPLOY, "corvette", "frigate"), "republic", "Deploy cruiser", 3);
    }

    @Test
    public void BalancedAttackDeploysAreNotOfferedWithoutBothOtherShips() {
        var scn = AtYavin4(Phase.DEPLOY, "corvette");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("balanced"), "Deploy frigate"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("balanced"), "Deploy cruiser"));
    }

    /** Light Side initiates battle at Yavin 4 and Dark Side plays Dark Maneuvers in the weapons segment. */
    private VirtualTableScenario DarkManeuversPlayedInBattle(String... ships) {
        var scn = AtYavin4(Phase.BATTLE, ships);
        var maneuvers = scn.GetDSCard("maneuvers");
        scn.LSInitiateBattle(scn.GetLSCard("yavin4"));
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(maneuvers));
        scn.DSPlayCard(maneuvers);
        scn.DSChooseCard(scn.GetDSCard("dsTie"));
        assertTrue(scn.LSDecisionAvailable("Dark Maneuvers"));
        return scn;
    }

    private void CancelDarkManeuvers(VirtualTableScenario scn) {
        var balanced = scn.GetLSCard("balanced");
        int power = scn.GetPower(scn.GetDSCard("dsTie"));
        assertTrue(scn.LSCardPlayAvailable(balanced));
        scn.LSPlayCard(balanced);
        scn.PassAllResponses();
        assertEquals(power, scn.GetPower(scn.GetDSCard("dsTie")));
        assertTrue(scn.GetLSUsedPile().contains(balanced));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("maneuvers")));
    }

    @Test
    public void BalancedAttackCancelsOpponentsInterruptDuringBattleWithCorvetteCruiserAndFrigate() {
        CancelDarkManeuvers(DarkManeuversPlayedInBattle("corvette", "cruiser", "frigate"));
    }

    @Test
    public void BalancedAttackCancelsOpponentsInterruptWithACruiserThatIsNotAStarCruiser() {
        CancelDarkManeuvers(DarkManeuversPlayedInBattle("corvette", "republic", "frigate"));
    }

    @Test
    public void BalancedAttackCancelIsNotOfferedWithoutAllThreeShipTypes() {
        var scn = DarkManeuversPlayedInBattle("corvette", "cruiser");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("balanced")));
    }
}
