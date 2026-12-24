package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1106_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("denied", "1106_1");
                    put("luke", "1_19");
                    put("leia", "108_2");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("stunning", "2_140");
                    put("vader", "1_168");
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
    public void AccessDeniedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("denied").getBlueprint();

        assertEquals("Access Denied", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AccessDeniedDeploysOnTable() {
        var scn = GetScenario();
        var denied = scn.GetLSCard("denied");

        scn.StartGame();
        scn.MoveCardsToLSHand(denied);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(denied));
        scn.LSDeployCard(denied);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, denied);
    }

    @Test
    public void AccessDeniedMakesNonPermanentWeaponRebelsOfAbilityMoreThanThreeImmuneToAttritionLessThanFourAtCloudCitySites() {
        var scn = GetScenario();
        var denied = scn.GetLSCard("denied");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(denied);
        scn.MoveCardsToLocation(site, luke);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
    }

    @Test
    public void AccessDeniedMakesCloudCitySitesImmuneToStunningLeader() {
        var scn = GetScenario();
        var denied = scn.GetLSCard("denied");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(denied);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), site, Title.Stunning_Leader));
    }

    @Test
    public void AccessDeniedDoesNotProtectPermanentWeaponOrLowAbilityRebels() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("denied"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("han"));
        var querying = scn.game().getModifiersQuerying();
        assertEquals(0, querying.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("leia")), scn.epsilon);
        assertEquals(0, querying.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("han")), scn.epsilon);
    }
}
