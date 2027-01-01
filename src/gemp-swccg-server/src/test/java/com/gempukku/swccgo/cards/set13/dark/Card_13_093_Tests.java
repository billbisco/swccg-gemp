package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Through The Corridor */
public class Card_13_093_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("obi", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("han", "1_11"); // Han Solo
                    put("sense", "1_109"); // Sense
                }},
                new HashMap<>() {{
                    put("card", "13_93"); // Through The Corridor
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168"); // Darth Vader
                    put("east", "1_295"); // Tatooine: Mos Eisley
                    put("farm", "1_294"); // Tatooine: Lars' Moisture Farm
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThroughTheCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Through The Corridor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Qui-Gon and this character are at Mos Eisley with this Dark Side character; there is an adjacent site on both sides of it, if wanted. */
    private VirtualTableScenario GetBattleScenario(String light, String dark, boolean lightInitiates, boolean adjacentSites) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (adjacentSites) {
            scn.MoveLocationToTable(scn.GetDSCard("east"));
            scn.MoveLocationToTable(scn.GetDSCard("farm"));
        }
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetLSCard(light), scn.GetDSCard(dark));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        if (lightInitiates) {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
        } else {
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
        }
        scn.PassForceUseResponses();
        if (lightInitiates)
            scn.LSPass();
        return scn;
    }

    private boolean MayPlay(VirtualTableScenario scn) {
        assertTrue(scn.IsActiveBattle());
        return scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void ThroughTheCorridorCancelsTheBattleAndRelocatesAJediWhoMayNotMoveThisTurn() {
        var scn = GetBattleScenario("obi", "maul", true, true);
        var quigon = scn.GetLSCard("quigon");
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseYes();
        assertTrue(scn.DSHasCardChoicesAvailable(quigon, scn.GetLSCard("obi")));
        scn.DSChooseCard(quigon);
        var site = scn.GetDSCard("farm");
        scn.DSChooseCard(site);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("sense"))); // immune to Sense
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
        assertAtLocation(site, quigon);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("maul"));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("obi")));
        assertFalse(scn.LSMoveAvailable(quigon));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(quigon));
    }

    @Test
    public void ThroughTheCorridorRelocationIsOptional() {
        var scn = GetBattleScenario("obi", "maul", true, true);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), scn.GetLSCard("obi"));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("quigon")));
    }

    @Test
    public void ThroughTheCorridorCancelsTheBattleEvenWithoutAnAdjacentSite() {
        var scn = GetBattleScenario("obi", "maul", true, false);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), scn.GetLSCard("obi"));
    }

    @Test
    public void ThroughTheCorridorNeedsTwoJediAgainstMaulInABattleInitiatedByOpponent() {
        assertTrue(MayPlay(GetBattleScenario("obi", "maul", true, true)));
        assertFalse(MayPlay(GetBattleScenario("han", "maul", true, true)));
        assertFalse(MayPlay(GetBattleScenario("obi", "vader", true, true)));
        assertFalse(MayPlay(GetBattleScenario("obi", "maul", false, true)));
    }
}
