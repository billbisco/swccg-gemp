package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** General Jar Jar */
public class Card_14_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generalJarJar", "14_11");
                    put("munchen", "11_16"); // Brisky Morning Munchen
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("droid", "14_80"); // Infantry Battle Droid
                    put("droid2", "14_80"); // Infantry Battle Droid
                    put("storm", "1_194"); // Stormtrooper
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
    public void GeneralJarJarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("generalJarJar").getBlueprint();
        
        assertEquals("General Jar Jar", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.GUNGAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.JAR_JAR);
        }});
    }

    @Test
    public void GeneralJarJarTakesBriskyMorningMunchenIntoHandOncePerGame() {
        var scn = GetScenario();
        var generalJarJar = scn.GetLSCard("generalJarJar");
        var munchen = scn.GetLSCard("munchen");
        var luke = scn.GetLSCard("luke");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, generalJarJar);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(munchen, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(generalJarJar);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(munchen));
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(munchen);
        scn.PassAllResponses();
        assertInHand(munchen);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(generalJarJar));
    }

    /** Jar Jar targets a battle droid in battle with the given destinies. */
    private void Targets(VirtualTableScenario scn, int yours, int opponents) {
        var generalJarJar = scn.GetLSCard("generalJarJar");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dstart, generalJarJar, droid, droid2, storm);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        while (!(scn.LSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PrepareLSDestiny(yours);
        scn.PrepareDSDestiny(opponents);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(generalJarJar, "droid lost");
        assertTrue(scn.LSHasCardChoicesAvailable(droid, droid2));
        assertTrue(scn.LSHasCardChoiceNotAvailable(storm));
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void GeneralJarJarDroidIsLostIfYourDestinyPlusOneExceedsOpponentsDestinyOncePerBattle() {
        var scn = GetScenario();
        //test1: 4 + 1 > 4
        //test2: once per battle
        var generalJarJar = scn.GetLSCard("generalJarJar");
        var droid = scn.GetDSCard("droid");
        scn.StartGame();
        Targets(scn, 4, 4);
        assertInZone(Zone.LOST_PILE, droid); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(generalJarJar, "droid lost")); //test2
    }

    @Test
    public void GeneralJarJarDroidIsNotLostIfYourDestinyPlusOneEqualsOpponentsDestiny() {
        var scn = GetScenario();
        var droid = scn.GetDSCard("droid");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        Targets(scn, 3, 4);
        assertAtLocation(dstart, droid);
    }
}
