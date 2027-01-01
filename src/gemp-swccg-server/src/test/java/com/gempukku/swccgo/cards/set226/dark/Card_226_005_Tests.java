package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_226_005_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("agents", "10_29"); // Agents Of Black Sun ([Reflections II] objective)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("blaster", "1_152"); // Blaster
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("guri", "226_5");
                    put("xizor", "10_45"); // Prince Xizor
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("vigo", "10_53"); // Vigo
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void GuriStatsAreCorrect() {
        /**
         * Title: Guri
         * Side: Dark
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 6
         * Armor: 5
         * Forfeit: 6
         * Icons: Droid, Reflections Ii, Pilot, Warrior, Presence, Virtual Set 26
         * Keywords: Female, Black Sun Agent, Bodyguard, Assassin
         * Set: Virtual Set 26
         * Lore: Human-replica droid. Programmed to function as Xizor's personal bodyguard and assassin. Black Sun agent. Cost 9 million credits. Worth every decicred.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("guri").getBlueprint();

        assertEquals("Guri", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Human-replica droid. Programmed to function as Xizor's personal bodyguard and assassin. Black Sun agent. Cost 9 million credits. Worth every decicred.", card.getLore());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PRESENCE);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.BLACK_SUN_AGENT);
            add(Keyword.BODYGUARD);
            add(Keyword.ASSASSIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GuriAddsTwoToPowerOfAnythingShePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("guri"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int Drain(String companion, boolean together) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guri"));
        scn.MoveCardsToLocation(together ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard(companion));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetDSStartingLocation());
    }

    @Test
    public void GuriAddsOneToForceDrainWhilePresentWithXizorAtSameSite() {
        assertEquals(2, Drain("xizor", true));
        assertEquals(1, Drain("xizor", false));
        assertEquals(1, Drain("vigo", true));
    }

    private VirtualTableScenario HanMayFire(boolean guriHere, boolean guriHit) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("xizor"), scn.GetDSCard("vigo"), scn.GetLSCard("han"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(guriHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("guri"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        if (guriHit) scn.GetDSCard("guri").setHit(true);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        return scn;
    }

    @Test
    public void GuriPresentWithXizorProtectsHimFromWeaponsUnlessHit() {
        //test1: with her he may not be targeted, others may; test2: he may without her; test3: and once she is 'hit'
        var scn = HanMayFire(true, false);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("xizor"))); //test1
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("vigo"), scn.GetDSCard("guri")));
        scn = HanMayFire(false, false);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("xizor"))); //test2
        scn = HanMayFire(true, true);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("xizor"))); //test3
    }

    private VirtualTableScenario WithObjective(boolean objective) {
        var scn = Start();
        if (objective) {
            scn.GetDSCard("agents").setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(scn.GetDSCard("agents"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guri"), scn.GetLSCard("ben"));
        return scn;
    }

    @Test
    public void GuriWithReflectionsIIObjectiveDrawsOneBattleDestinyIfUnableToOtherwise() {
        for (boolean objective : new boolean[]{true, false}) {
            var scn = WithObjective(objective);
            scn.EnsureDSForcePile(3);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(objective ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void GuriWithReflectionsIIObjectiveIsImmuneToAttritionLessThanFive() {
        var scn = WithObjective(true);
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("guri")), scn.epsilon);
        scn = WithObjective(false);
        assertEquals(0, AttritionImmunity(scn, scn.GetDSCard("guri")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
}
