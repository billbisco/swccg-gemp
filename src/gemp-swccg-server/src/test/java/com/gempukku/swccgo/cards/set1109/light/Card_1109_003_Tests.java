package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1109_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chirpa", "1109_3");
                    put("catapult", "8_88");
                    put("spearman", "8_12");
                    put("forest", "8_69");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("barrier", "1_249");
                    put("walker", "8_171");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chirpa").getBlueprint();
        assertEquals("Chief Chirpa", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var chirpa = scn.GetLSCard("chirpa");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, chirpa);
        assertTrue(chirpa.getZone() == Zone.AT_LOCATION || chirpa.getZone() == Zone.ATTACHED);
    }

    @Test
    public void ChiefChirpaMayNotBeTargetedByOpponentWeapon() {
        var scn = GetScenario();
        var chirpa = scn.GetLSCard("chirpa");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, chirpa, trooper);
        scn.AttachCardsTo(trooper, blaster);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(blaster, "Fire"));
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
    public void ChiefChirpaDeploysOnlyOnEndorAndMayNotBeTargetedByOpponentsInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        var chirpa = scn.GetLSCard("chirpa");
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToHand(chirpa, scn.GetDSCard("barrier"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        scn.LSDeployCard(chirpa);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("forest"));
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("barrier")));
        assertAtLocation(scn.GetLSCard("forest"), chirpa);
    }

    @Test
    public void ChiefChirpaMakesEwoksOnEndorPowerPlusOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("spearman"));
        int power = scn.GetPower(scn.GetLSCard("spearman"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("chirpa"));
        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("spearman")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("chirpa")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("spearman"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("spearman")));
    }

    private void CatapultFiresAtTrooper(boolean chirpa) {
        var scn = GetScenario();
        scn.StartGame();
        var forest = scn.GetLSCard("forest");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("catapult"), scn.GetLSCard("spearman"), scn.GetDSCard("trooper"), scn.GetDSCard("walker"));
        if (chirpa)
            scn.MoveCardsToLocation(forest, scn.GetLSCard("chirpa"));
        scn.LSStartBattleAndSkipToWeaponsSegment(forest);
        scn.PrepareLSDestiny(5);
        System.out.println("DBGk "+scn.GetAvailableActions(scn.LS));
        scn.LSUseCardAction(scn.GetLSCard("catapult"), "Fire");
        assertEquals(chirpa, scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        assertEquals(!chirpa, scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        if (chirpa) {
            scn.LSChooseCard(scn.GetDSCard("trooper"));
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("trooper"));
        }
    }

    @Test
    public void ChiefChirpaLetsEwokCatapultMakeCharacterLost() {
        CatapultFiresAtTrooper(true);
    }

    @Test
    public void ChiefChirpaAbsentLimitsEwokCatapultToVehiclesWithArmor() {
        CatapultFiresAtTrooper(false);
    }
}
