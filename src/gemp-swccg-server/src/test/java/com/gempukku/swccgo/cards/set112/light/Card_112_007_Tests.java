package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

public class Card_112_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("seeking", "112_7");
                    put("lando", "6_42");
                    put("leia", "6_32");
                    put("otherleia", "5_7");
                    put("artoo", "2_14");
                    put("threepio", "1_5");
                    put("contacts", "112_10");
                    put("luke", "1_19");
                    put("audience", "6_81");
                }},
                new HashMap<>() {{
                    put("fett", "7_167");
                    put("alien", "1_184");
                    put("trooper", "1_194");
                    put("pit", "6_166");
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
    public void SeekingAnAudienceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("seeking").getBlueprint();

        assertEquals("Seeking An Audience", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SeekingAnAudienceDeploysOneOfTheNamedCardsFromReserveDeckOnceDuringYourTurn() {
        var scn = GetScenario();
        //test1: Underworld Contacts, [Jabba's Palace] Lando and Leia, R2-D2, C-3PO; not another Leia
        //test2: once
        //the Princess Leia Organa there deploys as an escorted captive of a bounty hunter
        var fett = scn.GetDSCard("fett");
        var seeking = scn.GetLSCard("seeking");
        var lando = scn.GetLSCard("lando");
        var leia = scn.GetLSCard("leia");
        var otherleia = scn.GetLSCard("otherleia");
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");
        var contacts = scn.GetLSCard("contacts");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(seeking);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), fett);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        for (var card : new PhysicalCardImpl[] {lando, leia, otherleia, artoo, threepio, contacts})
            scn.MoveCardsToBottomOfLSReserveDeck(card);
        scn.LSUseCardAction(seeking);
        assertEquals(5, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(artoo);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), artoo); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(seeking)); //test2
    }

    /** Force Dark Side uses to move the character by landspeed from the Audience Chamber. */
    private int MoveCost(String mover, boolean lukeThere) {
        var scn = GetScenario();
        var seeking = scn.GetLSCard("seeking");
        var luke = scn.GetLSCard("luke");
        var audience = scn.GetLSCard("audience");
        var card = scn.GetDSCard(mover);
        var pit = scn.GetDSCard("pit");
        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLSSideOfTable(seeking);
        scn.MoveCardsToLocation(audience, card);
        scn.MoveCardsToLocation(lukeThere ? audience : pit, luke);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(card, pit);
        scn.PassAllResponses();
        assertAtLocation(pit, card);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SeekingAnAudienceOpponentsAliensUseOneMoreForceForLandspeedWhereLukeIs() {
        var scn = GetScenario();
        //test1: an alien with Luke there: 2
        //test2: not another character
        //test3: not when Luke is at another Jabba's Palace site
        assertEquals(2, MoveCost("alien", true)); //test1
        assertEquals(1, MoveCost("trooper", true)); //test2
        assertEquals(1, MoveCost("alien", false)); //test3
    }
}
