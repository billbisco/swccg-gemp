package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Darth Tyranus */
public class Card_213_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("jk", "9_24"); // Luke Skywalker, Jedi Knight
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                    put("mess", "2_57"); // Sorry About The Mess
                }},
                new HashMap<>() {{
                    put("card", "213_3"); // Darth Tyranus
                    put("trooper", "1_194"); // Stormtrooper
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
    public void DarthTyranusStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Darth Tyranus", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SEPARATIST);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        assertTrue(card.hasPersona(Persona.DOOKU));
    }

    @Test
    public void DarthTyranusDeploysForOneLessToEpisodeILocation() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(7, Cost(scn, card, lsSite), scn.epsilon);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card);
        assertEquals(force - (7 - 1), scn.GetDSForcePileCount());
    }

    @Test
    public void DarthTyranusLowersPowerAndImmunityOfJediHereByOne() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var obi = scn.GetLSCard("obi");
        var jk = scn.GetLSCard("jk");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, obi, jk, luke);
        int obiPower = scn.GetPower(obi);
        int lukePower = scn.GetPower(luke);
        float immunity = Immunity(scn, jk);
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(obiPower - 1, scn.GetPower(obi));
        assertEquals(lukePower, scn.GetPower(luke));
        assertEquals(immunity - 1, Immunity(scn, jk), scn.epsilon);
        assertEquals(6, Immunity(scn, card), scn.epsilon);
    }

    @Test
    public void DarthTyranusMayCancelAndRedrawOpponentsDestinyDuringBattle() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var obi = scn.GetLSCard("obi");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, obi);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(5);
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponses();
        scn.LSChooseYes();
        for (int i = 0; i < 8 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(card, "Cancel and re-draw destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSTotalDestiny());
    }

    @Test
    public void DarthTyranusIsImmuneToSorryAboutTheMess() {
        var scn = GetScenario();


        assertFalse(SorryAboutTheMessIsPlayable(scn, "card"));
    }

    @Test
    public void DarthTyranusOtherCharacterIsNotImmuneToSorryAboutTheMess() {
        var scn = GetScenario();


        assertTrue(SorryAboutTheMessIsPlayable(scn, "trooper"));
    }

    private boolean SorryAboutTheMessIsPlayable(VirtualTableScenario scn, String target) {
        var luke = scn.GetLSCard("luke");
        var mess = scn.GetLSCard("mess");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, scn.GetDSCard(target));
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(mess);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardPlayAvailable(mess);
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl character) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), character);
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), character, character, site, false, null, false, 0, null, false);
    }
}
