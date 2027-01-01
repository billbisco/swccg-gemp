package com.gempukku.swccgo.cards.set102.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_102_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tedn", "102_5");
                    put("figrin", "1_9");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("jawa", "1_182");
                    put("bib", "6_98");
                    put("vader", "1_168");
                    put("barquin", "7_166");
                    put("jawa2", "1_182");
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
    public void TednDahaiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tedn").getBlueprint();

        assertEquals("Tedn Dahai", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JEDI_PACK, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BITH, card.getSpecies());
        assertTrue(card.hasPersona(Persona.TEDN_DAHAI));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void TednDahaiMayCancelGameTextOfOpponentsAlienPresentForOneForcePerOtherMusicianDuringAnyControlPhase() {
        var scn = GetScenario();
        var tedn = scn.GetLSCard("tedn");
        var figrin = scn.GetLSCard("figrin");
        var luke = scn.GetLSCard("luke");
        var jawa = scn.GetDSCard("jawa");
        var bib = scn.GetDSCard("bib");
        var vader = scn.GetDSCard("vader");
        var jawa2 = scn.GetDSCard("jawa2");
        //test1: opponent's alien present only
        //test2: 1 Force
        //test3: for the rest of the turn
        //test4: once for one other musician
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tedn, figrin, bib, jawa, vader, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa2);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(tedn, "Cancel an alien's game text");
        assertTrue(scn.LSHasCardChoicesAvailable(bib, jawa)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(vader, figrin, jawa2));
        scn.LSChooseCard(bib);
        scn.PassAllResponses();
        assertEquals(1, force - scn.GetLSForcePileCount()); //test2
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), bib)); //test3
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(tedn)); //test4
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), bib));
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(tedn, "Cancel an alien's game text"));
    }

    @Test
    public void TednDahaiMayCancelTwiceWithTwoOtherMusicians() {
        var scn = GetScenario();
        var tedn = scn.GetLSCard("tedn");
        var figrin = scn.GetLSCard("figrin");
        var bib = scn.GetDSCard("bib");
        var barquin = scn.GetDSCard("barquin");
        //test1: the opponent's musician counts too
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tedn, figrin, bib, barquin);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.LSUseCardAction(tedn, "Cancel an alien's game text");
        scn.LSChooseCard(bib);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(tedn, "Cancel an alien's game text"); //test1
        scn.LSChooseCard(barquin);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(tedn));
    }

    @Test
    public void TednDahaiCannotCancelGameTextWithoutAnotherMusician() {
        var scn = GetScenario();
        var tedn = scn.GetLSCard("tedn");
        var figrin = scn.GetLSCard("figrin");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tedn, bib);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), figrin);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(tedn));
    }
}
