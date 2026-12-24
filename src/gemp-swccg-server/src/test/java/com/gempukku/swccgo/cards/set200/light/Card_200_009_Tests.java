package com.gempukku.swccgo.cards.set200.light;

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

public class Card_200_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("daughter", "200_9");
                    put("scout1", "3_16"); // Rebel Scout
                    put("scout2", "3_16");
                    put("trooper", "1_28");
                    put("village", "8_72");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("tarkin", "1_179");
                    put("biker", "8_92");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DaughterOfSkywalkerStatsAreCorrect() {
        /**
         * Title: Daughter Of Skywalker
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 5
         * Forfeit: 8
         * Icons: Rebel, Endor, Warrior, Virtual Set 0
         * Keywords: Scout, Leader, Female
         * Persona: Leia
         * Set: Virtual Set 0
         * Lore: Scout. Leader. Made friends with Wicket. Negotiated an alliance with the Ewoks. Leia found out the truth about her father from Luke in the Ewok village.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("daughter").getBlueprint();

        assertEquals("Daughter Of Skywalker", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Scout. Leader. Made friends with Wicket. Negotiated an alliance with the Ewoks. Leia found out the truth about her father from Luke in the Ewok village.", card.getLore());
        assertTrue(card.hasPersona(Persona.LEIA));
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DaughterOfSkywalkerAddsOneLightSideIconAtEndorSite() {
        //test1: at an Endor site; test2: not elsewhere
        var scn = Start();
        var village = scn.GetLSCard("village");
        scn.MoveLocationToTable(village);
        int atEndor = scn.GetIconCount(village, Icon.LIGHT_FORCE);
        int elsewhere = scn.GetIconCount(scn.GetDSStartingLocation(), Icon.LIGHT_FORCE);
        scn.MoveCardsToLocation(village, scn.GetLSCard("daughter"));
        assertEquals(atEndor + 1, scn.GetIconCount(village, Icon.LIGHT_FORCE)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("daughter"));
        assertEquals(atEndor, scn.GetIconCount(village, Icon.LIGHT_FORCE));
        assertEquals(elsewhere, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.LIGHT_FORCE)); //test2
    }

    private VirtualTableScenario Targeting(int destiny) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("daughter"), scn.GetLSCard("trooper"), scn.GetDSCard("biker"), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("daughter"), "Target"));
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSUseCardAction(scn.GetLSCard("daughter"), "Target");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("biker"), scn.GetDSCard("st1")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("trooper")));
        scn.LSChooseCard(scn.GetDSCard("st1"));
        scn.PrepareLSDestiny(destiny);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DaughterOfSkywalkerDestinyAboveAbilityMakesTargetPowerMinusTwoAndCancelsGameText() {
        //test1: destiny 2 > ability 1; test2: once per battle
        var scn = Targeting(2);
        assertEquals(0, scn.GetPower(scn.GetDSCard("st1"))); //test1
        assertTrue(scn.GetDSCard("st1").isGameTextCanceled());
        assertFalse(scn.GetDSCard("biker").isGameTextCanceled());
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("daughter"), "Target")); //test2
    }

    @Test
    public void DaughterOfSkywalkerDestinyEqualToAbilityDoesNothing() {
        var scn = Targeting(1);
        assertEquals(1, scn.GetPower(scn.GetDSCard("st1")));
        assertFalse(scn.GetDSCard("st1").isGameTextCanceled());
    }

    @Test
    public void DaughterOfSkywalkerMakesYourScoutsHereImmuneToSniperYouAreBeatenAndAttritionLessThanFour() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("daughter"), scn.GetLSCard("scout1"), scn.GetLSCard("trooper"), scn.GetDSCard("biker"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("scout2"));
        for (String card : new String[]{"daughter", "scout1", "trooper", "scout2"}) {
            boolean immune = card.equals("daughter") || card.equals("scout1");
            assertEquals(immune, ImmuneTo(scn, scn.GetLSCard(card), Title.Sniper));
            assertEquals(immune, ImmuneTo(scn, scn.GetLSCard(card), Title.You_Are_Beaten));
            assertEquals(immune ? 4 : 0, AttritionImmunity(scn, scn.GetLSCard(card)), scn.epsilon);
        }
        assertFalse(ImmuneTo(scn, scn.GetDSCard("biker"), Title.You_Are_Beaten));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
