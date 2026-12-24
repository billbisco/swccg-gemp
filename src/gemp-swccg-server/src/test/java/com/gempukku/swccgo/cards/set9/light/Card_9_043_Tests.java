package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("damage", "9_43");
                    put("hero", "1_19");
                    put("blaster", "1_152");
                    put("blaster2", "1_152");
                    put("rifle", "1_153");
                    put("jedi", "1_21");
                    put("saber", "1_157");
                    put("champion", "2_3");
                }},
                new HashMap<>() {{
                    put("master", "1_168");
                    put("blaster3", "12_188");
                    put("alter", "1_234");
                }},
                20, 20,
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
    public void SuperficialDamageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("damage").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** The opponent's ten troopers win a battle against your cards at the site. */
        private void LoseBattle(VirtualTableScenario scn) {
            var site = scn.GetDSStartingLocation();
            for (int i = 11; i <= 20; ++i)
                scn.MoveCardsToLocation(site, scn.GetDSFiller(i));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.SkipToDamageSegment(false);
            scn.PassDamageSegmentActions();
        }

    @Test
    public void SuperficialDamageLetsEachCharacterForfeitOneWeaponForThreePerTurn() {
        var scn = GetScenario();
        //test1: the weapon satisfies 3 battle damage, goes to Used Pile and its character stays
        //test2: the same character may not forfeit its other weapon this turn, but another character may forfeit one
        //test3: once each character has forfeited a weapon, only the ordinary payment is left
        var damage = scn.GetLSCard("damage");
        var hero = scn.GetLSCard("hero");
        var blaster = scn.GetLSCard("blaster");
        var rifle = scn.GetLSCard("rifle");
        var blaster2 = scn.GetLSCard("blaster2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var other = scn.GetLSFiller(1);
        scn.MoveCardsToLSSideOfTable(damage);
        scn.MoveCardsToLocation(site, hero, other);
        scn.AttachCardsTo(hero, blaster, rifle);
        scn.AttachCardsTo(other, blaster2);
        LoseBattle(scn);
        int owed = scn.GetUnpaidLSBattleDamage();

        scn.LSUseCardAction(damage, "Forfeit a weapon");
        assertTrue(scn.LSHasCardChoicesAvailable(blaster, rifle, blaster2));
        scn.LSChooseCard(blaster);
        scn.PassResponses("FORFEITED_TO_USED_PILE_FROM_TABLE");
        assertEquals(owed - 3, scn.GetUnpaidLSBattleDamage()); //test1
        assertAtLocation(site, hero);
        assertInZone(Zone.TOP_OF_USED_PILE, blaster);

        scn.LSUseCardAction(damage, "Forfeit a weapon");
        scn.LSChooseCard(blaster2); //test2
        scn.PassResponses("FORFEITED_TO_USED_PILE_FROM_TABLE");
        assertInZone(Zone.TOP_OF_USED_PILE, blaster2);
        assertAtLocation(site, other);
        assertTrue(scn.IsAttachedTo(hero, rifle));
    }

    @Test
    public void SuperficialDamageIsOptional() {
        var scn = GetScenario();
        var damage = scn.GetLSCard("damage");
        var hero = scn.GetLSCard("hero");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(damage);
        scn.MoveCardsToLocation(site, hero);
        scn.AttachCardsTo(hero, blaster);
        LoseBattle(scn);
        assertTrue(scn.LSCardActionAvailable(damage, "Forfeit a weapon"));
        scn.LSPass();

        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertTrue(scn.IsAttachedTo(hero, blaster));
    }

    @Test
    public void SuperficialDamageMayBeUsedAgainByTheSameCharacterNextTurn() {
        var scn = GetScenario();
        var damage = scn.GetLSCard("damage");
        var hero = scn.GetLSCard("hero");
        var blaster = scn.GetLSCard("blaster");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(damage);
        scn.MoveCardsToLocation(site, hero);
        scn.AttachCardsTo(hero, blaster, rifle);
        LoseBattle(scn);
        scn.LSUseCardAction(damage, "Forfeit a weapon");
        scn.LSChooseCard(blaster);
        scn.PassResponses("FORFEITED_TO_USED_PILE_FROM_TABLE");
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertAtLocation(site, hero);

        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSActivatePhaseActions());
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.LSUseCardAction(damage, "Forfeit a weapon");
        scn.LSChooseCard(rifle);
        scn.PassResponses("FORFEITED_TO_USED_PILE_FROM_TABLE");
        assertInZone(Zone.USED_PILE, rifle);
    }

    @Test
    public void SuperficialDamageDoesNotAllowForfeitingALightsaber() {
        var scn = GetScenario();
        var damage = scn.GetLSCard("damage");
        var jedi = scn.GetLSCard("jedi");
        var saber = scn.GetLSCard("saber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(damage);
        scn.MoveCardsToLocation(site, jedi);
        scn.AttachCardsTo(jedi, saber);
        LoseBattle(scn);

        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void SuperficialDamageDoesNotAllowOpponentToForfeitWeapons() {
        var scn = GetScenario();
        var damage = scn.GetLSCard("damage");
        var champion = scn.GetLSCard("champion");
        var blaster3 = scn.GetDSCard("blaster3");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSFiller(1);
        scn.MoveCardsToLSSideOfTable(damage);
        scn.MoveCardsToLocation(site, champion, trooper);
        scn.AttachCardsTo(trooper, blaster3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();

        assertTrue(scn.AwaitingDSBattleDamagePayment());
    }

    @Test
    public void SuperficialDamageIsImmuneToAlter() {
        var scn = GetScenario();
        var damage = scn.GetLSCard("damage");
        var alter = scn.GetDSCard("alter");
        var master = scn.GetDSCard("master");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(damage);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), master);
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
