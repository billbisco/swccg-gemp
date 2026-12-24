package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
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

public class Card_1109_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                    put("trooper", "1_194");
                    put("anger", "11_89");
                    put("rifle", "1109_35");
                    put("feltipern", "1_176");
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
    public void FeltipernTrevaggsStunRifleStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rifle").getBlueprint();
        assertEquals("Feltipern Trevagg's Stun Rifle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.WEAPON); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{ add(Keyword.RIFLE); }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WEAPON);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private int forceUsedToDeployRifle(String bearer) {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("feltipern"), scn.GetDSCard("boba"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(rifle);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        scn.DrainDSForcePileTo(2);
        scn.DSPlayCard(rifle);
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard(bearer));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(bearer), rifle));
        return 2 - scn.GetDSForcePileCount();
    }

    @Test
    public void FeltipernTrevaggsStunRifleDeploysForOneForceOnABountyHunterAndFreeOnTrevagg() {
        assertEquals(1, forceUsedToDeployRifle("boba"));
        assertEquals(0, forceUsedToDeployRifle("feltipern"));
    }

    /** Boba Fett fires the rifle for free in battle at Luke (defense value 4) with the given destiny. */
    private VirtualTableScenario fireAtLuke(int destiny) {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("boba"), rifle);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("anger"), scn.GetDSCard("filler-01"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponsesUntil("");
        return scn;
    }

    @Test
    public void FeltipernTrevaggsStunRifleCapturesWhenDestinyPlusTwoExceedsDefenseValueAndMayTakeAnInterrupt() {
        var scn = fireAtLuke(3);
        assertEquals(4, scn.GetDefense(scn.GetLSCard("luke")));
        scn.DSChooseSeizeCaptive();
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("rifle"), "Take Interrupt")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Take Interrupt");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("filler-01")));
        scn.DSChooseCard(scn.GetDSCard("anger"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("anger"));
        assertTrue(scn.GetLSCard("luke").isCaptive());
    }

    @Test
    public void FeltipernTrevaggsStunRifleMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        var scn = fireAtLuke(2);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.GetLSCard("luke").isCaptive());
        assertFalse(scn.GetLSCard("luke").isHit());
    }
}
