package com.gempukku.swccgo.cards.set213.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Rio Durant */
public class Card_213_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_41"); // Rio Durant
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("red1", "1_144"); // Red 1
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("vader", "1_168"); // Darth Vader
                    put("guard", "1_194"); // Stormtrooper
                    put("system", "1_282"); // Dantooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RioDurantStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rio Durant", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ARDENNIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.THIEF);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.RIO);
        }});
    }

    @Test
    public void RioDurantAddsTwoToPowerOfWhatHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("red1"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("red1")));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("card"), Icon.WARRIOR));
    }

    /** Rio is at Marketplace, and Light Side deploys the given character there while holding another card. */
    private void DeployToRio(VirtualTableScenario scn, PhysicalCardImpl character) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(character, scn.GetLSFiller(1));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(character);
        scn.LSChooseCard(scn.GetDSStartingLocation());
    }

    @Test
    public void RioDurantMayPlaceCardFromHandInUsedPileToActivateTwoForceWhenSmugglerIsDeployedHere() {
        var scn = GetScenario();
        scn.StartGame();
        DeployToRio(scn, scn.GetLSCard("han"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Activate 2 Force");
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSFiller(1)));
        assertEquals(force + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void RioDurantMayNotActivateForceWhenCharacterThatIsNotSmugglerIsDeployedHere() {
        var scn = GetScenario();
        scn.StartGame();
        DeployToRio(scn, scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void RioDurantMayStealStarfighterFromOpponentsLostPileIntoHandAfterWinningBattleHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("guard"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"), scn.GetDSCard("tie"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(false);
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Steal a starfighter");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSHand().contains(scn.GetDSCard("tie")));
    }
}
