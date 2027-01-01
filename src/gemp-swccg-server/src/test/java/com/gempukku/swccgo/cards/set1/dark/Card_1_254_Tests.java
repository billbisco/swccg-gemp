package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_1_254_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "1_254");
                    put("tk", "1_194");
                    put("jawa", "1_194");
                    put("vader", "1_168");
                    put("fett", "5_91");
                    put("weapon", "1_324");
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
    public void KintanStriderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Kintan Strider", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEJARIK);
        }});
    }

    /** Light Side forfeits a Rebel Trooper; Dark Side's Lost Pile holds a weapon above two characters. */
    private VirtualTableScenario ForfeitRebel(boolean force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"), scn.GetDSCard("tk"), scn.GetDSCard("jawa"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"), scn.GetDSCard("fett"), scn.GetDSCard("weapon"));
        if (!force)
            scn.DrainDSForcePileTo(0);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSAnyActionsAvailable()) && scn.GetCurrentDecision().getText().contains("ptional response"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void KintanStriderRetrievesTopmostCharacterIntoHandWhenOpponentsCharacterForfeited() {
        var scn = ForfeitRebel(true);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("fett"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("fett"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("vader")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void KintanStriderRequiresOneForce() {
        var scn = ForfeitRebel(false);
        assertInHand(scn.GetDSCard("card"));
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSAnyActionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
