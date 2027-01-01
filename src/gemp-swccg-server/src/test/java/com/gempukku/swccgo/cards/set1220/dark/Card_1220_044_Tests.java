package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "4_48");
                }},
                new HashMap<>() {{
                    put("squadron", "9_168");
                    put("devastator", "1_301");
                    put("run", "4_117");
                    put("comscan", "3_119");
                    put("forest", "7_284");
                    put("pride", "1220_44");
                    put("scimitar", "9_167");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void PrideOfTheEmpireStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pride").getBlueprint();

        assertEquals("Pride Of The Empire", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void PrideOfTheEmpireAttachesToAUniqueTIE() {
        var scn = GetScenario();
        var pride = scn.GetDSCard("pride");
        var scimitar = scn.GetDSCard("scimitar");
        var devastator = scn.GetDSCard("devastator");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, devastator, scimitar);
        scn.AttachCardsTo(scimitar, pride);
        assertEquals(scimitar, pride.getAttachedTo());
    }

    @Test
    public void PrideOfTheEmpireDeploysOnAUniqueTIEsaWhenATIEsaWasJustDeployed() {
        var scn = GetScenario();
        var pride = scn.GetDSCard("pride");
        var system = scn.GetDSStartingLocation();
        var scimitar = scn.GetDSCard("scimitar");
        var squadron = scn.GetDSCard("squadron");
        scn.StartGame();
        scn.MoveCardsToLocation(system, scimitar);
        scn.MoveCardsToDSHand(pride, squadron);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(pride));
        scn.EnsureDSForcePile(6);
        scn.DSDeployCard(squadron);
        scn.DSChooseCard(system);
        for (int i = 0; i < 20 && !(scn.DSDecisionAvailable("Optional responses") && scn.DSCardPlayAvailable(pride)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(pride);
        scn.DSChooseCard(scimitar);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scimitar, pride));
    }

    private VirtualTableScenario prideOnScimitar() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("scimitar"));
        scn.AttachCardsTo(scn.GetDSCard("scimitar"), scn.GetDSCard("pride"));
        return scn;
    }

    @Test
    public void PrideOfTheEmpireGoesToUsedPileToTakeBombingRunFromReserveDeckAndOpponentLosesOneForce() {
        var scn = prideOnScimitar();
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("run"), scn.GetDSCard("comscan"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("pride"), "into hand");
        scn.PassAllResponsesUntil("Choose card");
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("comscan")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("squadron")));
        scn.DSChooseCard(scn.GetDSCard("run"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("run"));
        assertEquals(1, scn.GetLSLostPileCount());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("pride")));
    }

    @Test
    public void PrideOfTheEmpireRetrievesBombingRunOrComScanDetectionOncePerGame() {
        var scn = prideOnScimitar();
        var pride = scn.GetDSCard("pride");
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("comscan"), scn.GetDSCard("squadron"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(pride, "Retrieve");
        scn.PassAllResponsesUntil("Choose card");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("squadron")));
        scn.DSChooseCard(scn.GetDSCard("comscan"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("comscan")));
        scn.AttachCardsTo(scn.GetDSCard("scimitar"), pride);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(pride, "into hand"));
        assertFalse(scn.DSCardActionAvailable(pride, "Retrieve"));
    }

    private boolean controlMayCancelBombingRun(boolean withPride) {
        var scn = withPride ? prideOnScimitar() : GetScenario();
        var control = scn.GetLSCard("control");
        if (!withPride) {
            scn.StartGame();
        }
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.AttachCardsTo(scn.GetDSCard("forest"), scn.GetDSCard("run"));
        scn.MoveCardsToLSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardPlayAvailable(control);
    }

    @Test
    public void PrideOfTheEmpireMakesBombingRunImmuneToControl() {
        assertTrue(controlMayCancelBombingRun(false));
        assertFalse(controlMayCancelBombingRun(true));
    }
}
