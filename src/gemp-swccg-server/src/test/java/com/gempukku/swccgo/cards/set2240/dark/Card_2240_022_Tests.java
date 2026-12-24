package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Crush The Rebellion (V) (Virtual Block 4 sheet, Dec 2009), a version of 1240_22. */
public class Card_2240_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_18");
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("crush", "2240_22");
                    put("evax", "1240_12");
                    put("aloo", "1230_18");
                    put("yularen", "1240_4");
                    put("motti", "1_164");
                    put("room", "1240_51");
                    put("site", "1_291");
                    put("tatooine", "1_289");
                }},
                10,
                10,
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
    public void CrushTheRebellionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("crush").getBlueprint();

        assertEquals("Crush The Rebellion", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
            add(Icon.LEGACY_BLOCK_4);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CrushTheRebellionSubtractsFromCharacterAtASite() throws DecisionResultInvalidException {
        var scn = GetScenario();
        var crush = scn.GetDSCard("crush");
        var evax = scn.GetDSCard("evax");
        var motti = scn.GetDSCard("motti");
        var room = scn.GetDSCard("room");
        var site = scn.GetDSCard("site");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToDSSideOfTable(crush);
        scn.MoveCardsToLocation(room, evax);
        scn.MoveCardsToLocation(site, luke);
        scn.StackCardsOn(crush, motti);
        scn.ApplyAdHocModifier(new KeywordModifier(crush, motti, Keyword.GENERAL));
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.CONTROL);

        assertEquals(Zone.STACKED, motti.getZone());
        int forfeitBefore = scn.GetForfeit(luke);
        assertTrue(scn.DSCardActionAvailable(crush, "Subtract influence from a character"));
        scn.DSUseCardAction(crush, "Subtract influence from a character");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(forfeitBefore - 1, scn.GetForfeit(luke));
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(crush, "Subtract influence from a character"));
    }

    @Test
    public void CrushTheRebellionPlacesCouncilMemberFromHand() {
        var scn = GetScenario();
        var crush = scn.GetDSCard("crush");
        var evax = scn.GetDSCard("evax");
        var yularen = scn.GetDSCard("yularen");

        scn.StartGame();
        scn.MoveCardsToDSHand(crush, evax, yularen);
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(crush));
        scn.DSPlayCard(crush);
        scn.LSPass();
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue("expected deploy actions after playing Crush, ds=" + scn.DSGetDecision()
                        + " ls=" + scn.LSGetDecision() + " zone=" + crush.getZone(),
                scn.AwaitingDSDeployPhaseActions());
        assertTrue(scn.DSCardActionAvailable(crush, "Place an Imperial Council Member"));
        scn.DSUseCardAction(crush, "Place an Imperial Council Member");
        assertTrue(scn.DSHasCardChoiceAvailable(evax));
        assertTrue(scn.DSHasCardChoiceAvailable(yularen));
        scn.DSChooseCard(evax);
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, evax.getZone());
    }

    @Test
    public void CrushTheRebellionDoesNotSubtractWithNothingStacked() {
        var scn = GetScenario();
        var crush = scn.GetDSCard("crush");
        var room = scn.GetDSCard("room");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSCard("site");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToDSSideOfTable(crush);
        scn.MoveCardsToLocation(site, luke);
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(crush, "Subtract influence from a character"));
    }

    @Test
    public void CrushTheRebellionCannotTargetCharacterNotAtASite() {
        var scn = GetScenario();
        var crush = scn.GetDSCard("crush");
        var evax = scn.GetDSCard("evax");
        var room = scn.GetDSCard("room");
        var site = scn.GetDSCard("site");
        var tatooine = scn.GetDSCard("tatooine");
        var ywing = scn.GetLSCard("ywing");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveLocationToTable(site);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSSideOfTable(crush);
        scn.MoveCardsToLocation(room, evax);
        scn.MoveCardsToLocation(site, leia);
        scn.MoveCardsToLocation(tatooine, ywing);
        scn.BoardAsPilot(ywing, luke);
        scn.StackCardsOn(crush, evax);
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.CONTROL);

        assertTrue(scn.DSCardActionAvailable(crush, "Subtract influence from a character"));
        scn.DSUseCardAction(crush, "Subtract influence from a character");
        assertTrue(scn.DSHasCardChoiceAvailable(leia));
        assertFalse(scn.DSHasCardChoiceAvailable(luke));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2240_22");
                    put("current", "1240_22");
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
    public void CrushTheRebellionIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "Deploy on table. May place an Imperial Council Member here from hand. Once per turn, if a logistics agenda or general here, may subtract X from forfeit and immunity to attrition of a character at a site for remainder of turn, where X = total influence at Conference Room.",
                "1240_22", "", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21));
    }

    @Test
    public void CrushTheRebellionAndItsCurrentPrintingAreTheSameUniqueCard() {
        var scn = GetVersionScenario();
        var version = scn.GetDSCard("version");
        var current = scn.GetDSCard("current");
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
        scn.MoveCardsToDSSideOfTable(version);
        assertTrue(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
    }
}
