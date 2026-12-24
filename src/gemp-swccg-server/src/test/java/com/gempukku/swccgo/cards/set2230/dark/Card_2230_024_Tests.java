package com.gempukku.swccgo.cards.set2230.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Bantha Herd (V) (Virtual Block 3 sheet, Dec 2009), a version of 1230_24. */
public class Card_2230_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("herd", "2230_24");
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
    public void BanthaHerdStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("herd").getBlueprint();
        assertEquals("Bantha Herd", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BanthaHerdMayStackCardsFromHandOnATatooineSite() {
        var scn = GetScenario();
        var herd = scn.GetDSCard("herd");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(site, herd);
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToDSTurn();
        assertTrue(scn.DSCardActionAvailable(herd, "Stack"));
    }

    private VirtualTableScenario GetReactScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("herd", "2230_24");
                    put("tusken", "1_196");
                    put("tusken2", "1_196");
                    put("bantha", "1_307");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("blaster", "1_312");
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

    /** Stacks a Tusken Raider, a Bantha and a weapon face down on Bantha Herd, with no Force left for Dark Side. */
    private VirtualTableScenario stackThreeCardsOnHerd(String... present) {
        var scn = GetReactScenario();
        var herd = scn.GetDSCard("herd");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(site, herd);
        for (String character : present)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"), scn.GetDSCard("blaster"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(herd, "Stack cards from hand face down");
        scn.DSChooseCard(scn.GetDSCard("tusken2"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("bantha"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetStackedCards(herd).size());
        return scn;
    }

    private void lightInitiatesBattle(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("initiated");
    }

    @Test
    public void BanthaHerdReactsForFreeWithStackedTuskenRaidersAndBanthasWhenYourLoneTuskenRaiderIsAttacked() {
        var scn = stackThreeCardsOnHerd("tusken");
        var herd = scn.GetDSCard("herd");
        var site = scn.GetDSStartingLocation();

        lightInitiatesBattle(scn);
        assertTrue(scn.DSCardActionAvailable(herd, "React"));
        scn.DSUseCardAction(herd, "React");
        scn.DSChooseCards(scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"));
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"));
        assertEquals(0, scn.GetDSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tusken2")));
        assertTrue(scn.IsStackedOn(herd, scn.GetDSCard("blaster")));
    }

    @Test
    public void BanthaHerdDoesNotReactIfTuskenRaiderIsNotAlone() {
        var scn = stackThreeCardsOnHerd("tusken", "trooper");

        lightInitiatesBattle(scn);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("herd"), "React"));
    }

    @Test
    public void BanthaHerdCardsMayNotDeployExceptAsAReact() {
        var scn = stackThreeCardsOnHerd("tusken");

        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("tusken2")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("bantha")));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2230_24");
                    put("current", "1230_24");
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
    public void BanthaHerdIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "Deploy on a Tatooine site. Once per turn, may place up to 3 cards from hand face down here. If a battle was just initiated against your lone Tusken Raider, may 'react' by deploying (for free) any Tusken Raider(s) and/or Bantha(s) here. (Immune to Alter.)",
                "1230_24", "", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21));
    }
}
