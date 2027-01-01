package com.gempukku.swccgo.cards.set1112.dark;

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

public class Card_1112_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("rifle", "1_317");
                    put("saber", "1_324");
                    put("camp", "1_292");
                    put("empire", "1_215");
                    put("decree", "5_120");
                    put("b1", "1_194");
                    put("b2", "1_194");
                    put("odds", "1112_22");
                    put("probe", "3_90");
                    put("devastator", "1_301");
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
    public void Three720To1StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("odds").getBlueprint();

        assertEquals("3,720 To 1", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Three720To1DeploysOnTable() {
        var scn = GetScenario();
        var odds = scn.GetDSCard("odds");

        scn.StartGame();
        scn.MoveCardsToDSHand(odds);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(odds));
        scn.DSDeployCard(odds);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, odds);
    }

    @Test
    public void Three720To1MakesDroidsDestinyPlusOne() {
        var scn = GetScenario();
        var odds = scn.GetDSCard("odds");
        var probe = scn.GetDSCard("probe");
        var devastator = scn.GetDSCard("devastator");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, devastator);
        scn.MoveCardsToLocation(site, probe);
        int base = scn.GetDestiny(probe);
        scn.MoveCardsToDSSideOfTable(odds);
        assertEquals(base + 1, scn.GetDestiny(probe));
    }

    private VirtualTableScenario readyWithLostPile(String... lostFromTheTop) {
        var scn = GetScenario();
        var odds = scn.GetDSCard("odds");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(odds);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("filler-10"));
        for (int i = lostFromTheTop.length - 1; i >= 0; i--) {
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard(lostFromTheTop[i]));
        }
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        return scn;
    }

    @Test
    public void Three720To1PlacesTheBottomTwoLostCardsOutOfPlayToDeployALocationOnceEachTurn() {
        var scn = readyWithLostPile("camp", "rifle", "saber", "empire", "decree", "b1", "b2");
        var odds = scn.GetDSCard("odds");
        scn.DSUseCardAction(odds, "Deploy a card from Lost Pile");
        scn.PassAllResponsesUntil("Choose card");
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("b1"), scn.GetDSCard("b2"));
        for (String key : new String[]{"camp", "rifle", "empire"}) {
            assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard(key)));
        }
        // Imperial Decree deploys on table
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("decree")));
        scn.DSChooseCard(scn.GetDSCard("camp"));
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("camp"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(odds));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(odds));
    }

    @Test
    public void Three720To1NeedsTwoCardsInTheLostPile() {
        var scn = readyWithLostPile("camp");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("odds")));
    }

    @Test
    public void Three720To1DeploysACharacterWeaponAtItsNormalCost() {
        var scn = readyWithLostPile("rifle", "b1", "b2");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("odds"), "Deploy a card from Lost Pile");
        scn.PassAllResponsesUntil("Choose card");
        scn.DSChooseCard(scn.GetDSCard("rifle"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("filler-10"), scn.GetDSCard("rifle")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
