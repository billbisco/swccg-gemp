package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

/** Jabba's Sail Barge (V) */
public class Card_601_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "601_11");
                    put("jabba", "6_109");
                    put("pote", "6_119");
                    put("deck", "6_167");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void JabbasSailBargeVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jabba's Sail Barge", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        assertEquals(8, card.getPassengerCapacity());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.SCOMP_LINK);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BARGE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.JABBAS_SAIL_BARGE);
        }});
    }

    @Test
    public void JabbasSailBargeVDeploysOnlyOnTatooineAndIsImmuneToAttritionLessThanSix() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("pote"));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetDSCard("card")), scn.epsilon);
    }

    @Test
    public void JabbasSailBargeVDeploysJabbaPoteOrPassengerDeckAboardFromReserveDeckOnlyInYourDeployPhase() {
        //test1: not in the control phase; test2: one of the three; test3: once
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("jabba"), scn.GetDSCard("pote"), scn.GetDSCard("deck"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("jabba"), scn.GetDSCard("pote"), scn.GetDSCard("deck"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(scn.GetDSCard("pote"));
        scn.DSChooseOption("Driver");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard("card"), scn.GetDSCard("pote")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test3
    }
}
