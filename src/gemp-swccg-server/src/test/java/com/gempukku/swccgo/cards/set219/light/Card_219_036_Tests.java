package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("malachor", "219_36");
                    put("ezra", "219_33");
                    put("red5", "2_71");
                    put("wedge", "15_16");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("vader", "1_168");
                    put("saber", "1_324");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MalachorStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("malachor").getBlueprint();

        assertEquals("Malachor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getParsec(), scn.epsilon);
        assertEquals("While you control with a Phoenix Squadron character, Vader is power -2 and his weapon destiny draws are -1.", card.getLocationLightSideGameText());
        assertEquals("While you control, Ezra is power -2 and may not apply ability toward drawing battle destiny.", card.getLocationDarkSideGameText());
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("malachor"), Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("malachor"), Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("malachor"));
        return scn;
    }

    @Test
    public void MalachorWeakensEzraWhileDarkSideControls() {
        //test1: nobody controls; test2: Dark Side controls; test3: another Rebel keeps power and ability; test4: contested
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ezra"), scn.GetLSCard("wedge"));
        assertEquals(4, scn.GetPower(scn.GetLSCard("ezra"))); //test1
        assertEquals(5, scn.GetBattleDestinyAbility(scn.GetLSCard("ezra")));
        scn.MoveCardsToLocation(scn.GetLSCard("malachor"), scn.GetDSCard("tie"));
        assertEquals(4 - 2, scn.GetPower(scn.GetLSCard("ezra"))); //test2
        assertEquals(0, scn.GetBattleDestinyAbility(scn.GetLSCard("ezra")));
        assertEquals(5, scn.GetAbility(scn.GetLSCard("ezra")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("wedge"))); //test3
        assertEquals(3, scn.GetBattleDestinyAbility(scn.GetLSCard("wedge")));
        LightShip(scn, "luke");
        assertEquals(4, scn.GetPower(scn.GetLSCard("ezra"))); //test4
        assertEquals(5, scn.GetBattleDestinyAbility(scn.GetLSCard("ezra")));
    }

    private void LightShip(VirtualTableScenario scn, String pilot) {
        scn.MoveCardsToLocation(scn.GetLSCard("malachor"), scn.GetLSCard("red5"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard(pilot));
    }

    @Test
    public void MalachorMakesVaderPowerMinusTwoWhileLightSideControlsWithPhoenixSquadronCharacter() {
        //test1: a Phoenix Squadron pilot; test2: another pilot; test3: contested
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        LightShip(scn, "ezra");
        assertEquals(6 - 2, scn.GetPower(scn.GetDSCard("vader"))); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("malachor"), scn.GetDSCard("tie"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader"))); //test3
        scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        LightShip(scn, "wedge");
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader"))); //test2
    }

    private boolean VaderHitsLuke(String pilot, int first, int second) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        LightShip(scn, pilot);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Fire");
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        Settle(scn);
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void MalachorSubtractsOneFromEachOfVadersWeaponDestinyDraws() {
        //test1: 3 + 3 beats defense value 4; test2: 2 + 2 does not; test3: 3 + 4 does
        assertTrue(VaderHitsLuke("wedge", 3, 3)); //test1
        assertFalse(VaderHitsLuke("ezra", 3, 3)); //test2
        assertTrue(VaderHitsLuke("ezra", 3, 4)); //test3
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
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

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
