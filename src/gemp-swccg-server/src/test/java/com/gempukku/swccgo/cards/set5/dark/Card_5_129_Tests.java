package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_129_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("epicDuel", "5_129");
                    put("epicDuelTwo", "5_129");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("circle", "1_271");
                    put("obsession", "101_6");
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
    public void EpicDuelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("epicDuel").getBlueprint();

        assertEquals("Epic Duel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EPIC_EVENT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EpicDuelDeploysOnYourSideOfTableAndIsUnique() {
        var scn = GetScenario();
        var epicDuel = scn.GetDSCard("epicDuel");
        scn.StartGame();
        scn.MoveCardsToDSHand(epicDuel, scn.GetDSCard("epicDuelTwo"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(epicDuel);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, epicDuel);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("epicDuelTwo")));
    }

    /** Vader and Obi-Wan at a site, The Circle Is Now Complete in hand; destinies are 1 and 2 for both players. */
    private VirtualTableScenario DuelObiWan(boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epicDuel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(armed ? 2 : 3);
        scn.DSPlayCard(scn.GetDSCard("circle"), "Initiate epic duel");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn;
    }

    @Test
    public void EpicDuelLosingObiWanIsPlacedOutOfPlayAndOpponentLosesNineForce() {
        var scn = DuelObiWan(true);
        // 6 + (1 + 1) + (2 + 1) = 11 for Vader with his lightsaber beats 6 + 2 + 2 = 10
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 9, scn.GetLSLostPileCount());
    }

    @Test
    public void EpicDuelLosingVaderIsPlacedOutOfPlayAndYouLoseSixForceAgainstObiWan() {
        var scn = DuelObiWan(false);
        // 6 + 1 + 2 = 9 loses to 6 + 2 + 3 = 11
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("vader"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"));
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 6, scn.GetDSLostPileCount());
    }

    /** Vader present with Luke, dueling by Vader's Obsession; Luke's destinies are 4 and 4. */
    private VirtualTableScenario DuelLuke(int darkDestiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epicDuel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("obsession"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(darkDestiny);
        scn.PrepareDSDestiny(darkDestiny);
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("obsession"), "Initiate epic duel");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void EpicDuelMayBeInitiatedOnlyWithEpicDuelOnTableAndVaderPresentWithTarget() {
        for (int i = 0; i < 3; ++i) {
            var scn = GetScenario();
            scn.StartGame();
            if (i != 1)
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epicDuel"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(i == 2 ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            scn.MoveCardsToDSHand(scn.GetDSCard("obsession"));
            scn.SkipToPhase(Phase.CONTROL);
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertEquals(i == 0, scn.DSCardPlayAvailable(scn.GetDSCard("obsession")));
        }
    }

    @Test
    public void EpicDuelLosingVaderAgainstLukeCostsNineForce() {
        var scn = DuelLuke(1);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("vader"));
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 9, scn.GetDSLostPileCount());
    }

    @Test
    public void EpicDuelLosingLukeMayCrossToTheDarkSideForForceEqualToHisAbility() {
        var scn = DuelLuke(5);
        scn.PassAllResponsesUntil("Choose result");
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseOption("Cross Luke");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(VirtualTableScenario.DS, scn.GetLSCard("luke").getOwner());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(lost + 4, scn.GetLSLostPileCount());
    }

    @Test
    public void EpicDuelLosingLukeMayBeLostWithTripleForce() {
        var scn = DuelLuke(5);
        scn.PassAllResponsesUntil("Choose result");
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseOption("Lose Luke");
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke"));
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 13, scn.GetLSLostPileCount());
    }
}
