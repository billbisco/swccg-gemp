package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beezer", "8_4");
                    put("vaporator", "1_41");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("page", "8_10");
                }},
                new HashMap<>() {{
                    put("scout", "3_156");
                    put("stormtrooper", "1_194");
                    put("camp", "1_292");
                    put("scanning", "1_266");
                    put("vader", "1_168");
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
    public void CorporalBeezerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("beezer").getBlueprint();

        assertEquals("Corporal Beezer", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void CorporalBeezerPreventsOpponentFromReactingToSameSite() {
        for (String rebel : new String[]{"beezer", "trooper"}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
            scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("scout"));
            scn.MoveCardsToLocation(site, scn.GetLSCard(rebel), scn.GetDSCard("stormtrooper"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(3);
            scn.LSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            assertEquals(rebel.equals("trooper"), Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("scout")));
        }
    }

    @Test
    public void CorporalBeezerMakesLowAbilityAndEndorRebelsImmuneToScanningCrew() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (onTable)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("beezer"));
            var query = scn.game().getModifiersQuerying();
            assertEquals(onTable, query.isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("trooper"), Title.Scanning_Crew));
            assertEquals(onTable, query.isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("page"), Title.Scanning_Crew));
            assertFalse(query.isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Scanning_Crew));
        }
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

    @Test
    public void CorporalBeezerDeploysDeviceToSameLocationOncePerDeployPhase() {
        var scn = GetScenario();
        var beezer = scn.GetLSCard("beezer");
        var vaporator = scn.GetLSCard("vaporator");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(site, beezer);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(vaporator, scn.GetLSCard("luke"));
        scn.LSUseCardAction(beezer);
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(vaporator);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, vaporator));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(beezer));
    }
}
