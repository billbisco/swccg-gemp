package com.gempukku.swccgo.cards.set8.light;

import static org.junit.Assert.assertEquals;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("know", "8_56");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("blaster", "1_156");
                    put("rifle", "7_161");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void IKnowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("know").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Dark Side attacks Han with Vader and the game stops at Light Side's response to the initiation. */
        private void DSAttacksHan(VirtualTableScenario scn, PhysicalCardImpl... companions) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLSHand(scn.GetLSCard("know"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"));
            scn.MoveCardsToLocation(site, companions);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            scn.DSPass();
        }

    @Test
    public void IKnowAddsTwoBattleDestinyWhenHanAndLeiaAreInBattleTogether() {
        var scn = GetScenario();
        var know = scn.GetLSCard("know");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(know);
        scn.MoveCardsToLocation(site, vader, han, leia);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetLSBattleDestinyCount());

        scn.LSPlayCard(know, "Add two battle destiny");
        scn.PassAllResponses();

        assertEquals(3, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, know);
    }

    @Test
    public void IKnowDoesNotAddBattleDestinyWhenLeiaIsElsewhere() {
        var scn = GetScenario();
        var know = scn.GetLSCard("know");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(know);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.MoveCardsToLocation(site, vader, han, luke);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);

        assertFalse(scn.LSCardPlayAvailable(know));
    }

    @Test
    public void IKnowDeploysLeiaFromHandAndHerWeaponFromReserveDeckForFreeAsReact() {
        var scn = GetScenario();
        var know = scn.GetLSCard("know");
        var leia = scn.GetLSCard("leia");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        scn.MoveCardsToLSHand(leia);
        DSAttacksHan(scn);
        scn.MoveCardsToTopOfLSReserveDeck(blaster);
        int force = scn.GetLSForcePileCount();

        scn.LSPlayCard(know, "react");
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();

        assertAtLocation(scn.GetDSStartingLocation(), leia);
        assertTrue(scn.IsParticipatingInBattle(leia));
        assertTrue(scn.IsAttachedTo(leia, blaster));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void IKnowMayDeployOnlyLeiaFromReserveDeckAndDeclineHerWeapon() {
        var scn = GetScenario();
        var know = scn.GetLSCard("know");
        var leia = scn.GetLSCard("leia");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        DSAttacksHan(scn);
        scn.MoveCardsToTopOfLSReserveDeck(leia, blaster);

        scn.LSPlayCard(know, "react");
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        scn.LSPass();
        scn.PassAllResponses();

        assertTrue(scn.IsParticipatingInBattle(leia));
        assertInZone(Zone.RESERVE_DECK, blaster);
    }

    @Test
    public void IKnowDeploysOneMatchingWeaponWhenLeiaIsAlreadyInBattle() {
        var scn = GetScenario();
        //test1: the weapon deploys on Leia for free
        //test2: her other matching weapon is not deployed as well
        var know = scn.GetLSCard("know");
        var leia = scn.GetLSCard("leia");
        var blaster = scn.GetLSCard("blaster");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        scn.MoveCardsToLSHand(blaster);
        DSAttacksHan(scn, leia);
        scn.MoveCardsToTopOfLSReserveDeck(rifle);
        int force = scn.GetLSForcePileCount();

        scn.LSPlayCard(know, "react");
        scn.PassAllResponses();
        scn.LSChooseCard(blaster);
        scn.LSChooseCard(leia);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(leia, blaster)); //test1
        assertEquals(force, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions()); //test2
        assertInZone(Zone.RESERVE_DECK, rifle);
    }

    @Test
    public void IKnowCannotReactWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var know = scn.GetLSCard("know");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(know, leia);
        scn.MoveCardsToLocation(site, vader, han);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();

        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardPlayAvailable(know));
    }

    @Test
    public void IKnowCannotReactWhenHanIsNotInTheBattle() {
        var scn = GetScenario();
        var know = scn.GetLSCard("know");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(know, leia);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();

        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardPlayAvailable(know));
    }

    @Test
    public void IKnowDeploysLeiaFromHandAsReactWithAnEmptyReserveDeck() {
        var scn = GetScenario();
        var know = scn.GetLSCard("know");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(know, leia);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.BATTLE);
        while (scn.GetLSReserveDeckCount() > 0) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        }
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        assertEquals(0, scn.GetLSReserveDeckCount());
        scn.LSPlayCard(know, "react");
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertAtLocation(site, leia);
        assertTrue(scn.IsParticipatingInBattle(leia));
    }
}
