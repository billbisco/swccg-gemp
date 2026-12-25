package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Run'heb Voend */
public class Card_227_012_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "227_12"); // Run'heb Voend
                    put("crawler", "1_309"); // Sandcrawler
                    put("vader", "1_168"); // Darth Vader
                    put("mos", "1_295"); // Tatooine: Mos Eisley
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RunhebVoendStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Run'heb Voend", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.JAWA, card.getSpecies());
    }

    @Test
    public void RunhebVoendDeploysSandcrawlerHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("crawler"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Sandcrawler");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("crawler"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("crawler"));
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("crawler"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Sandcrawler"));
    }

    private VirtualTableScenario GetDriving() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("crawler"));
        scn.BoardAsPilot(scn.GetDSCard("crawler"), scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void RunhebVoendMovesSandcrawlerForFreeWhileDriving() {
        var scn = GetDriving();
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("crawler"), scn.GetDSCard("mos"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("mos"), scn.GetDSCard("crawler"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void RunhebVoendAddsBattleDestinyAndProtectsSandcrawlerFromWeaponsWhileDriving() {
        var scn = GetDriving();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("blaster"));
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1 + 1, scn.GetDSBattleDestinyCount());
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("crawler")));
    }

    @Test
    public void RunhebVoendLetsChosenPlayerActivateOneForceOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "activate Force");
        scn.DSChooseOption("Light");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "ctivate"));
    }
}
