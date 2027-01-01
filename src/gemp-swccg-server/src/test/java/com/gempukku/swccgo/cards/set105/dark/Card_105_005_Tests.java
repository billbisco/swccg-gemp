package com.gempukku.swccgo.cards.set105.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_105_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("squadron", "105_5");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DeathStarAssaultSquadronStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("squadron").getBlueprint();

        assertEquals("Death Star Assault Squadron", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.FIRST_ANTHOLOGY, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(12, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(10, card.getForfeit(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.VADERS_CUSTOM_TIE); add(Persona.BLACK_2); add(Persona.BLACK_3); }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.TIE_ADVANCED_X1); add(ModelType.TIE_LN); add(ModelType.TIE_LN); }});
        assertEquals(CardSubtype.SQUADRON, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    @Test
    public void DeathStarAssaultSquadronPermanentPilotsProvideTotalAbilityOfTenAndAddNineToPower() {
        var scn = GetScenario();
        var squadron = scn.GetDSCard("squadron");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), squadron);
        assertEquals(10, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(12, scn.GetPower(squadron));
    }

    @Test
    public void DeathStarAssaultSquadronDarthVaderMayNotDeployWhileSquadronIsOnTable() {
        var scn = GetScenario();
        var squadron = scn.GetDSCard("squadron");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), squadron);
        scn.MoveCardsToDSHand(vader);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(vader));
    }
}
