package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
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

/** Tempest Scout 2 */
public class Card_8_173_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "8_173"); // Tempest Scout 2
                    put("darkForest", "8_161"); // Endor: Dark Forest
                    put("marketplace", "12_176"); // Tatooine: Marketplace
                    put("marquand", "8_106"); // Major Marquand
                    put("veers", "3_87"); // General Veers
                    put("watts", "8_107"); // Navy Trooper
                    put("scout", "8_92"); // Biker Scout Trooper
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("8_164"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TempestScout2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tempest Scout 2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getArmor(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getLandspeed(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.SCOMP_LINK);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AT_ST);
        }});
    }

    /** The Force used to deploy Tempest Scout 2 to this site unpiloted. */
    private int GetForceUsed(boolean toEndor) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        var site = toEndor ? scn.GetDSStartingLocation() : scn.GetDSCard("marketplace");
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TempestScout2IsDeployMinusOneToEndor() {
        assertEquals(2 - 1, GetForceUsed(true));
        assertEquals(2, GetForceUsed(false));
    }

    private float GetImmunity(String pilot, String passenger) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot));
        if (passenger != null)
            scn.BoardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard(passenger));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card"));
    }

    @Test
    public void TempestScout2IsImmuneToAttritionLessThanThreeOnlyWhenMarquandIsPiloting() {
        assertEquals(3, GetImmunity("marquand", null), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("veers", null), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("veers", "marquand"), VirtualTableScenario.epsilon);
    }

    /** Watts may board Tempest Scout 2, which already carries these characters. */
    private boolean WattsMayDeployAboard(String... aboard) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        for (var character : aboard)
            scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard("watts"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("watts"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        return scn.DSHasCardChoiceAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void TempestScout2MayAddTwoPilotsOrPassengers() {
        assertTrue(WattsMayDeployAboard("marquand"));
        assertFalse(WattsMayDeployAboard("marquand", "veers"));
    }

    /** Light Side initiates a battle; Tempest Scout 2 is there, or at the adjacent site with only Marquand's troopers in the battle. */
    private VirtualTableScenario GetReactScenario(boolean vehicleInBattle) {
        var scn = GetScenario();
        var battleSite = scn.GetDSStartingLocation();
        var adjacentSite = scn.GetDSCard("darkForest");
        scn.StartGame();
        scn.MoveLocationToTable(adjacentSite);
        assertTrue(scn.IsAdjacentTo(battleSite, adjacentSite));
        scn.MoveCardsToLocation(battleSite, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(adjacentSite, scn.GetDSCard("scout"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(vehicleInBattle ? battleSite : adjacentSite, scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("marquand"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(battleSite);
        return scn;
    }

    @Test
    public void TempestScout2MayMoveAsReact() {
        var scn = GetReactScenario(false);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSExpectDecision("before regular move");
        scn.DSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("card"), scn.GetDSCard("marquand")));
        assertEquals(1, force - scn.GetDSForcePileCount());
    }

    @Test
    public void TempestScout2YourScoutsMayMoveHereAsReact() {
        var scn = GetReactScenario(true);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Move scout as a 'react'");
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("scout"));
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("scout")));
        assertAtLocation(scn.GetDSCard("darkForest"), scn.GetDSCard("trooper"));
    }

    @Test
    public void TempestScout2YourScoutsMayNotMoveElsewhereAsReact() {
        var scn = GetReactScenario(false);
        scn.DSExpectDecision("Battle just initiated");
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Move scout as a 'react'"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("scout")));
    }
}
