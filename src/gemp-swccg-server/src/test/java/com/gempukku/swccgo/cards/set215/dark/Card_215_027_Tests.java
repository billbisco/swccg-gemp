package com.gempukku.swccgo.cards.set215.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

public class Card_215_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("clash", "5_38");
                    put("speeder", "1_149");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("industries", "215_27");
                    put("pote", "6_119");
                    put("z001", "1_310");
                    put("trooper", "1_194");
                    put("bossk", "4_92");
                }},
                20,
                20,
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
    public void UbrikkianIndustriesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("industries").getBlueprint();

        assertEquals("Ubrikkian Industries", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_15);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void UbrikkianIndustriesDeploysAlienRevealedFromHandSimultaneouslyWithTransportVehicleFromReserveDeck() {
        var scn = GetScenario();
        var industries = scn.GetDSCard("industries");
        var pote = scn.GetDSCard("pote");
        var z001 = scn.GetDSCard("z001");
        var trooper = scn.GetDSCard("trooper");
        var bossk = scn.GetDSCard("bossk");
        var dsSite = scn.GetDSStartingLocation();

        //test1: only the alien with vehicle in game text may be revealed; test2: driver and vehicle deployed together; test3: once per deploy phase
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(industries);
        scn.MoveCardsToDSHand(pote, trooper, bossk);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(z001);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(industries);
        assertTrue(scn.DSHasCardChoiceAvailable(pote)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(trooper, bossk)); //test1
        scn.DSChooseCard(pote);
        scn.PassAllResponses();
        scn.DSChooseCard(z001);
        scn.PassAllResponses();
        assertAtLocation(dsSite, z001);
        assertTrue(scn.IsAboardAsPilot(z001, pote)); //test2
        assertEquals(force - 2 - 3, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(industries)); //test3
    }

    @Test
    public void UbrikkianIndustriesDriversAreImmuneToClashOfSabers() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var clash = scn.GetLSCard("clash");
        var industries = scn.GetDSCard("industries");
        var pote = scn.GetDSCard("pote");
        var z001 = scn.GetDSCard("z001");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: driver may not be targeted; test2: character who is not driving may
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(industries);
        scn.MoveCardsToLocation(dsSite, z001, trooper, luke);
        scn.BoardAsPilot(z001, pote);
        scn.AttachCardsTo(luke, saber);
        scn.MoveCardsToLSHand(clash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(clash, "Prevent");
        assertTrue(scn.LSHasCardChoiceAvailable(trooper)); //test2
        assertTrue(scn.LSHasCardChoiceNotAvailable(pote)); //test1
    }

    @Test
    public void UbrikkianIndustriesDoesNotMakeOpponentsDriversImmuneToClashOfSabers() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var clash = scn.GetLSCard("clash");
        var speeder = scn.GetLSCard("speeder");
        var rebel = scn.GetLSCard("rebel");
        var industries = scn.GetDSCard("industries");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(industries);
        scn.MoveCardsToLocation(dsSite, speeder, trooper, luke);
        scn.BoardAsPilot(speeder, rebel);
        scn.AttachCardsTo(luke, saber);
        scn.MoveCardsToLSHand(clash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(clash, "Prevent");
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, rebel));
    }
}
