package com.gempukku.swccgo.cards.set222.dark;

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

public class Card_222_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11");
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("borin", "222_6");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer2", "1_302"); // Imperial-Class Star Destroyer
                    put("nalhutta", "6_168"); // Nal Hutta
                    put("dantooine", "1_282"); // Dantooine
                    put("pilot", "1_165"); // Chief Bast
                    put("pilot2", "102_10"); // Motti
                    put("gun", "1_323"); // Turbolaser Battery (draws two destiny)
                    put("gun2", "1_323"); // Turbolaser Battery
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DanzBorinStatsAreCorrect() {
        /**
         * Title: Danz Borin
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, A New Hope, Pilot, Virtual Set 22
         * Keywords: Gunner, Bounty Hunter
         * Set: Virtual Set 22
         * Lore: Cocky gunner and bounty hunter. Maintains a residence on Nar Shaddaa, the spaceport moon of the Hutt homeworld. To his companions' delight, he's nearly as good as he boasts.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("borin").getBlueprint();

        assertEquals("Danz Borin", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Cocky gunner and bounty hunter. Maintains a residence on Nar Shaddaa, the spaceport moon of the Hutt homeworld. To his companions' delight, he's nearly as good as he boasts.", card.getLore());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUNNER);
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean nalHutta, boolean passenger) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("nalhutta"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        var system = nalHutta ? scn.GetDSCard("nalhutta") : scn.GetDSCard("dantooine");
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("pilot"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer2"), scn.GetDSCard("pilot2"));
        if (passenger) scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("borin"));
        else scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("borin"));
        return scn;
    }

    @Test
    public void DanzBorinAddsThreeToPowerOfAnythingHePilots() {
        var scn = Table(true, true);
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn = Table(true, false);
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int DrainAt(boolean nalHutta, boolean passenger) {
        var scn = Table(nalHutta, passenger);
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, nalHutta ? scn.GetDSCard("nalhutta") : scn.GetDSCard("dantooine"));
    }

    @Test
    public void DanzBorinPassengerAtNalHuttaAddsOneToForceDrain() {
        assertEquals(1, DrainAt(true, true) - DrainAt(true, false));
        assertEquals(0, DrainAt(false, true) - DrainAt(false, false));
    }

    private VirtualTableScenario Battle(boolean nalHutta, boolean passenger) {
        var scn = Table(nalHutta, passenger);
        var system = nalHutta ? scn.GetDSCard("nalhutta") : scn.GetDSCard("dantooine");
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("gun"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer2"), scn.GetDSCard("gun2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(9);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassBattleStartResponses();
        return scn;
    }

    private int BattleDestiny(boolean nalHutta, boolean passenger) {
        var scn = Battle(nalHutta, passenger);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(2);
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void DanzBorinPassengerAtNalHuttaAddsOneToYourBattleDestinyDraws() {
        assertEquals(3, BattleDestiny(true, true));
        assertEquals(2, BattleDestiny(true, false));
        assertEquals(2, BattleDestiny(false, true));
    }

    private int WeaponDestiny(boolean nalHutta, boolean passenger, String gun) {
        var scn = Battle(nalHutta, passenger);
        scn.DSUseCardAction(scn.GetDSCard(gun), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        for (int i = 0; i < 60 && !scn.LSDecisionAvailable("weapons segment action"); i++) {
            for (var message : scn.gameState().getLastMessages()) {
                if (message.contains("Total destiny: ")) return Integer.parseInt(message.replaceAll("(?s).*Total destiny: (\\d+).*", "$1"));
            }
            Step(scn);
        }
        return -1;
    }

    @Test
    public void DanzBorinPassengerAtNalHuttaAddsOneToEachOfYourWeaponDestinyDrawsHere() {
        //test1: a weapon of his own starship; test2: a weapon of your other starship here; test3: as pilot; test4: elsewhere
        assertEquals(7, WeaponDestiny(true, true, "gun")); //test1
        assertEquals(7, WeaponDestiny(true, true, "gun2")); //test2
        assertEquals(5, WeaponDestiny(true, false, "gun")); //test3
        assertEquals(5, WeaponDestiny(false, true, "gun")); //test4
    }

    @Test
    public void DanzBorinGameTextMayBeCanceledByOpponentForThreeForceDuringYourTurn() {
        for (int force : new int[]{3, 2}) {
            var scn = Table(true, true);
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureLSForcePile(3);
            scn.DrainLSForcePileTo(force);
            scn.DSPass();
            assertEquals(force == 3, scn.LSCardActionAvailable(scn.GetDSCard("borin"), "Cancel Game Text"));
            if (force == 3) {
                scn.LSUseCardAction(scn.GetDSCard("borin"), "Cancel Game Text");
                scn.PassAllResponses();
                assertEquals(0, scn.GetLSForcePileCount());
                assertTrue(scn.GetDSCard("borin").isGameTextCanceled());
                StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
                assertFalse(scn.GetDSCard("borin").isGameTextCanceled());
                scn.EnsureLSForcePile(3);
                assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("borin"), "Cancel Game Text"));
            }
        }
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
