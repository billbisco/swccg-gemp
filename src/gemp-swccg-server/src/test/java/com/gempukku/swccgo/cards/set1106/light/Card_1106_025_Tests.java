package com.gempukku.swccgo.cards.set1106.light;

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

public class Card_1106_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("strangle", "1106_25");
                    put("chewie", "2_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "9_113");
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
    public void WookieeStrangleStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("strangle").getBlueprint();

        assertEquals("Wookiee Strangle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Chewbacca (defense value 2, power 6, destiny 1: +7) against Lord Vader (6, 7, 1: +12), with the given destiny draws. */
    private VirtualTableScenario Strangle(int yours, int opponents) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("strangle"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertEquals(2, scn.GetDefense(scn.GetLSCard("chewie")));
        assertEquals(6, scn.GetPower(scn.GetLSCard("chewie")));
        assertEquals(1, scn.GetDestiny(scn.GetLSCard("chewie")));
        assertEquals(6, scn.GetDefense(scn.GetDSCard("vader")));
        assertEquals(7, scn.GetPower(scn.GetDSCard("vader")));
        assertEquals(1, scn.GetDestiny(scn.GetDSCard("vader")));
        scn.PrepareLSDestiny(yours);
        scn.PrepareDSDestiny(opponents);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("strangle"), "Target a character");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.LSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("strangle"));
        return scn;
    }

    @Test
    public void WookieeStrangleTargetIsLostWhenYourTotalPlusTwoIsHigher() {
        // 5 + 7 + 2 = 14 against 1 + 12 = 13
        var scn = Strangle(5, 1);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"));
    }

    @Test
    public void WookieeStrangleTargetStaysWhenTotalsAreEqual() {
        // 4 + 7 + 2 = 13 against 1 + 12 = 13
        var scn = Strangle(4, 1);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("chewie"));
    }

    private void CheckUnavailable(String attacker, boolean samePlace, Phase phase) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(attacker));
        scn.MoveCardsToLocation(samePlace ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("strangle"));
        scn.SkipToLSTurn(phase);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("strangle")));
    }

    @Test
    public void WookieeStrangleNeedsAWookiee() {
        CheckUnavailable("luke", true, Phase.MOVE);
    }

    @Test
    public void WookieeStrangleNeedsACharacterPresentWithTheWookiee() {
        CheckUnavailable("chewie", false, Phase.MOVE);
    }

    @Test
    public void WookieeStrangleNeedsYourMovePhase() {
        CheckUnavailable("chewie", true, Phase.CONTROL);
    }
}
