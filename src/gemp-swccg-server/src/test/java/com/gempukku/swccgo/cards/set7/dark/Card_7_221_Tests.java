package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

public class Card_7_221_Tests {
    /** The printing under test; other printings that play the same run these tests too. */
    protected String CardId() {
        return "7_221";
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("herd", CardId());
                    put("jundland", "1_293");
                    put("carkoon", "6_170");
                    put("cantina", "1_290");
                    put("tusken", "1_196");
                    put("bantha", "1_307");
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
    public void BanthaHerdStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("herd").getBlueprint();

        assertEquals("Bantha Herd", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.MOBILE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BanthaHerdDeploysOnExteriorTatooineSiteAndMovesBackAndForthInYourControlPhase() {
        var scn = GetScenario();
        var herd = scn.GetDSCard("herd");
        var jundland = scn.GetDSCard("jundland");
        var carkoon = scn.GetDSCard("carkoon");
        var cantina = scn.GetDSCard("cantina");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(jundland);
        scn.MoveLocationToTable(carkoon);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToDSHand(herd);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(herd);
        assertTrue(scn.DSHasCardChoicesAvailable(jundland, carkoon, dsSite));
        assertTrue(scn.DSHasCardChoicesNotAvailable(cantina, lsSite));
        scn.DSChooseCard(jundland);
        scn.PassAllResponses();
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jundland, herd));

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(jundland, herd));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(herd);
        scn.PassAllResponses();
        var first = herd.getAttachedTo();
        assertNotSame(jundland, first);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(herd));

        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(jundland, herd));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertNotSame(jundland, herd.getAttachedTo());
        assertNotSame(first, herd.getAttachedTo());
    }

    @Test
    public void BanthaHerdMayAddOneBattleDestinyWithYourTuskenRaiderOrBanthaHere() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var herd = scn.GetDSCard("herd");
        var tusken = scn.GetDSCard("tusken");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(dsSite, herd);
        scn.MoveCardsToLocation(dsSite, tusken, rebel);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.DSUseCardAction(herd);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(herd));
    }

    @Test
    public void BanthaHerdMayAddOneBattleDestinyWithYourBantha() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var herd = scn.GetDSCard("herd");
        var bantha = scn.GetDSCard("bantha");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(dsSite, herd);
        scn.MoveCardsToLocation(dsSite, bantha, trooper, rebel);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertTrue(scn.DSCardActionAvailable(herd));
    }

    @Test
    public void BanthaHerdAddsNoBattleDestinyWithoutThem() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var herd = scn.GetDSCard("herd");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(dsSite, herd);
        scn.MoveCardsToLocation(dsSite, trooper, rebel);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertFalse(scn.DSCardActionAvailable(herd));
    }
}
