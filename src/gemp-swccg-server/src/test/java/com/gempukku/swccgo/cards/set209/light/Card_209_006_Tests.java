package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kenobi", "209_6");
                    put("clone", "210_9");
                    put("saber", "13_34");
                    put("otherSaber", "1_155");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void GeneralKenobiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kenobi").getBlueprint();

        assertEquals("General Kenobi", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_9);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        assertTrue(card.hasPersona(Persona.OBIWAN));
    }

    @Test
    public void GeneralKenobiTakesCloneOrReflectionsLightsaberIntoHandOncePerGame() {
        var scn = GetScenario();
        var kenobi = scn.GetLSCard("kenobi");
        var clone = scn.GetLSCard("clone");
        var saber = scn.GetLSCard("saber");
        var otherSaber = scn.GetLSCard("otherSaber");
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, kenobi);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(clone, saber, otherSaber, luke);
        scn.LSUseCardAction(kenobi, "Take card into hand");
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(saber);
        scn.PassAllResponses();
        assertInHand(saber);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(kenobi));
    }

    private VirtualTableScenario BattleWith(String companion) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("kenobi"), scn.GetDSCard("trooper"));
        if (companion != null) {
            scn.MoveCardsToLocation(site, scn.GetLSCard(companion));
        }
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void GeneralKenobiActivatesOneForceDuringBattleAloneOrWithClone() {
        //test1: alone; test2: with a clone; test3: with another character
        var scn = BattleWith(null);
        var kenobi = scn.GetLSCard("kenobi");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(kenobi, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount()); //test1
        assertTrue(BattleWith("clone").LSActionAvailable("Activate 1 Force")); //test2
        assertFalse(BattleWith("luke").LSActionAvailable("Activate 1 Force")); //test3
    }

    @Test
    public void GeneralKenobiAddsOneToJustDrawnDestinyInsteadOfActivatingForce() {
        //test1: adds 1 to battle destiny; test2: once per battle for either
        var scn = BattleWith(null);
        var kenobi = scn.GetLSCard("kenobi");
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW");
        scn.PassResponses("ABOUT_TO_DRAW");
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(kenobi, "Add 1");
        for (int i = 0; i < 40 && scn.GetLSTotalDestiny() == 0; i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(3 + 1, scn.GetLSTotalDestiny()); //test1
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), kenobi), scn.epsilon);
    }
}
