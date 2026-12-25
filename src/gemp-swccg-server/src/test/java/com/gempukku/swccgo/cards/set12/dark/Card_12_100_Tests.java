package com.gempukku.swccgo.cards.set12.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Coruscant Guard */
public class Card_12_100_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("opponent", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "12_100"); // Coruscant Guard
                    put("senator", "12_113"); // Orn Free Taa
                    put("second", "12_100"); // Coruscant Guard
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantGuardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Coruscant Guard", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CORUSCANT_GUARD);
        }});
    }

    /** The Guard is at the Galactic Senate with your senator. */
    private VirtualTableScenario GetAtSenate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"), scn.GetDSCard("senator"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }
    @Test
    public void CoruscantGuardAddsTwoToPoliticsOfYourSenatorPresentOncePerTurnForOneForce() {
        var scn = GetAtSenate();
        float politics = scn.game().getModifiersQuerying().getPolitics(scn.gameState(), scn.GetDSCard("senator"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "politics");
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("senator"))) scn.DSChooseCard(scn.GetDSCard("senator"));
        scn.PassAllResponses();
        assertEquals(politics + 2, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), scn.GetDSCard("senator")), scn.epsilon);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToLSTurn();
        assertEquals(politics, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), scn.GetDSCard("senator")), scn.epsilon);
    }
    @Test
    public void CoruscantGuardMakesForfeitOfCharactersWithoutPoliticsZeroAtGalacticSenate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("trooper"), scn.GetDSCard("second"), scn.GetLSCard("opponent"), scn.GetDSCard("senator"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("second"));
        int senator = scn.GetForfeit(scn.GetDSCard("senator"));
        int trooper = scn.GetForfeit(scn.GetDSCard("trooper"));
        assertTrue(trooper > 0);
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"), scn.GetDSCard("second"));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("opponent")));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("card")));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("second")));
        assertEquals(senator, scn.GetForfeit(scn.GetDSCard("senator")));
    }
}
