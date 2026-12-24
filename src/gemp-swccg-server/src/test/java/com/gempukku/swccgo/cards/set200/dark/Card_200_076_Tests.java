package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("obi2", "4_2");
                }},
                new HashMap<>()
                {{
                    put("dooku", "200_076"); //Count Dooku (V)
                    put("sidious", "14_79");
                    put("lightning", "9_136");
                    put("push", "200_120");
                    put("other", "1_264");
                    put("trooper", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CountDookuStatsAndKeywordsAreCorrect() {
        /**
         * Title: Count Dooku
         * Uniqueness: Unique
         * Side: Dark
         * Type: Character
         * Subtype: Dark Jedi Master
         * Destiny: 1
         * Deploy: 6
         * Power: 5
         * Ability: 7
         * Forfeit: 8
         * Icons: Episode I, Pilot, Warrior, Separatist, Virtual Set 0
         * Lore: Serennian leader. Trade Federation.
         * Set: Set 0
         * Rarity: V
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("dooku").getBlueprint();

        assertEquals("Count Dooku", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SEPARATIST);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DOOKU);
        }});
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CountDookuDeploysForOneLessWhileSidiousIsOnTable() {
        //test1: 6 Force without Sidious
        //test2: 5 Force with Sidious
        assertEquals(6, ForceUsedToDeploy(GetScenario(), false)); //test1
        assertEquals(5, ForceUsedToDeploy(GetScenario(), true)); //test2
    }

    private int ForceUsedToDeploy(VirtualTableScenario scn, boolean sidiousOnTable) {
        var dooku = scn.GetDSCard("dooku");
        scn.StartGame();
        scn.MoveCardsToDSHand(dooku);
        if (sidiousOnTable)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sidious"));
        scn.EnsureDSForcePile(7);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(dooku);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), dooku);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CountDookuIsStrongerAndHarderToAttriteWithJediHere() {
        var scn = GetScenario();
        //test1: alone or with Luke (ability 4), power 5 and immune to attrition < 6
        //test2: a Jedi at another site changes nothing
        //test3: with a Jedi here, power 6 and immune to attrition < 8
        //test4: with two Jedi here, power 7

        var dooku = scn.GetDSCard("dooku");
        var obi = scn.GetLSCard("obi");
        var yoda = scn.GetLSCard("obi2");
        var site = scn.GetDSStartingLocation();
        var query = scn.game().getModifiersQuerying();

        scn.StartGame();
        scn.MoveCardsToLocation(site, dooku, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obi);
        assertEquals(5, scn.GetPower(dooku)); //test1, test2
        assertEquals(6, query.getImmunityToAttritionLessThan(scn.gameState(), dooku), scn.epsilon); //test1, test2

        scn.MoveCardsToLocation(site, obi);
        assertEquals(6, scn.GetPower(dooku)); //test3
        assertEquals(8, query.getImmunityToAttritionLessThan(scn.gameState(), dooku), scn.epsilon); //test3

        scn.MoveCardsToLocation(site, yoda);
        assertEquals(7, scn.GetPower(dooku)); //test4
    }

    @Test
    public void CountDookuTakesForceLightningOrForcePushIntoHandWhenOpponentInitiatesBattleHereOncePerGame() {
        var scn = GetScenario();
        //test1: only Force Lightning and Force Push may be taken
        //test2: only once per game

        var dooku = scn.GetDSCard("dooku");
        var lightning = scn.GetDSCard("lightning");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, dooku, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(lightning, scn.GetDSCard("push"), scn.GetDSCard("other"));
        scn.LSInitiateBattle(site);
        scn.DSUseCardAction(dooku, "Take card into hand from Reserve Deck");
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(lightning);
        scn.PassAllResponses();
        assertInHand(lightning);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        // Dark Side is not asked again
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); //test2
        assertEquals(1, scn.GetDSHandCount()); //test2
    }

    @Test
    public void CountDookuMayNotTakeCardWhenYouInitiateBattle() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("dooku"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void CountDookuMayUseForceLightning() {
        //test1: with Count Dooku present, Force Lightning may target Luke
        //test2: with a stormtrooper instead it may not be played
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("lightning"))); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dooku"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("lightning"))); //test1
    }
}
