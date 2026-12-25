package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

public class Card_209_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("complex", "209_27");
                    put("beach", "209_24");
                    put("vault", "209_25");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("expand", "1_215");
                }},
                20,
                20,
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
    public void ScarifTurboliftComplexStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("complex").getBlueprint();

        assertEquals("Scarif: Turbolift Complex", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_9);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void ScarifTurboliftComplexLightSideMovesFreeBetweenHereAndAnyRelatedSite() {
        var scn = GetScenario();
        var complex = scn.GetLSCard("complex");
        var beach = scn.GetLSCard("beach");
        var vault = scn.GetLSCard("vault");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        //test1: from here, only to related sites; test2: to here
        scn.StartGame();
        scn.MoveLocationToTable(complex);
        scn.MoveLocationToTable(beach);
        scn.MoveLocationToTable(vault);
        scn.MoveCardsToLocation(complex, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(complex, "Move from here");
        scn.LSChooseCard(complex);
        assertTrue(scn.LSHasCardChoicesAvailable(beach, vault)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(dsSite)); //test1
        scn.LSChooseCard(vault);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(vault, luke); //test1
        assertEquals(force, scn.GetLSForcePileCount());
        scn.SkipToLSTurn(Phase.MOVE);
        force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(complex, "to here");
        scn.LSChooseCard(vault);
        scn.LSChooseCard(complex);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(complex, luke); //test2
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void ScarifTurboliftComplexDarkSideMayRotateThisSiteWhenForceDrainingHere() {
        //test1: rotated, so Dark Side has the text that moves characters free; test2: not rotated
        assertTrue(DarkSideMovesFromHereAfterForceDrain(true)); //test1
        assertFalse(DarkSideMovesFromHereAfterForceDrain(false)); //test2
    }

    private boolean DarkSideMovesFromHereAfterForceDrain(boolean rotate) {
        var scn = GetScenario();
        var complex = scn.GetLSCard("complex");
        scn.StartGame();
        scn.MoveLocationToTable(complex);
        scn.MoveLocationToTable(scn.GetLSCard("beach"));
        scn.MoveCardsToLocation(complex, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(complex);
        for (int i = 0; i < 40 && !(scn.DSAnyDecisionsAvailable() && scn.DSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        if (rotate) {
            scn.DSUseCardAction(complex, "Rotate");
        }
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        return scn.DSCardActionAvailable(complex, "Move from here");
    }

    @Test
    public void ScarifTurboliftComplexImmuneToExpandTheEmpire() {
        var scn = GetScenario();
        var complex = scn.GetLSCard("complex");
        var beach = scn.GetLSCard("beach");
        var expand = scn.GetDSCard("expand");

        scn.StartGame();
        scn.MoveLocationToTable(complex);
        scn.MoveLocationToTable(beach);
        scn.MoveCardsToDSHand(expand);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(expand);
        assertTrue(scn.DSHasCardChoiceAvailable(beach));
        assertTrue(scn.DSHasCardChoiceNotAvailable(complex));
    }
}
