package com.gempukku.swccgo.cards.set1230.light;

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

public class Card_1230_089_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("throne", "1_138");
                    put("theed", "12_83");
                    put("xwing", "1_146");
                    put("withYou", "1230_89");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("anger", "1110_13");
                    put("boba", "5_91");
                    put("cantina", "1_290");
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
    public void ImWithYouTooStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("withYou").getBlueprint();
        assertEquals("I'm With You Too", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImWithYouTooDeploysOnLukeOrAThroneRoomWithoutEpisodeIAndRecirculates() {
        var scn = GetScenario();
        var withYou = scn.GetLSCard("withYou");
        var throne = scn.GetLSCard("throne");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(scn.GetLSCard("theed"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetLSCard("obi"));
        scn.MoveCardsToLSHand(withYou);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("filler-01"), scn.GetLSCard("filler-02"));
        scn.LSPlayCard(withYou);
        assertTrue(scn.LSHasCardChoicesAvailable(luke, throne));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("obi"), scn.GetLSCard("theed"), scn.GetLSStartingLocation()));
        scn.LSChooseCard(throne);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(throne, withYou));
        assertEquals(0, scn.GetLSUsedPileCount());
        assertTrue(scn.GetLSReserveDeck().contains(scn.GetLSCard("filler-01")));
    }

    @Test
    public void ImWithYouTooDeploysOnACaptiveLuke() {
        var scn = GetScenario();
        var withYou = scn.GetLSCard("withYou");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("boba"), luke);
        scn.CaptureCardWith(scn.GetDSCard("boba"), luke);
        scn.MoveCardsToLSHand(withYou);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(withYou);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, withYou));
    }

    @Test
    public void ImWithYouTooAddsOneToEachOfYourDuelDestinies() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var vader = scn.GetDSCard("vader");
        var obi = scn.GetLSCard("obi");
        var anger = scn.GetDSCard("anger");
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, obi);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("withYou"));
        scn.MoveCardsToDSHand(anger);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(2);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(anger);
        scn.DSChooseCard(obi);
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponsesUntil("");
        // Obi-Wan 5 + 2 + 2 beats Vader 6 + 2 + 2 only with +1 to each draw
        assertInZone(Zone.OUT_OF_PLAY, vader);
        assertAtLocation(site, obi);
    }

    /** Vader and Obi-Wan battle at Cantina, on Tatooine; stops when Vader's battle destiny may be canceled, if ever. */
    private boolean mayCancelVadersBattleDestiny(VirtualTableScenario scn, boolean lukeRelated) {
        return mayCancelVadersBattleDestiny(scn, lukeRelated, false, true);
    }

    private boolean mayCancelVadersBattleDestiny(VirtualTableScenario scn, boolean lukeRelated, boolean lukeCaptive, boolean withYouOnLuke) {
        var cantina = scn.GetDSCard("cantina");
        var withYou = scn.GetLSCard("withYou");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        if (!withYouOnLuke) scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.MoveCardsToLocation(lukeRelated ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        if (lukeCaptive) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"));
            scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        }
        scn.AttachCardsTo(withYouOnLuke ? scn.GetLSCard("luke") : scn.GetLSCard("throne"), withYou);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DrainLSForcePileTo(0);
        scn.DSInitiateBattle(cantina);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        boolean offered = false;
        for (int i = 0; i < 20 && !offered && !scn.LSDecisionAvailable("battle destiny?"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
            offered = scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(withYou);
        }
        return offered;
    }

    @Test
    public void ImWithYouTooMayLoseThreeForceToCancelABattleDestinyAtALocationRelatedToLuke() {
        var scn = GetScenario();
        assertTrue(mayCancelVadersBattleDestiny(scn, true));
        assertEquals(0, scn.GetLSForcePileCount());
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("withYou"), "Lose 3 Force to cancel");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("");
        assertEquals(lost + 3, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void ImWithYouTooCannotCancelABattleDestinyAtAnUnrelatedLocation() {
        assertFalse(mayCancelVadersBattleDestiny(GetScenario(), false));
    }

    @Test
    public void ImWithYouTooMayCancelABattleDestinyAtALocationRelatedToACaptiveLuke() {
        //test1: on the captive Luke
        //test2: on a Throne Room, with a captive Luke elsewhere
        assertTrue(mayCancelVadersBattleDestiny(GetScenario(), true, true, true)); //test1
        assertTrue(mayCancelVadersBattleDestiny(GetScenario(), true, true, false)); //test2
    }

    @Test
    public void ImWithYouTooOnAThroneRoomCannotCancelABattleDestinyIfNothingIsRelated() {
        assertFalse(mayCancelVadersBattleDestiny(GetScenario(), false, false, false));
    }
}
