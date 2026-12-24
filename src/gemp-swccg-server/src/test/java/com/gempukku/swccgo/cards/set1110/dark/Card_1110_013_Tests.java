package com.gempukku.swccgo.cards.set1110.dark;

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

public class Card_1110_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("saber", "1_324");
                    put("trooper", "1_194");
                    put("anger", "1110_13");
                    put("vader", "1_168");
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
    public void VadersAngerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("anger").getBlueprint();

        assertEquals("Vader's Anger", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.OUT_OF_PLAY, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void VadersAngerOffersEpicDuelWhenJediIsPresentWithVader() {
        var scn = GetScenario();
        var anger = scn.GetDSCard("anger");
        var vader = scn.GetDSCard("vader");
        var obiwan = scn.GetLSCard("obiwan");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(anger);
        scn.MoveCardsToLocation(site, vader, obiwan);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(anger, "Initiate epic duel"));
    }

    /** Darth Vader (power 6) and Obi-Wan (power 5) duel with two destiny each. */
    private VirtualTableScenario duel(int vadersFirst, int vadersSecond, int obiwansFirst, int obiwansSecond) {
        var scn = GetScenario();
        var anger = scn.GetDSCard("anger");
        scn.StartGame();
        scn.MoveCardsToDSHand(anger);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(vadersSecond);
        scn.PrepareDSDestiny(vadersFirst);
        scn.PrepareLSDestiny(obiwansSecond);
        scn.PrepareLSDestiny(obiwansFirst);
        scn.DSPlayCard(anger);
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetLSCard("obiwan"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponsesUntil("");
        return scn;
    }

    @Test
    public void VadersAngerPlacesTheLosingJediOutOfPlayAndOpponentLosesFiveForce() {
        var scn = duel(3, 2, 2, 2);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obiwan"));
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("anger"));
    }

    @Test
    public void VadersAngerPlacesVaderOutOfPlayAndYouLoseFiveForceWhenHeLoses() {
        var scn = duel(1, 1, 2, 2);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("vader"));
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(5, scn.GetDSLostPileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
    }

    /** Vader fires his lightsaber at the given character and hits; true if the Interrupt may be played then. */
    private boolean mayRetrieveAfterVaderHits(VirtualTableScenario scn, String target) {
        var anger = scn.GetDSCard("anger");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(anger);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("filler-01"), scn.GetDSCard("filler-02"), scn.GetDSCard("filler-03"), scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard(target));
        boolean offered = false;
        for (int i = 0; i < 30 && !offered && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
            offered = scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(anger, "Retrieve any three cards");
        }
        assertTrue(scn.GetLSCard(target).isHit());
        return offered;
    }

    @Test
    public void VadersAngerRetrievesAnyThreeCardsWhenVaderJustHitAJedi() {
        var scn = GetScenario();
        assertTrue(mayRetrieveAfterVaderHits(scn, "obiwan"));
        scn.DSPlayCard(scn.GetDSCard("anger"), "Retrieve any three cards");
        scn.PassAllResponsesUntil("Choose card");
        for (String key : new String[]{"trooper", "filler-02", "filler-03"}) {
            scn.DSChooseCard(scn.GetDSCard(key));
            scn.PassAllResponses();
        }
        assertEquals(1, scn.GetDSLostPileCount());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("anger"));
    }

    @Test
    public void VadersAngerDoesNotRetrieveWhenVaderHitsACharacterWhoIsNoJedi() {
        assertFalse(mayRetrieveAfterVaderHits(GetScenario(), "luke"));
    }
}
