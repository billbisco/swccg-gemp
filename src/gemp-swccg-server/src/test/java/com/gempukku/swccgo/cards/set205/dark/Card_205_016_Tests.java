package com.gempukku.swccgo.cards.set205.dark;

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

public class Card_205_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1111_11"); // Obi-Wan Kenobi, Jedi Knight
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("gun", "1_152"); // Blaster
                    put("luke", "1_19");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("velken", "205_16");
                    put("gamall", "11_56"); // Gamall Wironicc
                    put("storm", "1_194");
                    put("fett", "105_4"); // Boba Fett
                    put("blaster", "200_141"); // Blaster Rifle (V)
                    put("rifle", "1_312"); // Blaster Rifle
                    put("pit", "221_34"); // Tatooine: Great Pit Of Carkoon
                    put("destroyer", "1_302");
                    put("dantooine", "1_282"); // Dantooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VelkenTezeriStatsAreCorrect() {
        /**
         * Title: Velken Tezeri
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Jabbas Palace, Pilot, Warrior, Virtual Set 5
         * Keywords: Smuggler
         * Set: Virtual Set 5
         * Lore: Assigned by Jabba to work with Hermi Odle. Former technician for the Empire. Developed a method to remotely control seekers. Plotting to kill Jabba.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("velken").getBlueprint();

        assertEquals("Velken Tezeri", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Assigned by Jabba to work with Hermi Odle. Former technician for the Empire. Developed a method to remotely control seekers. Plotting to kill Jabba.", card.getLore());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void VelkenTezeriAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("velken"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int Drain(boolean pit, String who) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("pit"));
        scn.MoveCardsToLocation(pit ? scn.GetDSCard("pit") : scn.GetDSStartingLocation(), scn.GetDSCard(who));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, pit ? scn.GetDSCard("pit") : scn.GetDSStartingLocation());
    }

    @Test
    public void VelkenTezeriAddsOneToForceDrainsWhilePresentAtPit() {
        assertEquals(Drain(true, "storm") + 1, Drain(true, "velken"));
        assertEquals(Drain(false, "storm"), Drain(false, "velken"));
    }

    private VirtualTableScenario LightFires(String weapon, String... dark) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("storm"));
        for (String name : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard(weapon));
        scn.EnsureLSForcePile(6);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        return scn;
    }

    @Test
    public void VelkenTezeriProtectsYourOtherCharactersHereFromLightsabers() {
        //test1: others may not be targeted, Velken may; test2: a blaster is no lightsaber; test3: not with Gamall Wironicc here
        var scn = LightFires("saber", "velken", "fett");
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("storm"), scn.GetDSCard("fett"))); //test1
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("velken")));
        scn = LightFires("gun", "velken", "fett");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("storm"), scn.GetDSCard("fett"), scn.GetDSCard("velken"))); //test2
        scn = LightFires("saber", "velken", "gamall");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("gamall"))); //test3 (Gamall protects the others himself)
    }

    @Test
    public void VelkenTezeriProtectsNobodyOnceHit() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetLSCard("wedge"), scn.GetDSCard("storm"), scn.GetDSCard("velken"));
        scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard("saber"));
        scn.AttachCardsTo(scn.GetLSCard("wedge"), scn.GetLSCard("gun"));
        scn.EnsureLSForcePile(8);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("gun"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("velken"));
        for (int i = 0; i < 30 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.GetDSCard("velken").isHit());
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("storm")));
    }

    private boolean MayTargetLuke(String shooter) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("wedge"), scn.GetDSCard("velken"), scn.GetDSCard("fett"));
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("rifle"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("wedge")));
        return scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"));
    }

    @Test
    public void VelkenTezeriMayNotTargetLukeWithWeapons() {
        assertFalse(MayTargetLuke("velken"));
        assertTrue(MayTargetLuke("fett"));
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
}
