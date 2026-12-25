package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_221_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("jendon", "221_1");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("mustafar", "210_39");
                    put("tatooine", "1_289");
                    put("castle", "209_50");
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
    public void ColonelJendonInVadersPersonalShuttleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jendon").getBlueprint();

        assertEquals("Colonel Jendon In Vader's Personal Shuttle", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_21);
            add(Icon.STARSHIP);
            add(Icon.SCOMP_LINK);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.LAMBDA_CLASS_SHUTTLE);
        }});
        assertTrue(card.hasPersona(Persona.VADERS_PERSONAL_SHUTTLE));
    }

    @Test
    public void ColonelJendonInVadersPersonalShuttlePermanentPilotIsJendonWithAbilityOfTwo() {
        var scn = GetScenario();
        var jendon = scn.GetDSCard("jendon");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, jendon);
        assertEquals(2, scn.GetDSAbilityAtLocation(tatooine));
        assertTrue(Filters.hasPermanentAboard(Filters.persona(Persona.JENDON)).accepts(scn.game(), jendon));
    }

    private int DeployCostTo(String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.MoveCardsToDSHand(scn.GetDSCard("jendon"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("jendon"), scn.GetDSCard(system));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ColonelJendonInVadersPersonalShuttleDeploysMinusTwoToMustafar() {
        assertEquals(5, DeployCostTo("tatooine"));
        assertEquals(3, DeployCostTo("mustafar"));
    }

    private int DrainAtTatooine(boolean armed, boolean atBattleground) {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(scn.GetDSCard("mustafar"));
        scn.MoveLocationToTable(scn.GetDSCard("castle"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("jendon"));
        scn.MoveCardsToLocation(atBattleground ? scn.GetDSStartingLocation() : scn.GetDSCard("castle"), scn.GetDSCard("vader"));
        if (armed) {
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(tatooine);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ColonelJendonInVadersPersonalShuttleForceDrainPlusOneHereIfVaderArmedWithLightsaberAtBattleground() {
        //test1: unarmed; test2: armed at a battleground; test3: armed elsewhere
        int unarmed = DrainAtTatooine(false, true);
        assertEquals(unarmed + 1, DrainAtTatooine(true, true)); //test2
        assertEquals(unarmed, DrainAtTatooine(true, false)); //test3
    }
}
