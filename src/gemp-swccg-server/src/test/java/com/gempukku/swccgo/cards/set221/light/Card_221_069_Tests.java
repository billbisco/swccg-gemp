package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "221_69");
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("obiwanI", "11_6"); // Obi-Wan Kenobi, Padawan Learner ([Episode I])
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19");
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("spy", "1_163"); // 5D6-RA-7 (spy)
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
        for (String name : List.of("quigon", "obiwanI", "obiwan", "luke")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(name));
            scn.MoveCardsToLSHand(scn.GetLSCard("saber"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(name.equals("quigon") || name.equals("obiwanI"), scn.LSDeployAvailable(scn.GetLSCard("saber")));
        }
    }

    private int DrainWith(boolean add) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"));
        scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Add 1");
        if (add) scn.LSUseCardAction(scn.GetLSCard("saber"), "Add 1");
        for (int i = 0; i < 8 && !scn.AwaitingDSForceLossPayment(); i++) Step(scn);
        return scn.GetForceDrainTotal();
    }

    @Test
    public void QuiGonJinnsLightsaberMayAddOneToForceDrain() {
        assertEquals(DrainWith(false) + 1, DrainWith(true));
    }

    private boolean HitsVader(int first, int second) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Fire");
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        int pile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertEquals(pile, scn.GetLSForcePileCount());
        assertEquals(scn.GetDSCard("vader").isHit() ? 0 : 8, scn.GetForfeit(scn.GetDSCard("vader")));
        return scn.GetDSCard("vader").isHit();
    }

    @Test
    public void QuiGonJinnsLightsaberHitsWhenTwoDestinyExceedDefenseValue() {
        //test1: total 7 > 6, forfeit = 0; test2: total 6 is not enough
        assertTrue(HitsVader(3, 4)); //test1
        assertFalse(HitsVader(3, 3)); //test2
    }

    private boolean MayFire(String user) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(user), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard(user), scn.GetLSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Fire", scn::IsReachedPowerSegment);
    }

    @Test
    public void QuiGonJinnsLightsaberMayBeUsedOnlyByQuiGonOrEpisodeIObiWan() {
        assertTrue(MayFire("quigon"));
        assertTrue(MayFire("obiwanI"));
        assertFalse(MayFire("obiwan"));
    }

    private VirtualTableScenario WithSpyAt(PhysicalCardImpl site, PhysicalCardImpl spySite, VirtualTableScenario scn) {
        scn.MoveCardsToLocation(spySite, scn.GetDSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetDSCard("spy"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void QuiGonJinnsLightsaberMakesUndercoverSpiesLostAtWattosJunkyard() {
        //test1: undercover spy here; test2: other characters stay; test3: elsewhere; test4: spy at another site
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
        WithSpyAt(scn.GetLSCard("junkyard"), scn.GetLSCard("junkyard"), scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("spy")); //test1
        assertAtLocation(scn.GetLSCard("junkyard"), scn.GetDSCard("st1")); //test2
        scn = Start();
        WithSpyAt(scn.GetDSStartingLocation(), scn.GetDSStartingLocation(), scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("spy")); //test3
        scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
        WithSpyAt(scn.GetLSCard("junkyard"), scn.GetDSStartingLocation(), scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("spy")); //test4
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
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
