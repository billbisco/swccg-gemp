package com.gempukku.swccgo.cards.set109.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

public class Card_109_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "109_2");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("tie", "1_303");
                }},
                20, 20,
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
    public void LandoInMillenniumFalconStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("falcon").getBlueprint();

        assertEquals("Lando In Millennium Falcon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENHANCED_CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.FALCON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MODIFIED_LIGHT_FREIGHTER);
        }});
    }

    @Test
    public void LandoInMillenniumFalconPermanentPilotAddsPowerAndAbility() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("falcon")));
        assertEquals(3, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("falcon"), true), scn.epsilon);
        assertEquals(2, scn.GetPassengerCapacity(scn.GetLSCard("falcon")));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("falcon")), scn.epsilon);
    }

    @Test
    public void LandoInMillenniumFalconMayNotBePilotedByHanWithoutSabaccWin() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"), scn.GetLSCard("chewie"));
        scn.EnsureLSForcePile(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("han"));
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("han")));
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("chewie"));
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        scn.LSChooseOption("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("chewie")));
    }
}
