package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("no", "225_55");
                    put("leia", "5_7"); // Princess Leia ([Cloud City])
                    put("han", "1_11"); // Han Solo (not [Cloud City])
                    put("luke", "224_20"); // Son Of Skywalker ([Cloud City])
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("motti", "1_164");
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("fett", "5_91");
                    put("blaster", "1_317"); // Imperial Blaster
                    put("alter", "1_234");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void NoDisintegrationsStatsAreCorrect() {
        /**
         * Title: No Disintegrations!
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Dagobah, Cloud City, Virtual Set 25
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("no").getBlueprint();

        assertEquals("No Disintegrations!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("no"));
        return scn;
    }

    @Test
    public void NoDisintegrationsDeploysOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("no"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("no"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("no"));
    }

    private VirtualTableScenario ForfeitInBattle(boolean opponentsTurn, String rebel, String... dark) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(rebel));
        for (String card : dark) scn.MoveCardsToLocation(site, scn.GetDSCard(card));
        if (opponentsTurn) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
        } else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
        }
        for (int i = 0; i < 60 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard(rebel));
        for (int i = 0; i < 6 && !scn.DSDecisionAvailable("Choose effect") && scn.IsActiveBattle(); i++) Step(scn);
        return scn;
    }

    @Test
    public void NoDisintegrationsLetsOpponentCaptureAndSeizeCloudCityRebel() {
        var scn = ForfeitInBattle(true, "leia", "vader", "st1");
        assertTrue(scn.DSDecisionAvailable("Choose effect"));
        scn.DSChoose("Capture and seize");

        scn.PassAllResponses();

        assertTrue(scn.GetLSCard("leia").isCaptive());
    }

    @Test
    public void NoDisintegrationsLetsOpponentLoseTwoForceInstead() {
        var scn = ForfeitInBattle(true, "leia", "vader", "st1");
        int lost = scn.GetDSLostPileCount();
        scn.DSChoose("Lose 2 Force");
        for (int i = 0; i < 20 && scn.GetDSLostPileCount() < lost + 2; i++) Step(scn);
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertEquals(scn.GetLSCard("leia"), scn.GetTopOfLSLostPile());
    }

    @Test
    public void NoDisintegrationsNeedsOpponentsTurnWarriorAndCloudCityRebelOtherThanLuke() {
        //test1: your own turn; test2: no [Cloud City] icon; test3: Luke; test4: only a non-warrior there
        assertFalse(ForfeitInBattle(false, "leia", "vader", "st1").DSDecisionAvailable("Choose effect")); //test1
        assertFalse(ForfeitInBattle(true, "han", "vader", "st1").DSDecisionAvailable("Choose effect")); //test2
        assertFalse(ForfeitInBattle(true, "luke", "vader", "st1").DSDecisionAvailable("Choose effect")); //test3
        assertFalse(ForfeitInBattle(true, "leia", "motti", "emperor").DSDecisionAvailable("Choose effect")); //test4
    }

    private int CostToFire(boolean withEffect, String shooter, boolean vaderThere) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("no"));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard(shooter));
        if (vaderThere) scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("han"));
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void NoDisintegrationsMakesBountyHunterUseMoreForceToFireWeapon() {
        //test1: bounty hunter; test2: with Vader there; test3: not a bounty hunter
        int normal = CostToFire(false, "fett", false);
        assertEquals(normal + 1, CostToFire(true, "fett", false)); //test1
        assertEquals(normal + 2, CostToFire(true, "fett", true)); //test2
        assertEquals(normal, CostToFire(true, "st1", false)); //test3
    }

    @Test
    public void NoDisintegrationsIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }
}
