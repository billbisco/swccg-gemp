package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mace", "201_42");
                    put("saber", "201_21");
                }},
                new HashMap<>() {{
                    put("boba", "13_59");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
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
    public void MaceWinduStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mace").getBlueprint();

        assertEquals("Mace Windu", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    @Test
    public void MaceWinduMaySwingOneLightsaberTwiceDuringBattle() {
        var scn = GetScenario();
        var mace = scn.GetLSCard("mace");
        var saber = scn.GetLSCard("saber");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mace, trooper, trooper2, vader);
        scn.AttachCardsTo(mace, saber);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        for (var target : new PhysicalCardImpl[]{trooper, trooper2}) {
            scn.PrepareLSDestiny(5);
            scn.PrepareLSDestiny(5);
            scn.LSUseCardAction(saber, "Fire");
            scn.LSChooseCard(target);
            scn.PassAllResponses();
            assertTrue(target.isHit());
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(saber));
    }

    @Test
    public void MaceWinduKeepsFettsHereFromAddingBattleDestiny() {
        var scn = GetScenario();
        var mace = scn.GetLSCard("mace");
        var boba = scn.GetDSCard("boba");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, boba, vader);
        assertFalse(scn.game().getModifiersQuerying().mayNotAddBattleDestinyDraws(scn.gameState(), boba));
        scn.MoveCardsToLocation(dsSite, mace);
        assertTrue(scn.game().getModifiersQuerying().mayNotAddBattleDestinyDraws(scn.gameState(), boba));
        assertFalse(scn.game().getModifiersQuerying().mayNotAddBattleDestinyDraws(scn.gameState(), vader));
        scn.MoveCardsToLocation(lsSite, boba);
        assertFalse(scn.game().getModifiersQuerying().mayNotAddBattleDestinyDraws(scn.gameState(), boba));
    }

    @Test
    public void MaceWinduIsImmuneToAttritionLessThanSixOrEightWithADarkJedi() {
        var scn = GetScenario();
        var mace = scn.GetLSCard("mace");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mace, trooper);
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), mace), scn.epsilon);
        scn.MoveCardsToLocation(dsSite, vader);
        assertEquals(8, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), mace), scn.epsilon);
    }
}
