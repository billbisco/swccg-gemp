package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1115_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("collateral", "1115_41");
                    put("trooper", "1_194");
                    put("tarkin", "1_179");
                    put("dewback", "1210_80");
                    put("alone", "2_92");
                    put("civilian", "1_172");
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
    public void CollateralDamageStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("collateral").getBlueprint();

        assertEquals("Collateral Damage", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CollateralDamageAddsTwoBattleDestinyAndNoOpponentBattleDamageWhenInitiatingWithTrooperAndLeader() {
        var scn = GetScenario();
        var collateral = scn.GetDSCard("collateral");
        var trooper = scn.GetDSCard("trooper");
        var tarkin = scn.GetDSCard("tarkin");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, tarkin, luke);
        scn.MoveCardsToDSHand(collateral);
        scn.SkipToDSTurn(Phase.BATTLE);

        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("Battle just initiated"));
        assertTrue(scn.DSCardPlayAvailable(collateral));
        scn.DSPlayCard(collateral);
        scn.PassAllResponses();

        assertEquals(3, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.DS, false, true));
        assertTrue(scn.game().getModifiersQuerying().isTakesNoBattleDamage(scn.gameState(), scn.LS));
        assertInZone(Zone.USED_PILE, collateral);
    }

    @Test
    public void CollateralDamageIsNotOfferedWithoutTrooperAndLeader() {
        var scn = GetScenario();
        var collateral = scn.GetDSCard("collateral");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, luke);
        scn.MoveCardsToDSHand(collateral);
        scn.SkipToDSTurn(Phase.BATTLE);

        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(collateral));
    }

    @Test
    public void CollateralDamageDeploysDewbackFromReserveDeck() {
        var scn = GetScenario();
        var collateral = scn.GetDSCard("collateral");
        var dewback = scn.GetDSCard("dewback");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(collateral);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToTopOfDSReserveDeck(dewback);

        assertTrue(scn.DSCardPlayAvailable(collateral, "Deploy Dewback"));
        scn.DSPlayCard(collateral, "Deploy Dewback");
        for (int i = 0; i < 20; i++) {
            if (dewback.getZone() == Zone.AT_LOCATION) {
                break;
            }
            if (scn.DSHasCardChoiceAvailable(dewback)) {
                scn.DSChooseCard(dewback);
                continue;
            }
            if (scn.DSHasCardChoiceAvailable(site)) {
                scn.DSChooseCard(site);
                continue;
            }
            if (scn.LSGetDecision() != null) {
                scn.LSPass();
                continue;
            }
            if (scn.DSGetDecision() != null && scn.DSGetDecision().getText().toLowerCase().contains("optional")) {
                scn.DSPass();
                continue;
            }
            if (scn.DSDecisionAvailable("Choose Force")) {
                var force = scn.GetTopOfDSForcePile();
                if (force != null) {
                    scn.DSChooseCard(force);
                }
                continue;
            }
            break;
        }
        for (int i = 0; i < 10; i++) {
            if (collateral.getZone() == Zone.USED_PILE) {
                break;
            }
            if (scn.LSGetDecision() != null) {
                scn.LSPass();
                continue;
            }
            if (scn.DSGetDecision() != null && scn.DSGetDecision().getText().toLowerCase().contains("optional")) {
                scn.DSPass();
                continue;
            }
            break;
        }

        assertAtLocation(site, dewback);
        assertInZone(Zone.USED_PILE, collateral);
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

    private boolean OfferedWith(String... characters) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        for (String character : characters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard("collateral"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return Offered(scn, scn.DS, scn.GetDSCard("collateral"));
    }

    @Test
    public void CollateralDamageNeedsTheTrooperAndTheLeaderToBeTwoCharacters() {
        assertFalse(OfferedWith("alone"));
        assertFalse(OfferedWith("alone", "civilian"));
        assertTrue(OfferedWith("alone", "trooper"));
    }

    @Test
    public void CollateralDamageNeedsYouToInitiateTheBattle() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToDSHand(scn.GetDSCard("collateral"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("collateral")));
    }
}
