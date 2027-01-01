package com.gempukku.swccgo.cards.set1210.dark;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1210_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scanner", "1210_138");
                }},
                new HashMap<>() {{
                    put("necklace", "1210_47");
                }},
                10, 10,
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
    public void OrganasCeremonialNecklaceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("necklace").getBlueprint();

        assertEquals("Organa's Ceremonial Necklace", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void OrganasCeremonialNecklaceDeploysOnTable() {
        var scn = GetScenario();
        var necklace = scn.GetDSCard("necklace");

        scn.StartGame();
        scn.MoveCardsToDSHand(necklace);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);

        assertTrue(scn.DSCardPlayAvailable(necklace));
        scn.DSPlayCard(necklace);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, necklace);
    }

    @Test
    public void OrganasCeremonialNecklaceBlocksOpponentPeekWhenHandHasFewerThanThirteenCards() {
        var scn = GetScenario();
        var necklace = scn.GetDSCard("necklace");
        var scanner = scn.GetLSCard("scanner");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(necklace);
        scn.MoveCardsToLSSideOfTable(scanner);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardActionAvailable(scanner, "Peek"));
    }

    @Test
    public void OrganasCeremonialNecklaceLosesTwoForceToTargetTwoPoliticalEffects() {
        var scn = scenario("D:necklace=1210_47", "D:motion=12_137", "D:accepting=12_127", "L:x=1_28");
        var necklace = scn.GetDSCard("necklace");
        var motion = scn.GetDSCard("motion");
        var accepting = scn.GetDSCard("accepting");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(necklace, motion, accepting);
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetDSLifeForceRemaining();
        scn.DSUseCardAction(necklace, "Target two Political Effects");
        again(scn, scn.DS);
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
        assertTrue(necklace.getTargetedCards(scn.gameState()).values().containsAll(java.util.List.of(motion, accepting)));
    }
}
