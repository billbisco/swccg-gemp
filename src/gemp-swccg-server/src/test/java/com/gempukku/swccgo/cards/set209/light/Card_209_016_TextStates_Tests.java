package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.setup;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.table;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * A Brave Resistance: as first printed (209_16o), PC-E1 (209_16o1), PC-E2 (209_16o2) and PC-E5 (209_16o3).
 */
public class Card_209_016_TextStates_Tests {
    private static final String LIGHT = "niima=204_27 jakku=204_26 takodana=211_38 finn=204_6 leia=207_5 poe=204_8 trooper=1_28 madine=8_14 brave=";

    private static VirtualTableScenario inDeployPhase(String brave, String... locations) {
        var scn = start(LIGHT + brave, "vader=1_168");
        for (String location : locations)
            scn.MoveLocationToTable(scn.GetLSCard(location));
        scn.MoveCardsToLSHand(scn.GetLSCard("brave"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn;
    }

    private static boolean deploys(String brave, String... locations) {
        var scn = inDeployPhase(brave, locations);
        return scn.LSCardPlayAvailable(scn.GetLSCard("brave"));
    }

    @Test
    public void ABraveResistanceOlderTextsDeployDuringTheGameWithTheirLocation() {
        //test1: any [Episode VII] location of yours, not only on Jakku; test2: the Jakku system; test3: only at start of game
        for (String brave : new String[]{"209_16o", "209_16o1"}) {
            assertTrue(deploys(brave, "takodana")); //test1
            assertFalse(deploys(brave));
        }
        assertTrue(deploys("209_16o2", "jakku")); //test2
        assertFalse(deploys("209_16o2", "takodana"));
        assertFalse(deploys("209_16o3", "jakku")); //test3
        assertFalse(deploys("209_16", "jakku"));
    }

    private static VirtualTableScenario onTable(String brave) {
        var scn = start(LIGHT + brave, "vader=1_168");
        scn.MoveLocationToTable(scn.GetLSCard("niima"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("brave"));
        return scn;
    }

    @Test
    public void ABraveResistanceOlderTextsAddToForceGenerationAtJakkuBattlegroundsYouOccupy() {
        for (String brave : new String[]{"209_16o", "209_16o1", "209_16o2", "209_16o3", "209_16"}) {
            var scn = onTable(brave);
            var niima = scn.GetLSCard("niima");
            var query = scn.game().getModifiersQuerying();
            float unoccupied = query.getForceGenerationFromLocation(scn.gameState(), niima, LS);
            scn.MoveCardsToLocation(niima, scn.GetLSCard("trooper"));
            assertEquals(brave, brave.matches("209_16o[12]?") ? 1 : 0, query.getForceGenerationFromLocation(scn.gameState(), niima, LS) - unoccupied, scn.epsilon);
        }
    }

    private static List<Boolean> takesForFinn(String brave) {
        var scn = onTable(brave);
        scn.MoveCardsToLSHand(scn.GetLSCard("finn"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        inReserveDeck(scn, scn.GetLSCard("poe"), scn.GetLSCard("leia"), scn.GetLSCard("madine"));
        scn.LSUseCardAction(scn.GetLSCard("brave"), "Place Resistance character");
        if (scn.LSDecisionAvailable("Choose card from hand") || scn.GetLSCard("finn").getZone() == Zone.HAND)
            scn.LSChooseCard(scn.GetLSCard("finn"));
        for (int i = 0; i < 10 && !mayChoose(scn, LS, scn.GetLSCard("poe")); i++)
            step(scn);
        var result = List.of(mayChoose(scn, LS, scn.GetLSCard("poe")), mayChoose(scn, LS, scn.GetLSCard("leia")), mayChoose(scn, LS, scn.GetLSCard("madine")));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("finn"));
        scn.LSChooseCard(scn.GetLSCard("poe"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("poe"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("brave"), "Place Resistance character"));
        return result;
    }

    @Test
    public void ABraveResistanceOlderTextsSwapAResistanceCharacterInHandForOneInReserveDeck() {
        //Finn (ability 3) for Poe (ability 3); General Leia Organa (ability 5) as first printed only; never General Madine
        assertEquals(List.of(true, true, false), takesForFinn("209_16o"));
        assertEquals(List.of(true, false, false), takesForFinn("209_16o1"));
        assertEquals(List.of(true, false, false), takesForFinn("209_16o2"));
    }

    @Test
    public void ABraveResistanceE5DeploysAtStartOfGameWithJakkuInsteadOfAnObjective() {
        //the check of the text state during the start of the game, with the Jakku system on table and no Objective
        var may = new boolean[2];
        for (int i = 0; i < 2; i++) {
            final int n = i;
            var scn = table(LIGHT + (i == 0 ? "209_16o3" : "209_16"), "", setup("starting-location=204_26", s -> s.LSChooseCard(s.GetLSCard("starting-location"))),
                    setup("site=1_293", s -> {
                        s.DSChooseCard(s.GetDSCard("site"));
                    }));
            scn.StartGame();
            var brave = scn.GetLSCard("brave");
            var phase = scn.gameState().getCurrentPhase();
            scn.gameState().setCurrentPhase(Phase.PLAY_STARTING_CARDS);
            may[n] = Filters.playable(brave).accepts(scn.game(), brave);
            scn.gameState().setCurrentPhase(phase);
        }
        assertTrue(may[0]);
        assertFalse(may[1]);
    }

    @Test
    public void ABraveResistanceTextStates() {
        String older = "deploy on table. Your Force generation is +1 at Jakku battlegrounds you occupy. During your deploy phase, may place a Resistance character from hand on top of Used Pile to [upload] a Resistance character";
        assertState(onTable("209_16o").GetLSCard("brave").getBlueprint(), "209_16", "Printed", LocalDate.of(2018, 7, 6), "If your [Episode VII] location on table, " + older + ". [Immune to Alter.]");
        assertState(onTable("209_16o1").GetLSCard("brave").getBlueprint(), "209_16", "PC-E1", LocalDate.of(2019, 12, 8), "If your [Episode VII] location on table, " + older + " of equal or lesser ability. [Immune to Alter.]");
        assertState(onTable("209_16o2").GetLSCard("brave").getBlueprint(), "209_16", "PC-E2", LocalDate.of(2021, 3, 19), "If Jakku on table, " + older + " of equal or lesser ability. [Immune to Alter.]");
        assertState(onTable("209_16o3").GetLSCard("brave").getBlueprint(), "209_16", "PC-E5", LocalDate.of(2023, 9, 30), "If Jakku on table, deploy on table (only at start of game). Twice per game, may [upload] a Resistance leader. Resistance characters with printed forfeit < 6 are forfeit +1. Where you have a Resistance Agent, your total power is +3. Strike Planning is canceled. [Immune to Alter.]");
    }
}
