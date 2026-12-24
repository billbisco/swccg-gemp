package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "221_69");
                    put("quigon", "11_10");
                    put("padawan", "11_6"); // Obi-Wan Kenobi, Padawan Learner ([Episode I])
                    put("oldObi", "1_21"); // Obi-Wan Kenobi (not [Episode I])
                    put("luke", "1_19");
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("spy", "6_103"); // Fozec
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void QuiGonJinnsLightsaberStatsAreCorrect() {
        /**
         * Title: Qui-Gon Jinn's Lightsaber
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Icons: Weapon, Tatooine, Episode I, Virtual Set 21
         * Keywords: Lightsaber
         * Persona: Quigon Jinns Lightsaber
         * Set: Virtual Set 21
         * Lore: Qui-Gon was forced to defend himself when Darth Maul tracked them down on Tatooine. He was barely able to escape, in order to fight another day.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Qui-Gon Jinn's Lightsaber", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals("Qui-Gon was forced to defend himself when Darth Maul tracked them down on Tatooine. He was barely able to escape, in order to fight another day.", card.getLore());
        assertTrue(card.hasPersona(Persona.QUIGON_JINNS_LIGHTSABER));
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void QuiGonJinnsLightsaberDeploysOnQuiGonOrEpisodeIObiWan() {
        for (String obiwan : new String[]{"padawan", "oldObi"}) {
            var scn = Start();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetLSCard(obiwan), scn.GetLSCard("luke"));
            scn.MoveCardsToLSHand(scn.GetLSCard("saber"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(scn.GetLSCard("saber"));
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("quigon")));
            assertEquals(obiwan.equals("padawan"), scn.LSHasCardChoiceAvailable(scn.GetLSCard(obiwan)));
            assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        }
    }

    @Test
    public void QuiGonJinnsLightsaberMayAddOneToForceDrainWherePresent() {
        //test1: taken; test2: declined; test3: not at another site
        for (int way = 1; way <= 3; way++) {
            var scn = Start();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(way == 3 ? scn.GetLSStartingLocation() : site, scn.GetLSCard("quigon"));
            scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("saber"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
            if (way < 3) PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Add 1 to Force drain");
            else assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Add 1 to Force drain")); //test3
            if (way == 1) scn.LSUseCardAction(scn.GetLSCard("saber"), "Add 1 to Force drain");
            scn.PassAllResponses();
            assertEquals(way == 1 ? 2 : 1, scn.GetForceDrainTotal()); //test1 test2
        }
    }

    private VirtualTableScenario Fire(int destiny1, int destiny2) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.PrepareLSDestiny(destiny1);
        scn.PrepareLSDestiny(destiny2);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void QuiGonJinnsLightsaberHitsWithForfeitZeroIfTotalDestinyAboveDefenseValue() {
        //test1: 7 > 6 hits, forfeit 0; test2: 6 does not
        var scn = Fire(3, 4);
        assertTrue(scn.GetDSCard("vader").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        scn = Fire(3, 3);
        assertFalse(scn.GetDSCard("vader").isHit()); //test2
        assertTrue(scn.GetForfeit(scn.GetDSCard("vader")) > 0);
    }

    private Zone UndercoverSpyWithLightsaberAt(boolean junkyard, boolean lightSpy) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
        var site = junkyard ? scn.GetLSCard("junkyard") : scn.GetDSStartingLocation();
        PhysicalCardImpl spy = lightSpy ? scn.GetLSCard("leia") : scn.GetDSCard("spy");
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), spy);
        scn.MakeCardGoUndercover(spy);
        assertTrue(spy.isUndercover());
        scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("saber"));
        for (int i = 0; i < 6 && spy.getZone() == Zone.AT_LOCATION; i++) Step(scn);
        return spy.getZone();
    }

    @Test
    public void QuiGonJinnsLightsaberMakesUndercoverSpiesAtWattosJunkyardLost() {
        //test1: opponent's spy; test2: your own spy; test3: not at another site
        assertEquals(Zone.TOP_OF_LOST_PILE, UndercoverSpyWithLightsaberAt(true, false)); //test1
        assertEquals(Zone.TOP_OF_LOST_PILE, UndercoverSpyWithLightsaberAt(true, true)); //test2
        assertEquals(Zone.AT_LOCATION, UndercoverSpyWithLightsaberAt(false, false)); //test3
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
