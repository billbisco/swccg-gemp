package com.gempukku.swccgo.cards.set12.light;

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
public class Card_12_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_3"); // Coruscant Guard
                    put("senator", "12_11"); // Liana Merian
                    put("second", "12_3"); // Coruscant Guard
                    put("senate", "12_75"); // Coruscant: Galactic Senate
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("opponent", "1_194"); // Stormtrooper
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
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Coruscant Guard", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("card"), scn.GetLSCard("senator"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }
    @Test
    public void CoruscantGuardAddsTwoToPoliticsOfYourSenatorPresentOncePerTurnForOneForce() {
        var scn = GetAtSenate();
        float politics = scn.game().getModifiersQuerying().getPolitics(scn.gameState(), scn.GetLSCard("senator"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "politics");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("senator"))) scn.LSChooseCard(scn.GetLSCard("senator"));
        scn.PassAllResponses();
        assertEquals(politics + 2, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), scn.GetLSCard("senator")), scn.epsilon);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToDSTurn();
        assertEquals(politics, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), scn.GetLSCard("senator")), scn.epsilon);
    }
    @Test
    public void CoruscantGuardMakesForfeitOfCharactersWithoutPoliticsZeroAtGalacticSenate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("trooper"), scn.GetLSCard("second"), scn.GetDSCard("opponent"), scn.GetLSCard("senator"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("second"));
        int senator = scn.GetForfeit(scn.GetLSCard("senator"));
        int trooper = scn.GetForfeit(scn.GetLSCard("trooper"));
        assertTrue(trooper > 0);
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("card"), scn.GetLSCard("second"));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("trooper")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("opponent")));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("card")));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("second")));
        assertEquals(senator, scn.GetForfeit(scn.GetLSCard("senator")));
    }
}
