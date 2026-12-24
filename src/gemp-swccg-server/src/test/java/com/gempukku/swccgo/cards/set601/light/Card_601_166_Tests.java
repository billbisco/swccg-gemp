package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_166_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "601_166");
                    put("yoda", "12_35"); // Yoda, Senior Council Member
                    put("mace", "14_18"); // Mace Windu, Jedi Master
                    put("luke", "1_19");
                    put("council", "12_76"); // Coruscant: Jedi Council Chamber
                    put("jedi", "1_155"); // Jedi Lightsaber
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // (defense value 6)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JediLightsaberStatsAreCorrect() {
        /**
         * Title: Jedi Lightsaber
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNRESTRICTED
         * Destiny: 2
         * Icons: Weapon, Legacy Block 5
         * Keywords: Lightsaber
         * Set: Virtual Block 5
         * Lore: Elegant sword of pure energy. 'This is the weapon of a Jedi Knight. Not as clumsy or as random as a blaster.' A lightsaber can be dangerous to an unskilled user.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Jedi Lightsaber", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("Elegant sword of pure energy. 'This is the weapon of a Jedi Knight. Not as clumsy or as random as a blaster.' A lightsaber can be dangerous to an unskilled user.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.LEGACY_BLOCK_5);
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
    public void JediLightsaberDeploysOnlyOnMaceOrYoda() {
        for (String name : List.of("mace", "yoda", "luke")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
            scn.MoveCardsToLSHand(scn.GetLSCard("saber"));
            LSReady(scn, 5);
            if (name.equals("luke")) assertFalse(scn.LSDeployAvailable(scn.GetLSCard("saber")));
            else {
                assertEquals(0, LSPays(scn, "saber", scn.GetLSCard(name)));
                assertTrue(scn.IsAttachedTo(scn.GetLSCard(name), scn.GetLSCard("saber")));
            }
        }
    }

    private int Drain(String saber, boolean council, boolean add) {
        var scn = Start();
        if (council) scn.MoveLocationToTable(scn.GetLSCard("council"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("mace"));
        scn.AttachCardsTo(scn.GetLSCard("mace"), scn.GetLSCard(saber));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard(saber), "Force drain");
        if (add) scn.LSUseCardAction(scn.GetLSCard(saber), "Force drain");
        for (int i = 0; i < 20 && !scn.AwaitingDSForceLossPayment(); i++) Step(scn);
        return scn.GetForceDrainTotal();
    }

    @Test
    public void JediLightsaberMayAddOneToForceDrainWherePresent() {
        assertEquals(2, Drain("saber", false, true));
        assertEquals(1, Drain("saber", false, false));
    }

    @Test
    public void JediLightsaberKeepsCoruscantSitesFromCancelingForceDrainBonuses() {
        //test1: Jedi Council Chamber cancels the bonus of another non-unique lightsaber; test2: not while this one is on table
        assertEquals(1, Drain("jedi", true, true)); //test1
        assertEquals(2, Drain("saber", true, true)); //test2
    }

    private VirtualTableScenario Fire(String user, boolean defending) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(user), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(user), scn.GetLSCard("saber"));
        if (!defending) scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.BATTLE);
        if (defending) scn.DSInitiateBattle(scn.GetDSStartingLocation());
        else scn.LSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Fire");
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        int used = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("vader"));
        for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertEquals(used, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void JediLightsaberDrawsThreeDestinyOnlyOnYodaWhileDefending() {
        //test1: three draws of 3 hit defense value 6, forfeit 0; test2: Yoda attacking draws two; test3: Mace defending draws two
        var scn = Fire("yoda", true);
        assertTrue(scn.GetDSCard("vader").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        assertFalse(Fire("yoda", false).GetDSCard("vader").isHit()); //test2
        assertFalse(Fire("mace", true).GetDSCard("vader").isHit()); //test3
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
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
