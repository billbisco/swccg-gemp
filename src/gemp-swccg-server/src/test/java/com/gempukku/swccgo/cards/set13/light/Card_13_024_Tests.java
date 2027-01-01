package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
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

public class Card_13_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("strength", "13_24");
                    put("obi", "1_21");
                    put("luke", "1_19");
                    put("sorry", "2_57");
                    put("clash", "5_38");
                    put("closer", "4_47");
                    put("cardA", "1_28");
                    put("cardB", "1_28");
                    put("cardC", "1_28");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
                    put("strikes", "12_153");
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                }},
                15,
                15,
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
    public void InnerStrengthStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("strength").getBlueprint();

        assertEquals("Inner Strength", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void InnerStrengthDeploysOnTableForFree() {
        var scn = GetScenario();
        var strength = scn.GetLSCard("strength");

        scn.StartGame();
        scn.MoveCardsToLSHand(strength);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSDeployCard(strength);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, strength);
    }

    @Test
    public void InnerStrengthPlacesOneCombatCardFaceDownUnderYourJediEachDeployPhaseToMaximumOfTwo() {
        var scn = GetScenario();
        var strength = scn.GetLSCard("strength");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var cardA = scn.GetLSCard("cardA");
        var cardB = scn.GetLSCard("cardB");
        var cardC = scn.GetLSCard("cardC");

        //test1: only a Jedi may receive a combat card
        //test2: one card per deploy phase
        //test3: also during opponent's deploy phase
        //test4: no more than two
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(strength);
        scn.MoveCardsToLocation(site, obi, luke);
        scn.MoveCardsToLSHand(cardA, cardB, cardC);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(strength);
        scn.LSChooseCard(obi);
        scn.LSChooseCard(cardA);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(obi, cardA)); //test1
        assertTrue(cardA.isCombatCard());
        assertInZone(Zone.STACKED_FACE_DOWN, cardA);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(strength)); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        scn.LSUseCardAction(strength); //test3
        scn.LSChooseCard(obi);
        scn.LSChooseCard(cardB);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(obi, cardB));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(strength)); //test4
    }

    @Test
    public void InnerStrengthCharacterMustBeJediToHaveCombatCards() {
        var scn = GetScenario();
        var strength = scn.GetLSCard("strength");
        var luke = scn.GetLSCard("luke");
        var cardA = scn.GetLSCard("cardA");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(strength);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLSHand(cardA);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertFalse(scn.LSCardActionAvailable(strength));
    }

    private void StackCombatCard(VirtualTableScenario scn, PhysicalCardImpl jedi, PhysicalCardImpl card) {
        scn.StackCardsFaceDownOn(jedi, card);
        card.setCombatCard(true);
    }
    private void StartDuel(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("strength"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("maul"));
        StackCombatCard(scn, scn.GetLSCard("obi"), scn.GetLSCard("closer"));
        scn.MoveCardsToDSHand(scn.GetDSCard("strikes"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(1);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("strikes"), "Initiate duel");
        scn.DSChooseCard(scn.GetLSCard("obi"));
        for (int i = 0; i < 60 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("strength"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void InnerStrengthCombatCardUsedInsteadOfDrawingDuelDestinyThenPlacedInUsedPile() {
        var scn = GetScenario();
        var strength = scn.GetLSCard("strength");
        var obi = scn.GetLSCard("obi");
        var closer = scn.GetLSCard("closer");
        var maul = scn.GetDSCard("maul");

        //test1: destiny 6 of the combat card wins a duel that the drawn 0 would lose
        //test2: used combat card goes to Used Pile
        scn.StartGame();
        StartDuel(scn);
        scn.LSUseCardAction(strength, "Use combat card");
        scn.LSChooseCard(closer);
        scn.PassAllResponses();

        assertTrue(scn.GetDSLostPile().contains(maul)); //test1
        assertInZone(Zone.AT_LOCATION, obi);
        assertTrue(scn.GetLSUsedPile().contains(closer)); //test2
    }

    @Test
    public void InnerStrengthCombatCardUseIsOptional() {
        var scn = GetScenario();
        var strength = scn.GetLSCard("strength");
        var obi = scn.GetLSCard("obi");
        var closer = scn.GetLSCard("closer");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        StartDuel(scn);
        assertTrue(scn.LSCardActionAvailable(strength, "Use combat card"));
        scn.LSPass();
        scn.PassAllResponses();
        scn.PassAllResponses();
        scn.PassAllResponses();

        assertTrue(scn.GetLSLostPile().contains(obi));
    }

    @Test
    public void InnerStrengthCombatCardsGoToUsedPileWhenJediLeavesTable() {
        var scn = GetScenario();
        var strength = scn.GetLSCard("strength");
        var obi = scn.GetLSCard("obi");
        var cardA = scn.GetLSCard("cardA");
        var vader = scn.GetDSCard("vader");

        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(strength);
        scn.MoveCardsToLocation(site, obi, vader);
        StackCombatCard(scn, obi, cardA);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(obi));
        assertTrue(scn.GetLSUsedPile().contains(cardA));
    }

    @Test
    public void InnerStrengthYouMayNotPlaySorryAboutTheMessOrClashOfSabers() {
        var scn = GetScenario();
        var strength = scn.GetLSCard("strength");
        var obi = scn.GetLSCard("obi");
        var saber = scn.GetLSCard("saber");
        var sorry = scn.GetLSCard("sorry");
        var clash = scn.GetLSCard("clash");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        //test1: both playable without Inner Strength
        //test2: neither with it
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, obi, stormtrooper);
        scn.AttachCardsTo(obi, saber);
        scn.MoveCardsToLSHand(sorry, clash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        assertTrue(scn.LSCardPlayAvailable(sorry)); //test1
        assertTrue(scn.LSCardPlayAvailable(clash));
        scn.LSPass();
        scn.DSPass();
        scn.MoveCardsToLSSideOfTable(strength);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(sorry)); //test2
        assertFalse(scn.LSCardPlayAvailable(clash));
    }

    @Test
    public void InnerStrengthOnlyOneCombatCardIsUsedInsteadOfOneDuelDestiny() {
        //test1: the second combat card is not offered for the destiny already replaced; test2: it is for the next destiny
        var scn = GetScenario();
        var strength = scn.GetLSCard("strength");
        var closer = scn.GetLSCard("closer");
        var cardA = scn.GetLSCard("cardA");

        scn.StartGame();
        StackCombatCard(scn, scn.GetLSCard("obi"), cardA);
        StartDuel(scn);
        int replaced = 0;
        for (int i = 0; i < 100 && scn.GetCurrentDecision().getText().toLowerCase().contains("response"); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(strength, "Use combat card")) {
                scn.LSUseCardAction(strength, "Use combat card");
                scn.LSChooseCard(++replaced == 1 ? closer : cardA);
                assertFalse(scn.LSAnyActionsAvailable()); //test1
            }
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(2, replaced); //test2
        assertInZone(Zone.USED_PILE, closer, cardA);
    }
}
