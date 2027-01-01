package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

/** Death Star */
public class Card_216_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("destroyer", "1_301");
                    put("vader", "1_168");
                    put("yavin", "1_296");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                VergeOfGreatness,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Death Star", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.MOBILE);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** On The Verge Of Greatness deploys the Death Star, Scarif with the Shield Gate, and the Citadel Tower. */
    private static final StartingSetup VergeOfGreatness = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("verge", "216_11");
                put("card", "216_7");
                put("scarif", "216_13");
                put("tower", "216_15");
                put("gate", "216_18");
            }};
        }

        public void Setup(VirtualTableScenario scn) { }
    };

    @Test
    public void DeathStarVDeploysOnlyIfOnTheVergeOfGreatnessOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("card"));
        assertEquals(4, scn.GetDSCard("card").getParsec(), scn.epsilon);
        assertEquals(2, scn.GetDSCard("card").getBlueprint().getHyperspeed(), scn.epsilon);
        scn = GetScenarioWithoutObjective();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("yavin"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("yavin")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
    }

    private VirtualTableScenario GetScenarioWithoutObjective() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "216_7");
                    put("yavin", "1_296"); // Yavin 4
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** Light Side battles a TIE fighter at the Death Star while a piloted Star Destroyer is at Yavin 4. May it move there as a 'react'? */
    private boolean MayReact(boolean orbits) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        if (orbits)
            scn.GetDSCard("card").setSystemOrbited("Yavin 4");
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSCard("card"), "Initiate battle");
        for (int i = 0; i < 8 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSActionAvailable("react"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void DeathStarVStarshipsMayMoveAsReactFromSystemItOrbits() {
        assertTrue(MayReact(true));
        assertFalse(MayReact(false));
    }
}
