package com.gempukku.swccgo.cards.set1220.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1220_144_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luck", "1220_144");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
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
    public void GamblersLuckStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luck").getBlueprint();

        assertEquals("Gambler's Luck", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void GamblersLuckPlaysDuringOpponentsControlPhaseWhenYourGamblerIsOnTable() {
        var scn = GetScenario();
        var luck = scn.GetLSCard("luck");
        var han = scn.GetLSCard("han");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, han, stormtrooper);
        scn.MoveCardsToLSHand(luck);
        scn.EnsureLSForcePile(2);
        scn.SkipToDSTurn(Phase.CONTROL);
        for (int i = 0; i < 16; i++) {
            if (scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(luck, "Draw destiny against opponent")) {
                break;
            }
            if (scn.LSGetDecision() != null && !scn.LSAnyActionsAvailable()) {
                scn.LSPass();
                continue;
            }
            if (scn.DSGetDecision() != null) {
                scn.DSPass();
                continue;
            }
            break;
        }

        assertTrue("ls=" + scn.GetLSAvailableActions() + " dsDec=" + (scn.DSGetDecision() != null ? scn.DSGetDecision().getText() : null),
                scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(luck, "Draw destiny against opponent"));
        scn.LSPlayCard(luck, "Draw destiny against opponent");
        for (int i = 0; i < 30; i++) {
            if (luck.getZone() == Zone.LOST_PILE || luck.getZone() == Zone.TOP_OF_LOST_PILE) {
                break;
            }
            if (scn.LSHasCardChoiceAvailable(stormtrooper)) {
                scn.LSChooseCard(stormtrooper);
                continue;
            }
            scn.PassAllResponses();
        }
        assertInZone(Zone.LOST_PILE, luck);
    }

    /** Destinies are drawn in this order; Han (printed power 3), Rebel Trooper (1) and Vader (6), Tarkin (4) are on table. */
    private VirtualTableScenario Drawn(int[] yours, int[] theirs) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luck"));
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.DSPass();
        for (int i = 2; i >= 0; i--) {
            scn.PrepareLSDestiny(yours[i]);
            scn.PrepareDSDestiny(theirs[i]);
        }
        scn.LSPlayCard(scn.GetLSCard("luck"));
        for (int i = 0; i < 120 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(0, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void GamblersLuckLetsYouLoseOpponentsCharacterWithMatchingPrintedPowerWhenYouWin() {
        var scn = Drawn(new int[]{6, 1, 2}, new int[]{3, 0, 3});
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("stormtrooper")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("tarkin")));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"), scn.GetLSCard("luck"));
    }

    @Test
    public void GamblersLuckLetsOpponentLoseYourCharacterWhenTheyWin() {
        var scn = Drawn(new int[]{6, 1, 0}, new int[]{3, 5, 2});
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooper")));
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));
    }

    @Test
    public void GamblersLuckLetsWinnerDecline() {
        var scn = Drawn(new int[]{6, 1, 2}, new int[]{3, 0, 3});
        scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("stormtrooper"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luck"));
    }

    @Test
    public void GamblersLuckDoesNothingOnATie() {
        var scn = Drawn(new int[]{6, 1, 0}, new int[]{3, 1, 3});
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luck"));
    }

    @Test
    public void GamblersLuckNeedsYourGambler() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luck"));
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("luck")));
    }

    @Test
    public void GamblersLuckIsNotPlayableDuringYourControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luck"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("luck")));
    }
}
