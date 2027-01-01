package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("reflection", "222_26");
                    put("leia", "1_17"); // Leia Organa (Rebel leader, immune to attrition < 2)
                    put("resistanceLeia", "207_5"); // General Leia Organa (Resistance)
                    put("han", "1_11");
                    put("obiwan", "1_21");
                    put("wolfman", "1_30");
                    put("communing", "216_24"); // Communing
                    put("yodaC", "216_38"); // Master Yoda
                    put("dunes", "1_130");
                    put("lost1", "1_72");
                    put("lost2", "1_74");
                    put("lost3", "1_146");
                    put("lost4", "1_143");
                }},
                new HashMap<>() {{
                    put("plains", "3_148"); // Hoth: Ice Plains (no Light Side Force icon)
                    put("st1", "1_194");
                    put("boba", "5_91");
                    put("alter", "1_234");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ReflectionStatsAreCorrect() {
        /**
         * Title: Reflection
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Dagobah, Virtual Set 22
         * Keywords: Deploys On Characters
         * Set: Virtual Set 22
         * Lore: It was hard to imagine the enormous losses the Alliance suffered during the Battle of Hoth. Leia contemplated what she could do to help the Rebellion recover.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("reflection").getBlueprint();

        assertEquals("Reflection", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("It was hard to imagine the enormous losses the Alliance suffered during the Battle of Hoth. Leia contemplated what she could do to help the Rebellion recover.", card.getLore());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        return scn;
    }

    private VirtualTableScenario StartWithReflectionAt(boolean battleground) {
        var scn = Start();
        scn.MoveCardsToLocation(battleground ? scn.GetLSCard("dunes") : scn.GetDSCard("plains"), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("reflection"));
        return scn;
    }

    @Test
    public void ReflectionDeploysOnRebelLeaderLeiaOnly() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("resistanceLeia"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("reflection"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("reflection")));
        scn.MoveOutOfPlay(scn.GetLSCard("resistanceLeia"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("reflection"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), scn.GetLSCard("reflection")));
    }

    @Test
    public void ReflectionAddsOneToDefenseValueAndImmunityToAttrition() {
        var scn = Start();
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), leia, scn.GetLSCard("han"));
        int defense = scn.GetDefense(leia);
        int hanDefense = scn.GetDefense(scn.GetLSCard("han"));
        assertEquals(2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon);
        scn.AttachCardsTo(leia, scn.GetLSCard("reflection"));
        assertEquals(defense + 1, scn.GetDefense(leia));
        assertEquals(hanDefense, scn.GetDefense(scn.GetLSCard("han")));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon);
    }

    @Test
    public void ReflectionAddsOneToForceDrainAtBattlegroundOnly() {
        var scn = StartWithReflectionAt(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(2, LSDrain(scn, scn.GetLSCard("dunes")));
        scn = StartWithReflectionAt(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        int drain = LSDrain(scn, scn.GetDSCard("plains"));
        assertEquals(scn.GetDSIconsOnLocation(scn.GetDSCard("plains")), drain);
    }

    private int Retrieved(boolean leiaAtBattleground, boolean leiaInBattle, String fighter, String opponent, boolean opponentInitiates) {
        var scn = StartWithReflectionAt(leiaAtBattleground);
        var site = leiaInBattle ? (leiaAtBattleground ? scn.GetLSCard("dunes") : scn.GetDSCard("plains")) : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(fighter), scn.GetDSCard(opponent));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"), scn.GetLSCard("lost3"), scn.GetLSCard("lost4"));
        if (opponentInitiates) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
        } else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
        }
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        return 4 - scn.GetLSLostPileCount();
    }

    @Test
    public void ReflectionRetrievesWhenYouInitiateBattleWithLowAbilityRebel() {
        //test1: Leia elsewhere: 1; test2: with Leia and an Imperial: 2; test3: with Leia and an alien: 1
        assertEquals(1, Retrieved(true, false, "han", "st1", false)); //test1
        assertEquals(2, Retrieved(true, true, "han", "st1", false)); //test2
        assertEquals(1, Retrieved(true, true, "han", "boba", false)); //test3
    }

    @Test
    public void ReflectionDoesNotRetrieveOtherwise() {
        //test1: Leia not at a battleground; test2: ability 5 Rebel or an alien instead; test3: opponent initiates
        assertEquals(0, Retrieved(false, false, "han", "st1", false)); //test1
        assertEquals(0, Retrieved(true, false, "obiwan", "st1", false)); //test2
        assertEquals(0, Retrieved(true, false, "wolfman", "st1", false));
        assertEquals(0, Retrieved(true, true, "han", "st1", true)); //test3
    }

    @Test
    public void ReflectionIsLostWhileJediIsCommuning() {
        var scn = StartWithReflectionAt(true);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), scn.GetLSCard("reflection")));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("yodaC"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("reflection"));
    }

    @Test
    public void ReflectionIsImmuneToAlter() {
        var scn = StartWithReflectionAt(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }
}
