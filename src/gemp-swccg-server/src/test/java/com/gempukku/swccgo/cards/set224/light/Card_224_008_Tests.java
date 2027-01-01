package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("warrior", "224_8");
                    put("family", "217_50"); // The Force Is Strong In My Family ([Skywalker] Epic Event)
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                    put("han", "1_11");
                    put("ben", "15_9"); // Old Ben Kenobi (a Jedi)
                    put("saber", "210_3"); // Anakin's Lightsaber
                    put("corridor", "224_13"); // Cloud City: Lower Corridor
                    put("chamber", "225_41"); // Cloud City: Carbonite Chamber
                    put("other", "1_146");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "1_234"); // Alter
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ACunningWarriorStatsAreCorrect() {
        /**
         * Title: A Cunning Warrior
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Skywalker, Virtual Set 24
         * Set: Virtual Set 24
         * Lore: Luke's experience on Dagobah gave him great skill in using the Force. Vader had to keep his focus on Luke at all times, or face the consequences.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("warrior").getBlueprint();

        assertEquals("A Cunning Warrior", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Luke's experience on Dagobah gave him great skill in using the Force. Vader had to keep his focus on Luke at all times, or face the consequences.", card.getLore());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SKYWALKER);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("family"), scn.GetLSCard("warrior"));
        return scn;
    }

    @Test
    public void ACunningWarriorDeploysOnlyWithYourSkywalkerEpicEventOnTable() {
        for (boolean event : new boolean[]{true, false}) {
            var scn = Start();
            if (event) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("family"));
            scn.MoveCardsToLSHand(scn.GetLSCard("warrior"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(event, scn.LSDeployAvailable(scn.GetLSCard("warrior")));
        }
    }

    private int BattleCost(String hero, boolean yours) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(hero), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        if (!yours) {
            scn.GetLSCard(hero).setOwner(VirtualTableScenario.DS);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(hero));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        int pile = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        return pile - scn.GetLSForcePileCount();
    }

    @Test
    public void ACunningWarriorInitiatesBattlesForFreeWhereYouHaveSkywalker() {
        //test1: your Skywalker; test2: none; test3: a Skywalker who crossed over to the opponent
        assertEquals(0, BattleCost("luke", true)); //test1
        assertEquals(1, BattleCost("han", true)); //test2
        assertEquals(1, BattleCost("luke", false)); //test3
    }

    @Test
    public void ACunningWarriorDeploysAnakinsLightsaberOrCloudCityCorridorOncePerTurn() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("saber"), scn.GetLSCard("corridor"), scn.GetLSCard("chamber"), scn.GetLSCard("other"));
        scn.LSUseCardAction(scn.GetLSCard("warrior"), "Deploy card");
        assertTrue(LSMayChoose(scn, "saber"));
        assertTrue(LSMayChoose(scn, "corridor"));
        assertTrue(LSOnlySees(scn, "chamber"));
        assertTrue(LSOnlySees(scn, "other"));
        scn.LSChooseCard(scn.GetLSCard("corridor"));
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("corridor"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("warrior"), "Deploy card"));
    }

    private VirtualTableScenario Battle(String hero) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(hero), scn.GetLSCard("ben"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    @Test
    public void ACunningWarriorActivatesOneForceOncePerBattleInvolvingJediSkywalker() {
        var scn = Battle("jedi");
        int pile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("warrior"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(pile + 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("warrior"), "Activate 1 Force"));
        scn = Battle("luke");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("warrior"), "Activate 1 Force"));
    }

    @Test
    public void ACunningWarriorIsImmuneToAlter() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }
}
