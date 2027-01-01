package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Stolen Data Tapes */
public class Card_203_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "203_14"); // Stolen Data Tapes
                    put("r2", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("dunesea", "1_130"); // Tatooine: Dune Sea
                    put("alderaan", "1_121"); // Alderaan
                    put("kessel", "1_126"); // Kessel
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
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
    public void StolenDataTapesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Stolen Data Tapes", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void StolenDataTapesDeploysOnlyOnR2D2() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("r2"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("r2"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("r2"), scn.GetLSCard("card")));
        assertTrue(scn.GetLSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void StolenDataTapesRelocatesToDuneSeaWhenAboutToLeaveTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunesea"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("r2"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("r2"), scn.GetLSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("r2"));
        scn.PassResponses("forfeit");
        for (int i = 0; i < 20 && !scn.IsAttachedTo(scn.GetLSCard("dunesea"), scn.GetLSCard("card")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("dunesea"), scn.GetLSCard("card")));
    }

    @Test
    public void StolenDataTapesMayRelocateFromDuneSeaToOwnCharacterThere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunesea"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunesea"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("dunesea"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Relocate to your character");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
    }

    @Test
    public void StolenDataTapesAreDeliveredAtAlderaanAndMayTakeAnyCardIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("r2"));
        scn.AttachCardsTo(scn.GetLSCard("r2"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureLSForcePile(1);
        scn.LSMoveCard(scn.GetLSCard("falcon"), scn.GetLSCard("alderaan"));
        scn.PassAllResponsesUntil("take a card into hand");
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("rebel"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
    }
}
