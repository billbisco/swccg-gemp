package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1106_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hopping", "1106_10");
                    put("threepio", "1_5");
                    put("maker", "1_114");
                    put("savrip", "1_55");
                    put("sandcrawler", "1_148");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("cantina", "1_290");
                    put("saber", "1_324");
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
    public void HoppingMadStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hopping").getBlueprint();

        assertEquals("Hopping Mad", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void HoppingMadDeploysOnNonEpisodeIC3PO() {
        var scn = GetScenario();
        var hopping = scn.GetLSCard("hopping");
        var threepio = scn.GetLSCard("threepio");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, threepio);
        scn.MoveCardsToLSHand(hopping);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(hopping));
        scn.LSPlayCard(hopping);
        scn.LSChooseCard(threepio);
        scn.PassAllResponses();
        assertEquals(threepio, hopping.getAttachedTo());
    }

    @Test
    public void HoppingMadTakesThankTheMakerFromReserveDeck() {
        var scn = GetScenario();
        var hopping = scn.GetLSCard("hopping");
        var threepio = scn.GetLSCard("threepio");
        var maker = scn.GetLSCard("maker");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, threepio);
        scn.AttachCardsTo(threepio, hopping);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(maker);
        assertTrue(scn.LSCardActionAvailable(hopping, "Take card into hand from Reserve Deck"));
        scn.LSUseCardAction(hopping, "Take card into hand from Reserve Deck");
        int safety = 0;
        while (safety++ < 16 && !scn.LSHasCardChoiceAvailable(maker)) {
            if (scn.DSGetDecision() != null) {
                scn.DSPass();
            }
            else if (scn.LSGetDecision() != null) {
                scn.LSPass();
            }
            else {
                break;
            }
        }
        scn.LSChooseCard(maker);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, maker);
    }

    @Test
    public void HoppingMadMakesSavripImmuneToAlterWhileC3POAtBattleground() {
        var scn = GetScenario();
        var hopping = scn.GetLSCard("hopping");
        var threepio = scn.GetLSCard("threepio");
        var savrip = scn.GetLSCard("savrip");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, threepio);
        scn.AttachCardsTo(threepio, hopping);
        scn.MoveCardsToLSSideOfTable(savrip);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), savrip, Title.Alter));
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void HoppingMadMakesThankTheMakerAUsedInterruptThatNeedsDrainOfThree() {
        var scn = DrainedOfThree(true);
        var maker = scn.GetLSCard("maker");
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(maker);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, maker);
    }

    @Test
    public void HoppingMadAbsentLeavesThankTheMakerNeedingDrainOfFive() {
        var scn = DrainedOfThree(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("maker")));
    }

    private VirtualTableScenario DrainedOfThree(boolean hoppingMad) {
        var scn = GetScenario();
        scn.StartGame();
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"));
        if (hoppingMad)
            scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetLSCard("hopping"));
        scn.MoveCardsToLSHand(scn.GetLSCard("maker"));
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(cantina);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("saber")));
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetForceDrainTotal());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        return scn;
    }

    @Test
    public void HoppingMadDoesNotProtectSavripWhileC3poIsInsideEnclosedVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        var savrip = scn.GetLSCard("savrip");
        scn.MoveCardsToLSSideOfTable(savrip);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("sandcrawler"), scn.GetLSCard("threepio"));
        scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetLSCard("hopping"));
        var querying = scn.game().getModifiersQuerying();
        assertTrue(querying.isImmuneToCardTitle(scn.gameState(), savrip, Title.Alter));
        scn.MoveCardsToLSHand(scn.GetLSCard("threepio"));
        scn.BoardAsPassenger(scn.GetLSCard("sandcrawler"), scn.GetLSCard("threepio"));
        scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetLSCard("hopping"));
        assertFalse(querying.isImmuneToCardTitle(scn.gameState(), savrip, Title.Alter));
    }
}
