package com.gempukku.swccgo.cards.set1104.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1104_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rieekan", "1104_8");
                    put("atgar", "3_72");
                    put("base", "111_1");
                    put("golan", "3_75");
                    put("survival", "3_30");
                    put("minersite", "3_61");
                    put("kalit", "1_28");
                    put("tauntaun", "3_70");
                }},
                new HashMap<>() {{
                    put("wampaCave", "3_150");
                    put("ridge", "3_149");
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
    public void GeneralCarlistRieekanStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rieekan").getBlueprint();

        assertEquals("General Carlist Rieekan", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.HOTH);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void GeneralCarlistRieekanPowersArtilleryWeaponsAtSameAndRelatedSitesAndAddsTwoForfeit() {
        var scn = GetScenario();
        var rieekan = scn.GetLSCard("rieekan");
        var atgar = scn.GetLSCard("atgar");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, rieekan, atgar);
        assertTrue(scn.game().getModifiersQuerying().isPowered(scn.gameState(), atgar));
        assertEquals(4, scn.GetForfeit(atgar));
    }

    @Test
    public void GeneralCarlistRieekanDeploysAnArtilleryWeaponFromReserveDeckDuringDeployPhase() {
        var scn = GetScenario();
        var rieekan = scn.GetLSCard("rieekan");
        var atgar = scn.GetLSCard("atgar");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, rieekan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(atgar);
        assertTrue(scn.LSCardActionAvailable(rieekan, "Deploy card from Reserve Deck"));
        scn.LSUseCardAction(rieekan, "Deploy card from Reserve Deck");
        chooseFromSearch(scn, atgar);
        scn.PassAllResponses();
        assertTrue(atgar.getZone().isInPlay());
    }

    private void chooseFromSearch(VirtualTableScenario scn, PhysicalCardImpl card) {
        int safety = 0;
        while (safety++ < 16 && !scn.LSHasCardChoiceAvailable(card)) {
            if (scn.DSGetDecision() != null) {
                scn.DSPass();
            } else if (scn.LSGetDecision() != null) {
                scn.LSPass();
            } else {
                break;
            }
        }
        scn.LSChooseCard(card);
    }

    @Test
    public void GeneralCarlistRieekanHelpsOnlyYourArtilleryAtSameAndRelatedSites() {
        var scn = GetScenario();
        var rieekan = scn.GetLSCard("rieekan");
        var atgar = scn.GetLSCard("atgar");
        var ridge = scn.GetDSCard("ridge");
        var cave = scn.GetDSCard("wampaCave");
        var mods = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(ridge, rieekan);
        scn.MoveCardsToLocation(cave, atgar);
        assertTrue(mods.isPowered(scn.gameState(), atgar));
        assertEquals(4, scn.GetForfeit(atgar));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), atgar);
        assertFalse(mods.isPowered(scn.gameState(), atgar));
        assertEquals(2, scn.GetForfeit(atgar));
    }

    @Test
    public void GeneralCarlistRieekanDeploysOneListedCardOncePerDeployPhase() {
        var scn = GetScenario();
        var rieekan = scn.GetLSCard("rieekan");
        var survival = scn.GetLSCard("survival");
        var golan = scn.GetLSCard("golan");
        var trooper = scn.GetLSCard("kalit");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rieekan);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(rieekan, "Deploy card from Reserve Deck"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.MoveCardsToTopOfLSReserveDeck(survival, golan, trooper);
        scn.LSUseCardAction(rieekan, "Deploy card from Reserve Deck");
        chooseFromSearch(scn, survival);
        if (scn.LSHasCardChoiceAvailable(rieekan))
            scn.LSChooseCard(rieekan);
        scn.PassAllResponses();
        assertEquals(rieekan, survival.getAttachedTo());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(rieekan, "Deploy card from Reserve Deck"));
    }

    @Test
    public void GeneralCarlistRieekanFindsNewSecretBaseAndHothCardsButNoOtherCard() {
        var scn = GetScenario();
        var rieekan = scn.GetLSCard("rieekan");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("minersite"));
        scn.MoveCardsToLocation(scn.GetLSCard("minersite"), rieekan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("base"), scn.GetLSCard("survival"), scn.GetLSCard("golan"),
                scn.GetLSCard("tauntaun"), scn.GetLSCard("kalit"));
        scn.LSUseCardAction(rieekan, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(selectable(scn, scn.GetLSCard("base")));
        assertTrue(selectable(scn, scn.GetLSCard("survival")));
        assertTrue(selectable(scn, scn.GetLSCard("golan")));
        assertFalse(selectable(scn, scn.GetLSCard("kalit")));
    }

    /** Whether the open list of cards lets Light Side pick the card (such lists also show cards that may not be picked). */
    private boolean selectable(VirtualTableScenario scn, PhysicalCardImpl card) {
        int i = scn.LSGetADParamAsList("blueprintId").indexOf(card.getBlueprintId(true));
        return i >= 0 && scn.LSGetADParamAsList("selectable").get(i).equals("true");
    }
}
