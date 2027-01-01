package com.gempukku.swccgo.cards.set1114.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("radiant", "1114_11");
                    put("luke", "1_19");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("infiltrator", "12_182");
                    put("maul", "11_55");
                    put("vader", "1_168");
                    put("lack", "1_217");
                }},
                30, 30,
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
    public void ObiWanInRadiantVIIStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("radiant").getBlueprint();
        assertEquals("Obi-Wan In Radiant VII", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(2, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, bp.getCardSubtype());
        assertEquals(4, bp.getPower(), scn.epsilon);
        assertEquals(4, bp.getArmor(), scn.epsilon);
        assertEquals(4, bp.getHyperspeed(), scn.epsilon);
        assertEquals(5, bp.getDeployCost(), scn.epsilon);
        assertEquals(6, bp.getForfeit(), scn.epsilon);
        assertEquals(1, bp.getPilotCapacity());
        assertEquals(0, bp.getPassengerCapacity());
        assertTrue(bp.hasPersona(Persona.RADIANT_VII));
        scn.BlueprintModelTypeCheck(bp, new ArrayList<>() {{
                    add(ModelType.CORELLIAN_REPUBLIC_CRUISER);
                }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private VirtualTableScenario infiltratorAtTatooine(boolean withRadiant) {
        var scn = GetScenario();
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("infiltrator"));
        scn.BoardAsPilot(scn.GetDSCard("infiltrator"), scn.GetDSCard("maul"));
        if (withRadiant) {
            scn.MoveCardsToLocation(tatooine, scn.GetLSCard("radiant"));
        }
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void ObiWanInRadiantVIIPreventsOpponentsStarshipsFromCloaking() {
        var scn = infiltratorAtTatooine(true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("infiltrator"), "loak"));
        scn = infiltratorAtTatooine(false);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("infiltrator"), "loak"));
    }

    @Test
    public void ObiWanInRadiantVIIPermanentPilotProvidesAbilityOfSix() {
        var scn = infiltratorAtTatooine(true);
        assertEquals(6, scn.GetLSAbilityAtLocation(scn.GetLSCard("tatooine")));
    }

    /** No card reduces an opponent's total ability at a system, so the protection there is checked directly. */
    @Test
    public void ObiWanInRadiantVIIDoesNotProtectYourTotalAbilityAtOtherLocations() {
        var scn = GetScenario();
        var tatooine = scn.GetLSCard("tatooine");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("radiant"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("lack"));
        assertEquals(4 - 2, scn.GetLSAbilityAtLocation(site));
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromHavingTotalAbilityReduced(scn.gameState(), tatooine, scn.LS));
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromHavingTotalAbilityReduced(scn.gameState(), tatooine, scn.DS));
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromHavingTotalAbilityReduced(scn.gameState(), site, scn.LS));
    }
}
