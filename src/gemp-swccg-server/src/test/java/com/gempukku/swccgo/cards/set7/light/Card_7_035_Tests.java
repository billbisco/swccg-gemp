package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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

/** Princess Organa */
public class Card_7_035_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_35"); // Princess Organa
                    put("dodonna", "1_10"); // General Dodonna
                    put("alderaan", "5_28"); // Leia Of Alderaan
                    put("reflection", "4_33"); // Reflection
                    put("trooper", "1_28"); // Rebel Trooper
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PrincessOrganaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Princess Organa", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SENATOR);
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LEIA);
        }});
    }

    @Test
    public void PrincessOrganaSubtractsOneFromOpponentsDrainsAtRelatedLocationsWhileAtRebelBase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        float throne = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("throne"), scn.DS);
        float light = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("throne"), scn.LS);
        float unrelated = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS);
        scn.MoveCardsToLocation(scn.GetLSCard("warroom"), scn.GetLSCard("card"));
        assertEquals(throne - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("throne"), scn.DS), scn.epsilon);
        assertEquals(light, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("throne"), scn.LS), scn.epsilon);
        assertEquals(unrelated, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
    }

    @Test
    public void PrincessOrganaDoesNotReduceDrainsWhenNotAtRebelBase() {
        var scn = GetScenario();
        scn.StartGame();
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(drain, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
    }

    /** Light Side uses the search during its deploy phase, with four cards in Reserve Deck. */
    private VirtualTableScenario GetSearched() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("dodonna"), scn.GetLSCard("alderaan"), scn.GetLSCard("reflection"), scn.GetLSCard("trooper"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount());
        return scn;
    }

    @Test
    public void PrincessOrganaDeploysLowAbilityLeaderToSameSiteOncePerDeployPhase() {
        var scn = GetSearched();
        int force = scn.GetLSForcePileCount();
        scn.LSChooseCard(scn.GetLSCard("dodonna"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("dodonna"));
        assertEquals(force - 3, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy card from Reserve Deck"));
    }

    @Test
    public void PrincessOrganaDeploysReflectionOnHerself() {
        var scn = GetSearched();
        scn.LSChooseCard(scn.GetLSCard("reflection"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("card"), scn.GetLSCard("reflection")));
    }
}
