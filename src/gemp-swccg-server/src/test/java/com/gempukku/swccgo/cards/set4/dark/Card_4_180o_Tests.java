package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

/** Zuckuss' Snare Rifle */
public class Card_4_180o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_180o"); // Zuckuss' Snare Rifle
                    put("zuckuss", "4_107"); // Zuckuss
                    put("dengar", "4_100"); // Dengar
                    put("trooper", "1_194"); // Stormtrooper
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
    public void ZuckussSnareRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Zuckuss' Snare Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RIFLE);
        }});
        assertTrue(card.hasPersona(Persona.ZUCKUSS_SNARE_RIFLE));
    }

    @Test
    public void ZuckussSnareRifleDeploysForFreeOnZuckussOrForOneForceOnOtherBountyHunter() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var zuckuss = scn.GetDSCard("zuckuss");
        var dengar = scn.GetDSCard("dengar");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, zuckuss, dengar, trooper);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        assertTrue(scn.DSHasCardChoicesAvailable(zuckuss, dengar));
        assertTrue(scn.DSHasCardChoiceNotAvailable(trooper));
        scn.DSChooseCard(dengar);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dengar, card));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ZuckussSnareRifleIsFreeOnZuckuss() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var zuckuss = scn.GetDSCard("zuckuss");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, zuckuss);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.DSChooseCard(zuckuss);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(zuckuss, card));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ZuckussSnareRifleCapturesCharacterWhenDestinyMinusOneExceedsAbility() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        FireAtLuke(scn, 6);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.DSCaptureDecisionAvailable());
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(luke.isCaptive());
    }

    @Test
    public void ZuckussSnareRifleDoesNotCaptureWhenDestinyMinusOneOnlyEqualsAbility() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        FireAtLuke(scn, 5);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(luke.isCaptive());
        assertAtLocation(dsSite, luke);
    }

    private void FireAtLuke(VirtualTableScenario scn, int destiny) {
        var card = scn.GetDSCard("card");
        var zuckuss = scn.GetDSCard("zuckuss");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, zuckuss, luke);
        scn.AttachCardsTo(zuckuss, card);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
}
