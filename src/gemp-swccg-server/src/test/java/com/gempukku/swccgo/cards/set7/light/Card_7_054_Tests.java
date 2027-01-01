package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wrist Comlink */
public class Card_7_054_Tests {
    private static final String REACT = "Move character or vehicle as a 'react'";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("comlink", "7_54");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("speeder", "1_149");
                    put("cantina", "1_128");
                    put("db94", "1_129");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WristComlinkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("comlink").getBlueprint();

        assertEquals("Wrist Comlink", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Luke has Wrist Comlink at the Cantina; Han is at Docking Bay 94, next to it. Vader starts a battle at the Cantina. */
    private VirtualTableScenario VaderBattlesLukeAtCantina(boolean comlink, int force) {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var db94 = scn.GetLSCard("db94");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(db94);
        assertTrue(scn.IsAdjacentTo(cantina, db94));
        scn.MoveCardsToLocation(cantina, luke, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(db94, scn.GetLSCard("han"));
        if (comlink) scn.AttachCardsTo(luke, scn.GetLSCard("comlink"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        return scn;
    }

    @Test
    public void WristComlinkLetsYourCharacterAtRelatedSiteMoveAsReactToSameSite() {
        var scn = VaderBattlesLukeAtCantina(true, 3);
        var han = scn.GetLSCard("han");
        scn.LSUseCardAction(scn.GetLSCard("comlink"), REACT);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("cantina"), han, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void WristComlinkReactMayBeDeclined() {
        var scn = VaderBattlesLukeAtCantina(true, 3);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("comlink"), REACT));
        scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("db94"), scn.GetLSCard("han"));
        assertEquals(3, scn.GetLSForcePileCount());
    }

    @Test
    public void WristComlinkReactRequiresTheDeviceAndForce() {
        //test1: no Wrist Comlink
        //test2: no Force for the move
        var without = VaderBattlesLukeAtCantina(false, 3);
        assertFalse(without.LSAnyDecisionsAvailable()); //test1
        var noForce = VaderBattlesLukeAtCantina(true, 0);
        assertFalse(noForce.LSAnyDecisionsAvailable()); //test2
    }

    @Test
    public void WristComlinkLetsYourVehicleMoveAsReactToForceDrainAtAdjacentSite() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var db94 = scn.GetLSCard("db94");
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(db94);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder);
        scn.BoardAsPilot(speeder, scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("comlink"));
        scn.MoveCardsToLocation(db94, scn.GetDSCard("vader"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(db94);
        scn.LSUseCardAction(scn.GetLSCard("comlink"), REACT);
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertAtLocation(db94, speeder);
        assertTrue(scn.IsAboard(speeder, scn.GetLSCard("han")));
    }

    @Test
    public void WristComlinkDeploysOnlyOnYourRebelForOneForce() {
        var scn = GetScenario();
        var comlink = scn.GetLSCard("comlink");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(comlink);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.PassControlActions();
        scn.LSDeployCard(comlink);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, comlink));
        assertEquals(0, scn.GetLSForcePileCount());
    }
}
