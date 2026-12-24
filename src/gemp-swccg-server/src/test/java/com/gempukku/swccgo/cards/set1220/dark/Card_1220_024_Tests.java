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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooperL", "1_28");
                    put("combat", "1_105");
                    put("senator", "12_28");
                }},
                new HashMap<>() {{
                    put("ability", "1220_24");
                    put("barrier", "1_249");
                    put("plain", "1_168");
                    put("maintenance", "13_87");
                    put("armed", "108_6");
                    put("trooperD", "1_194");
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
    public void AbilityAbilityAbilityStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ability").getBlueprint();

        assertEquals("Ability, Ability, Ability", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AbilityAbilityAbilityDeploysOnTable() {
        var scn = GetScenario();
        var ability = scn.GetDSCard("ability");

        scn.StartGame();
        scn.MoveCardsToDSHand(ability);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(ability));
        scn.DSDeployCard(ability);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, ability);
    }

    @Test
    public void AbilityAbilityAbilityPreventsPlayingImperialBarrier() {
        var scn = GetScenario();
        var ability = scn.GetDSCard("ability");
        var barrier = scn.GetDSCard("barrier");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(ability);
        scn.MoveCardsToDSHand(barrier);
        scn.MoveCardsToLSHand(luke);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(luke));
        scn.LSPlayCard(luke);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertFalse(scn.DSPlayUsedInterruptAvailable(barrier));
    }

    private VirtualTableScenario YourBattle(String initiator) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ability"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooperD"), scn.GetLSCard("trooperL"));
        scn.SkipToTurn(initiator, 1);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("plain"), scn.GetDSCard("maintenance"), scn.GetDSCard("armed"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.InitiateBattle(initiator, site);
        return scn;
    }

    private boolean RetrievalOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("ability"), "Retrieve topmost character"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void AbilityAbilityAbilityRetrievesTopmostCharacterWithoutPermanentWeaponOrMaintenance() {
        var scn = YourBattle(VirtualTableScenario.DS);
        assertTrue(RetrievalOffered(scn));
        scn.DSUseCardAction(scn.GetDSCard("ability"), "Retrieve topmost character");
        scn.PassAllResponses();
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("maintenance")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("armed")));
        scn.DSChooseCard(scn.GetDSCard("plain"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("plain"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("maintenance"), scn.GetDSCard("armed"));
    }

    @Test
    public void AbilityAbilityAbilityRetrievalMayBeDeclined() {
        var scn = YourBattle(VirtualTableScenario.DS);
        assertTrue(RetrievalOffered(scn));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("plain"));
    }

    @Test
    public void AbilityAbilityAbilityDoesNotRetrieveWhenOpponentInitiatesBattle() {
        var scn = YourBattle(VirtualTableScenario.LS);
        assertFalse(RetrievalOffered(scn));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void AbilityAbilityAbilityPlacesCombatCardInOwnersLostPileForTopCardOfReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ability"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooperL"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ability")));
        scn.StackCardsFaceDownOn(scn.GetLSCard("trooperL"), scn.GetLSCard("combat"));
        scn.GetLSCard("combat").setCombatCard(true);
        scn.SkipToPhase(Phase.DEPLOY);
        var top = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(scn.GetDSCard("ability"), "Place a combat card in Lost Pile");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, top);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("combat"));
        assertEquals(scn.LS, scn.GetLSCard("combat").getZoneOwner());
    }

    @Test
    public void AbilityAbilityAbilityMakesOpponentsSenatorsDeployPlusTwoToo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ability"));
        assertEquals(scn.GetLSCard("senator").getBlueprint().getDeployCost() + 2, scn.GetDeployCost(scn.GetLSCard("senator")), scn.epsilon);
        assertEquals(scn.GetLSCard("trooperL").getBlueprint().getDeployCost(), scn.GetDeployCost(scn.GetLSCard("trooperL")), scn.epsilon);
    }
}
