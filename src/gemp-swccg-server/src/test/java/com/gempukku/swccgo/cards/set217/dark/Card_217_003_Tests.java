package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nabrun", "1_97"); // Nabrun Leids
                    put("padme", "12_22"); // Queen Amidala (unique Republic character)
                    put("gungan", "14_13");
                    put("luke", "1_19");
                    put("alter", "1_69");
                }},
                new HashMap<>() {{
                    put("effect", "217_3");
                    put("gane", "12_105"); // Edcel Bar Gane (unique Republic character, ability 2)
                    put("gunray", "12_112"); // Nute Gunray (ability 4)
                    put("guard", "12_100"); // Coruscant Guard (not unique)
                    put("vader", "1_168");
                    put("droidship", "12_181"); // Droid Starfighter
                    put("tie", "1_304");
                    put("elis", "1_243"); // Elis Helrot
                    put("naboo", "12_169");
                    put("coruscantBay", "7_276"); // Coruscant: Docking Bay (no [Episode I])
                    put("bay94", "1_291"); // Tatooine: Docking Bay 94
                    put("espaBay", "12_177"); // Tatooine: Mos Espa Docking Bay ([Episode I])
                    put("st1", "1_194");
                    put("cantina", "1_290"); // Tatooine: Cantina (interior)
                    put("dunes", "1_293"); // Tatooine: Jundland Wastes
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BeginLandingYourTroopsFightersStraightAheadStatsAreCorrect() {
        /**
         * Title: Begin Landing Your Troops & Fighters Straight Ahead
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode I, Virtual Set 17
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("effect").getBlueprint();

        assertEquals("Begin Landing Your Troops & Fighters Straight Ahead", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BeginLandingYourTroopsAddsTwoToForfeitOfYourUniqueRepublicCharactersOfAbilityLessThanFour() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("gane"), scn.GetDSCard("gunray"), scn.GetDSCard("guard"), scn.GetDSCard("st1"), scn.GetLSCard("padme"));
        int gane = scn.GetForfeit(scn.GetDSCard("gane"));
        int gunray = scn.GetForfeit(scn.GetDSCard("gunray"));
        int guard = scn.GetForfeit(scn.GetDSCard("guard"));
        int st1 = scn.GetForfeit(scn.GetDSCard("st1"));
        int padme = scn.GetForfeit(scn.GetLSCard("padme"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("effect"));
        assertEquals(gane + 2, scn.GetForfeit(scn.GetDSCard("gane")));
        assertEquals(gunray, scn.GetForfeit(scn.GetDSCard("gunray")));
        assertEquals(guard, scn.GetForfeit(scn.GetDSCard("guard")));
        assertEquals(st1, scn.GetForfeit(scn.GetDSCard("st1")));
        assertEquals(padme, scn.GetForfeit(scn.GetLSCard("padme")));
    }

    @Test
    public void BeginLandingYourTroopsAddsTwoToForfeitOfYourTradeFederationStarships() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("droidship"), scn.GetDSCard("tie"));
        int droidship = scn.GetForfeit(scn.GetDSCard("droidship"));
        int tie = scn.GetForfeit(scn.GetDSCard("tie"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("effect"));
        assertEquals(droidship + 2, scn.GetForfeit(scn.GetDSCard("droidship")));
        assertEquals(tie, scn.GetForfeit(scn.GetDSCard("tie")));
    }

    private VirtualTableScenario WithTransportCards(boolean effect) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetDSCard("dunes"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (effect) scn.MoveCardsToSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToHand(scn.GetDSCard("elis"), scn.GetLSCard("nabrun"));
        return scn;
    }

    @Test
    public void BeginLandingYourTroopsLimitsElisHelrotToOwnersMovePhase() {
        //test1: without the Effect playable in the control phase; test2: with it not
        //test3: playable in your move phase; test4: not in opponent's move phase
        var scn = WithTransportCards(false);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("elis"))); //test1
        scn = WithTransportCards(true);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("elis"))); //test2
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("elis"))); //test3
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("elis"))); //test4
    }

    @Test
    public void BeginLandingYourTroopsLimitsNabrunLeidsToOwnersMovePhase() {
        var scn = WithTransportCards(true);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("nabrun")));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("nabrun")));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("nabrun")));
    }

    @Test
    public void BeginLandingYourTroopsLimitsTransportToExteriorSites() {
        var scn = WithTransportCards(true);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(scn.GetDSCard("elis"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("dunes")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("cantina")));
        scn.DSChooseCard(scn.GetDSCard("dunes"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("cantina")));
    }

    @Test
    public void BeginLandingYourTroopsDeploysEpisodeIOrCoruscantDockingBayOncePerTurn() {
        //test1: an [Episode I] or a Coruscant docking bay, not another one, not another [Episode I] location
        //test2: once per turn; test3: again next turn
        var scn = Start();
        var effect = scn.GetDSCard("effect");
        scn.MoveCardsToSideOfTable(effect);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(effect, "Deploy docking bay");
        assertTrue(DSMayChoose(scn, "coruscantBay")); //test1
        assertTrue(DSMayChoose(scn, "espaBay"));
        assertTrue(DSOnlySees(scn, "bay94"));
        assertTrue(DSOnlySees(scn, "naboo"));
        scn.DSChooseCard(scn.GetDSCard("coruscantBay"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("coruscantBay"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(effect)); //test2
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(effect, "Deploy docking bay")); //test3
    }

    @Test
    public void BeginLandingYourTroopsAddsOneToYourForceGenerationAtNabooSystemYouOccupyWithTradeFederationStarship() {
        //test1: only another starship there; test2: a [Trade Federation] starship
        var scn = Start();
        var naboo = scn.GetDSCard("naboo");
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, scn.GetDSCard("tie"));
        var query = scn.game().getModifiersQuerying();
        float dark = query.getForceGenerationFromLocation(scn.gameState(), naboo, VirtualTableScenario.DS);
        float light = query.getForceGenerationFromLocation(scn.gameState(), naboo, VirtualTableScenario.LS);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("effect"));
        assertEquals(dark, query.getForceGenerationFromLocation(scn.gameState(), naboo, VirtualTableScenario.DS), scn.epsilon); //test1
        scn.MoveCardsToLocation(naboo, scn.GetDSCard("droidship"));
        assertEquals(dark + 1, query.getForceGenerationFromLocation(scn.gameState(), naboo, VirtualTableScenario.DS), scn.epsilon); //test2
        assertEquals(light, query.getForceGenerationFromLocation(scn.gameState(), naboo, VirtualTableScenario.LS), scn.epsilon);
    }

    @Test
    public void BeginLandingYourTroopsIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("effect"));
        assertTrue(ImmuneTo(scn, scn.GetDSCard("effect"), Title.Alter));
        assertFalse(ImmuneTo(scn, scn.GetDSCard("effect"), Title.Sense));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }
}
