package com.gempukku.swccgo.cards.set220.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_220_008_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("agents", "10_29"); // Agents Of Black Sun ([Reflections II])
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generator", "220_8");
                    put("jedi", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("luke", "1_19");
                    put("anakin", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("communing", "216_24"); // Communing
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("yoda", "4_2"); // Yoda
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader (a Dark Jedi)
                    put("trooper", "1_194");
                    put("xizor", "10_45"); // Prince Xizor
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void NabooTheedPalaceGeneratorStatsAreCorrect() {
        /**
         * Title: Naboo: Theed Palace Generator
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Icons: Dark Force x2, Light Force x2, Reflections Iii, Episode I, Interior Site, Planet, Virtual Set 20
         * Keywords: Theed Palace Site
         * Set: Virtual Set 20
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("generator").getBlueprint();

        assertEquals("Naboo: Theed Palace Generator", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("generator"), Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("generator"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_20, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_20);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("generator"));
        return scn;
    }

    @Test
    public void NabooTheedPalaceGeneratorMakesDarkJediPlusOneAndJediPlusTwoHere() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("jedi"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        int vader = scn.GetPower(scn.GetDSCard("vader")), jedi = scn.GetPower(scn.GetLSCard("jedi")), luke = scn.GetPower(scn.GetLSCard("luke")), trooper = scn.GetPower(scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("generator"), scn.GetDSCard("vader"), scn.GetLSCard("jedi"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        assertEquals(vader + 1, scn.GetPower(scn.GetDSCard("vader")));
        assertEquals(jedi + 2, scn.GetPower(scn.GetLSCard("jedi")));
        assertEquals(luke, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(trooper, scn.GetPower(scn.GetDSCard("trooper")));
    }

    @Test
    public void NabooTheedPalaceGeneratorDarkSideForceDrainIsMinusOneHere() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("generator"), scn.GetDSCard("trooper"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("generator"), VirtualTableScenario.DS), scn.epsilon);
        scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("generator"), scn.GetLSCard("luke"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("generator"), VirtualTableScenario.LS), scn.epsilon);
    }

    private boolean Flips(String communing, String hero) {
        var scn = Table();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard(communing));
        scn.GetDSCard("agents").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("agents"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(hero));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("xizor"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.GetDSCard("agents").isFlipped();
    }

    @Test
    public void NabooTheedPalaceGeneratorMakesReflectionsIIObjectiveTargetAnakinWhileQuiGonCommuning() {
        //test1: Qui-Gon 'communing'; test2: another Jedi 'communing'
        assertTrue(Flips("quigon", "luke")); //test1
        assertFalse(Flips("quigon", "anakin"));
        assertFalse(Flips("yoda", "luke")); //test2
        assertTrue(Flips("yoda", "anakin"));
    }
}
