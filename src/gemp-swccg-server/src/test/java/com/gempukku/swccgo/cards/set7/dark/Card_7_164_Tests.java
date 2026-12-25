package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Ak-rev */
public class Card_7_164_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("musician", "2_94"); // Lirin Car'n
                    put("storm", "1_194"); // Stormtrooper
                    put("card", "7_164"); // Ak-rev
                }},
                20, 20,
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
    public void AkRevStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ak-rev", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WEEQUAY, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
    }
    private VirtualTableScenario Battle(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn;
    }
    @Test
    public void AkRevSubtractsOneFromAttritionAgainstYouAtSameSite() {
        var scn = Battle(true);
        assertEquals(4, scn.gameState().getBattleState().getAttritionTotal(scn.game(), scn.DS), scn.epsilon);
        assertEquals(3 + 1, scn.gameState().getBattleState().getAttritionTotal(scn.game(), scn.LS), scn.epsilon);
    }
    @Test
    public void AkRevDoesNotChangeAttritionAtAnotherSite() {
        var scn = Battle(false);
        assertEquals(5, scn.gameState().getBattleState().getAttritionTotal(scn.game(), scn.DS), scn.epsilon);
    }

    @Test
    public void AkRevTakesMusicianIntoHandForOneForceOncePerControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("musician"), scn.GetDSCard("storm"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("musician"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("musician"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Take"));
    }
}
