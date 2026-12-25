package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Asajj Ventress */
public class Card_221_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tup", "209_3"); // CT-5385 (Tup)
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("rebelrifle", "1_153"); // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("card", "221_8"); // Asajj Ventress
                    put("dooku", "200_76"); // Count Dooku
                    put("rifle", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AsajjVentressStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Asajj Ventress", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(Species.DATHOMIRIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SITH);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SEPARATIST);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.ASSASSIN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.VENTRESS);
        }});
    }

    @Test
    public void AsajjVentressDeploysForOneLessWithDookuOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        assertEquals(5, scn.GetDeployCost(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dooku"));
        assertEquals(4, scn.GetDeployCost(scn.GetDSCard("card")));
    }

    @Test
    public void AsajjVentressMakesPlayerWhoLosesBattleHereLoseOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        int life = scn.GetLSLifeForceRemaining();
        scn.SkipBattleDestinyDraws(false);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void AsajjVentressMayNotBeTargetedByPermanentWeaponAndIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("tup"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), VirtualTableScenario.epsilon);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("tup"), "Fire"));
    }

    @Test
    public void AsajjVentressKeepsOpponentFromCancelingBattlesHere() {
        var scn = GetScenario();
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().mayNotCancelBattle(scn.gameState(), scn.LS, scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().mayNotCancelBattle(scn.gameState(), scn.LS, scn.GetDSStartingLocation()));
        assertFalse(scn.game().getModifiersQuerying().mayNotCancelBattle(scn.gameState(), scn.DS, scn.GetDSStartingLocation()));
    }

    /** Luke has fired a Blaster Rifle (destiny +1) at Ventress (defense value 5), drawing 5. */
    private VirtualTableScenario GetFired(boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rebelrifle"));
        if (armed) scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("rifle"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(2);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("rebelrifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void AsajjVentressReducesWeaponDestinyTargetingHerWhileArmed() {
        var scn = GetFired(true);
        assertFalse(scn.GetDSCard("card").isHit());
    }

    @Test
    public void AsajjVentressDoesNotReduceWeaponDestinyWhileUnarmed() {
        var scn = GetFired(false);
        assertTrue(scn.GetDSCard("card").isHit());
    }
}
