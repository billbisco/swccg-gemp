package com.gempukku.swccgo.cards.set12.light;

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

/** Mace Windu */
public class Card_12_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamber", "12_76"); // Coruscant: Jedi Council Chamber
                    put("amidala", "14_25"); // Queen Amidala
                    put("card", "12_13"); // Mace Windu
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MaceWinduStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Mace Windu", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    /** Mace Windu at the Jedi Council Chamber; Queen Amidala at the Marketplace, a battleground. */
    private VirtualTableScenario GetScenarioWithMaceAtTheChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("amidala"));
        return scn;
    }

    @Test
    public void MaceWinduDeploysForThreeMoreExceptToTheJediCouncilChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.DrainLSForcePileTo(6);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("chamber")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void MaceWinduIsImmuneToAttritionOnlyAtTheJediCouncilChamber() {
        var scn = GetScenarioWithMaceAtTheChamber();
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
    }

    @Test
    public void MaceWinduMakesOpponentLoseTwoForceOnceDuringYourControlPhase() {
        var scn = GetScenarioWithMaceAtTheChamber();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToLSTurn(Phase.CONTROL);
        int life = scn.GetDSLifeForceRemaining();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void MaceWinduDoesNothingWithMaulOnTableOrWithoutAmidalaAtABattleground() {
        var scn = GetScenarioWithMaceAtTheChamber();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));

        var noAmidala = GetScenario();
        noAmidala.StartGame();
        noAmidala.MoveLocationToTable(noAmidala.GetLSCard("chamber"));
        noAmidala.MoveCardsToLocation(noAmidala.GetLSCard("chamber"), noAmidala.GetLSCard("card"), noAmidala.GetLSCard("amidala"));
        noAmidala.SkipToLSTurn(Phase.CONTROL);
        assertFalse(noAmidala.LSCardActionAvailable(noAmidala.GetLSCard("card")));
    }
}
