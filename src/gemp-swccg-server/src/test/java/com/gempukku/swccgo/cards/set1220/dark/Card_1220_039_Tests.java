package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("boba", "5_91");
                    put("slave", "7_301");
                    put("tarkin", "1_179");
                    put("system", "1_282");
                    put("domination", "1220_39");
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
    public void ImperialDominationStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("domination").getBlueprint();

        assertEquals("Imperial Domination", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImperialDominationDeploysOnTable() {
        var scn = GetScenario();
        var domination = scn.GetDSCard("domination");

        scn.StartGame();
        scn.MoveCardsToDSHand(domination);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(domination));
        scn.DSPlayCard(domination);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, domination);
    }

    private VirtualTableScenario ready(int opponentsLocations) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("domination"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (opponentsLocations > 1) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        }
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("trooper"), scn.GetDSCard("boba"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        return scn;
    }

    private static boolean offered(VirtualTableScenario scn, String text) {
        return scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(scn.GetDSCard("domination"), text);
    }

    private static void passUntilOffered(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 40 && !offered(scn, text); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(offered(scn, text));
    }

    @Test
    public void ImperialDominationRetrievesAnImperialWhenYouInitiateBattle() {
        var scn = ready(1);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        passUntilOffered(scn, "Retrieve an Imperial");
        scn.DSUseCardAction(scn.GetDSCard("domination"), "Retrieve an Imperial");
        scn.PassAllResponsesUntil("Choose card");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("boba")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("trooper"));
    }

    @Test
    public void ImperialDominationDoesNothingWhileYouOccupyFewerLocationsThanOpponent() {
        var scn = ready(2);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(offered(scn, ""));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ImperialDominationTakesAnImperialDrawnForBattleDestinyIntoHandAndRedraws() {
        var scn = ready(1);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tarkin"));
        passUntilBattleDestinyIsOffered(scn, scn.DS);
        scn.DSChooseYes();
        passUntilOffered(scn, "Take Imperial into hand");
        scn.DSUseCardAction(scn.GetDSCard("domination"), "Take Imperial into hand");
        scn.PassAllResponsesUntil("");
        assertInHand(scn.GetDSCard("tarkin"));
        assertEquals(5 + 1, scn.GetDSTotalDestiny()); // Vader adds 1
    }

    @Test
    public void ImperialDominationRetrievesAnImperialWhenYouWinABattleOpponentInitiated() {
        var scn = ready(1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        passUntilOffered(scn, "Retrieve an Imperial");
        assertTrue(scn.DSWonBattle());
    }

    private static void passUntilBattleDestinyIsOffered(VirtualTableScenario scn, String player) {
        for (int i = 0; i < 40 && !scn.DecisionAvailable(player, "battle destiny?"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.ExpectDecision(player, "battle destiny?");
    }

    private void isLostWhenYouHave(String key) {
        var scn = GetScenario();
        var domination = scn.GetDSCard("domination");
        var card = scn.GetDSCard(key);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToDSSideOfTable(domination);
        scn.MoveCardsToDSHand(card, scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);
        scn.DSDeployCard(scn.GetDSCard("trooper"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, domination);
        scn.LSPass();
        scn.DSDeployCard(card);
        scn.DSChooseCard(key.equals("slave") ? scn.GetDSCard("system") : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, domination);
    }

    @Test
    public void ImperialDominationIsLostWhenYouHaveANonImperialCharacterOrIndependentStarship() {
        isLostWhenYouHave("boba");
        isLostWhenYouHave("slave");
    }
}
