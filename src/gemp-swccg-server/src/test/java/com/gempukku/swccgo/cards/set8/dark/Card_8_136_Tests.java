package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_136_Tests {
    protected VirtualTableScenario GetScenario() { return GetScenario(StartingSetup.DeclineDSStartingInterrupt); }

    protected VirtualTableScenario GetScenario(StartingSetup startingInterrupt) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("readiness", "8_136");
                    put("vader", "1_168");
                    put("camp", "1_292");
                    put("landingsite", "11_92");
                    put("plaza", "7_270");
                    put("city", "7_288");
                    put("street", "7_291");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                startingInterrupt,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CombatReadinessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("readiness").getBlueprint();

        assertEquals("Combat Readiness", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CombatReadinessUsedDrawsDestinyAndActivatesUpToThatMuchForceWhenBattleWasJustInitiated() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var readiness = scn.GetDSCard("readiness");
        var vader = scn.GetDSCard("vader");
        //test1: up to 3
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        scn.MoveCardsToDSHand(readiness);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        assertTrue(Offered(scn, VirtualTableScenario.DS, readiness));
        scn.DSPlayUsedInterrupt(readiness);
        scn.PrepareDSDestiny(3);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose amount of Force to activate");
        assertEquals(3, scn.DSGetChoiceMax()); //test1
        int force = scn.GetDSForcePileCount();
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, readiness);
    }

    @Test
    public void CombatReadinessUsedIsNotPlayableOutsideBattle() {
        var scn = GetScenario();
        var readiness = scn.GetDSCard("readiness");

        scn.StartGame();
        scn.MoveCardsToDSHand(readiness);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(readiness));
    }

    /** Dark Side chooses Combat Readiness as its Starting Interrupt (Marketplace is its starting location) and picks the site. */
    private VirtualTableScenario StartWithCombatReadiness(String site) {
        var scn = GetScenario(new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return new HashMap<>(); }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.DSExpectDecision("Choose starting interrupt");
                scn.DSChooseCard(scn.GetDSCard("readiness"));
                scn.PassAllResponses();
                assertTrue(Selectable(scn, VirtualTableScenario.DS, scn.GetDSCard("camp")));
                assertTrue(Selectable(scn, VirtualTableScenario.DS, scn.GetDSCard("city")));
                assertFalse(Selectable(scn, VirtualTableScenario.DS, scn.GetDSCard("landingsite")));
                assertFalse(Selectable(scn, VirtualTableScenario.DS, scn.GetDSCard("plaza")));
                scn.DSChooseCard(scn.GetDSCard(site));
                scn.DSChoose("Left");
                if (site.equals("city")) {
                    scn.DSChooseCard(scn.GetDSCard("street"));
                    scn.DSChoose("Left");
                }
            }
        });
        scn.StartGame();
        return scn;
    }

    @Test
    public void CombatReadinessStartingDeploysOneBattlegroundSiteRelatedToStartingLocation() {
        var scn = GetScenario();
        //test1: a battleground site related to Marketplace (checked while choosing)
        //test2: the Interrupt goes to the Reserve Deck
        scn = StartWithCombatReadiness("camp");
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("camp")); //test1
        assertTrue(scn.GetDSReserveDeck().contains(scn.GetDSCard("city")));
        assertTrue(scn.GetDSReserveDeck().contains(scn.GetDSCard("readiness"))); //test2
    }

    @Test
    public void CombatReadinessStartingDeploysTwoGenericSitesRelatedToStartingLocation() {
        var scn = GetScenario();
        scn = StartWithCombatReadiness("city");
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("city"), scn.GetDSCard("street"));
        assertTrue(scn.GetDSReserveDeck().contains(scn.GetDSCard("camp")));
        assertTrue(scn.GetDSReserveDeck().contains(scn.GetDSCard("readiness")));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
