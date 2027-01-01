package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("master", "1_19");
                    put("blaster3", "1_152");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("losses", "9_126");
                    put("jedi", "1_168");
                    put("saber", "1_324");
                    put("hero", "5_91");
                    put("blaster", "12_188");
                    put("blaster2", "12_188");
                    put("rifle", "5_179");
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
    public void InconsequentialLossesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("losses").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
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
                scn.MoveCardsToLocation(site, scn.GetLSFiller(i));
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.SkipToDamageSegment(false);
            scn.PassDamageSegmentActions();
        }

    @Test
    public void InconsequentialLossesLetsEachCharacterForfeitOneWeaponForThreePerTurn() {
        var scn = GetScenario();
        //test1: the weapon satisfies 3 battle damage, goes to Used Pile and its character stays
        //test2: the same character may not forfeit its other weapon this turn, but another character may forfeit one
        //test3: once each character has forfeited a weapon, only the ordinary payment is left
        var losses = scn.GetDSCard("losses");
        var hero = scn.GetDSCard("hero");
        var blaster = scn.GetDSCard("blaster");
        var rifle = scn.GetDSCard("rifle");
        var blaster2 = scn.GetDSCard("blaster2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var other = scn.GetDSFiller(1);
        scn.MoveCardsToDSSideOfTable(losses);
        scn.MoveCardsToLocation(site, hero, other);
        scn.AttachCardsTo(hero, blaster, rifle);
        scn.AttachCardsTo(other, blaster2);
        LoseBattle(scn);
        int owed = scn.GetUnpaidDSBattleDamage();

        scn.DSUseCardAction(losses, "Forfeit a weapon");
        assertTrue(scn.DSHasCardChoicesAvailable(blaster, rifle, blaster2));
        scn.DSChooseCard(blaster);
        scn.PassResponses("FORFEITED_TO_USED_PILE_FROM_TABLE");
        assertEquals(owed - 3, scn.GetUnpaidDSBattleDamage()); //test1
        assertAtLocation(site, hero);
        assertInZone(Zone.TOP_OF_USED_PILE, blaster);

        scn.DSUseCardAction(losses, "Forfeit a weapon");
        scn.DSChooseCard(blaster2); //test2
        scn.PassResponses("FORFEITED_TO_USED_PILE_FROM_TABLE");
        assertInZone(Zone.TOP_OF_USED_PILE, blaster2);
        assertAtLocation(site, other);
        assertTrue(scn.IsAttachedTo(hero, rifle));
    }

    @Test
    public void InconsequentialLossesIsOptional() {
        var scn = GetScenario();
        var losses = scn.GetDSCard("losses");
        var hero = scn.GetDSCard("hero");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(losses);
        scn.MoveCardsToLocation(site, hero);
        scn.AttachCardsTo(hero, blaster);
        LoseBattle(scn);
        assertTrue(scn.DSCardActionAvailable(losses, "Forfeit a weapon"));
        scn.DSPass();

        assertTrue(scn.AwaitingDSBattleDamagePayment());
        assertTrue(scn.IsAttachedTo(hero, blaster));
    }

    @Test
    public void InconsequentialLossesMayBeUsedAgainByTheSameCharacterNextTurn() {
        var scn = GetScenario();
        var losses = scn.GetDSCard("losses");
        var hero = scn.GetDSCard("hero");
        var blaster = scn.GetDSCard("blaster");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(losses);
        scn.MoveCardsToLocation(site, hero);
        scn.AttachCardsTo(hero, blaster, rifle);
        LoseBattle(scn);
        scn.DSUseCardAction(losses, "Forfeit a weapon");
        scn.DSChooseCard(blaster);
        scn.PassResponses("FORFEITED_TO_USED_PILE_FROM_TABLE");
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertAtLocation(site, hero);

        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.DSUseCardAction(losses, "Forfeit a weapon");
        scn.DSChooseCard(rifle);
        scn.PassResponses("FORFEITED_TO_USED_PILE_FROM_TABLE");
        assertInZone(Zone.USED_PILE, rifle);
    }

    @Test
    public void InconsequentialLossesDoesNotAllowForfeitingALightsaber() {
        var scn = GetScenario();
        var losses = scn.GetDSCard("losses");
        var jedi = scn.GetDSCard("jedi");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(losses);
        scn.MoveCardsToLocation(site, jedi);
        scn.AttachCardsTo(jedi, saber);
        LoseBattle(scn);

        assertTrue(scn.AwaitingDSBattleDamagePayment());
    }

    @Test
    public void InconsequentialLossesDoesNotAllowOpponentToForfeitWeapons() {
        var scn = GetScenario();
        var losses = scn.GetDSCard("losses");
        var jedi = scn.GetDSCard("jedi");
        var blaster3 = scn.GetLSCard("blaster3");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToDSSideOfTable(losses);
        scn.MoveCardsToLocation(site, jedi, trooper);
        scn.AttachCardsTo(trooper, blaster3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();

        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void InconsequentialLossesIsImmuneToAlter() {
        var scn = GetScenario();
        var losses = scn.GetDSCard("losses");
        var alter = scn.GetLSCard("alter");
        var master = scn.GetLSCard("master");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(losses);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), master);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
