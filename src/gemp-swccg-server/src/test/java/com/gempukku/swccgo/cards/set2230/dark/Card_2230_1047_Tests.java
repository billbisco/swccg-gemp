package com.gempukku.swccgo.cards.set2230.dark;

import com.gempukku.swccgo.cards.set1230.dark.Card_1230_047_Tests;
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Batch R8-P: the card-list version 2230_1047 of 1230_47 keeps the behaviour the current card had before the Master List text (2013) became current; these are the former Card_1230_047_Tests tests run on 2230_1047. */
public class Card_2230_1047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("recon", "2230_1047");
                    put("scout", "8_92");
                    put("scout2", "8_92");
                    put("trooper", "1_194");
                    put("gone", "1_168");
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
    public void ScoutReconStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("recon").getBlueprint();
        assertEquals("Scout Recon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ScoutReconCardStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("recon");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(6, scn.GetDestiny(card), scn.epsilon);
    }


    @Test
    public void ScoutReconFindsYourMissingCharacter() {
        var scn = GetScenario();
        var gone = scn.GetDSCard("gone");
        var recon = scn.GetDSCard("recon");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gone);
        scn.MakeCardGoMissing(gone);
        scn.MoveCardsToDSHand(recon);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(gone.isMissing());
        scn.DSPlayCard(recon, "Find a missing character");
        scn.DSChooseCard(gone);
        scn.PassAllResponses();
        assertFalse(gone.isMissing());
        assertAtLocation(scn.GetDSStartingLocation(), gone);
        assertTrue(scn.GetDSUsedPile().contains(recon));
    }

    @Test
    public void ScoutReconCannotFindOpponentsMissingCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MakeCardGoMissing(scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("recon"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("recon")));
    }

    private VirtualTableScenario inBattle(String light, String... dark) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(light));
        for (String key : dark) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(key));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("recon"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ScoutReconActivatesOneForceForEachOfYourScoutsInBattle() {
        var scn = inBattle("luke", "scout", "scout2", "trooper");
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("recon"), "Activate 2 Force");
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetDSForcePileCount());
    }

    @Test
    public void ScoutReconCannotBePlayedInBattleWithoutAScoutOrOpponentsAlien() {
        var scn = inBattle("luke", "trooper");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("recon")));
    }

    @Test
    public void ScoutReconAddsThreeToYourTotalBattleDestinyWithAnImperialAndOpponentsAlien() {
        var scn = inBattle("momaw", "trooper", "gone");
        scn.DSPlayCard(scn.GetDSCard("recon"), "Add 3 to total battle destiny");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.SkipToEndOfPowerSegment(true);
        //destiny 2, +1 from Vader, +3
        assertEquals(6, scn.GetDSTotalDestiny());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("recon", "2230_1047");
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
    public void ScoutReconStatsIconsAndKeywordsAreCorrectInThisVersion() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("recon").getBlueprint();
        assertEquals("Scout Recon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ScoutReconCardStaysInHandUntilPlayedInThisVersion() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("recon");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(6, scn.GetDestiny(card), scn.epsilon);
    }
}
