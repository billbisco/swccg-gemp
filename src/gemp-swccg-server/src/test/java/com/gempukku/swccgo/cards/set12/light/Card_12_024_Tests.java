package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Ric Olié */
public class Card_12_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_24"); // Ric Olie
                    put("royal", "12_91"); // Queen's Royal Starship
                    put("fighter", "12_90"); // Naboo Defense Fighter
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RicOlieStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ric Olie", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.BRAVO_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.RIC);
        }});
    }

    @Test
    public void RicOlieAddsFourToPowerOfQueensRoyalStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("royal"), scn.GetLSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("royal"), scn.GetLSCard("card"));
        assertEquals(7, scn.GetPower(scn.GetLSCard("royal")));
        assertEquals(2, scn.GetPower(scn.GetLSCard("fighter")));
    }

    @Test
    public void RicOlieAddsThreeToPowerOfOtherStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("fighter"), scn.GetLSCard("card"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("fighter")));
    }

    /** Ric pilots the given starship; Dark Side has drawn a battle destiny of 5. */
    private VirtualTableScenario GetAttrition(String ship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard(ship), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("motti"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.SkipBattleDestinyDraws(true);
        scn.DSPass();
        return scn;
    }

    @Test
    public void RicOlieUsesForceToReduceAttritionByThatAmount() {
        var scn = GetAttrition("royal");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reduce attrition");
        scn.LSDecided(3);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertEquals(2, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void RicOlieMayNotReduceAttritionWhenPilotingAnotherStarship() {
        var scn = GetAttrition("fighter");
        assertFalse(scn.ActionAvailable(scn.LS, scn.GetLSCard("card"), "Reduce attrition"));
    }
}
