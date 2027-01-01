package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_071_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("whaaaaaooow", "4_71");
                    put("trooper", "1_28");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("rancor", "6_139");
                    put("stormtrooper", "1_194");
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
    public void WHAAAAAAAAAOOOOWStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("whaaaaaooow").getBlueprint();

        assertEquals("WHAAAAAAAAAOOOOW!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Rancor attacks the only other character at Marketplace; the Lars' Moisture Farm is adjacent (or not on table). Is the Interrupt offered? */
    private boolean OfferedAfterDefeat(VirtualTableScenario scn, PhysicalCardImpl victim, boolean adjacentSite) {
        var whaaaaaooow = scn.GetLSCard("whaaaaaooow");
        var farm = scn.GetLSCard("farm");
        var rancor = scn.GetDSCard("rancor");
        scn.StartGame();
        if (adjacentSite) scn.MoveLocationToTable(farm);
        scn.MoveCardsToLSHand(whaaaaaooow);
        scn.SkipToLSTurn();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rancor, victim);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(rancor, "attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        boolean offered = Offered(scn, VirtualTableScenario.LS, whaaaaaooow);
        return offered;
    }

    @Test
    public void WHAAAAAAAAAOOOOWHurlsYourDefeatedCharacterToAdjacentSiteInsteadOfBeingEaten() {
        var scn = GetScenario();
        var whaaaaaooow = scn.GetLSCard("whaaaaaooow");
        var trooper = scn.GetLSCard("trooper");
        var farm = scn.GetLSCard("farm");

        assertTrue(OfferedAfterDefeat(scn, scn.GetLSCard("trooper"), true));
        scn.LSPlayCard(whaaaaaooow);
        scn.LSChooseCard(farm);
        scn.PassAllResponses();
        assertAtLocation(farm, trooper);
        assertInZone(Zone.TOP_OF_USED_PILE, whaaaaaooow);
    }

    @Test
    public void WHAAAAAAAAAOOOOWMayBeDeclined() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");

        assertTrue(OfferedAfterDefeat(scn, scn.GetLSCard("trooper"), true));
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper);
    }

    @Test
    public void WHAAAAAAAAAOOOOWIsNotPlayableWithoutAdjacentSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");

        assertFalse(OfferedAfterDefeat(scn, scn.GetLSCard("trooper"), false));
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper);
    }

    @Test
    public void WHAAAAAAAAAOOOOWDoesNotSaveOpponentsCharacter() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");

        assertFalse(OfferedAfterDefeat(scn, scn.GetDSCard("stormtrooper"), true));
        assertInZone(Zone.TOP_OF_LOST_PILE, stormtrooper);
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
