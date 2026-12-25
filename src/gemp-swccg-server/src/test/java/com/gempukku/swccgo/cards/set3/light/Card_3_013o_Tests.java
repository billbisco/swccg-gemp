package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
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

public class Card_3_013o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("derlin", "3_13o");
                    put("rebel", "1_28");
                    put("cantina", "1_128");
                    put("corridor", "3_58");
                    put("snowtrench", "3_63");
                }},
                new HashMap<>() {{
                    put("breached", "3_98");
                    put("local", "1_256");
                    put("officer", "3_92");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void MajorBrenDerlinPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("derlin").getBlueprint();

        assertEquals("Major Bren Derlin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** Light Side battles the Snowtrooper Officer at a Hoth site; is his 'react' offered? */
    private boolean MayReactTo(String battleSite, String troopersSite, boolean derlinOnHoth) {
        var scn = GetScenario();
        var derlin = scn.GetLSCard("derlin");
        var rebel = scn.GetLSCard("rebel");
        var corridor = scn.GetLSCard("corridor");
        var snowtrench = scn.GetLSCard("snowtrench");
        var officer = scn.GetDSCard("officer");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSCard(battleSite);
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(snowtrench);
        assertTrue(scn.IsAdjacentTo(corridor, snowtrench));
        scn.MoveCardsToLocation(site, officer, rebel);
        scn.MoveCardsToLocation(scn.GetLSCard(troopersSite), trooper);
        scn.MoveCardsToLocation(derlinOnHoth ? site : scn.GetLSStartingLocation(), derlin);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        return Offered(scn, VirtualTableScenario.DS, officer);
    }

    @Test
    public void MajorBrenDerlinPrintedPreventsOpponentsReactsToEchoSitesWhileOnHoth() {
        var scn = GetScenario();
        //test1: possible while he is not on Hoth
        //test2: not while he is
        //test3: still possible to a Hoth site that is not an Echo site
        assertTrue(MayReactTo("corridor", "snowtrench", false)); //test1
        assertFalse(MayReactTo("corridor", "snowtrench", true)); //test2
        assertTrue(MayReactTo("snowtrench", "corridor", true)); //test3
    }

    @Test
    public void MajorBrenDerlinPrintedPowerPlusOneAtCantinaOnly() {
        var scn = GetScenario();
        var derlin = scn.GetLSCard("derlin");
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), derlin);
        assertEquals(2, scn.GetPower(derlin));
        scn.MoveCardsToLocation(cantina, derlin);
        assertEquals(3, scn.GetPower(derlin));
    }

    @Test
    public void MajorBrenDerlinPrintedMayUseOneForceToCancelBreachedDefensesWhileOnHoth() {
        var scn = GetScenario();
        //test1: not while elsewhere
        //test2: from a Hoth site
        var derlin = scn.GetLSCard("derlin");
        var corridor = scn.GetLSCard("corridor");
        var breached = scn.GetDSCard("breached");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToDSSideOfTable(breached);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), derlin);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(derlin)); //test1
        scn.MoveCardsToLocation(corridor, derlin);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(derlin);
        scn.LSChooseCard(breached);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, breached); //test2
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void MajorBrenDerlinPrintedMayUseOneForceToCancelLocalTroubleWhileAtCantina() {
        var scn = GetScenario();
        var derlin = scn.GetLSCard("derlin");
        var cantina = scn.GetLSCard("cantina");
        var local = scn.GetDSCard("local");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, derlin, trooper, trooper2);
        scn.MoveCardsToDSHand(local);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSPlayCard(local);
        scn.DSChooseCards(trooper, trooper2);
        scn.DSChooseCard(derlin);
        assertTrue(Offered(scn, VirtualTableScenario.LS, derlin));
        scn.LSUseCardAction(derlin);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, local);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
