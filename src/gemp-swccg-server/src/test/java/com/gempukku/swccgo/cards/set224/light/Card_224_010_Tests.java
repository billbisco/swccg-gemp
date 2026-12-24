package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("valance", "224_10");
                    put("blaster", "1_152");
                    put("luke", "1_19");
                    put("blaster2", "1_152");
                    put("obiwan", "1_21");
                    put("construct", "5_13"); // Cyborg Construct
                    put("momaw", "1_20");
                    put("falcon", "1_143");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BeilertValanceStatsAreCorrect() {
        /**
         * Title: Beilert Valance
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 5
         * Power: 6
         * Ability: 2
         * Armor: 5
         * Forfeit: 6
         * Icons: Alien, Pilot, Warrior, Virtual Set 24
         * Keywords: Miner, Mercenary
         * Species: Chorinian
         * Set: Virtual Set 24
         * Lore: Chorin cyborg mercenary. Former miner.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("valance").getBlueprint();

        assertEquals("Beilert Valance", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Chorin cyborg mercenary. Former miner.", card.getLore());
        assertEquals(Species.CHORINIAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MINER);
            add(Keyword.MERCENARY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BeilertValanceAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("valance"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }

    @Test
    public void BeilertValanceDrawsOneBattleDestinyIfUnableToOtherwise() {
        //test1: ability of 2 alone; test2: another alien of ability 3 needs help; test3: not one more with enough ability
        for (int i = 0; i < 3; i++) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), i == 1 ? scn.GetLSCard("momaw") : scn.GetLSCard("valance"));
            if (i == 2) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            assertEquals(i == 1 ? 0 : 1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), VirtualTableScenario.LS, false, false)); //test1, test2, test3
        }
    }

    private VirtualTableScenario Hit(String shooter, boolean jediHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("valance"), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("storm"));
        if (jediHere) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetLSCard("valance"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        var gun = shooter.equals("valance") ? scn.GetLSCard("blaster") : scn.GetLSCard("blaster2");
        PassUntil(scn, VirtualTableScenario.LS, gun, "Fire");
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(gun, "Fire");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("storm"));
        for (int i = 0; i < 30 && !scn.GetDSCard("storm").isHit(); i++) Step(scn);
        assertTrue(scn.GetDSCard("storm").isHit());
        return scn;
    }

    private boolean MayMakeLost(String shooter, boolean jediHere) {
        var scn = Hit(shooter, jediHere);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("valance"), "lost", () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void BeilertValanceMayMakeCharacterJustHitByHimLostUnlessJediHere() {
        //test1: his hit; test2: a Jedi here; test3: another character's hit
        assertTrue(MayMakeLost("valance", false)); //test1
        assertFalse(MayMakeLost("valance", true)); //test2
        assertFalse(MayMakeLost("luke", false)); //test3
    }

    @Test
    public void BeilertValanceMakesHitCharacterLostAtOnceOrDeclines() {
        for (boolean accept : new boolean[]{true, false}) {
            var scn = Hit("valance", false);
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("valance"), "lost");
            if (accept) {
                scn.LSUseCardAction(scn.GetLSCard("valance"), "lost");
                if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("storm"))) scn.LSChooseCard(scn.GetDSCard("storm"));
            }
            Settle(scn);
            assertTrue(scn.IsActiveBattle());
            if (accept) assertInZone(Zone.LOST_PILE, scn.GetDSCard("storm"));
            else assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        }
    }

    @Test
    public void BeilertValanceDeploysCyborgConstructFromReserveDeckOnHimselfOncePerGame() {
        //test1: only on him; test2: once per game
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("valance"), scn.GetLSCard("momaw"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("construct"));
        scn.LSUseCardAction(scn.GetLSCard("valance"), "Cyborg Construct");
        for (int i = 0; i < 10 && scn.GetLSCard("construct").getZone() != Zone.ATTACHED; i++) {
            assertTrue(!LSMayChoose(scn, "momaw"));
            if (LSMayChoose(scn, "construct")) scn.LSChooseCard(scn.GetLSCard("construct"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("valance"), scn.GetLSCard("construct"))); //test1
        Settle(scn);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("construct"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("valance"), "Cyborg Construct")); //test2
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
