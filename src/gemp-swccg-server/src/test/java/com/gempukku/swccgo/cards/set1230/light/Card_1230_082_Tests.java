package com.gempukku.swccgo.cards.set1230.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_082_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tawss", "1230_82");
                    put("doallyn", "6_38");
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("council", "12_76");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("control", "4_139");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tawss").getBlueprint();
        assertEquals("Tawss Khaa", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tawss");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    private VirtualTableScenario DrainStarted(String tawssAt, String drainAt) {
        var scn = GetScenario();
        scn.StartGame();
        var walkway = scn.GetLSStartingLocation();
        var cantina = scn.GetLSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(tawssAt.equals("walkway") ? walkway : cantina, scn.GetLSCard("tawss"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("control"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(drainAt.equals("walkway") ? walkway : cantina);
        return scn;
    }

    private boolean CancelOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("control")))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void TawssKhaaProtectsYourForceDrainAtHerSite() {
        assertFalse(CancelOffered(DrainStarted("cantina", "cantina")));
    }

    @Test
    public void TawssKhaaDoesNotProtectForceDrainElsewhere() {
        assertTrue(CancelOffered(DrainStarted("walkway", "cantina")));
    }

    @Test
    public void TawssKhaaProtectsYourForceDrainAtSergeantDoallynsSiteOnlyWhileAtBattlegroundPlanetSite() {
        for (boolean atPlanetSite : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var cantina = scn.GetLSCard("cantina");
            scn.MoveLocationToTable(cantina);
            scn.MoveCardsToLocation(cantina, scn.GetLSCard("doallyn"));
            // Chasm Walkway is a mobile site, not a planet site
            scn.MoveCardsToLocation(atPlanetSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("tawss"));
            scn.MoveCardsToDSHand(scn.GetDSCard("control"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(cantina);
            assertEquals(!atPlanetSite, CancelOffered(scn));
        }
    }

    @Test
    public void TawssKhaaKeepsYourForceDrainBonusFromBeingCanceled() {
        for (boolean withTawss : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var cantina = scn.GetLSCard("cantina");
            scn.MoveLocationToTable(cantina);
            // "Non-unique lightsaber Force drain bonuses everywhere are canceled."
            scn.MoveLocationToTable(scn.GetLSCard("council"));
            scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            scn.MoveCardsToLocation(withTawss ? cantina : scn.GetLSStartingLocation(), scn.GetLSCard("tawss"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(cantina);
            scn.DSPass();
            scn.LSUseCardAction(scn.GetLSCard("saber"));
            scn.PassAllResponses();
            assertEquals(withTawss ? 3 : 2, scn.GetForceDrainTotal());
        }
    }

    @Test
    public void TawssKhaaIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("tawss"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("tawss")), scn.epsilon);
    }
}
