package com.gempukku.swccgo.cards.set2273.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertVersion;

/** Original Communing (first printing 2011-06-03, reconstructed in batch B39 as PC-E1 without the I Can't Believe He's Gone sentence), a version of 1273_33: no I Can't Believe He's Gone cancel; it has the look at top cards. An Epic Event played instead of a starting Interrupt (never deployed from hand), so no deploy-from-hand uniqueness test. */
public class Card_2273_033_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("communing", "2273_33");
                    put("obi", "1_21");
                    put("quigon", "11_10");
                    put("icbhg", "11_19"); // I Can't Believe He's Gone
                    put("immune", "9_47");
                    put("immune2", "8_35");
                    put("ordinary", "1_66");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("neimoidian", "14_78"); // may place a just lost Jedi out of play
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario Starting(String site) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("communing", "2273_33");
                    put("obi", "1_21");
                    put("immune", "9_47");
                    put("immune2", "8_35");
                    put("ordinary", "1_66");
                }},
                new HashMap<>() {{
                }},
                30, 30,
                StartingSetup.LSStartingLocation(site),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CommuningStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("communing").getBlueprint();

        assertEquals("Communing", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CommuningIsPlayedInsteadOfAStartingInterruptWithTwoLightSideIcons() {
        var scn = Starting("1_128");
        scn.StartGame();
        // Both starting sites are on Tatooine
        scn.LSChooseOption("Right");
        scn.LSExpectDecision("Choose starting interrupt");
        scn.LSChooseCard(scn.GetLSCard("communing"));
        scn.PassAllResponses();
        // Only the two always immune to Alter
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("immune"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("immune2"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("communing"), scn.GetLSCard("immune"), scn.GetLSCard("immune2"));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("communing"), scn.GetLSCard("obi")));
    }

    @Test
    public void CommuningMayNotBePlayedInsteadOfAStartingInterruptWithOneLightSideIcon() {
        var scn = Starting("1_129");
        scn.StartGame();
        assertFalse(scn.LSDecisionAvailable("Choose starting interrupt"));
    }

    @Test
    public void CommuningAddsOneToForceGenerationForEachCardStackedHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        float generation = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.LS);
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("obi"));
        assertEquals(generation + 1, scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.LS), scn.epsilon);
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("quigon"));
        assertEquals(generation + 2, scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.LS), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().isCommuning(scn.gameState(), scn.GetLSCard("obi")));
    }

    /** Obi-Wan or Luke is forfeited in a battle opponent initiated; a Neimoidian is alone elsewhere. */
    private VirtualTableScenario Forfeited(String character) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("neimoidian"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(scn.GetLSCard(character));
        return scn;
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void CommuningMayStackAJediJustLostFromTable() {
        var scn = Forfeited("obi");
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("communing")));
        scn.LSUseCardAction(scn.GetLSCard("communing"), "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("communing"), scn.GetLSCard("obi")));
    }

    @Test
    public void CommuningNeedNotStackTheJedi() {
        var scn = Forfeited("obi");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("obi"));
    }

    @Test
    public void CommuningDoesNotStackACharacterWhoIsNotAJedi() {
        var scn = Forfeited("luke");
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("communing")));
    }

    @Test
    public void CommuningMayStackAJediPlacedOutOfPlayFromTable() {
        var scn = Forfeited("obi");
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("neimoidian")));
        scn.DSUseCardAction(scn.GetDSCard("neimoidian"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("communing")));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi"));
        scn.LSUseCardAction(scn.GetLSCard("communing"), "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("communing"), scn.GetLSCard("obi")));
    }

    @Test
    public void CommuningDoesNotCancelICantBelieveHesGoneWhenItIsPlayed() {
        var scn = Forfeited("obi");
        scn.MoveCardsToLSHand(scn.GetLSCard("icbhg"));
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("neimoidian")));
        scn.DSUseCardAction(scn.GetDSCard("neimoidian"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("icbhg")));
        scn.LSPlayCard(scn.GetLSCard("icbhg"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("icbhg"));
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("icbhg", "1112_12");
            put("jedi1", "1_21");
            put("jedi2", "1_21");
            put("version", "2273_33");
            put("current", "1273_33");
        }}, new HashMap<>() {{
        }}, 30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields,
                StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OriginalCommuningIsTheCurrentCardWithItsOwnText() {
        assertVersion(VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("2273_33"),
                VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("1273_33"), "1273_33", "",
                LocalDate.of(2011, 6, 3), LocalDate.of(2011, 6, 22),
                "If your starting location has exactly two [Light Side], play instead of a Starting Interrupt. [download] two always [Immune to Alter] Effects. Deploy on table; [upload] and stack a Jedi here. Luminous Beings: Whenever a Jedi is lost (or placed out of play) from table, may stack it here. Jedi stacked here are 'communing' and considered out of play. You generate +1 Force for each card stacked here. Once per turn, if two cards here, may use 1 Force to look at top card of Reserve Deck, Force Pile, and/or Used Pile; return one card to each deck or pile.");
    }

    private VirtualTableScenario withTwoStacked(String key) {
        var s = versionScenario();
        var communing = s.GetLSCard(key);
        s.StartGame();
        s.MoveCardsToLSSideOfTable(communing, s.GetLSCard("icbhg"));
        s.StackCardsOn(communing, s.GetLSCard("jedi1"));
        s.StackCardsOn(communing, s.GetLSCard("jedi2"));
        s.EnsureLSForcePile(10);
        s.SkipToLSTurn(Phase.CONTROL);
        s.PassAllResponses();
        return s;
    }

    @Test
    public void OriginalCommuningLooksAtTopCardsButDoesNotCancelICantBelieveHesGone() {
        var s = withTwoStacked("version");
        assertTrue(s.LSCardActionAvailable(s.GetLSCard("version"), "Look at top cards"));
        assertEquals(Zone.SIDE_OF_TABLE, s.GetLSCard("icbhg").getZone());
    }

    @Test
    public void CurrentCommuningLooksAtTopCardsAndCancelsICantBelieveHesGone() {
        var s = withTwoStacked("current");
        assertTrue(s.LSCardActionAvailable(s.GetLSCard("current"), "Look at top cards"));
        assertFalse(s.GetLSCard("icbhg").getZone() == Zone.SIDE_OF_TABLE);
    }
}
