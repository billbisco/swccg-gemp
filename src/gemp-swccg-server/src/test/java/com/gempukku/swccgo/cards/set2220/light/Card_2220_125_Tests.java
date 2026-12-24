package com.gempukku.swccgo.cards.set2220.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1220_125 (Anything Goes only). */
public class Card_2220_125_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hopping", "2220_125");
                    put("threepio", "1_5");
                    put("maker", "1_114");
                    put("savrip", "1_55");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void HoppingMadStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hopping").getBlueprint();

        assertEquals("Hopping Mad", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void HoppingMadDeploysOnNonEpisodeIC3PO() {
        var scn = GetScenario();
        var hopping = scn.GetLSCard("hopping");
        var threepio = scn.GetLSCard("threepio");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, threepio);
        scn.MoveCardsToLSHand(hopping);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(hopping));
        scn.LSPlayCard(hopping);
        scn.LSChooseCard(threepio);
        scn.PassAllResponses();
        assertEquals(threepio, hopping.getAttachedTo());
    }

    @Test
    public void HoppingMadTakesThankTheMakerFromReserveDeck() {
        var scn = GetScenario();
        var hopping = scn.GetLSCard("hopping");
        var threepio = scn.GetLSCard("threepio");
        var maker = scn.GetLSCard("maker");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, threepio);
        scn.AttachCardsTo(threepio, hopping);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(maker);
        assertTrue(scn.LSCardActionAvailable(hopping, "Take card into hand from Reserve Deck"));
        scn.LSUseCardAction(hopping, "Take card into hand from Reserve Deck");
        int safety = 0;
        while (safety++ < 16 && !scn.LSHasCardChoiceAvailable(maker)) {
            if (scn.DSGetDecision() != null) {
                scn.DSPass();
            }
            else if (scn.LSGetDecision() != null) {
                scn.LSPass();
            }
            else {
                break;
            }
        }
        scn.LSChooseCard(maker);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, maker);
    }

    @Test
    public void HoppingMadMakesSavripImmuneToAlterWhileC3POAtBattleground() {
        var scn = GetScenario();
        var hopping = scn.GetLSCard("hopping");
        var threepio = scn.GetLSCard("threepio");
        var savrip = scn.GetLSCard("savrip");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, threepio);
        scn.AttachCardsTo(threepio, hopping);
        scn.MoveCardsToLSSideOfTable(savrip);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), savrip, Title.Alter));
    }

    private VirtualTableScenario GetSavripScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hoppingMad", "2220_125");
                    put("threepio", "1_5");
                    put("savrip", "1_55");
                    put("thankTheMaker", "1_114");
                    put("doomed", "1_120");
                    put("falcon", "1_143");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("desert", "1_290");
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
    public void HoppingMadSavripIsImmuneToAlterOnlyWhileThreepioIsPresentAtABattleground() {
        var scn = GetSavripScenario();
        var savrip = scn.GetLSCard("savrip");
        var threepio = scn.GetLSCard("threepio");
        var falcon = scn.GetLSCard("falcon");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(savrip);
        scn.MoveCardsToLocation(site, threepio, falcon);
        scn.AttachCardsTo(threepio, scn.GetLSCard("hoppingMad"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), savrip, Title.Alter));

        scn.BoardAsPassenger(falcon, threepio);
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), savrip, Title.Alter));
    }

    @Test
    public void HoppingMadTakesOnlyTheNamedCardsOncePerTurn() {
        var scn = GetSavripScenario();
        var hoppingMad = scn.GetLSCard("hoppingMad");
        var threepio = scn.GetLSCard("threepio");
        var savrip = scn.GetLSCard("savrip");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), threepio);
        scn.AttachCardsTo(threepio, hoppingMad);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(savrip, scn.GetLSCard("thankTheMaker"), scn.GetLSCard("doomed"), scn.GetLSCard("trooper"));
        scn.LSUseCardAction(hoppingMad, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to take into hand");
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(savrip);
        scn.PassAllResponses();

        assertInHand(savrip);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(hoppingMad, "Take card into hand from Reserve Deck"));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2220_125");
                    put("current", "1220_125");
                }},
                new HashMap<>() {{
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
    public void HoppingMadVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploy on non-[Episode I] C-3PO. Once per turn, you may take How Did We Get Into This Mess?, Mantellian Savrip, Thank The Maker, or We're Doomed into hand from Reserve Deck; reshuffle. If C-3PO present at a battleground, Savrip is immune to Alter. Thank The Maker is a Used Interrupt and treat '5' in its game text as '3'.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1220_125", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
