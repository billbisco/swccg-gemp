package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.finishBattle;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.immunity;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.setup;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.stepTo;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.table;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The Galaxy May Need A Legend / We Need Luke Skywalker: as first printed (211_36o), PC-E1 (o1), PC-E2 (o2) and
 * PC-E3 (o3).
 */
public class Card_211_036_TextStates_Tests {
    private static final String[] OLDER = {"211_36o", "211_36o1", "211_36o2", "211_36o3"};

    private static VirtualTableScenario started(String objective) {
        var scn = table("hut=211_44 tuanul=204_31 cliffs=211_47 luke=1_19 jediLuke=210_20 obiwan=1_21 quigon=11_11 finn=204_6 rey=204_9 poe=204_8 villager=204_13 trooper1=1_28 blaster=1_152",
                "snoke=209_39 vader=1_168 st1=1_194 st2=1_194 rifle=1_312",
                setup("objective=" + objective + " ahchto=" + (objective.equals("211_36") ? "210_1" : "211_48") + " niima=204_27", s -> s.LSChooseCard(s.GetLSCard("niima"))),
                StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        return scn;
    }

    @Test
    public void TheGalaxyMayNeedALegendOlderTextsStartWithTheAhchToSystem() {
        for (String objective : OLDER) {
            var scn = started(objective);
            assertInZone(Zone.LOCATIONS, scn.GetLSCard("ahchto"), scn.GetLSCard("niima"));
        }
    }

    @Test
    public void TheGalaxyMayNeedALegendOlderTextsLimitOnlyLukeAndLaterASecondJedi() {
        //test1: Obi-Wan Kenobi may deploy (not with the current card); test2: with a Jedi on table, until PC-E2
        for (String objective : new String[]{"211_36o", "211_36o1", "211_36o2", "211_36o3", "211_36"}) {
            var scn = started(objective);
            scn.MoveCardsToLSHand(scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
            scn.LSActivateForceCheat(10);
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("luke")));
            assertEquals(objective, !objective.equals("211_36"), scn.LSDeployAvailable(scn.GetLSCard("obiwan"))); //test1
            if (objective.equals("211_36"))
                continue;
            scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("jediLuke"));
            scn.LSPass();
            scn.DSPass();
            stepTo(scn, LS, Phase.MOVE);
            stepTo(scn, DS, Phase.CONTROL);
            stepTo(scn, LS, Phase.DEPLOY);
            assertEquals(objective, objective.matches("211_36o1?"), scn.LSDeployAvailable(scn.GetLSCard("obiwan"))); //test2
        }
    }

    @Test
    public void TheGalaxyMayNeedALegendOlderTextsUseOneForceForTheLocation() {
        for (String objective : new String[]{"211_36o", "211_36o1", "211_36o2", "211_36o3", "211_36"}) {
            var scn = started(objective);
            scn.LSActivateForceCheat(4);
            scn.SkipToLSTurn(Phase.DEPLOY);
            inReserveDeck(scn, scn.GetLSCard("hut"), scn.GetLSCard("tuanul"));
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(scn.GetLSCard("objective"), "Deploy location");
            for (int i = 0; i < 6 && !mayChoose(scn, LS, scn.GetLSCard("hut")); i++)
                step(scn);
            assertTrue(mayChoose(scn, LS, scn.GetLSCard("tuanul")));
            assertEquals(objective, objective.equals("211_36") ? 0 : 1, force - scn.GetLSForcePileCount());
        }
    }

    /** Flips the Objective in a battle at Niima Outpost Shipyard that the Light Side initiates. */
    private static VirtualTableScenario flippedInBattle(String objective, String... light) {
        var scn = started(objective);
        var niima = scn.GetLSCard("niima");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("snoke"));
        scn.MoveLocationToTable(scn.GetLSCard("cliffs"));
        scn.MoveCardsToLocation(scn.GetLSCard("cliffs"), scn.GetLSCard("jediLuke"));
        for (String card : light)
            scn.MoveCardsToLocation(niima, scn.GetLSCard(card));
        scn.MoveCardsToLocation(niima, scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("finn"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        scn.LSActivateForceCheat(5);
        scn.DSActivateForceCheat(5);
        stepTo(scn, LS, Phase.BATTLE);
        scn.LSInitiateBattle(niima);
        assertTrue(passUntil(scn, LS, scn.GetLSCard("objective"), "Flip"));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Flip");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("jediLuke"));
        return scn;
    }

    @Test
    public void WeNeedLukeSkywalkerOlderTextsStopOnlyOpponentsWeaponsAndLimitImmunityToFive() {
        //test1: your weapons may fire until PC-E3; test2: opponent's may not; test3: < 5 until PC-E3
        for (String objective : OLDER) {
            boolean e3 = objective.equals("211_36o3");
            var scn = flippedInBattle(objective, "finn", "rey");
            assertTrue(scn.AwaitingLSWeaponsSegmentActions());
            assertEquals(objective, !e3, scn.LSCardActionAvailable(scn.GetLSCard("blaster"), "Fire")); //test1
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("rifle"), "Fire")); //test2
            assertEquals(objective, e3 ? 6 : 5, immunity(scn, scn.GetDSCard("snoke")), scn.epsilon); //test3
        }
    }

    private static boolean mayRedrawOpponentsDestiny(String objective, String... light) {
        var scn = flippedInBattle(objective, light);
        boolean offered = false;
        for (int i = 0; i < 80 && !offered && scn.IsActiveBattle(); i++) {
            offered = offered(scn, LS, scn.GetLSCard("objective"), "Cancel destiny");
            if (!offered)
                step(scn);
        }
        return offered;
    }

    @Test
    public void WeNeedLukeSkywalkerOlderTextsRedrawInOtherBattles() {
        //test1: one Resistance character; test2: two, one of them not unique; test3: two unique ones
        String[] one = {"finn"};
        String[] two = {"finn", "villager"};
        String[] twoUnique = {"finn", "rey"};
        assertTrue(mayRedrawOpponentsDestiny("211_36o", one)); //test1
        assertFalse(mayRedrawOpponentsDestiny("211_36o1", one));
        assertTrue(mayRedrawOpponentsDestiny("211_36o1", two)); //test2
        assertFalse(mayRedrawOpponentsDestiny("211_36o2", two));
        assertFalse(mayRedrawOpponentsDestiny("211_36o3", two));
        assertTrue(mayRedrawOpponentsDestiny("211_36o2", twoUnique)); //test3
        assertTrue(mayRedrawOpponentsDestiny("211_36o3", twoUnique));
    }

    /** Total of your Force drain with two unique Resistance characters, and the Force opponent loses in all. */
    private static List<Integer> drainWithTwoUniqueResistanceCharacters(String objective) {
        var scn = flippedInBattle(objective, "finn");
        finishBattle(scn);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("finn"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        stepTo(scn, DS, Phase.DRAW);
        var niima = scn.GetLSCard("niima");
        scn.MoveCardsToLocation(niima, scn.GetLSCard("poe"), scn.GetLSCard("rey"));
        stepTo(scn, LS, Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(niima);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int total = scn.GetForceDrainTotal();
        for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++)
            step(scn);
        return List.of(total - scn.GetDSIconsOnLocation(niima), scn.GetDSLostPileCount() - lost - total);
    }

    @Test
    public void WeNeedLukeSkywalkerE2MakesOpponentLoseOneForceInsteadOfAddingToTheDrain() {
        assertEquals(List.of(1, 0), drainWithTwoUniqueResistanceCharacters("211_36o"));
        assertEquals(List.of(1, 0), drainWithTwoUniqueResistanceCharacters("211_36o1"));
        assertEquals(List.of(0, 1), drainWithTwoUniqueResistanceCharacters("211_36o2"));
        assertEquals(List.of(1, 0), drainWithTwoUniqueResistanceCharacters("211_36o3"));
    }

    @Test
    public void TheGalaxyMayNeedALegendTextStates() {
        String front = "Deploy Ahch-To system and any [Episode VII] battleground. For remainder of game, ";
        String frontEnd = "While this side up, once per turn, may use 1 Force to [download] an Ahch-To location or [Episode VII] battleground. May flip this card if Luke on Ahch-To and a battle was just initiated involving a Resistance character.";
        String printed = front + "you may not Force drain on Ahch-To. You may not deploy [Episode I] locations or non-[Episode VII] Luke. Once per game, may take any one card into hand from Force Pile; reshuffle. Luke deploys only to Ahch-To. " + frontEnd;
        String e2 = front + "Luke deploys only to Ahch-To. You may not Force drain on Ahch-To. You may not deploy [Episode I] locations or non-[Episode VII] Luke. You may not deploy Jedi while a Jedi on table. Once per game, may take any one card into hand from Force Pile; reshuffle. " + frontEnd;
        String back = "Immediately place Luke out of play (ignore [Death Star II] objective restrictions, if any). For remainder of battle, ";
        String five = back + "opponent may not fire weapons. While this side up, opponent's immunity to attrition is limited to < 5. ";
        String drains = "Your Force drains are +1 where you have two unique (•) Resistance characters. ";
        String peek = "Once during your turn, may peek at the top card of your Force Pile and Reserve Deck; place both cards (in any order) on top of one of those piles. ";
        String[] labels = {"Printed", "PC-E1", "PC-E2", "PC-E3"};
        LocalDate[] dates = {LocalDate.of(2019, 8, 2), LocalDate.of(2020, 10, 15), LocalDate.of(2021, 3, 18), LocalDate.of(2022, 12, 11)};
        String[] fronts = {printed, printed, e2, e2};
        String[] backs = {
                five + drains + peek + "Once per turn during battle, may cancel an opponent's just drawn destiny to cause a re-draw.",
                five + drains + peek + "Once per turn during battle involving two Resistance characters, may cancel an opponent's just drawn destiny to cause a re-draw.",
                five + peek + "Where you have two unique (•) Resistance characters: once per turn, if you just Force drained, opponent loses 1 Force; and once per turn during battle, may cancel an opponent's just drawn destiny to cause a re-draw.",
                back + "weapons may not be fired. While this side up, opponent's immunity to attrition is limited to < 6. " + peek + "Where you have two unique (•) Resistance characters, your Force drains are +1 and, once per turn during battle, may cancel an opponent's just drawn destiny to cause a redraw."};
        for (int i = 0; i < 4; i++) {
            var card = started(OLDER[i]).GetLSCard("objective");
            assertState(card.getBlueprint(), "211_36", labels[i], dates[i], fronts[i]);
            assertState(card.getOtherSideBlueprint(), "211_36_BACK", labels[i], dates[i], backs[i]);
        }
    }
}
