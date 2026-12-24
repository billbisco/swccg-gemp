package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_025_Tests {
    /** Objective or Epic Event outside the deck, so that the game does not start with it. */
    private static final StartingSetup OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("family", "217_50"); // The Force Is Strong In My Family, a [Skywalker] Epic Event
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("greatest", "227_25"); // The Greatest Of All The Jedi
                    put("anakin", "216_21"); // Anakin Skywalker, Jedi Knight
                    put("padawan", "200_2"); // Anakin Skywalker, Padawan Learner, no Jedi
                    put("saber", "3_71"); // Anakin's Lightsaber
                    put("cannon", "3_75"); // Golan Laser Battery, not carried by Anakin
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("fett", "15_157"); // Boba Fett
                    put("guard", "15_161"); // Emperor's Royal Guard
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                    put("cantina", "1_290"); // Tatooine: Cantina
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                OUTSIDE_DECK, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheGreatestOfAllTheJediStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("greatest").getBlueprint();
        assertEquals("The Greatest Of All The Jedi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.SKYWALKER);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheGreatestOfAllTheJediNeedsYourSkywalkerEpicEvent() {
        for (boolean epicEvent : new boolean[] {true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (epicEvent)
                scn.MoveCardsToLSSideOfTable(scn.GetLSCard("family"));
            scn.MoveCardsToLSHand(scn.GetLSCard("greatest"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(epicEvent, scn.LSCardPlayAvailable(scn.GetLSCard("greatest")));
        }
    }

    @Test
    public void TheGreatestOfAllTheJediSetsYourPersonalForceGenerationToTwo() {
        var scn = GetScenario();
        scn.StartGame();
        var query = scn.game().getModifiersQuerying();
        float light = query.getTotalForceGeneration(scn.gameState(), scn.LS); // icons and personal Force generation of 1
        float dark = query.getTotalForceGeneration(scn.gameState(), scn.DS);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("greatest"));
        assertEquals(light + 1, query.getTotalForceGeneration(scn.gameState(), scn.LS), scn.epsilon);
        assertEquals(dark, query.getTotalForceGeneration(scn.gameState(), scn.DS), scn.epsilon);
    }

    /** Light Side battles Dark Side's three characters at the Cantina with these cards; up to the weapons segment. */
    private VirtualTableScenario BattleWith(String... light) {
        var scn = GetScenario();
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("greatest"));
        for (String name : light)
            scn.MoveCardsToLocation(cantina, scn.GetLSCard(name));
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("fett"), scn.GetDSCard("guard"), scn.GetDSCard("vader"));
        if (light[0].equals("anakin"))
            scn.AttachCardsTo(scn.GetLSCard("anakin"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(cantina);
        return scn;
    }

    private float TotalBattleDestiny(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getTotalBattleDestiny(scn.gameState(), player, 4);
    }

    @Test
    public void TheGreatestOfAllTheJediAddsOneForEachOpposingCharacterOnlyWhileJediAnakinIsAlone() {
        var alone = BattleWith("anakin");
        assertEquals(4 + 3, TotalBattleDestiny(alone, alone.LS), alone.epsilon);
        assertEquals(4, TotalBattleDestiny(alone, alone.DS), alone.epsilon);
        var together = BattleWith("anakin", "wedge");
        assertEquals(4, TotalBattleDestiny(together, together.LS), together.epsilon);
        var padawan = BattleWith("padawan");
        assertEquals(4, TotalBattleDestiny(padawan, padawan.LS), padawan.epsilon);
    }

    /** Anakin swings his lightsaber at this character without hitting. */
    private void SwingAt(VirtualTableScenario scn, String target) {
        scn.LSUseCardAction(scn.GetLSCard("saber"));
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(0);
        scn.PassAllResponses();
    }

    @Test
    public void TheGreatestOfAllTheJediLetsAnakinsWeaponFireTwice() {
        var scn = BattleWith("anakin");
        //test1: Effect is placed out of play as the cost
        //test2: the lightsaber fires twice, not three times
        var saber = scn.GetLSCard("saber");
        scn.LSUseCardAction(scn.GetLSCard("greatest"), "Fire a weapon twice");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(saber))
            scn.LSChooseCard(saber);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("greatest")); //test1
        scn.DSPass();
        SwingAt(scn, "fett");
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(saber)); //test2
        SwingAt(scn, "guard");
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(saber)); //test2
    }

    @Test
    public void TheGreatestOfAllTheJediLeavesWeaponAtOneShotWhenDeclined() {
        var scn = BattleWith("anakin");
        SwingAt(scn, "fett");
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("saber")));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("greatest"));
    }

    @Test
    public void TheGreatestOfAllTheJediHelpsOnlyAnakinsOwnWeapon() {
        var armed = BattleWith("anakin", "cannon");
        armed.LSUseCardAction(armed.GetLSCard("greatest"), "Fire a weapon twice");
        assertFalse(armed.LSAnyDecisionsAvailable() && armed.LSHasCardChoiceAvailable(armed.GetLSCard("cannon")));

        var together = BattleWith("anakin", "wedge");
        assertFalse(together.LSCardActionAvailable(together.GetLSCard("greatest")));
        var padawan = BattleWith("padawan");
        assertFalse(padawan.LSCardActionAvailable(padawan.GetLSCard("greatest")));
    }
}
